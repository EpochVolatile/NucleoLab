package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.fusionlab.FusionLabContent;
import com.nucleolab.fusionlab.HeatingBench.Route;
import com.nucleolab.machine.ArcSection;
import com.nucleolab.machine.FieldMeshes;
import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import static com.nucleolab.gametest.EndToEndMvpGameTests.run;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.ENABLED;

@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class HeatingGalleryGameTests {
    private HeatingGalleryGameTests(){}

    @GameTest(template="megaplant",batch="heating")
    public static void beamAndRadiofrequencyInterlocks(GameTestHelper h){
        var level=h.getLevel();
        var f=Direction.NORTH;
        var start=h.absolutePos(new BlockPos(21,2,34));
        try(var p=new LabTestPlayer(level);var other=new LabTestPlayer(level)){
            p.setPos(start.getBottomCenter());
            p.setYRot(f.toYRot());
            var first=start.relative(f,5).relative(f.getClockWise(),-4).above();
            var obstacle=first.relative(f,6);
            level.setBlock(obstacle,Blocks.CHEST.defaultBlockState(),18);
            var chest=(ChestBlockEntity)level.getBlockEntity(obstacle);
            chest.setItem(0,new ItemStack(Items.DIAMOND,3));
            h.assertTrue(run(p,"scale neutral_beam size")==1&&level.isEmptyBlock(first),"Preview placed a desk");
            h.assertTrue(run(p,"scale neutral_beam")==0&&level.isEmptyBlock(first)
                    &&level.getBlockEntity(obstacle)==chest&&chest.getItem(0).getCount()==3,"Occupied site damaged");
            level.removeBlockEntity(obstacle);
            level.setBlock(obstacle,Blocks.AIR.defaultBlockState(),18);
            h.assertTrue(run(p,"scale neutral_beam")==1,"Construction");
            p.setGameMode(GameType.SURVIVAL);
            other.setGameMode(GameType.SURVIVAL);
            for(var route:Route.values()){
                var desk=route==Route.NBI?first:first.relative(f.getClockWise(),13);
                h.assertTrue(level.getBlockState(desk).is(FusionLabContent.NBI_INJECTOR.get()),"Missing injector");
                h.assertTrue(route.missing(level,desk,f)==null,"Incomplete "+route);
                operate(h,level,p,desk,f);
                var head=desk.relative(f);
                operate(h,level,p,head,f.getClockWise());
                h.assertTrue(head.equals(route.missing(level,desk,f)),"Isolated injector accepted");
                operate(h,level,other,desk,f);
                h.assertTrue(!level.getBlockState(head).getValue(ENABLED),"Another player overrode isolation");
                operate(h,level,p,head,f.getClockWise());
                h.assertTrue(route.missing(level,desk,f)==null,"Local reset failed");
                var cells=new ArrayList<BlockPos>();
                FieldMeshes.draw(route.mesh,f,(offset,s)->cells.add(route.origin(desk,f)
                        .relative(f.getClockWise(),offset.getX()).above(offset.getY()).relative(f,offset.getZ())));
                for(int i:new int[]{0,cells.size()/2,cells.size()-1}){
                    var pos=cells.get(i);
                    var part=level.getBlockState(pos);
                    level.setBlock(pos,part.cycle(ArcSection.FACE),18);
                    h.assertTrue(pos.equals(route.missing(level,desk,f)),"Wrong rotation not located");
                    level.setBlock(pos,Blocks.AIR.defaultBlockState(),18);
                    h.assertTrue(pos.equals(route.missing(level,desk,f)),"Missing part not located");
                    level.setBlock(pos,part,18);
                    h.assertTrue(route.missing(level,desk,f)==null,"Repair not recognized");
                }
                other.setShiftKeyDown(true);
                operate(h,level,other,desk,f);
                other.setShiftKeyDown(false);
            }
        }
        h.succeed();
    }

    @GameTest(template="fusionfloor",batch="pulseAccess")
    public static void continuousPulseBridge(GameTestHelper h){
        try(var player=new LabTestPlayer(h.getLevel())){
            var start=h.absolutePos(new BlockPos(23,1,1));
            player.setPos(start.getBottomCenter());
            player.setYRot(Direction.SOUTH.toYRot());
            h.assertTrue(run(player,"scale z_pinch")==1,"Z hall placement");
            player.setGameMode(GameType.SURVIVAL);
            for(int x=-21;x<=21;x++)checkStep(h,player,start.offset(x,7,28));
        }
        h.succeed();
    }

    @GameTest(template="megaplant",batch="targetAccess")
    public static void targetGalleryHeadroom(GameTestHelper h){
        try(var player=new LabTestPlayer(h.getLevel())){
            var start=h.absolutePos(new BlockPos(23,1,1));
            player.setPos(start.getBottomCenter());
            player.setYRot(Direction.SOUTH.toYRot());
            h.assertTrue(run(player,"scale laser_icf_nif core")==1,"NIF placement");
            player.setGameMode(GameType.SURVIVAL);
            for(int x:new int[]{-9,9})for(int z=-2;z<=2;z++)
                checkStep(h,player,start.offset(z<0?x+Integer.signum(x):x,10,18+z));
        }
        h.succeed();
    }

    private static void checkStep(GameTestHelper h,LabTestPlayer p,BlockPos foot){
        p.setPos(foot.getBottomCenter());
        var box=p.getBoundingBox();
        h.assertTrue(h.getLevel().noCollision(box),"Blocked passage at "+foot);
        h.assertTrue(!h.getLevel().noCollision(box.move(0,-.03,0)),"Missing deck at "+foot);
    }

    private static void operate(GameTestHelper h,ServerLevel level,LabTestPlayer p,BlockPos at,Direction f){
        p.setPos(at.relative(f,-2).below().getBottomCenter());
        boolean strap=level.getBlockState(at).is(Route.RF.port.block.get());
        var aim=at.getCenter().add(0,strap?.292:0,0).subtract(p.getEyePosition());
        p.setYRot((float)Math.toDegrees(Math.atan2(-aim.x,aim.z)));
        p.setYHeadRot(p.getYRot());
        p.setXRot((float)-Math.toDegrees(Math.atan2(aim.y,aim.horizontalDistance())));
        var hit=(BlockHitResult)p.pick(p.blockInteractionRange(),1,false);
        h.assertTrue(level.noCollision(p)&&hit.getType()==HitResult.Type.BLOCK
                &&hit.getBlockPos().equals(at),"Injector out of reach "+at+" got "+hit.getBlockPos()
                +" "+hit.getType()+" free="+level.noCollision(p)+" eye="+p.getEyePosition());
        h.assertTrue(p.gameMode.useItemOn(p,level,ItemStack.EMPTY,InteractionHand.MAIN_HAND,hit)
                .consumesAction(),"No response");
    }
}
