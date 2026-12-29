package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.detector.*;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.physics.detector.DetectorArchetype;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import static com.nucleolab.detector.DetectorContent.*;

@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class DetectorLineGameTests {
    private DetectorLineGameTests() {}

    private static LabMachine place(GameTestHelper h,int x,int z,Block block){
        var pos=h.absolutePos(new BlockPos(x,2,z));
        h.getLevel().setBlock(pos,block.defaultBlockState(),18);
        return (LabMachine)h.getLevel().getBlockEntity(pos);
    }

    private static void click(GameTestHelper h,LabTestPlayer p,LabMachine bench,boolean crouch){
        var at=bench.getBlockPos();
        p.setPos(at.north(2).getBottomCenter());
        p.setShiftKeyDown(crouch);
        var aim=at.getCenter().subtract(p.getEyePosition());
        p.setYRot((float)Math.toDegrees(Math.atan2(-aim.x,aim.z)));
        p.setYHeadRot(p.getYRot());
        p.setXRot((float)-Math.toDegrees(Math.atan2(aim.y,aim.horizontalDistance())));
        var hit=(BlockHitResult)p.pick(p.blockInteractionRange(),1,false);
        h.assertTrue(hit.getType()==HitResult.Type.BLOCK && hit.getBlockPos().equals(at),"Missed "+bench.getBlockState());
        var result=p.gameMode.useItemOn(p,h.getLevel(),p.getMainHandItem(),InteractionHand.MAIN_HAND,hit);
        h.assertTrue(result.consumesAction(),"Click failed "+result);
        p.setShiftKeyDown(false);
    }

    @GameTest(template="megaplant",batch="sampleTransfers")
    public static void coveredLegacyPanelPreservesBufferAndRoutesOnlyFrontClicks(GameTestHelper h){
        var level=h.getLevel();
        var furnace=place(h,10,10,CRYSTAL_FURNACE_CONTROLLER.get());
        var pos=furnace.getBlockPos().north();
        level.setBlock(pos,com.nucleolab.power.PowerContent.BUFFER.get().defaultBlockState(),18);
        var battery=(com.nucleolab.power.EnergyBufferBlock.Entity)level.getBlockEntity(pos);
        battery.storage().receiveEnergy(400,false);
        var sample=ScintillatorIngotItem.of(ScintillatorCrystalComponent.ideal(DetectorArchetype.NAI_TL));
        furnace.inventory().setStackInSlot(3,sample.copy());
        try(var p=new LabTestPlayer(level)){
            p.setGameMode(GameType.SURVIVAL);
            for(var face:new Direction[]{Direction.WEST,Direction.NORTH,Direction.NORTH}){
                boolean take=p.containerMenu instanceof com.nucleolab.machine.MachineMenu;
                if(take)p.closeContainer();
                p.setShiftKeyDown(take);
                p.setPos(pos.relative(face,2).getBottomCenter());
                var ray=level.clip(new net.minecraft.world.level.ClipContext(p.getEyePosition(),pos.getCenter(),
                        net.minecraft.world.level.ClipContext.Block.OUTLINE,net.minecraft.world.level.ClipContext.Fluid.NONE,p));
                h.assertTrue(ray.getBlockPos().equals(pos)&&ray.getDirection()==face,"Missed legacy feed");
                p.gameMode.useItemOn(p,level,ItemStack.EMPTY,InteractionHand.MAIN_HAND,ray);
                h.assertTrue((p.containerMenu instanceof com.nucleolab.machine.MachineMenu)==(face==Direction.NORTH&&!take),
                        "Wrong legacy panel on "+face);
            }
            h.assertTrue(battery.storage().getEnergyStored()==400&&ItemStack.matches(p.getMainHandItem(),sample)
                    &&furnace.inventory().getStackInSlot(3).isEmpty(),"Covered panel lost energy or sample");
        }
        h.succeed();
    }

    @GameTest(template="megaplant",batch="sampleTransfers",timeoutTicks=220)
    public static void growthWindowsAndFloorFeedsLeaveBothOperatorsInReach(GameTestHelper h){
        var level=h.getLevel();
        var origin=h.absolutePos(new BlockPos(22,2,21));
        try(var player=new LabTestPlayer(level)){
            player.setYRot(0);
            player.setPos(origin.getBottomCenter());
            h.assertTrue(EndToEndMvpGameTests.run(player,"demo detector_lab")==1,"Course layout failed");
            player.setGameMode(GameType.SURVIVAL);
            for(int x:new int[]{2,6}){
                var desk=origin.offset(x,1,7);
                var machine=(CrystalFurnaceControllerBlockEntity)level.getBlockEntity(desk);
                h.assertTrue(machine!=null&&machine.inspect().valid()
                        &&level.getBlockState(desk.below()).is(com.nucleolab.power.PowerContent.BUFFER.get()),
                        "Supply must be below the panel");
                player.setPos(desk.north(2).getBottomCenter());
                var hit=level.clip(new net.minecraft.world.level.ClipContext(player.getEyePosition(),
                        desk.getCenter().add(0,-.18,0),net.minecraft.world.level.ClipContext.Block.OUTLINE,
                        net.minecraft.world.level.ClipContext.Fluid.NONE,player));
                h.assertTrue(level.noCollision(player)&&hit.getType()==HitResult.Type.BLOCK&&hit.getBlockPos().equals(desk),
                        "Blocked furnace "+desk+" by "+hit.getBlockPos());
                h.assertTrue(player.gameMode.useItemOn(player,level,ItemStack.EMPTY,InteractionHand.MAIN_HAND,hit)
                        .consumesAction() && player.containerMenu instanceof com.nucleolab.machine.MachineMenu,
                        "Panel not opened");
                player.closeContainer();
                h.assertTrue(machine.startGrowth(),"Missing power or ingredients");
            }
        }
        h.runAfterDelay(112,()->{
            for(int x:new int[]{2,6}){
                var source=(CrystalFurnaceControllerBlockEntity)level.getBlockEntity(origin.offset(x,1,7));
                h.assertTrue(!source.isGrowing()&&source.inventory().getStackInSlot(3).is(SCINTILLATOR_INGOT.get())
                        &&source.visualVessel()&&source.visualPuller()==(x==2),"Missing output or wrong idle state "+x);
            }
            h.succeed();
        });
    }

    @GameTest(template="megaplant",batch="sampleTransfers")
    public static void operatorsCarryOneCrystalAndPreserveItsHistory(GameTestHelper h){
        var furnace=place(h,5,10,CRYSTAL_FURNACE_CONTROLLER.get());
        var optics=(OpticalPolishingBenchBlockEntity)place(h,11,10,OPTICAL_POLISHING_BENCH.get());
        var glove=(GloveboxAssemblyBenchBlockEntity)place(h,17,10,GLOVEBOX_ASSEMBLY_BENCH.get());
        var raw=ScintillatorCrystalComponent.ideal(DetectorArchetype.NAI_TL).withOpticalFinish(false,false);
        furnace.inventory().setStackInSlot(3,ScintillatorIngotItem.of(raw));
        try(var a=new LabTestPlayer(h.getLevel());var b=new LabTestPlayer(h.getLevel())){
            a.setGameMode(GameType.SURVIVAL);
            b.setGameMode(GameType.SURVIVAL);
            click(h,a,furnace,true);
            click(h,b,furnace,true);
            h.assertTrue(furnace.inventory().getStackInSlot(3).isEmpty() && b.getMainHandItem().isEmpty()
                    && a.getMainHandItem().is(SCINTILLATOR_INGOT.get())
                    && raw.equals(ScintillatorIngotItem.data(a.getMainHandItem())),"Output duplicated or altered");
            a.setPos(furnace.getBlockPos().north(3).getBottomCenter());
            SampleHandoff.load(a,optics);
            h.assertTrue(optics.inventory().getStackInSlot(0).isEmpty(),"Out-of-reach insertion");
            click(h,a,optics,false);
            h.assertTrue(a.getMainHandItem().isEmpty()&&raw.equals(ScintillatorIngotItem.data(
                    optics.inventory().getStackInSlot(0))),"Crystal lost in transit");
            optics.inventory().setStackInSlot(1,BARIUM_SULFATE_COATING.toStack());
            h.assertTrue(optics.processNow(),"Polishing failed");
            click(h,b,optics,true);
            click(h,b,glove,false);
            h.assertTrue(raw.withOpticalFinish(true,true).equals(ScintillatorIngotItem.data(
                    glove.inventory().getStackInSlot(0)))&&b.getMainHandItem().isEmpty(),"Coating or history lost");
            glove.inventory().setStackInSlot(1,PMT_TUBE.toStack());
            h.assertTrue(glove.assembleNow()&&!glove.assembleNow()&&!glove.inventory().getStackInSlot(5).isEmpty(),
                    "Probe assembly did not consume exactly one crystal");
        }
        h.succeed();
    }

    @GameTest(template="megaplant",batch="sampleTransfers")
    public static void busyWaferPortPreservesBothSamples(GameTestHelper h){
        var cvd=place(h,6,9,CVD_REACTOR_CONTROLLER.get());
        var fab=(SemiconductorFabBenchBlockEntity)place(h,12,9,SEMICONDUCTOR_FAB_BENCH.get());
        try(var p=new LabTestPlayer(h.getLevel())){
            p.setGameMode(GameType.SURVIVAL);
            cvd.inventory().setStackInSlot(2,SC_CVD_DIAMOND_WAFER.toStack());
            fab.inventory().setStackInSlot(0,POLY_CVD_DIAMOND_WAFER.toStack());
            click(h,p,cvd,true);
            click(h,p,fab,false);
            h.assertTrue(p.getMainHandItem().is(SC_CVD_DIAMOND_WAFER.get())
                    &&fab.inventory().getStackInSlot(0).is(POLY_CVD_DIAMOND_WAFER.get()),"Overwrote a wafer");
            fab.inventory().extractItem(0,1,false);
            click(h,p,fab,false);
            fab.inventory().setStackInSlot(1,GOLD_EVAPORATION_TARGET.toStack());
            h.assertTrue(p.getMainHandItem().isEmpty()&&fab.fabricateNow()&&!fab.fabricateNow()
                    &&!fab.inventory().getStackInSlot(5).isEmpty(),"Wafer not consumed exactly once");
        }
        h.succeed();
    }
}
