package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.field.Field;
import com.nucleolab.field.ProcessUnit;
import com.nucleolab.oncology.Station;
import com.nucleolab.oncology.StationTop;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.neoforged.neoforge.gametest.*;
import static net.minecraft.world.InteractionHand.MAIN_HAND;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class StationTopGameTests {
    private static List<Block> machines() {
        return List.of(Field.RIG.get(),Field.TOWER.get(),Field.ISL.get(),Field.INJECT.get(),
                Field.NANO.get(),Field.CDI.get(),Field.RADIO.get(),Field.BREED.get(),Field.DEMO.get(),
                Field.HYDRO.get(),Field.REPO.get(),Field.WELL.get(),Field.RELAY.get());
    }

    private static BlockHitResult pick(LabTestPlayer player, Vec3 target) {
        var d = target.subtract(player.getEyePosition());
        player.setYRot((float)Math.toDegrees(Math.atan2(-d.x,d.z)));
        player.setYHeadRot(player.getYRot());
        player.setXRot((float)-Math.toDegrees(Math.atan2(d.y,Math.hypot(d.x,d.z))));
        return (BlockHitResult)player.pick(player.blockInteractionRange(),1,false);
    }

    private static boolean use(LabTestPlayer player, BlockHitResult hit) {
        return player.gameMode.useItemOn(player,player.serverLevel(),player.getMainHandItem(),MAIN_HAND,hit).consumesAction();
    }

    private static void checkDrops(GameTestHelper h, BlockPos base, Block machine, int expected, boolean battery) {
        int hosts=0, cells=0;
        for (var e : h.getLevel().getEntitiesOfClass(ItemEntity.class,new AABB(base).inflate(2))) {
            var item=e.getItem();
            if (item.is(machine.asItem())) hosts+=item.getCount();
            else if (item.is(Field.BATTERY.get())) cells+=item.getCount();
            else h.fail("Unexpected drop "+item+" from "+machine);
            e.discard();
        }
        h.assertTrue(hosts==expected && cells==(battery?1:0),machine+" drops="+hosts+" batteries="+cells);
    }

    @GameTest(template="lab",batch="station_top")
    public static void lightingCannotRequestAnOwnerChunk(GameTestHelper h) {
        var cap=NucleoLab.STATION_TOP.get().defaultBlockState();
        BlockGetter lighting=new BlockGetter() {
            public BlockState getBlockState(BlockPos p){throw new AssertionError("Lighting read block "+p);}
            public BlockEntity getBlockEntity(BlockPos p){throw new AssertionError("Lighting read entity "+p);}
            public FluidState getFluidState(BlockPos p){throw new AssertionError("Lighting read fluid "+p);}
            public int getMinBuildHeight(){return -64;}
            public int getHeight(){return 384;}
        };
        for(int y:new int[]{-48,0,16,319}){
            var pos=new BlockPos(-16,y,15);
            h.assertTrue(cap.getLightBlock(lighting,pos)==0 && cap.propagatesSkylightDown(lighting,pos),
                    "Opaque or world-dependent fitting at "+pos);
        }
        h.succeed();
    }

    @GameTest(template="lab",batch="station_top")
    public static void placePickAndDismantle(GameTestHelper h) {
        var level=h.getLevel();
        var base=h.absolutePos(new BlockPos(6,3,6));
        var cap=base.above();
        level.setBlockAndUpdate(base.below(),Blocks.STONE.defaultBlockState());
        var floor=new BlockHitResult(base.getBottomCenter(),Direction.UP,base.below(),false);
        try (var rules = new PlacementRules(false); var p=new LabTestPlayer(level)) {
            p.setGameMode(GameType.SURVIVAL);
            h.assertTrue(Math.abs(p.getEyeHeight()-1.62)<.001 && p.blockInteractionRange()==4.5,"Survival ray");
            for (var machine:machines()) for (var face:Direction.Plane.HORIZONTAL) {
                String label=machine+" "+face;
                var feet=base.relative(face,2);
                var wall=cap.relative(face.getOpposite());
                level.setBlockAndUpdate(feet.below(),Blocks.STONE.defaultBlockState());
                p.setPos(feet.getBottomCenter());
                pick(p,base.getCenter());
                // A pre-existing block must not be replaced, nor may the item be spent.
                level.setBlockAndUpdate(cap,Blocks.STONE.defaultBlockState());
                p.setItemInHand(MAIN_HAND,new ItemStack(machine));
                h.assertTrue(!use(p,floor) && level.isEmptyBlock(base) && level.getBlockState(cap).is(Blocks.STONE)
                        && p.getMainHandItem().getCount()==1,"Ceiling first "+label);
                level.removeBlock(cap,false);
                for (boolean upper : new boolean[]{true,false}) {
                    p.setItemInHand(MAIN_HAND,new ItemStack(machine));
                    pick(p,base.getCenter());
                    h.assertTrue(use(p,floor) && p.getMainHandItem().isEmpty(),"Place "+label);
                    var state=level.getBlockState(base);
                    var top=level.getBlockState(cap);
                    h.assertTrue(state.is(machine) && state.getValue(Station.FACE)==face
                            && top.is(NucleoLab.STATION_TOP.get()),"Orientation "+label);
                    var body=state.getShape(level,base);
                    var clipped=Shapes.join(body.move(0,-1,0),Shapes.block(),BooleanOp.AND);
                    h.assertTrue(!Block.isShapeFullBlock(clipped) && top.getFluidState().isEmpty(),
                            "Upper fitting now needs a different light profile "+label);
                    h.assertTrue(!clipped.isEmpty() && !Shapes.joinIsNotEmpty(clipped,top.getShape(level,cap),BooleanOp.NOT_SAME)
                            && !Shapes.joinIsNotEmpty(clipped,top.getCollisionShape(level,cap),BooleanOp.NOT_SAME),
                            "Upper shape "+label);
                    // Use the same upper aim point as the 24.4.0 field reproduction.
                    var box=body.toAabbs().stream().filter(b->b.maxY>1)
                            .max(Comparator.comparingDouble(b->(b.maxY-Math.max(1,b.minY))*b.getXsize()*b.getZsize())).orElseThrow();
                    var aim=box.getCenter().add(base.getX(),base.getY()+Math.max(0,1-box.minY)/2,base.getZ());
                    var low=body.toAabbs().stream().filter(b->b.maxY<=1)
                            .max(Comparator.comparingDouble(AABB::getSize)).orElseThrow().getCenter().add(Vec3.atLowerCornerOf(base));
                    var first=pick(p,aim);
                    h.assertTrue(first.getType()==HitResult.Type.BLOCK && first.getBlockPos().equals(cap),"Open sky "+label);
                    level.setBlockAndUpdate(wall,Blocks.STONE.defaultBlockState());
                    var hit=pick(p,aim);
                    h.assertTrue(hit.getType()==HitResult.Type.BLOCK && hit.getBlockPos().equals(cap),"Through wall "+label);
                    boolean battery=machine==Field.RELAY.get() && upper;
                    if (battery) p.setItemInHand(MAIN_HAND,Field.BATTERY.toStack());
                    h.assertTrue(use(p,hit),"Upper use "+label);
                    if (battery) h.assertTrue(p.getMainHandItem().isEmpty()
                            && ((ProcessUnit)level.getBlockEntity(base)).loaded(),"Battery not transferred "+label);
                    p.closeContainer();
                    var lower=pick(p,low);
                    h.assertTrue(lower.getType()==HitResult.Type.BLOCK && lower.getBlockPos().equals(base)
                            && use(p,lower),"Lower use "+label);
                    p.closeContainer();
                    // Target the wall face directly even if the new upper shape already intercepts a normal ray.
                    p.setItemInHand(MAIN_HAND,new ItemStack(Items.STONE,2));
                    var against=new BlockHitResult(wall.getCenter().relative(face,.5),face,wall,false);
                    h.assertTrue(!use(p,against) && level.getBlockState(cap)==top && p.getMainHandItem().getCount()==2,
                            "Machine first "+label);
                    p.setItemInHand(MAIN_HAND,new ItemStack(Items.DIAMOND_PICKAXE));
                    h.assertTrue(p.gameMode.destroyBlock(upper?cap:base) && level.isEmptyBlock(base)
                            && level.isEmptyBlock(cap) && level.getBlockState(wall).is(Blocks.STONE),"Removal "+label);
                    checkDrops(h,base,machine,1,battery);
                    level.removeBlock(wall,false);
                }
                System.out.println("STATION PASS "+label+" placement=both pick=top+base use=both drops=1+1");
            }
        }
        h.succeed();
    }

    @GameTest(template="lab",batch="station_legacy")
    public static void occupiedLegacyCellAndCreativeBreak(GameTestHelper h) {
        var level=h.getLevel();
        var base=h.absolutePos(new BlockPos(5,2,5));
        var cap=base.above();
        level.setBlockAndUpdate(cap,Blocks.CHEST.defaultBlockState());
        var box=(net.minecraft.world.Container)level.getBlockEntity(cap);
        box.setItem(0,new ItemStack(Items.DIAMOND,7));
        for (var b:machines()) {
            level.setBlockAndUpdate(base,b.defaultBlockState());
            h.assertTrue(StationTop.needed(level.getBlockState(base)) && level.getBlockEntity(cap)==box,"Old host "+b);
            level.removeBlock(base,false);
            h.assertTrue(level.getBlockEntity(cap)==box && box.getItem(0).getCount()==7,"Old chest "+b);
        }
        level.setBlockAndUpdate(base,Field.RIG.get().defaultBlockState());
        var controller=level.getBlockEntity(base);
        box.clearContent();
        level.removeBlock(cap,false);
        h.runAfterDelay(3,()->{
            h.assertTrue(level.getBlockState(cap).is(NucleoLab.STATION_TOP.get())
                    && level.getBlockEntity(base)==controller,"Vacated cell must reattach without replacing the host");
            try (var p=new LabTestPlayer(level)) {
                p.setGameMode(GameType.CREATIVE);
                p.setPos(base.north(2).getBottomCenter());
                h.assertTrue(p.gameMode.destroyBlock(cap) && level.isEmptyBlock(base) && level.isEmptyBlock(cap),"Creative break");
                checkDrops(h,base,Field.RIG.get(),0,false);
            }
            h.succeed();
        });
    }
}
