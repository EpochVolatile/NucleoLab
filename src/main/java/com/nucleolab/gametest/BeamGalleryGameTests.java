package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.machine.ArcSection;
import com.nucleolab.machine.FieldMeshes;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.machine.SectionVariants;
import com.nucleolab.megascience.BeamHardware;
import com.nucleolab.megascience.CosmicRibBlockEntity;
import com.nucleolab.megascience.SynchrotronLightBlockEntity;
import com.nucleolab.sample.SampleContent;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.megascience.MegascienceContent.*;

@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class BeamGalleryGameTests {
    private BeamGalleryGameTests() {}

    @GameTest(template="megaplant",timeoutTicks=200,batch="beamHardware")
    public static void onlyExactSectionKeysNarrowTheSearch(GameTestHelper h){
        var definition=NucleoLab.FIELD_SECTION.get().getStateDefinition();
        var states=definition.getPossibleStates();
        for(var state:states){
            String key="facing="+state.getValue(ArcSection.FACE).getName()+",page="
                    +state.getValue(ArcSection.Field.PAGE)+",slot="+state.getValue(ArcSection.Field.SLOT);
            var values=SectionVariants.candidates(states,definition,key);
            var turned=state.cycle(ArcSection.Field.PAGE).cycle(ArcSection.FACE).cycle(ArcSection.Field.SLOT);
            h.assertTrue(turned!=state
                    &&turned.trySetValue(ArcSection.FACE,state.getValue(ArcSection.FACE))
                    .setValue(ArcSection.Field.SLOT,state.getValue(ArcSection.Field.SLOT))
                    .trySetValue(ArcSection.Field.PAGE,state.getValue(ArcSection.Field.PAGE))==state,
                    "Lost canonical section on page/slot/rotation round trip "+key);
            h.assertTrue(values.size()==1&&values.getFirst()==state,"Wrong model candidate "+key);
        }
        for(String bad:List.of("","facing=north","facing=north,page=1","facing=up,page=1,slot=0",
                "facing=north,page=1,slot=16","facing=north,page=1,slot=0,slot=1","facing=north,page=x,slot=0"))
            h.assertTrue(SectionVariants.candidates(states,definition,bad)==states,"Unexpected narrowing "+bad);
        var partial=states.subList(1,10);
        String valid="facing=north,page=1,slot=0";
        h.assertTrue(SectionVariants.candidates(partial,definition,valid)==partial,"Changed a custom state list");
        var other=Blocks.STONE.getStateDefinition();
        h.assertTrue(SectionVariants.candidates(other.getPossibleStates(),other,valid)==other.getPossibleStates(),
                "Changed an unrelated block");
        h.succeed();
    }

    private static void install(GameTestHelper h,BlockPos desk,Direction dir,BeamHardware mode){
        var level=h.getLevel();
        for(var part:mode.parts()){
            FieldMeshes.draw(part.id(),dir,(p,s)->level.setBlock(part.origin(desk,dir)
                    .relative(dir.getClockWise(),p.getX()).relative(dir,p.getZ()).above(p.getY()),s,18));
        }
        level.setBlock(desk,(mode==BeamHardware.FLASH?SYNCHROTRON_LIGHT_SOURCE:COSMIC_RIB_OBSERVATORY)
                .get().defaultBlockState(),18);
        h.assertTrue(mode.missing(level,desk,dir)==null,"Incomplete "+mode);
    }

    @GameTest(template="megaplant",timeoutTicks=200,batch="beamHardware")
    public static void twoOperatorsCannotRepeatAFragmentationOrMixModes(GameTestHelper h){
        var level=h.getLevel();
        var desk=h.absolutePos(new BlockPos(20,2,20));
        var f=Direction.NORTH;
        install(h,desk,f,BeamHardware.HFRS);
        try(var p=new LabTestPlayer(level);var q=new LabTestPlayer(level)){
            var line=(CosmicRibBlockEntity)level.getBlockEntity(desk);
            line.installArray(f,true);
            var a=p.inspect(line);
            var b=q.inspect(line);
            h.assertFalse(a.clickMenuButton(p,0),"Changed a dedicated station into an array");
            var ports=line.automation();
            h.assertTrue(!ports.isItemValid(0,CALCIUM48_ION_CAPSULE.toStack())
                    &&!ports.isItemValid(1,SampleContent.sample("sn132"))
                    &&ports.isItemValid(1,SampleContent.sample("u238")),"Shared port accepted the wrong projectile");
            // Force invalid stored data past the public input checks.
            line.inventory().setStackInSlot(0,CALCIUM48_ION_CAPSULE.toStack());
            h.assertFalse(line.observeFrontier(p),"Calcium is not the uranium projectile");
            line.inventory().setStackInSlot(1,SampleContent.sample("u238"));
            var at=BeamHardware.HFRS.parts().getFirst().origin(desk,f).above();
            var keep=level.getBlockState(at);
            level.setBlock(at,Blocks.AIR.defaultBlockState(),18);
            h.assertTrue(at.equals(BeamHardware.HFRS.missing(level,desk,f))&&!line.observeFrontier(p)
                    &&LabMachine.acceptsSample(line.inventory().getStackInSlot(1),"u238"),"Broken separator consumed a sample");
            level.setBlock(at,keep,18);
            a.clickMenuButton(p,3);
            b.clickMenuButton(q,3);
            h.assertTrue(line.inventory().getStackInSlot(1).isEmpty()
                    &&LabMachine.acceptsSample(line.inventory().getStackInSlot(2),"sn132")
                    &&line.inventory().getStackInSlot(2).getCount()==1,"Incorrect fragment count");
            line.inventory().setStackInSlot(1,SampleContent.sample("u238"));
            h.assertTrue(!line.observeFrontier(q)&&!line.inventory().getStackInSlot(1).isEmpty(),"Blocked output lost feed");
            line.inventory().extractItem(2,1,false);
            h.assertTrue(line.observeFrontier(q),"No restart after collection");
        }
        h.succeed();
    }

    @GameTest(template="megaplant",timeoutTicks=200,batch="beamHardware")
    public static void flashOrbitAndDamagedMagnetStopEmission(GameTestHelper h){
        var level=h.getLevel();
        var desk=h.absolutePos(new BlockPos(22,2,22));
        var f=Direction.EAST;
        install(h,desk,f,BeamHardware.FLASH);
        var light=(SynchrotronLightBlockEntity)level.getBlockEntity(desk);
        light.installFlash(f);
        h.assertFalse(light.automation().isItemValid(1,net.minecraft.world.item.Items.QUARTZ.getDefaultInstance()),
                "Bragg input still available on FLASH1");
        light.inventory().setStackInSlot(0,UNDULATOR_MAGNET_ARRAY.toStack());
        try(var p=new LabTestPlayer(level)){
            var menu=p.inspect(light);
            h.assertTrue(menu.value(3)==1000&&light.resolveCrystal(p),"FLASH1 start");
            for(int i=0;i<6;i++)menu.clickMenuButton(p,0);
            h.assertTrue(menu.value(3)==350&&!light.visualShining(),"Energy wrap did not reset emission");
            menu.clickMenuButton(p,1);
            menu.clickMenuButton(p,2);
            h.assertTrue(menu.value(3)==1250&&!light.resolveCrystal(p),"Misaligned orbit");
            menu.clickMenuButton(p,2);
            h.assertTrue(light.resolveCrystal(p),"No restart after alignment");
        }
        var gap=BeamHardware.FLASH.parts().getLast().origin(desk,f).above();
        var keep=level.getBlockState(gap);
        level.setBlock(gap,keep.setValue(ArcSection.FACE,f.getOpposite()),18);
        h.runAfterDelay(8,()->{
            h.assertTrue(gap.equals(BeamHardware.FLASH.missing(level,desk,f))&&!light.visualShining()
                    &&!light.resolveCrystal(null),"Undulator was not inspected while emitting");
            level.setBlock(gap,keep,18);
            h.assertTrue(!light.visualShining()&&light.resolveCrystal(null),"Repair or restart failed");
            light.inventory().extractItem(0,1,false);
            h.assertFalse(light.visualShining(),"Unpowered FLASH still emitting");
            h.succeed();
        });
    }

    @GameTest(template="megaplant",timeoutTicks=200,batch="beamHardware")
    public static void arrayNeedsScintillatorMuonTankAndWaterCell(GameTestHelper h){
        var level=h.getLevel();
        var desk=h.absolutePos(new BlockPos(20,2,8));
        var f=Direction.SOUTH;
        install(h,desk,f,BeamHardware.ARRAY);
        var monitor=(CosmicRibBlockEntity)level.getBlockEntity(desk);
        monitor.installArray(f,false);
        h.assertFalse(monitor.automation().isItemValid(0,CALCIUM48_ION_CAPSULE.toStack()),"Array accepted ion capsules");
        monitor.inventory().setStackInSlot(0,LHAASO_SCINTILLATOR_TILE.toStack());
        for(var part:BeamHardware.ARRAY.parts()){
            var pos=part.origin(desk,f);
            var keep=level.getBlockState(pos);
            level.setBlock(pos,Blocks.AIR.defaultBlockState(),18);
            h.assertTrue(pos.equals(BeamHardware.ARRAY.missing(level,desk,f))&&!monitor.observeFrontier(null),
                    "Unmonitored array section "+part.id());
            level.setBlock(pos,keep,18);
            h.assertTrue(monitor.observeFrontier(null),"Array failed after repair "+part.id());
        }
        monitor.configureLhaaso(true,false);
        h.assertFalse(monitor.observeFrontier(null),"Hadronic shower passed");
        h.succeed();
    }
}
