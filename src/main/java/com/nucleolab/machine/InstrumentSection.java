package com.nucleolab.machine;

import com.nucleolab.NucleoLab;
import java.util.Collection;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** No item, inventory or ticking block entity. Coordinates in the section
 * name refer to the unrotated chassis, not to an absolute world position. */
public final class InstrumentSection extends Block {
    public static final Property<String> PART = new Property<>("part", String.class) {
        @Override public Collection<String> getPossibleValues() { return InstrumentLayout.sections().keySet(); }
        @Override public String getName(String key) { return key; }
        @Override public Optional<String> getValue(String key) {
            var part = InstrumentLayout.sections().get(key);
            return part == null ? Optional.empty() : Optional.of(part.key());
        }
    };
    public static final Property<Direction> FACE = BlockStateProperties.HORIZONTAL_FACING;

    public InstrumentSection() {
        // A thin part still occupies its cell. Fluid replacement would fold the whole machine.
        super(Properties.ofFullCopy(Blocks.IRON_BLOCK).noOcclusion().forceSolidOn().pushReaction(PushReaction.BLOCK));
    }

    // The stepped rotor/column is not a stair. A path node at the centre
    // of its lower shell can strand a villager against the upper section.
    @Override public net.minecraft.world.level.pathfinder.PathType getBlockPathType(
            BlockState state, BlockGetter level, BlockPos pos, net.minecraft.world.entity.Mob mob) {
        return net.minecraft.world.level.pathfinder.PathType.FENCE;
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder) {
        builder.add(PART,FACE);
    }

    public static BlockState state(InstrumentLayout.Cell cell, Direction front) {
        return NucleoLab.INSTRUMENT_SECTION.get().defaultBlockState().setValue(PART,cell.key()).setValue(FACE,front);
    }

    private static InstrumentLayout.Cell part(BlockState state) {
        return InstrumentLayout.sections().get(state.getValue(PART));
    }

    public static BlockPos root(BlockState state, BlockPos pos) {
        return pos.subtract(part(state).delta(state.getValue(FACE)));
    }

    private static FloorInstrumentBlock owner(LevelReader level, BlockPos root, BlockState state) {
        if (!level.hasChunkAt(root)) return null;
        var anchor = level.getBlockState(root);
        return anchor.getBlock() instanceof FloorInstrumentBlock machine
                && machine.equipmentId().equals(part(state).id)
                && anchor.getValue(FloorInstrumentBlock.MODE).front == state.getValue(FACE) ? machine : null;
    }

    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return part(state).shape(state.getValue(FACE));
    }

    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                                          Player player, BlockHitResult hit) {
        var root = root(state,pos);
        var machine = owner(level,root,state);
        if (machine == null || !level.mayInteract(player,root)) return InteractionResult.PASS;
        return level.getBlockState(root).useWithoutItem(level,player,hit.withPosition(root));
    }

    @Override public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        var machine = owner(level,root(state,pos),state);
        return machine == null ? ItemStack.EMPTY : new ItemStack(machine);
    }

    @Override protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        if (!level.isClientSide && !level.restoringBlockSnapshots && state != next) {
            BlockPos root = root(state,pos);
            var machine = owner(level,root,state);
            if (machine != null) machine.fold(level,root,level.getBlockState(root));
        }
        super.onRemove(state,level,pos,next,moving);
    }

    // A section may outlive its anchor if only its own chunk was unloaded
    // when the anchor broke. Only cross-chunk sections require a follow-up.
    @Override protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
        super.onPlace(state,level,pos,old,moving);
        var anchor = root(state,pos);
        if (!level.isClientSide && ((anchor.getX()>>4) != (pos.getX()>>4) || (anchor.getZ()>>4) != (pos.getZ()>>4)))
            level.scheduleTick(pos,this,40);
    }

    @Override protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        var root = root(state,pos);
        if (level.isLoaded(root) && owner(level,root,state) == null) {
            level.removeBlock(pos,false);
        } else {
            level.scheduleTick(pos,this,100);
        }
    }
}
