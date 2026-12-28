package com.nucleolab.detector;

import com.nucleolab.machine.MachineBlock;
import com.nucleolab.machine.LabFixtures;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.shapes.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;

/**
 * Horizontal-facing Multi-Channel Analyzer (MCA) Gamma Spectrometer Controller.
 * Outputs comparator signal: 0 = no probe, 4 = uncalibrated, 10 = calibrated, 15 = unknown nuclide identified.
 */
public final class McaSpectrometerBlock extends MachineBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    public McaSpectrometerBlock() {
        super(McaSpectrometerBlockEntity::new);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(LabFixtures.ASSAY,0));
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING,LabFixtures.ASSAY);
    }

    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){
        return profile(LabFixtures.model("mca_spectrometer_controller",s.getValue(LabFixtures.ASSAY)),s.getValue(FACING));
    }

    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override protected BlockState mirror(BlockState state, Mirror mirror) {
        return rotate(state, mirror.getRotation(state.getValue(FACING)));
    }

    @Override protected boolean hasAnalogOutputSignal(BlockState state) { return true; }

    @Override protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof McaSpectrometerBlockEntity be) {
            return be.comparatorLevel();
        }
        return 0;
    }
}
