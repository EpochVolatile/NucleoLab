package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.fusionlab.*;
import com.nucleolab.power.EnergyBufferBlock;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import static com.nucleolab.gametest.EndToEndMvpGameTests.run;

@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class FusionSiteGameTests {
    @GameTest(template="megaplant",timeoutTicks=400)
    public static void fusionSouth(GameTestHelper h) { exercise(h, Direction.SOUTH); }
    @GameTest(template="megaplant",timeoutTicks=400)
    public static void fusionWest(GameTestHelper h) { exercise(h, Direction.WEST); }
    @GameTest(template="megaplant",timeoutTicks=400)
    public static void fusionNorth(GameTestHelper h) { exercise(h, Direction.NORTH); }
    @GameTest(template="megaplant",timeoutTicks=400)
    public static void fusionEast(GameTestHelper h) { exercise(h, Direction.EAST); }

    private static void exercise(GameTestHelper h, Direction f) {
        var world=h.getLevel();
        var origin=h.absolutePos(new BlockPos(23,1,23)).relative(f.getOpposite(),21);
        var right=f.getClockWise();
        try (var p=new LabTestPlayer(world)) {
            var maps=new java.util.LinkedHashMap<String,Map<BlockPos,Block>>();
            for (var design : FusionDesign.values()) {
                var ctrl=origin.relative(f,5).above();
                generate(h,p,origin,f,"demo "+design.id,ctrl);
                var blocks=measure(h,origin,f,design.id,ctrl.relative(f.getOpposite(),2).relative(right,2),12,22,13);
                for (var entry:maps.entrySet()) {
                    var old=entry.getValue();
                    int same=0, shared=0;
                    for (var pos:blocks.keySet()) if (old.containsKey(pos)) {
                        shared++;
                        if (blocks.get(pos)==old.get(pos)) same++;
                    }
                    h.assertTrue(same < .45*Math.min(old.size(),blocks.size()),entry.getKey()+" vs "+design.id);
                    if (f==Direction.NORTH)
                        System.out.println("FusionOverlap "+entry.getKey()+" "+design.id+" "+old.size()+" "+blocks.size()+" "+shared+" "+same);
                }
                maps.put(design.id,blocks);
                verify(h,p,ctrl,design);
                // Only clear the above-floor contents of this test template. Suppress barrel drops.
                for (var pos : BlockPos.betweenClosed(origin.relative(f,2).relative(right,-12),
                        origin.relative(f,22).relative(right,12).above(13))) {
                    if (!world.isEmptyBlock(pos)) {
                        world.removeBlockEntity(pos);
                        world.setBlock(pos,Blocks.AIR.defaultBlockState(),18);
                    }
                }
            }
            generate(h,p,origin,f,"fusion_park",origin.relative(f,8).relative(right,-5).above());
            measure(h,origin,f,"fusion_park",origin.relative(f,2).relative(right,2).above(),18,44,13);
            int[] z={8,21,36,9,22,36};
            var designs=new FusionDesign[]{FusionDesign.SPARC,FusionDesign.ST,FusionDesign.RFP,
                    FusionDesign.NIF,FusionDesign.Z,FusionDesign.CRAFT};
            for (int i=0;i<6;i++) {
                var ctrl=origin.relative(f,z[i]).relative(right,i<3?-5:5).above();
                verify(h,p,ctrl,designs[i]);
                var board=ctrl.relative(right,i<3?2:-2).relative(f,2);
                var sign=(SignBlockEntity)world.getBlockEntity(board);
                h.assertTrue(sign.getFrontText().getMessage(0,false).getString().equals(designs[i].label),"Wrong exhibit");
            }
        }
        h.succeed();
    }

    private static void generate(GameTestHelper h, LabTestPlayer p, BlockPos origin, Direction f, String cmd, BlockPos ctrl) {
        var world=h.getLevel();
        p.setYRot(f.toYRot());
        p.setPos(Vec3.atBottomCenterOf(origin));
        for (int dy=0;dy>=-1;dy--) {
            var target=origin.relative(f,7).above(dy);
            world.setBlockAndUpdate(target,Blocks.CHEST.defaultBlockState());
            var box=(ChestBlockEntity)world.getBlockEntity(target);
            box.setItem(0,new ItemStack(Items.DIAMOND,3));
            h.assertTrue(run(p,cmd)==0 && world.getBlockEntity(target)==box && box.getItem(0).getCount()==3
                    && world.isEmptyBlock(ctrl) && world.isEmptyBlock(origin.relative(f,4)),cmd+" damaged "+target);
            world.removeBlockEntity(target);
            world.setBlock(target,(dy==0?Blocks.AIR:Blocks.DIAMOND_BLOCK).defaultBlockState(),18);
        }
        h.assertTrue(run(p,cmd)==1 && world.getBlockState(origin.relative(f,7).below()).is(Blocks.DIAMOND_BLOCK),
                f+" "+cmd+" failed on intact floor");
    }

    private static Map<BlockPos,Block> measure(GameTestHelper h,BlockPos origin,Direction f,String id,BlockPos plaque,
                                                int radius,int depth,int high) {
        var world=h.getLevel();
        var cells=new HashMap<BlockPos,Block>();
        int minX=radius,maxX=-radius,minZ=depth,maxZ=0,top=0;
        for (int z=2;z<=depth;z++) for (int x=-radius;x<=radius;x++) for(int y=0;y<=high;y++) {
            var at=origin.relative(f,z).relative(f.getClockWise(),x).above(y);
            var state=world.getBlockState(at);
            if (state.isAir()) continue;
            if (y>0) cells.put(new BlockPos(x,y,z),state.getBlock());
            minX=Math.min(minX,x);maxX=Math.max(maxX,x);
            minZ=Math.min(minZ,z);maxZ=Math.max(maxZ,z);top=Math.max(top,y);
        }
        var size=(maxX-minX+1)+"×"+(maxZ-minZ+1)+"×"+(top+1);
        var board=(SignBlockEntity)world.getBlockEntity(plaque);
        h.assertTrue(board!=null && size.equals(board.getFrontText().getMessage(2,false).getString())
                && size.equals(board.getBackText().getMessage(2,false).getString()),id+" expected "+size);
        System.out.println("FusionMeasured "+f+" "+id+" "+size+" cells="+cells.size());
        return cells;
    }

    private static boolean scan(FusionConsole c) {
        return switch (c) {
            case FusionFacilityControllerBlockEntity m -> m.inspect().ready();
            case LaserIcfControllerBlockEntity l -> l.inspect().valid();
            case ZPinchControllerBlockEntity z -> z.inspect().valid();
            case CraftPlatformControllerBlockEntity a -> {
                a.inspect();
                yield a.installation().ready();
            }
            default -> false;
        };
    }
    private static void verify(GameTestHelper h,LabTestPlayer p,BlockPos ctrl,FusionDesign d) {
        ServerLevel world=h.getLevel();
        var console=(FusionConsole)world.getBlockEntity(ctrl);
        var rig=console.installation();
        h.assertTrue(rig!=null && rig.design==d && scan(console) && rig.online==rig.total && rig.total>0,
                d+" unready "+(rig==null?"unbound":rig.reason+" "+rig.fault));
        var menu=p.inspect(console);
        h.assertTrue(menu.auxiliary(1)==rig.total && menu.auxiliary(0)==d.ordinal()+1,d+" menu");
        p.setPos(ctrl.relative(rig.front,2).below().getBottomCenter());
        int fire = d==FusionDesign.NIF ? 4 : d==FusionDesign.Z ? 5 : d==FusionDesign.CRAFT ? 6 : 7;
        int fuel = fire<6 ? console.inventory().getStackInSlot(0).getCount() : 0;
        for (var part:rig.parts()) {
            if (!(part.state().getBlock() instanceof FusionAuxiliary)) continue;
            var pos=part.pos();
            world.setBlockAndUpdate(pos,part.state().cycle(BlockStateProperties.ENABLED));
            h.assertTrue(!scan(console) && menu.auxiliary(8)==2 && menu.auxiliary(1)==rig.total-1
                    && menu.auxiliary(3)==rig.total && pos.equals(rig.fault),d+" isolation "+pos);
            h.assertTrue(!menu.clickMenuButton(p,fire),d+" started with isolated equipment");
            if (fire<6) h.assertTrue(console.inventory().getStackInSlot(0).getCount()==fuel,d+" lost a target");
            if (console instanceof FusionFacilityControllerBlockEntity m)
                h.assertTrue(!m.isRunning() && m.state().fusionPowerMW()==0,d+" did not stop");
            if (console instanceof CraftPlatformControllerBlockEntity a)
                h.assertTrue(!a.result().allQualified(),"CRAFT stale result");
            world.setBlockAndUpdate(pos,Blocks.AIR.defaultBlockState());
            h.assertTrue(!scan(console) && menu.auxiliary(8)==1 && menu.auxiliary(3)==rig.total-1
                    && menu.auxiliary(9)==pos.getX() && menu.auxiliary(10)==pos.getY()
                    && menu.auxiliary(11)==pos.getZ(),d+" lost head");
            world.setBlockAndUpdate(pos,part.state());
            h.assertTrue(scan(console) && menu.auxiliary(8)==0 && rig.online==rig.total,d+" repair");
        }
        var feed=rig.at(0,0,-1);
        world.setBlockAndUpdate(feed,Blocks.AIR.defaultBlockState());
        h.assertTrue(!scan(console) && rig.reason==3 && rig.online==0,d+" disconnected supply");
        world.setBlockAndUpdate(feed,com.nucleolab.power.PowerContent.BUFFER.get().defaultBlockState());
        h.assertTrue(!scan(console) && rig.reason==3,d+" empty FE");
        ((EnergyBufferBlock.Entity)world.getBlockEntity(feed)).storage().receiveEnergy(512,false);
        h.assertTrue(scan(console),d+" no recovery");
        h.assertTrue(menu.clickMenuButton(p,fire),d+" restart");
        if (fire<6) h.assertTrue(console.inventory().getStackInSlot(0).getCount()==fuel-1,d+" target count");
        if (console instanceof FusionFacilityControllerBlockEntity m)
            h.assertTrue(m.isRunning(),d+" did not resume");
        if (console instanceof CraftPlatformControllerBlockEntity a)
            h.assertTrue(a.result().allQualified(),"CRAFT restart");
    }
}
