package com.nucleolab.field;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;

public final class HardyCrop extends CropBlock {
    public HardyCrop(){super(Properties.ofFullCopy(Blocks.WHEAT));}
    @Override protected ItemLike getBaseSeedId(){return this;}
    public ItemLike food(){
        if(this==Field.GRAIN.get())return Items.WHEAT;
        if(this==Field.ROOT.get())return Items.CARROT;
        if(this==Field.TUBER.get())return Items.POTATO;
        return Items.OAK_LOG;
    }
    @Override protected boolean mayPlaceOn(BlockState s,BlockGetter l,BlockPos p){
        return super.mayPlaceOn(s,l,p)||s.is(Blocks.DIRT)||s.is(Blocks.GRASS_BLOCK);
    }
    @Override protected void randomTick(BlockState s,ServerLevel l,BlockPos p,RandomSource r){
        if(l.getRawBrightness(p,0)<9||isMaxAge(s))return;
        int age=Math.min(getMaxAge(),getAge(s)+2);
        var event=net.neoforged.neoforge.common.CommonHooks.canCropGrow(l,p,s,true);
        if(event){
            l.setBlock(p,getStateForAge(age),2);
            net.neoforged.neoforge.common.CommonHooks.fireCropGrowPost(l,p,s);
        }
    }
}
