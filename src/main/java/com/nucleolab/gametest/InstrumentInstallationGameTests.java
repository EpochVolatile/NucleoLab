package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.machine.FloorInstrumentBlock;
import com.nucleolab.machine.InstrumentLayout;
import com.nucleolab.machine.InstrumentSection;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.particle.ParticleContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class InstrumentInstallationGameTests {
    private static void install(LabTestPlayer player, BlockPos pos, FloorInstrumentBlock block, Direction front) {
        var level = player.serverLevel();
        level.setBlockAndUpdate(pos.below(),Blocks.STONE.defaultBlockState());
        player.setPos(Vec3.atBottomCenterOf(pos.relative(front,3)));
        player.setYRot(front.getOpposite().toYRot());
        var item = new ItemStack(block);
        player.setItemInHand(InteractionHand.MAIN_HAND,item);
        var face = new BlockHitResult(Vec3.atBottomCenterOf(pos),Direction.UP,pos.below(),false);
        player.gameMode.useItemOn(player,level,item,InteractionHand.MAIN_HAND,face);
    }

    @GameTest(template = "megaplant", batch = "floorEquipment")
    public static void installUseAndRemoveInFourDirections(GameTestHelper h) {
        var level = h.getLevel();
        var pos = h.absolutePos(new BlockPos(9,5,9));
        int n = 0;
        try (var rules = new PlacementRules(false); var player = new LabTestPlayer(level)) {
            player.setGameMode(GameType.SURVIVAL);
            for (var entry : NucleoLab.BLOCKS.getEntries()) {
                if (!(entry.get() instanceof FloorInstrumentBlock block)) continue;
                var layout = InstrumentLayout.of(block.equipmentId());
                h.assertTrue(block.defaultBlockState().getValue(FloorInstrumentBlock.MODE).front == null,
                        "Legacy state expanded: " + block);
                for (var front : Direction.Plane.HORIZONTAL) {
                    install(player,pos,block,front);
                    var state = level.getBlockState(pos);
                    h.assertTrue(state.is(block) && state.getValue(FloorInstrumentBlock.MODE).front == front
                            && player.getMainHandItem().isEmpty(), "Failed survival placement " + block + " " + front);
                    BlockPos side = null;
                    for (var cell : layout.values()) {
                        var p = pos.offset(cell.delta(front));
                        var s = level.getBlockState(p);
                        var outline = s.getShape(level,p);
                        h.assertTrue(!outline.isEmpty() && !Shapes.joinIsNotEmpty(outline,
                                s.getCollisionShape(level,p),BooleanOp.NOT_SAME), "Contact mismatch " + s);
                        if (p.equals(pos)) continue;
                        h.assertTrue(s == InstrumentSection.state(cell,front) && InstrumentSection.root(s,p).equals(pos)
                                && level.getBlockEntity(p) == null, "Misplaced extension " + s);
                        if (side == null) side = p;
                    }
                    h.assertTrue(side != null,"No extension " + block);
                    var hit = new BlockHitResult(side.getCenter(),front,side,false);
                    level.getBlockState(side).useWithoutItem(level,player,hit);
                    h.assertTrue(player.containerMenu != player.inventoryMenu, "No menu via " + side + " for " + block);
                    player.closeContainer();
                    level.removeBlock(pos,false);
                    for (var cell : layout.values())
                        h.assertTrue(level.isEmptyBlock(pos.offset(cell.delta(front))), "Orphan " + cell.key());
                    n++;
                }
            }
        }
        h.assertTrue(n >= 82 * 4, "Missing floor equipment");
        System.out.println("NucleoLab survival equipment placements: " + n);
        h.succeed();
    }

    @GameTest(template = "megaplant", batch = "floorEquipment")
    public static void foldedChassisProtectsInventoryAndNeighbours(GameTestHelper h) {
        var level = h.getLevel();
        var pos = h.absolutePos(new BlockPos(8,4,8));
        var side = pos.east();
        var block = (FloorInstrumentBlock)ParticleContent.CYCLOTRON.get();
        try (var rules = new PlacementRules(false); var player = new LabTestPlayer(level)) {
            player.setGameMode(GameType.SURVIVAL);
            level.setBlockAndUpdate(side,Blocks.CHEST.defaultBlockState());
            var chest = (ChestBlockEntity)level.getBlockEntity(side);
            chest.setItem(0,new ItemStack(Items.GOLD_INGOT));
            install(player,pos,block,Direction.NORTH);
            h.assertTrue(level.getBlockState(pos) == block.defaultBlockState() && level.getBlockEntity(side) == chest
                    && chest.getItem(0).is(Items.GOLD_INGOT), "Blocked layout overwrote a chest");
            level.removeBlock(pos,false);
            level.removeBlock(side,false);
            player.setShiftKeyDown(true);
            install(player,pos,block,Direction.NORTH);
            h.assertTrue(level.getBlockState(pos) == block.defaultBlockState(),"Sneak placement expanded");
            level.removeBlock(pos,false);
            player.setShiftKeyDown(false);
            install(player,pos,block,Direction.NORTH);
            var machine = (LabMachine)level.getBlockEntity(pos);
            machine.inventory().setStackInSlot(0,new ItemStack(Items.DIAMOND));
            h.assertTrue(level.getBlockState(side).is(NucleoLab.INSTRUMENT_SECTION.get()), "Missing chassis");
            level.destroyBlock(side,true);
            h.assertTrue(level.getBlockEntity(pos) == machine && level.getBlockState(pos) == block.defaultBlockState()
                    && machine.inventory().getStackInSlot(0).is(Items.DIAMOND), "Lost inventory on fold");
            level.destroyBlock(pos,true);
            var drops = level.getEntitiesOfClass(ItemEntity.class,new AABB(pos).inflate(3));
            for (var item : new net.minecraft.world.item.Item[]{Items.DIAMOND,block.asItem()})
                h.assertTrue(drops.stream().filter(d -> d.getItem().is(item)).mapToInt(d -> d.getItem().getCount()).sum() == 1,
                        "Expected one drop for " + item);
        }
        h.succeed();
    }
}
