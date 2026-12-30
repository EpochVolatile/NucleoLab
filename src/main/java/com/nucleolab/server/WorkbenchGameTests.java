package com.nucleolab.server;

import com.nucleolab.advanced.MetrologyBenchBlockEntity;
import com.nucleolab.medicine.*;
import com.nucleolab.museum.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class WorkbenchGameTests {
    @GameTest(template="lab")
    public static void equipmentReportsOnInspection(GameTestHelper h){
        var l=h.getLevel();
        var p=FakePlayerFactory.getMinecraft(l);
        var at=h.absolutePos(new BlockPos(4,2,4));
        var missing=new java.util.ArrayList<String>();
        for(var holder:com.nucleolab.NucleoLab.BLOCKS.getEntries()){
            var block=holder.get();
            if(!(block instanceof net.minecraft.world.level.block.EntityBlock))continue;
            l.setBlock(at,block.defaultBlockState(),18);
            var be=l.getBlockEntity(at);
            if(com.nucleolab.team.Access.equipment(be)){
                h.assertTrue(net.minecraft.locale.Language.getInstance().has("bench.nucleolab.station."+holder.getId().getPath()),
                        "Missing station guide "+holder.getId());
                var c=Telemetry.block(p,at);
                if(c==null||c.first().getString().isBlank()||c.second().getString().isBlank())
                    missing.add(holder.getId().getPath());
            }
            l.setBlock(at,Blocks.AIR.defaultBlockState(),18);
        }
        h.assertTrue(missing.isEmpty(),"No reading "+missing);
        h.succeed();
    }

    @GameTest(template="lab")
    public static void flightGeAtCharacterizationBench(GameTestHelper h){
        var s=com.nucleolab.orbital.Orbit.GE.toStack();
        h.assertTrue(MetrologyBenchBlockEntity.isValidSample(s),"Orbital Ge missing");
        var pos=new BlockPos(3,2,3);
        h.setBlock(pos,com.nucleolab.advanced.AdvancedContent.METROLOGY_BENCH.get());
        var unit=(MetrologyBenchBlockEntity)h.getBlockEntity(pos);
        unit.inventory().setStackInSlot(0,s);
        double flight=unit.sampleResistivityOhmCm();
        unit.inventory().setStackInSlot(0,com.nucleolab.advanced.AdvancedContent.HPGE_12N_INGOT.toStack());
        h.assertTrue(flight>0 && flight==unit.sampleResistivityOhmCm(),"Matched teaching references");
        h.succeed();
    }

    @GameTest(template="lab")
    public static void matchedTracerPorts(GameTestHelper h){
        var pos=new BlockPos(3,2,3);
        h.setBlock(pos,MedicineContent.SPECT.get());
        var unit=(PetCtScannerBlockEntity)h.getBlockEntity(pos);
        var lutetium=com.nucleolab.accelerator.AcceleratorContent.LU177_PSMA_VIAL.toStack();
        var astatine=com.nucleolab.accelerator.AcceleratorContent.AT211_TAT_VIAL.toStack();
        for(int slot=0;slot<2;slot++){
            var inv=unit.inventory();
            h.assertTrue(inv.isItemValid(slot,lutetium),"Missing Lu port "+slot);
            inv.setStackInSlot(slot,lutetium);
            h.assertTrue(unit.hasSinglePhotonTracer()&&!unit.hasPositronTracer(),"SPECT tracer");
            h.assertTrue(inv.isItemValid(slot,astatine),"Missing alpha reference");
            inv.setStackInSlot(slot,astatine);
            h.assertTrue(!unit.hasSinglePhotonTracer()&&!unit.hasPositronTracer(),"Do not image alpha reference");
            inv.setStackInSlot(slot,ItemStack.EMPTY);
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void originalCredentialsFitInMuseum(GameTestHelper h){
        for(var s:java.util.List.of(MedicineContent.OPERATOR_LICENSE_BADGE.toStack(),
                com.nucleolab.engineering.Engineering.PROOF.toStack(),
                com.nucleolab.field.Field.LOG.toStack(),com.nucleolab.field.Field.NOTES.toStack())){
            var stamp=Stamp.read(s);
            h.assertTrue(stamp!=null && stamp.valid() && stamp.acquired()<0 && stamp.piece()!=Piece.HONOUR
                    && !Piece.ALL.contains(stamp.piece()),"Originals do not generate medals or archive rewards");
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void recycledPelletHasFuelUse(GameTestHelper h){
        var input=CraftingInput.of(2,1,java.util.List.of(
                com.nucleolab.advancedeng.AdvancedEngContent.RECYCLED_MOX_PELLET.toStack(),Items.IRON_BARS.getDefaultInstance()));
        var recipe=h.getLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING,input,h.getLevel());
        h.assertTrue(recipe.isPresent() && recipe.get().value().assemble(input,h.getLevel().registryAccess())
                .is(com.nucleolab.plant.PlantContent.FUEL_MOX.asItem()),"No recycled fuel assembly");
        h.succeed();
    }
}
