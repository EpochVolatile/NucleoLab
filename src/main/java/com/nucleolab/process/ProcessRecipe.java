package com.nucleolab.process;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.nucleolab.NucleoLab;
import com.nucleolab.accelerator.AcceleratorContent;
import com.nucleolab.accelerator.ClinicalBatch;
import com.nucleolab.fuel.SpentFuelAssemblyItem;
import com.nucleolab.physics.field.FieldPhysics;
import com.nucleolab.process.ProcessSpec.Mode;
import com.nucleolab.sample.SampleContent;
import java.util.*;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The client catalogue and the server both consume the recipes that Minecraft actually loaded. */
public record ProcessRecipe(Item machine, List<Ingredient> inputs, List<ItemStack> products,
                            int fe, int ticks, int water, Mode mode, String nuclide)
        implements Recipe<ProcessRecipe.Batch> {
    public static final RecipeType<ProcessRecipe> TYPE=RecipeType.simple(NucleoLab.id("process"));
    private static final Codec<Mode> RULE=Codec.STRING.comapFlatMap(s -> {
        for (var rule:Mode.values()) if(rule.key().equals(s)) return DataResult.success(rule);
        return DataResult.error(()->"Unknown process mode "+s);
    },Mode::key);
    public static final MapCodec<ProcessRecipe> CODEC=RecordCodecBuilder.<ProcessRecipe>mapCodec(b->b.group(
            BuiltInRegistries.ITEM.byNameCodec().fieldOf("machine").forGetter(ProcessRecipe::machine),
            Ingredient.CODEC_NONEMPTY.listOf(0,3).fieldOf("inputs").forGetter(ProcessRecipe::inputs),
            ItemStack.STRICT_CODEC.listOf(1,5).fieldOf("products").forGetter(ProcessRecipe::products),
            Codec.intRange(0,160000).fieldOf("fe").forGetter(ProcessRecipe::fe),
            Codec.intRange(1,72000).fieldOf("ticks").forGetter(ProcessRecipe::ticks),
            Codec.intRange(0,4000).optionalFieldOf("water_mb",0).forGetter(ProcessRecipe::water),
            RULE.optionalFieldOf("mode",Mode.DIRECT).forGetter(ProcessRecipe::mode),
            Codec.STRING.optionalFieldOf("nuclide","").forGetter(ProcessRecipe::nuclide)
    ).apply(b,ProcessRecipe::new)).validate(ProcessRecipe::validate);
    public static final RecipeSerializer<ProcessRecipe> SERIALIZER=new RecipeSerializer<>() {
        private final StreamCodec<RegistryFriendlyByteBuf,ProcessRecipe> stream=ByteBufCodecs.fromCodecWithRegistries(CODEC.codec());
        @Override public MapCodec<ProcessRecipe> codec(){return CODEC;}
        @Override public StreamCodec<RegistryFriendlyByteBuf,ProcessRecipe> streamCodec(){return stream;}
    };

    public static void register(IEventBus bus) {
        var types=DeferredRegister.create(Registries.RECIPE_TYPE,NucleoLab.MODID);
        var codecs=DeferredRegister.create(Registries.RECIPE_SERIALIZER,NucleoLab.MODID);
        types.register("process",()->TYPE);
        codecs.register("process",()->SERIALIZER);
        types.register(bus);
        codecs.register(bus);
    }

    public ProcessSpec specification(){
        return new ProcessSpec(BuiltInRegistries.ITEM.getKey(machine).getPath(),mode,inputs.size(),products.size(),fe,ticks,water,nuclide);
    }
    private DataResult<ProcessRecipe> validate(){
        var error=specification().error();
        if(!BuiltInRegistries.ITEM.getKey(machine).getNamespace().equals(NucleoLab.MODID) || error!=null)
            return DataResult.error(()->"Invalid NucleoLab process "+machine+" ("+error+")");
        if((specification().machine().equals("gas_centrifuge") || mode==Mode.COOLED || mode==Mode.CHECKED)
                && products.stream().anyMatch(s->s.getCount()!=1))
            return DataResult.error(()->"This machine has single-item output ports");
        if(machine==com.nucleolab.orbital.Orbit.BRIDGE.asItem() && com.nucleolab.orbital.Mission.of(products)==null)
            return DataResult.error(()->"Orbital processing requires a flight crystal, exhibition crystal or chart with drawings");
        if(machine==com.nucleolab.xfel.Xfel.CONSOLE.asItem()){
            var result=products.getFirst();
            if(!products.get(1).is(com.nucleolab.xfel.Xfel.MOVIE.get()) ||
                    !(result.is(com.nucleolab.xfel.Xfel.MAP.get()) || result.is(com.nucleolab.xfel.Xfel.ARMOUR.get())
                            || result.is(com.nucleolab.xfel.Xfel.COIL.get())))
                return DataResult.error(()->"XFEL expects one research product and a movie");
        }
        if(mode==Mode.EXHIBIT && (!(products.getFirst().getItem() instanceof com.nucleolab.museum.Specimen)
                || products.getFirst().is(com.nucleolab.museum.Museum.MEDAL.get()) || products.getFirst().getCount()!=1))
            return DataResult.error(()->"Use a single exhibition template. Medals are issued only after drills.");
        return DataResult.success(this);
    }

    public record Batch(Item station,List<ItemStack> stacks) implements RecipeInput {
        @Override public int size(){return stacks.size();}
        @Override public ItemStack getItem(int slot){return stacks.get(slot);}
    }

    public boolean accepts(int slot,ItemStack stack,long now) {
        if(slot<0 || slot>=inputs.size() || stack.isEmpty() || !inputs.get(slot).test(stack))return false;
        if(slot!=0)return true;
        if(machine==com.nucleolab.engineering.Engineering.SLIP.asItem())
            return stack.getOrDefault(com.nucleolab.engineering.Engineering.PACKED.get(),false);
        if(mode==Mode.COOLED)return SpentFuelAssemblyItem.cooled(stack);
        if(mode==Mode.CHECKED){
            var lot=ClinicalBatch.read(stack);
            return lot!=null && lot.stage()==ClinicalBatch.CHECKED && lot.matches(stack)
                    && lot.isotope().equals(nuclide) && lot.epoch()<=now && lot.activity(now)>=1;
        }
        if(mode==Mode.DIRECT && !nuclide.isEmpty()){
            var sample=stack.get(SampleContent.COMPONENT.get());
            return sample!=null && sample.primaryNuclideId().equals(nuclide);
        }
        return true;
    }

    @Override public boolean matches(Batch input,Level level) {
        if(input.station()!=machine || input.size()<inputs.size())return false;
        for(int i=0;i<inputs.size();i++)if(!accepts(i,input.getItem(i),level.getGameTime()))return false;
        return true;
    }

    public List<ItemStack> produce(ItemStack input,double roll,double relativeDose) {
        // Exhibition templates need a matching personal record, checked by ExhibitMenu.
        if(mode==Mode.EXHIBIT)return List.of();
        if(mode==Mode.PGNA) {
            var product=FieldPhysics.pgna(roll,input.is(com.nucleolab.field.Field.TAIL.get()));
            return List.of(products.get(product.ordinal()).copy());
        }
        if(mode==Mode.SELECTION && roll>=FieldPhysics.selection(relativeDose))return List.of();
        if(mode==Mode.CHECKED){
            var result=products.getFirst().copy();
            var lot=ClinicalBatch.read(input);
            if(lot==null || !lot.matches(input) || lot.stage()!=ClinicalBatch.CHECKED || !nuclide.equals(lot.isotope()))return List.of();
            result.set(AcceleratorContent.CLINICAL_BATCH.get(),lot);
            return List.of(result);
        }
        return products.stream().map(ItemStack::copy).toList();
    }
    @Override public ItemStack assemble(Batch input,HolderLookup.Provider registry){
        return produce(input.size()==0?ItemStack.EMPTY:input.getItem(0),0,1).stream().findFirst().orElse(ItemStack.EMPTY);
    }
    @Override public boolean canCraftInDimensions(int x,int y){return false;}
    @Override public boolean isSpecial(){return true;}
    @Override public boolean isIncomplete(){return inputs.stream().anyMatch(i->i.getItems().length==0);}
    @Override public ItemStack getResultItem(HolderLookup.Provider registry){return products.getFirst().copy();}
    @Override public NonNullList<Ingredient> getIngredients(){
        NonNullList<Ingredient> list=NonNullList.create();list.addAll(inputs);return list;
    }
    @Override public ItemStack getToastSymbol(){return new ItemStack(machine);}
    @Override public RecipeSerializer<?> getSerializer(){return SERIALIZER;}
    @Override public RecipeType<?> getType(){return TYPE;}

    private record Catalog(Collection<RecipeHolder<?>> recipes, Map<Item,List<ProcessRecipe>> stations) {}
    private static final Map<RecipeManager,Catalog> ACTIVE=Collections.synchronizedMap(new WeakHashMap<>());
    public static List<ProcessRecipe> at(Level level,Block station){
        if(level==null)return List.of();
        var manager=level.getRecipeManager();
        var index=ACTIVE.get(manager);
        var recipes=manager.getRecipes();
        if(index==null || index.recipes!=recipes){
            var map=new IdentityHashMap<Item,List<ProcessRecipe>>();
            manager.getAllRecipesFor(TYPE).stream().sorted(Comparator.comparing(RecipeHolder::id))
                    .map(RecipeHolder::value).forEach(r->map.computeIfAbsent(r.machine,k->new ArrayList<>()).add(r));
            index=new Catalog(recipes,map);
            ACTIVE.put(manager,index);
        }
        return index.stations.getOrDefault(station.asItem(),List.of());
    }
    public static ProcessRecipe find(Level level,Block station,ItemStack... stacks) {
        var batch=new Batch(station.asItem(),List.of(stacks));
        for(var r:at(level,station))if(r.matches(batch,level))return r;
        return null;
    }
    public static boolean allowed(Level level,Block station,int slot,ItemStack stack) {
        for(var r:at(level,station))if(r.accepts(slot,stack,level.getGameTime()))return true;
        return false;
    }
}
