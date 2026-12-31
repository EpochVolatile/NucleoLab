package com.nucleolab.gametest;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.accelerator.ClinicalBatch;
import com.nucleolab.grid.*;
import com.nucleolab.light.Lighting;
import com.nucleolab.oncology.*;
import com.nucleolab.sample.SampleContent;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class ContinuityGameTests {
    private static BlockEntity restore(ServerLevel l,BlockPos p) {
        var registry=l.registryAccess();
        var state=l.getBlockState(p);
        var tag=l.getBlockEntity(p).saveWithFullMetadata(registry);
        l.removeBlockEntity(p);
        var replacement=BlockEntity.loadStatic(p,state,tag,registry);
        if(replacement==null)throw new AssertionError("Cannot reload "+state);
        l.setBlockEntity(replacement);
        return replacement;
    }

    @GameTest(template="lab",batch="lab_clocks")
    public static void halfwayThroughVentilationTheRemainingServiceIsStillPaid(GameTestHelper h) {
        var l=h.getLevel();
        var p=h.absolutePos(new BlockPos(4,3,5));
        l.setBlockAndUpdate(p.south(),Blocks.STONE.defaultBlockState());
        l.setBlockAndUpdate(p,Clinic.FAN.get().defaultBlockState());
        var energy=l.getCapability(Capabilities.EnergyStorage.BLOCK,p,Direction.WEST);
        h.assertTrue(energy.receiveEnergy(10,false)==10,"Power the fan for one interval");
        h.runAfterDelay(10,()->{
            var old=(Station.Unit)l.getBlockEntity(p);
            h.assertTrue(old.powered() && energy.getEnergyStored()==0,"Fan did not buy one interval");
            var fan=(Station.Unit)restore(l,p);
            h.assertTrue(fan.powered(),"Reload lost the paid second half of the ventilation interval");
            h.assertTrue(energy.receiveEnergy(10,false)==0,"Old fan still accepts power");
        });
        h.runAfterDelay(24,()->{
            h.assertTrue(!((Station.Unit)l.getBlockEntity(p)).powered(),"Reload extended service without power");
            h.succeed();
        });
    }

    @GameTest(template="lab",batch="lab_clock_command")
    public static void daylightCommandsAndDawnCannotAdvanceEquipment(GameTestHelper h) throws CommandSyntaxException {
        var l=h.getLevel();
        var server=l.getServer();
        var p=h.absolutePos(new BlockPos(4,3,4));
        l.setBlockAndUpdate(p.below(),Blocks.STONE.defaultBlockState());
        l.setBlockAndUpdate(p,Lighting.TORCH.get().defaultBlockState());
        long now=l.getGameTime(),day=l.getDayTime();
        var vial=new ClinicalBatch(UUID.randomUUID(),"f18",now,100,109.8,ClinicalBatch.VIAL);
        var lamp=l.getBlockEntity(p);
        var before=lamp.saveWithoutMetadata(l.registryAccess());
        h.assertTrue(before.getInt("fuel")>0,"Torch not lit");
        var source=server.createCommandSourceStack().withPermission(4).withSuppressedOutput();
        try {
            for (String command:new String[]{"time set 0","time add 240000","time set night"}) {
                server.getCommands().getDispatcher().execute(command,source);
                for(var world:server.getAllLevels())
                    h.assertTrue(world.getGameTime()==now && vial.activity(world.getGameTime())==100,"Wrong clock in "+world.dimension());
                l.setDayTime((Math.floorDiv(l.getDayTime(),24000L)+1)*24000L);
                l.getBlockState(p).tick(l,p,l.random);
                h.assertTrue(lamp.saveWithoutMetadata(l.registryAccess()).getInt("fuel")==before.getInt("fuel"),
                        "Daylight jump spent torch fuel");
            }
        } finally { l.setDayTime(day); }
        h.succeed();
    }

    @GameTest(template="lab",batch="lab_redstone")
    public static void togglingEveryTickDoesNotMultiplyVentilationCredit(GameTestHelper h) {
        var l=h.getLevel();
        var p=h.absolutePos(new BlockPos(5,4,5));
        l.setBlockAndUpdate(p.south(),Blocks.SMOOTH_STONE.defaultBlockState());
        l.setBlockAndUpdate(p,Clinic.FAN.get().defaultBlockState());
        var power=l.getCapability(Capabilities.EnergyStorage.BLOCK,p,Direction.DOWN);
        h.assertTrue(power.receiveEnergy(100,false)==100,"Initial energy");
        for(int i=1;i<=80;i++){
            boolean on=i%2==1;
            h.runAfterDelay(i,()->{
                l.setBlockAndUpdate(p.east(),(on?Blocks.REDSTONE_BLOCK:Blocks.AIR).defaultBlockState());
                h.assertTrue(((Station.Unit)l.getBlockEntity(p)).powered() || !on,"Powered edge lost");
            });
        }
        h.runAfterDelay(81,()->{
            int used=100-power.getEnergyStored();
            h.assertTrue(used>=40 && used<=50 && used%10==0,"Charged more often than once per 20 ticks: "+used);
            h.succeed();
        });
    }

    @GameTest(template="lab")
    public static void competingPlayersCanRetrieveAChargedDrawerOnlyOnce(GameTestHelper h) {
        var l=h.getLevel();
        var p=h.absolutePos(new BlockPos(4,3,5));
        l.setBlockAndUpdate(p,Grid.RACK.get().defaultBlockState());
        var frame=(Frame)l.getBlockEntity(p);
        var drawer=Grid.PACK.toStack();Pack.set(drawer,18307);
        h.assertTrue(frame.insert(drawer) && drawer.isEmpty(),"Rack setup");
        try(var a=new LabTestPlayer(l);var b=new LabTestPlayer(l)) {
            a.setPos(p.north().getCenter());b.setPos(p.east().getCenter());
            frame.use(a,ItemStack.EMPTY,true);
            frame.use(b,ItemStack.EMPTY,true);
            h.assertTrue(frame.count()==0 && a.getInventory().countItem(Grid.PACK.get())==1
                    && b.getInventory().countItem(Grid.PACK.get())==0 && Pack.charge(a.getInventory().getItem(0))==18307,
                    "Two viewers retrieved the same drawer or charge disappeared");
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void pharmacyRejectsStaleAndNonFiniteVialsWithoutBlockingAFreshOne(GameTestHelper h){
        var l=h.getLevel();
        var p=h.absolutePos(new BlockPos(5,3,5));
        l.setBlockAndUpdate(p,Clinic.BENCH.get().defaultBlockState());
        var io=l.getCapability(Capabilities.ItemHandler.BLOCK,p,Direction.UP);
        long now=l.getGameTime();
        for(long time:new long[]{now-120000,now+1,Long.MIN_VALUE,now}) {
            var lot=new ClinicalBatch(UUID.randomUUID(),"i131",time,time==now?Double.NaN:100,1,ClinicalBatch.VIAL);
            var sample=lot.check(SampleContent.sample("i131"));
            h.assertTrue(!io.isItemValid(0,sample) && ItemStack.matches(sample,io.insertItem(0,sample,true))
                    && ItemStack.matches(sample,io.insertItem(0,sample,false)) && io.getStackInSlot(0).isEmpty(),
                    "Invalid vial accepted at epoch "+time);
        }
        var vial=new ClinicalBatch(UUID.randomUUID(),"i131",now,80,1,ClinicalBatch.VIAL).check(SampleContent.sample("i131"));
        for(long epoch:new long[]{0,1,30,24000,2400000,1L<<33}){
            var marked=new ClinicalBatch(UUID.randomUUID(),"i131",epoch,80,1,ClinicalBatch.VIAL)
                    .check(SampleContent.sample("i131"));
            var copy=ItemStack.parse(l.registryAccess(),marked.save(l.registryAccess())).orElseThrow();
            h.assertTrue(ItemStack.matches(marked,copy),"Vial label changed across save at tick "+epoch);
        }
        h.assertTrue(io.insertItem(0,vial,false).isEmpty() && io.extractItem(0,1,false).isEmpty(),"Fresh feed or custody");
        h.succeed();
    }
}
