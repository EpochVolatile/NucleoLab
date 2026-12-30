package com.nucleolab.oncology;

import com.nucleolab.NucleoLab;
import com.nucleolab.engineering.Trunnion;
import com.nucleolab.engineering.WorksBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ChunkEvent;

/** The upper cell has no inventory, item or second mesh. Only the base owns the machine. */
@EventBusSubscriber(modid = NucleoLab.MODID)
public final class StationTop extends Block {
    public StationTop() {
        super(Properties.ofFullCopy(Blocks.COPPER_BLOCK).noOcclusion().forceSolidOn().dynamicShape().pushReaction(PushReaction.BLOCK));
    }

    public static boolean needed(BlockState state) {
        return state.getBlock() instanceof Station station && !station.top(state).isEmpty()
                || state.getBlock() instanceof WorksBlock unit && unit.design==WorksBlock.Design.CANNON;
    }

    public static void attach(Level level, BlockPos base, BlockState state) {
        if (level.isClientSide || !needed(state)) return;
        var pos = base.above();
        if (!level.isOutsideBuildHeight(pos) && level.isEmptyBlock(pos) && level.getBlockState(base) == state)
            level.setBlock(pos, NucleoLab.STATION_TOP.get().defaultBlockState(), UPDATE_ALL);
    }

    // Old worlds have no upper cells. Filter by section palette, inspect this chunk only
    // and defer mutations until it can tick. Never replace existing builds or fluids.
    @SubscribeEvent public static void onLoad(ChunkEvent.Load event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getChunk() instanceof LevelChunk chunk)) return;
        chunk.findBlocks(StationTop::needed, (pos, state) -> {
            if (!level.isOutsideBuildHeight(pos.above()) && chunk.getBlockState(pos.above()).isAir())
                level.scheduleTick(pos.immutable(), state.getBlock(), 1);
        });
    }

    // All upper fittings are open, dry and non-occluding. The threaded light
    // engine must not call getShape: resolving the owner through ServerLevel can
    // synchronously request the very chunk whose lighting it is completing.
    @Override protected boolean propagatesSkylightDown(BlockState state, BlockGetter world, BlockPos pos) {
        return true;
    }

    // A path over the adjacent buffer can otherwise cut diagonally across
    // the ram at head height, under a low workshop arch.
    @Override public net.minecraft.world.level.pathfinder.PathType getBlockPathType(BlockState state,BlockGetter world,
            BlockPos pos,net.minecraft.world.entity.Mob mob){
        return world.getBlockState(pos.below()).getBlock() instanceof WorksBlock
                ? net.minecraft.world.level.pathfinder.PathType.FENCE
                : super.getBlockPathType(state,world,pos,mob);
    }

    @Override protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext ctx) {
        var owner = world.getBlockState(pos.below());
        if(owner.getBlock() instanceof WorksBlock && needed(owner))
            return Trunnion.head(world,pos.below(),owner);
        return owner.getBlock() instanceof Station station ? station.top(owner) : Shapes.empty();
    }

    @Override public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        var owner = level.getBlockState(pos.below());
        return needed(owner) ? new ItemStack(owner.getBlock()) : ItemStack.EMPTY;
    }

    @Override protected net.minecraft.world.InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,
            Player player,BlockHitResult hit){
        var base=pos.below();
        var owner=level.getBlockState(base);
        if(owner.getBlock() instanceof WorksBlock && needed(owner) && level.mayInteract(player,base))
            return owner.useWithoutItem(level,player,hit.withPosition(base));
        return super.useWithoutItem(state,level,pos,player,hit);
    }

    @Override protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level,
            BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        var base = pos.below();
        var owner = level.getBlockState(base);
        if (!needed(owner) || !level.mayInteract(player, base)) return ItemInteractionResult.FAIL;
        return owner.useItemOn(stack, level, player, hand, hit.withPosition(base));
    }

    @Override public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player,
            boolean harvest, FluidState fluid) {
        var base = pos.below();
        if (!needed(level.getBlockState(base))) return super.onDestroyedByPlayer(state,level,pos,player,harvest,fluid);
        if (!level.mayInteract(player,base)) return false;
        if (level.isClientSide) return level.removeBlock(pos,false);
        return level.destroyBlock(base,harvest,player);
    }

    @Override protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        // When the base initiated removal it is already absent. A direct break of
        // the upper cell by e.g. an explosion must also release the base once.
        if (!level.isClientSide && !level.restoringBlockSnapshots && next.isAir()
                && needed(level.getBlockState(pos.below()))) level.destroyBlock(pos.below(),true);
        super.onRemove(state,level,pos,next,moving);
    }
}
