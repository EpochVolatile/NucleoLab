package com.nucleolab.radiation;

import com.nucleolab.physics.radiation.DoseBreakdown;
import com.nucleolab.physics.radiation.PointRadiationSource;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class CalibrationSourceBlock extends Block implements EntityBlock {
    private final DoseBreakdown strength;

    public CalibrationSourceBlock(DoseBreakdown strength) {
        super(Properties.ofFullCopy(Blocks.IRON_BLOCK));
        this.strength = strength;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new Emitter(pos, state);
    }

    public static final class Emitter extends BlockEntity implements RadiationEmitter {
        public Emitter(BlockPos pos, BlockState state) {
            super(RadiationContent.SOURCE.get(), pos, state);
        }

        @Override
        public Optional<PointRadiationSource> emission() {
            var block = (CalibrationSourceBlock) getBlockState().getBlock();
            return Optional.of(new PointRadiationSource(RadiationField.center(worldPosition), block.strength));
        }
    }
}
