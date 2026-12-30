package com.nucleolab.client;

import com.nucleolab.NucleoLab;
import com.nucleolab.machine.MachineMenu;
import com.nucleolab.climate.ClimateContent;
import com.nucleolab.climate.ClimateUnit;
import com.nucleolab.process.ProcessRecipe;
import com.nucleolab.process.ProcessSpec.Mode;
import com.nucleolab.sample.SampleContent;
import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

/** Built only when the player opens the viewer. Entries come from this server's recipe manager. */
final class ProcessIndex {
    enum Field { ALL, MACHINE, INPUT, OUTPUT }
    record Note(Item machine,String key,List<ItemStack> examples,List<Ingredient> materials){}
    record Entry(ResourceLocation id,ProcessRecipe job,boolean smelting,String station,String inputs,String outputs,Note note) {
        Item machine(){return note==null?job.machine():note.machine();}
        boolean matches(Field filter,String query){
            return switch(filter){
                case MACHINE->station.contains(query);
                case INPUT->inputs.contains(query);
                case OUTPUT->outputs.contains(query);
                case ALL->station.contains(query)||inputs.contains(query)||outputs.contains(query)||normalize(id.toString()).contains(query)
                        ||note!=null && normalize(net.minecraft.locale.Language.getInstance().getOrDefault(note.key())).contains(query);
            };
        }
    }
    private ProcessIndex(){}
    static String normalize(String s){
        return s.toLowerCase(Locale.ROOT).replaceAll("[ _‐‑–-]","");
    }
    static String isotope(ItemStack item){
        var sample=item.get(SampleContent.COMPONENT.get());
        return sample==null?"":sample.primaryNuclideId();
    }
    private static void word(StringBuilder b,ItemStack item){
        b.append('|').append(item.getHoverName().getString()).append('|').append(BuiltInRegistries.ITEM.getKey(item.getItem()))
                .append('|').append(isotope(item));
    }
    private static Entry describe(ResourceLocation id,ProcessRecipe job,boolean furnace){
        var machine=new StringBuilder();
        word(machine,job.machine().getDefaultInstance());
        var in=new StringBuilder(job.nuclide());
        var out=new StringBuilder();
        if(!job.nuclide().isEmpty() && job.mode()==Mode.CHECKED)out.append(job.nuclide());
        if(job.water()>0)word(in,Items.WATER_BUCKET.getDefaultInstance());
        for(var ingredient:job.inputs())for(var item:ingredient.getItems())word(in,item);
        for(var item:job.products())word(out,item);
        return new Entry(id,job,furnace,normalize(machine.toString()),normalize(in.toString()),normalize(out.toString()),null);
    }
    static List<Entry> entries(Level level){
        var list=new ArrayList<Entry>();
        var book=level.getRecipeManager();
        book.getAllRecipesFor(ProcessRecipe.TYPE).stream()
                .sorted(Comparator.comparing(RecipeHolder::id))
                .filter(h->!h.value().isIncomplete()).forEach(h->list.add(describe(h.id(),h.value(),false)));
        // The induction furnace also runs standard single-input smelting recipes.
        // Respect the same container and explicit custom recipe precedence as ClimateUnit.
        var furnace=ClimateContent.Kind.FURNACE.get();
        book.getAllRecipesFor(RecipeType.SMELTING).stream().sorted(Comparator.comparing(RecipeHolder::id)).forEach(h->{
            var r=h.value();
            if(r.isIncomplete() || r.getIngredients().size()!=1)return;
            var choices=Arrays.stream(r.getIngredients().getFirst().getItems()).filter(s->!s.hasCraftingRemainingItem()
                    && !ProcessRecipe.allowed(level,furnace,0,s)).toArray(ItemStack[]::new);
            if(choices.length==0)return;
            var result=r.getResultItem(level.registryAccess());
            if(!result.isEmpty())list.add(describe(h.id(),new ProcessRecipe(furnace.asItem(),
                    List.of(Ingredient.of(choices)),List.of(result),ClimateUnit.SMELT_FE,ClimateUnit.SMELT_TICKS,0,Mode.DIRECT,""),true));
        });
        addNotes(list,level);
        return List.copyOf(list);
    }

    /** Preview examples from slot predicates. An input port is not a guarantee of a runnable recipe. */
    private static void addNotes(List<Entry> list,Level level){
        var builds=new HashMap<Item,List<Ingredient>>();
        for(var holder:level.getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING).stream()
                .filter(h->h.id().getNamespace().equals(NucleoLab.MODID)).sorted(Comparator.comparing(RecipeHolder::id)).toList()){
            var recipe=holder.value();
            if(recipe.isSpecial() || recipe.isIncomplete())continue;
            var product=recipe.getResultItem(level.registryAccess());
            if(!product.isEmpty())builds.putIfAbsent(product.getItem(),recipe.getIngredients().stream()
                    .filter(ingredient->!ingredient.isEmpty()).toList());
        }
        var language=net.minecraft.locale.Language.getInstance();
        var probes=new ArrayList<ItemStack>();
        for(var item:NucleoLab.ITEMS.getEntries())probes.add(item.get().getDefaultInstance());
        for(var item:List.of(Items.WATER_BUCKET,Items.GLASS_BOTTLE,Items.GOLD_INGOT,Items.IRON_INGOT,
                Items.COPPER_INGOT,Items.PAPER,Items.REDSTONE,Items.PISTON,Items.GLASS,Items.BLUE_ICE))
            probes.add(item.getDefaultInstance());
        for(var block:NucleoLab.BLOCKS.getEntries()){
            var id=block.getId();
            String key="bench.nucleolab.station."+id.getPath();
            if(!language.has(key))continue;
            var machine=block.get().asItem();
            var station=new StringBuilder();
            word(station,machine.getDefaultInstance());
            var examples=new ArrayList<ItemStack>();
            var in=new StringBuilder();
            var ports=MachineMenu.Layout.portsFor(id.getPath());
            if(id.getPath().equals("nuclide_analyzer")){
                var sample=SampleContent.SAMPLE.toStack();
                examples.add(sample);
                word(in,sample);
            }
            for(var stack:probes){
                for(var port:ports)if(port.accepts().test(stack)){
                    examples.add(stack);
                    word(in,stack);
                    break;
                }
            }
            list.add(new Entry(id,null,false,normalize(station.toString()),normalize(in.toString()),"",
                    new Note(machine,key,List.copyOf(examples),builds.getOrDefault(machine,List.of()))));
        }
    }
}
