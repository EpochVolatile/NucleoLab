package com.nucleolab.mixins;

import com.nucleolab.climate.ClimateData;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Only undo a fresh weather deposit within the same precipitation call.
 * Existing snow, ice and unknown worldgen blocks are never candidates. */
@Mixin(ServerLevel.class)
abstract class FreshSnow {
    @Inject(method="tickPrecipitation",at=@At("HEAD"))
    private void nucleolab$mildWinter(BlockPos column,CallbackInfo ci){
        var level=(ServerLevel)(Object)this;
        if(!ClimateData.thaw() || level.random.nextInt(8)!=0)return;
        var data=ClimateData.get(level);
        if(data.stage().ordinal()<2)return;
        var p=level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING,column);
        if(!level.isAreaLoaded(p,1))return;
        var below=level.getBlockState(p.below());
        boolean water=below.is(Blocks.WATER) && below.getFluidState().isSource();
        if(water || level.getBlockState(p).isAir())
            nucleolab$deposit=p;
        nucleolab$water=water;
        nucleolab$air=level.getBlockState(p).isAir();
    }
    @org.spongepowered.asm.mixin.Unique private BlockPos nucleolab$deposit;
    @org.spongepowered.asm.mixin.Unique private boolean nucleolab$water,nucleolab$air;
    @Inject(method="tickPrecipitation",at=@At("RETURN"))
    private void nucleolab$thaw(BlockPos column,CallbackInfo ci){
        var d=nucleolab$deposit;
        nucleolab$deposit=null;
        if(d==null)return;
        var l=(ServerLevel)(Object)this;
        var p=d;
        if(nucleolab$air && l.getBlockState(p).is(Blocks.SNOW)){
            if(ClimateData.get(l).allowMelt(l.getGameTime())) l.setBlockAndUpdate(p,Blocks.AIR.defaultBlockState());
        }else if(nucleolab$water && l.getBlockState(p.below()).is(Blocks.ICE) && l.getBlockState(p).isAir()
                && ClimateData.get(l).allowMelt(l.getGameTime())) l.setBlockAndUpdate(p.below(),Blocks.WATER.defaultBlockState());
    }
}
