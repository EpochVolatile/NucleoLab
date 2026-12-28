package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.apps.AppsContent;
import com.nucleolab.apps.MedicalGeneratorBlockEntity;
import com.nucleolab.reactor.GalleryPool;
import com.nucleolab.reactor.PoolReactorControllerBlockEntity;
import com.nucleolab.reactor.PoolStructure;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.gametest.EndToEndMvpGameTests.run;

@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class PowerExhibitGameTests {
    private PowerExhibitGameTests() {}

    @GameTest(template="megaplant",timeoutTicks=200,batch="deepPool")
    public static void galleryRequiresSealedWaterAndUsableStairs(GameTestHelper h){
        var l=h.getLevel();
        var base=h.absolutePos(new BlockPos(14,1,2));
        try(var p=new LabTestPlayer(l)){
            p.setPos(base.getBottomCenter());
            p.setYRot(0);
            var panel=base.offset(0,9,7);
            var obstruction=base.offset(0,10,12);
            l.setBlockAndUpdate(obstruction,Blocks.CHEST.defaultBlockState());
            var chest=l.getBlockEntity(obstruction);
            h.assertTrue(run(p,"scale pool_reactor size")==1&&run(p,"scale pool_reactor")==0
                    &&l.getBlockEntity(obstruction)==chest&&l.isEmptyBlock(panel),"Occupied pool was overwritten");
            l.removeBlock(obstruction,false);
            h.assertTrue(run(p,"scale pool_reactor")==1,"Gallery construction failed");
            var core=(PoolReactorControllerBlockEntity)l.getBlockEntity(panel);
            h.assertTrue(core.isRunning()&&core.fePerTick()>0&&core.structure().grid().equals(PoolStructure.REFERENCE),
                    "Deep pool failed to drive the classroom loop");
            for(int x:new int[]{-7,-6,6,7})for(int i=0;i<=9;i++){
                var step=base.offset(x,Math.min(i,8),2+i);
                h.assertTrue((i==9?l.getBlockState(step).isCollisionShapeFullBlock(l,step):
                        l.getBlockState(step).is(Blocks.STONE_BRICK_STAIRS))
                        &&l.isEmptyBlock(step.above())&&l.isEmptyBlock(step.above(2)),"Obstructed stair "+step);
            }
            for(var broken:new BlockPos[]{GalleryPool.at(panel,core.front(),3,4,6),
                    GalleryPool.at(panel,core.front(),0,1,5),GalleryPool.at(panel,core.front(),1,7,4),obstruction}){
                var keep=l.getBlockState(broken);
                l.setBlockAndUpdate(broken,broken.equals(obstruction)?Blocks.STONE.defaultBlockState():Blocks.AIR.defaultBlockState());
                core.advance(.25);
                h.assertTrue(!core.assembled()&&core.structure().location().equals(broken)&&core.state().scramActive()
                        &&core.fePerTick()==0&&!core.reset(),"Trip or location failed "+broken);
                l.setBlockAndUpdate(broken,keep);
                h.assertTrue(core.reset()&&core.setInsertion(.05),"Repair failed "+broken);
            }
        }
        h.succeed();
    }

    @GameTest(template="megaplant",timeoutTicks=200,batch="transferCell")
    public static void transferExhibitKeepsOneRealGenerator(GameTestHelper h){
        var l=h.getLevel();
        var base=h.absolutePos(new BlockPos(12,1,2));
        try(var p=new LabTestPlayer(l)){
            p.setPos(base.getBottomCenter());
            p.setYRot(0);
            h.assertTrue(run(p,"scale nuclear_apps size")==1 && run(p,"scale nuclear_apps")==1,"Build applications");
            var q=base.offset(2,1,3);
            var unit=(MedicalGeneratorBlockEntity)l.getBlockEntity(q);
            h.assertTrue(unit!=null && !unit.inventory().getStackInSlot(0).isEmpty()
                    && run(p,"scale nuclear_apps")==0 && l.getBlockEntity(q)==unit,"Lost the live column");
            h.assertTrue(l.getBlockState(base.offset(-2,1,3)).is(AppsContent.RTG.get())
                    && l.getBlockState(base.offset(-4,1,3)).is(AppsContent.RTG.get()),"Missing RTG pair");
            h.runAfterDelay(75,()->{
                try(var tech=new LabTestPlayer(l)){
                    var menu=tech.inspect(unit);
                    h.assertTrue(menu.clickMenuButton(tech,0)&&!menu.clickMenuButton(tech,0)
                            && unit.inventory().getStackInSlot(1).is(AppsContent.TRACER.get()),"Single vial elution");
                }
                h.succeed();
            });
        }
    }
}
