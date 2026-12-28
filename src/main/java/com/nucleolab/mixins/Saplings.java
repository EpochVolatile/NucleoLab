package com.nucleolab.mixins;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TreeGrower.class)
abstract class Saplings {
    @Inject(method="growTree",at=@At("RETURN"))
    private void nucleolab$tree(ServerLevel level,ChunkGenerator gen,BlockPos p,BlockState before,RandomSource random,CallbackInfoReturnable<Boolean> result){
        if(result.getReturnValueZ() && level.getBlockState(p).is(net.minecraft.tags.BlockTags.LOGS))
            com.nucleolab.climate.ClimateData.get(level).remove(com.nucleolab.physics.climate.Atmosphere.tree(),false);
    }
}
