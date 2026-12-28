package com.nucleolab.mixins;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.nucleolab.geometry.FittingIndex;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Air caches an empty collision shape. Patch both query paths, never the shared
 * cached state. Real blocks and any pre-existing shape have priority. */
@Mixin(BlockBehaviour.BlockStateBase.class)
abstract class AirFittings {
    @Shadow public abstract Block getBlock();

    @ModifyReturnValue(method = "getCollisionShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/phys/shapes/VoxelShape;",
            at = @At("RETURN"))
    private VoxelShape nucleolab$cached(VoxelShape original, BlockGetter world, BlockPos pos) {
        return getBlock() instanceof AirBlock && original.isEmpty() ? FittingIndex.shape(world,pos) : original;
    }

    @ModifyReturnValue(method = "getCollisionShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/shapes/CollisionContext;)Lnet/minecraft/world/phys/shapes/VoxelShape;",
            at = @At("RETURN"))
    private VoxelShape nucleolab$contact(VoxelShape original, BlockGetter world, BlockPos pos, CollisionContext ctx) {
        return getBlock() instanceof AirBlock && original.isEmpty() ? FittingIndex.shape(world,pos) : original;
    }

    @ModifyReturnValue(method = "getShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/shapes/CollisionContext;)Lnet/minecraft/world/phys/shapes/VoxelShape;",
            at = @At("RETURN"))
    private VoxelShape nucleolab$outline(VoxelShape original, BlockGetter world, BlockPos pos, CollisionContext ctx) {
        return getBlock() instanceof AirBlock && original.isEmpty() ? FittingIndex.outline(world,pos,ctx) : original;
    }
}
