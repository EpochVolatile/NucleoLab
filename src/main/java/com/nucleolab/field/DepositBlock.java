package com.nucleolab.field;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** Only terrain generation opts in. Placement and legacy blocks keep a single recoverable ore. */
public final class DepositBlock extends Block {
    public static final BooleanProperty NATURAL = BooleanProperty.create("natural");

    public DepositBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(NATURAL, false));
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> states) {
        states.add(NATURAL);
    }
}
