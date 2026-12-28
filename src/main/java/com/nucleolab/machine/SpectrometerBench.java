package com.nucleolab.machine;

import com.nucleolab.advanced.ModernSpectrometerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Only the central head changes. The two outer lips belong to the common service tray. */
public final class SpectrometerBench extends FloorInstrumentBlock {
    public static final IntegerProperty HEAD=IntegerProperty.create("head",0,3);
    public static String model(int i) {
        return switch(i) {
            case 1 -> "czt_collimator";
            case 2 -> "labr_phototube";
            case 3 -> "sdd_peltier";
            default -> "modern_spectrometer_bench";
        };
    }

    public SpectrometerBench() {
        super(ModernSpectrometerBlockEntity::new);
        registerDefaultState(defaultBlockState().setValue(HEAD,0));
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(HEAD);
    }

    @Override protected VoxelShape getShape(BlockState state,BlockGetter view,BlockPos pos,CollisionContext ctx) {
        int head=state.getValue(HEAD);
        if(head==0)return super.getShape(state,view,pos,ctx);
        var front=state.getValue(MODE).front;
        return profile(model(head),front==null?Direction.NORTH:front);
    }
}