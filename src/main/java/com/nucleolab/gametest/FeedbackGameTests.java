package com.nucleolab.gametest;

import com.nucleolab.fuel.FuelContent;
import com.nucleolab.fuel.GasCentrifugeBlockEntity;
import com.nucleolab.megascience.OnionColliderBlockEntity;
import com.nucleolab.nobel.BubbleChamberBlockEntity;
import com.nucleolab.oncology.Clinic;
import com.nucleolab.oncology.Station;
import com.nucleolab.physics.megascience.OnionColliderSimulator.PhysicsChannel;
import com.nucleolab.physics.nobel.BubbleChamberSimulator.BubbleEventKind;
import com.nucleolab.plant.CondenserBasinBlockEntity;
import com.nucleolab.plant.GiantTurbineControllerBlockEntity;
import com.nucleolab.radiation.RadiationContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.*;
import static com.nucleolab.gametest.EndToEndMvpGameTests.run;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class FeedbackGameTests {
    @GameTest(template="lab")
    public static void fanRedstoneAndFeAreSeparateFromTheClientMotor(GameTestHelper h){
        var world=h.getLevel();
        var pos=h.absolutePos(new BlockPos(4,3,4));
        var reg=world.registryAccess();
        world.setBlockAndUpdate(pos.south(),Blocks.STONE.defaultBlockState());
        world.setBlockAndUpdate(pos,Clinic.FAN.get().defaultBlockState());
        var fan=(Station.Unit)world.getBlockEntity(pos);
        var fe=world.getCapability(Capabilities.EnergyStorage.BLOCK,pos,Direction.UP);
        h.assertTrue(!fan.spinning() && fe.receiveEnergy(10,true)==10,"preflight");
        h.runAfterDelay(3,()->{
            h.assertFalse(fan.spinning(),"simulation spun the rotor");
            fe.receiveEnergy(10,false);
        });
        h.runAfterDelay(7,()->{
            var tag=fan.getUpdateTag(reg);
            h.assertTrue(fan.spinning() && tag.getBoolean("Blades") && tag.size()==1,"drive bit only");
            h.assertTrue(fe.getEnergyStored()==0 && !fan.saveWithoutMetadata(reg).contains("Blades"),"no persisted animation");
        });
        h.runAfterDelay(28,()->{
            h.assertFalse(fan.spinning() || fan.getUpdateTag(reg).getBoolean("Blades"),"unpaid motor");
            world.setBlockAndUpdate(pos.west(),Blocks.REDSTONE_BLOCK.defaultBlockState());
        });
        h.runAfterDelay(33,()->{
            h.assertTrue(fan.spinning() && fe.getEnergyStored()==0,"redstone did not start fan");
            world.removeBlock(pos.west(),false);
        });
        h.runAfterDelay(38,()->{h.assertFalse(fan.spinning(),"redstone motor did not stop");h.succeed();});
    }

    @GameTest(template="lab")
    public static void blockedCentrifugeStopsEvenWithFeedAndACharge(GameTestHelper h){
        var level=h.getLevel();
        var p=new BlockPos(4,3,4);
        h.setBlock(p,FuelContent.CENTRIFUGE.get());
        GasCentrifugeBlockEntity unit=h.getBlockEntity(p);
        var reg=level.registryAccess();
        unit.inventory().setStackInSlot(0,RadiationContent.URANINITE.toStack());
        unit.input().receiveEnergy(240,false);
        h.runAfterDelay(5,()->{
            var tag=unit.getUpdateTag(reg);
            h.assertTrue(unit.driven() && tag.getBoolean("Drum") && tag.size()==1,"client did not receive powered work");
            h.assertFalse(unit.saveWithoutMetadata(reg).contains("Drum"),"drum is not progress");
        });
        h.runAfterDelay(16,()->{
            h.assertFalse(unit.driven(),"outage must stop");
            unit.inventory().setStackInSlot(2,FuelContent.DEPLETED.toStack());
            unit.input().receiveEnergy(240,false);
        });
        h.runAfterDelay(22,()->{
            h.assertTrue(!unit.driven() && unit.input().getEnergyStored()==240,"blocked output spent energy");
            unit.inventory().extractItem(2,1,false);
        });
        h.runAfterDelay(27,()->{h.assertTrue(unit.driven(),"restart");h.succeed();});
    }

    @GameTest(template="megaplant")
    public static void colliderSendsTheAcceptedChannelAndExpiresOnTrip(GameTestHelper h) {
        var level=h.getLevel();
        var pos=h.absolutePos(new BlockPos(23,1,4));
        try(var user=new LabTestPlayer(level)){
            user.setYRot(0);user.setPos(Vec3.atBottomCenterOf(pos));
            h.assertTrue(run(user,"scale onion_collider")==1,"barrel");
        }
        var c=(OnionColliderBlockEntity)level.getBlockEntity(pos.offset(0,1,3));
        var reg=level.registryAccess();
        c.configure(PhysicsChannel.Z_DIMUON,true,false);
        h.assertFalse(c.collideAndReconstruct(null) || c.eventEnd()!=0,"false event");
        for(var channel:PhysicsChannel.values()){
            c.configure(channel,true,true);
            h.assertTrue(c.eventEnd()==0 && c.collideAndReconstruct(null),"channel "+channel);
            var tag=c.getUpdateTag(reg);
            h.assertTrue(tag.getInt("Ch")==channel.ordinal() && tag.getString("Barrel").equals("south")
                    && tag.getLong("EventEnd")==level.getGameTime()+100,"invalid frame");
            h.assertFalse(c.saveWithoutMetadata(reg).contains("EventEnd"),"replay on load");
        }
        level.removeBlock(c.getBlockPos().below(),false);
        h.runAfterDelay(8,()->{h.assertTrue(c.halted() && c.eventEnd()==0,"trip left active projections");h.succeed();});
    }

    @GameTest(template="megaplant")
    public static void bubbleImagesRequireANewExposure(GameTestHelper h) {
        var level=h.getLevel();
        var pos=h.absolutePos(new BlockPos(8,1,3));
        try(var user=new LabTestPlayer(level)){
            user.setYRot(0);user.setPos(Vec3.atBottomCenterOf(pos));
            h.assertTrue(run(user,"demo bubble_chamber")==1,"chamber");
        }
        var c=(BubbleChamberBlockEntity)level.getBlockEntity(pos.offset(0,1,3));
        var reg=level.registryAccess();
        for(var mode:BubbleEventKind.values()){
            c.configure(mode,27,true,2.5);
            h.assertTrue(c.eventEnd()==0 && c.triggerExpansion(null),"frame "+mode);
            var tag=c.getUpdateTag(reg);
            h.assertTrue(tag.getInt("Ev")==mode.ordinal() && tag.getInt("B10")==25
                    && tag.getLong("EventEnd")==level.getGameTime()+100,"event or field lost");
        }
        var saved=c.saveWithoutMetadata(reg);
        c.loadWithComponents(saved,reg);
        h.assertTrue(c.eventEnd()==0 && c.visualTracks(),"restore result without replaying");
        c.configure(BubbleEventKind.PAIR_PRODUCTION_EE,27,true,0);
        h.assertFalse(c.triggerExpansion(null) || c.eventEnd()!=0,"phantom pair");
        h.succeed();
    }

    @GameTest(template="megaplant")
    public static void powerIslandDrivesBothTheMixAndTheCondensingStage(GameTestHelper h) {
        var level=h.getLevel();
        var pos=h.absolutePos(new BlockPos(8,1,40));
        try(var user=new LabTestPlayer(level)){
            user.setYRot(180);user.setPos(Vec3.atBottomCenterOf(pos));
            h.assertTrue(run(user,"demo magnox_plant")==1,"plant");
        }
        var shaft=(GiantTurbineControllerBlockEntity)level.getBlockEntity(pos.offset(17,2,-8));
        var tower=(CondenserBasinBlockEntity)level.getBlockEntity(pos.offset(28,0,-22));
        var reg=level.registryAccess();
        h.assertTrue(shaft.visualRpm()>1200 && shaft.getUpdateTag(reg).getInt("AudioLoad")>0,"no running mix");
        h.assertTrue(tower.getUpdateTag(reg).getBoolean("Assist") && tower.plumeIntensity()>0,"tower");
        h.assertFalse(shaft.saveWithoutMetadata(reg).contains("AudioLoad"),"load is view-only");
        h.succeed();
    }

    @GameTest(template="megaplant", timeoutTicks=175)
    public static void isolatedShaftAndTowerCannotRunForeverWithoutAnIsland(GameTestHelper h) {
        var level=h.getLevel();
        var pos=h.absolutePos(new BlockPos(8,1,40));
        try(var user=new LabTestPlayer(level)){
            user.setYRot(180);user.setPos(Vec3.atBottomCenterOf(pos));
            h.assertTrue(run(user,"demo magnox_plant")==1,"plant");
        }
        var shaft=(GiantTurbineControllerBlockEntity)level.getBlockEntity(pos.offset(17,2,-8));
        var tower=(CondenserBasinBlockEntity)level.getBlockEntity(pos.offset(28,0,-22));
        h.assertTrue(shaft.visualRpm()>0 && tower.plumeIntensity()>0,"initial spin and steam");
        h.runAfterDelay(8,()->level.removeBlock(pos.offset(0,1,-4),false));
        h.runAfterDelay(124,()->{
            h.assertTrue(shaft.visualRpm()==0 && shaft.electricalLoad()==0 && tower.plumeIntensity()==0,
                    "orphan rotor rpm="+shaft.visualRpm()+" load="+shaft.electricalLoad()+" plume="+tower.plumeIntensity());
            h.succeed();
        });
    }
}
