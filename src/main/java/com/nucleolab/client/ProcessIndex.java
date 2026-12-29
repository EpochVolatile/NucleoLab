package com.nucleolab.client;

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
    record Entry(ResourceLocation id,ProcessRecipe job,boolean smelting,String station,String inputs,String outputs) {
        boolean matches(Field filter,String query){
            return switch(filter){
                case MACHINE->station.contains(query);
                case INPUT->inputs.contains(query);
                case OUTPUT->outputs.contains(query);
                case ALL->station.contains(query)||inputs.contains(query)||outputs.contains(query)||normalize(id.toString()).contains(query);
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
        return new Entry(id,job,furnace,normalize(machine.toString()),normalize(in.toString()),normalize(out.toString()));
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
        return List.copyOf(list);
    }
}
