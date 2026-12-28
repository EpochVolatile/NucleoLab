package com.nucleolab.particle;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

public final class ElectromagnetCoilBlock extends com.nucleolab.machine.EquipmentBlock implements EntityBlock {
    public static final BooleanProperty REVERSED = BooleanProperty.create("reversed");

    public ElectromagnetCoilBlock() {
        super("electromagnet_coil", Properties.ofFullCopy(Blocks.COPPER_BLOCK));
        registerDefaultState(defaultBlockState().setValue(REVERSED, false));
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(REVERSED);
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new Entity(pos, state); }

    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                                         Player player, BlockHitResult hit) {
        if (!player.mayBuild() || player.isSpectator() || !level.mayInteract(player, pos)) return InteractionResult.PASS;
        if (!level.isClientSide) {
            var next = state.cycle(REVERSED);
            level.setBlock(pos, next, UPDATE_ALL);
            player.displayClientMessage(Component.translatable("cloud.nucleolab.flip",
                    next.getValue(REVERSED) ? "−B ↓" : "+B ↑",
                    Component.translatable(level.hasNeighborSignal(pos) ? "cloud.nucleolab.on" : "cloud.nucleolab.off")), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    public static final class Entity extends BlockEntity {
        public Entity(BlockPos pos, BlockState state) { super(ParticleContent.COIL_ENTITY.get(), pos, state); }

        public int signedPower() {
            if (level == null || !level.hasNeighborSignal(worldPosition)) return 0;
            return getBlockState().getValue(REVERSED) ? -1 : 1;
        }
    }
}
