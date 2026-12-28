package com.nucleolab.mixins;

import com.nucleolab.geometry.FittingIndex;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevelChunk.class)
abstract class FittingChanges {
    @Inject(method = "setBlockState", at = @At("RETURN"))
    private void nucleolab$changed(BlockPos pos, BlockState state, boolean moving, CallbackInfoReturnable<BlockState> result) {
        var before = result.getReturnValue();
        if (before != null && before.getBlock() != state.getBlock()) {
            var chunk = (LevelChunk)(Object)this;
            FittingIndex.changed(chunk.getLevel(), ChunkPos.asLong(pos), before, state);
        }
    }
}
