package com.nucleolab.gametest;

import com.nucleolab.reactor.*;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class StandbyGameTests {
    @GameTest(template="lab",timeoutTicks=400)
    public static void savedIrradiationIsDisplayedOnceWithoutReplayingTheBatch(GameTestHelper h) {
        var level=h.getLevel();
        try (var user=new LabTestPlayer(level);
             var site=new ResearchCampusGameTests.Plot(h,user,Direction.SOUTH,"gamma_bunker")) {
            var panel=(com.nucleolab.frontier.HallConsole)level.getBlockEntity(site.at(0,1,2));
            var menu=user.inspect(panel);
            h.assertTrue(menu.clickMenuButton(user,4) && panel.running(),"First exposure");
            var lot=panel.inventory().serializeNBT(level.registryAccess());
            var nbt=panel.saveWithFullMetadata(level.registryAccess());
            panel.loadWithComponents(nbt,level.registryAccess());
            menu=user.inspect(panel);
            h.assertTrue(panel.running() && panel.hallReading(12)==0 && panel.hallReading(10)>0,
                    "Reload confused a saved run with reinserting a spent dosimeter");
            menu.clickMenuButton(user,4);
            h.assertTrue(!panel.running() && lot.equals(panel.inventory().serializeNBT(level.registryAccess())),
                    "Start command replayed an existing batch");
        }
        h.succeed();
    }

    @GameTest(template="lab",batch="nucleolab_border")
    public static void partialPoolRetainsHotStateAndResumesWithoutReset(GameTestHelper h){
        var l=h.getLevel();
        var example=PoolFixture.standard(h);
        h.assertTrue(example.setInsertion(.58),"Operate reference pool");
        for(int i=0;i<16;i++) example.advance(.25);
        var state=example.saveWithoutMetadata(l.registryAccess());
        var x=(example.getBlockPos().getX()>>4)*16+7;
        var z=(example.getBlockPos().getZ()>>4)*16+15;
        // Find the actual edge of the GameTest server's loaded area. No production
        // mock hook, chunk ticket or global test-specific branch in the scanner.
        while(l.isLoaded(new BlockPos(x,245,z+1)))z+=16;
        var panel=new BlockPos(x,245,z);
        var absent=panel.south();
        int flags=Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE;
        var controller=ReactorContent.CONTROLLER.get().defaultBlockState()
                .setValue(PoolReactorControllerBlock.FACING,Direction.NORTH);
        l.setBlock(panel,controller,flags);
        var restored=(PoolReactorControllerBlockEntity)l.getBlockEntity(panel);
        restored.loadWithComponents(state,l.registryAccess());
        for(var d:new Direction[]{Direction.WEST,Direction.EAST})
            l.setBlock(panel.relative(d),ReactorContent.WALL.get().defaultBlockState(),flags);
        h.assertTrue(!l.isLoaded(absent),"Partial-load setup requested a ticket");
        for(int i=0;i<16;i++)restored.advance(.25);
        h.assertTrue(restored.standby() && !l.isLoaded(absent) && restored.state().equals(example.state())
                && restored.insertion()==example.insertion() && restored.fePerTick()==0,
                "Unloaded water caused a false trip, disappearing heat or free generation");
        l.getChunk(absent);
        for(int y=0;y<3;y++)for(var part:PoolBlueprint.layer(y)){
            var pos=PoolStructure.at(panel,Direction.NORTH,3,part.x(),y,part.z());
            if(!pos.equals(panel))l.setBlock(pos,part.block().defaultBlockState(),flags);
        }
        example.advance(.25);
        restored.advance(.25);
        h.assertTrue(restored.assembled() && restored.state().equals(example.state()),"Did not resume at saved step");
        l.setBlock(absent,Blocks.AIR.defaultBlockState(),flags);
        h.assertTrue(restored.inspect().fault()==PoolStructure.Fault.WATER,"Confirmed water loss was masked");
        for(int y=0;y<3;y++)for(var part:PoolBlueprint.layer(y))
            l.setBlock(PoolStructure.at(panel,Direction.NORTH,3,part.x(),y,part.z()),Blocks.AIR.defaultBlockState(),flags);
        h.succeed();
    }
}
