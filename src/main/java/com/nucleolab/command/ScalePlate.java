package com.nucleolab.command;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RotationSegment;

/** Put a two-sided datum beside the entry, leaving the centre lane clear. */
record ScalePlate(BlockPos pos,String reference,String dimension) {
    static ScalePlate plan(Map<BlockPos,BlockState> states,BlockPos origin,Direction forward,
                           String label,String size) {
        for(int z=2;z<=5;z++)for(int side:new int[]{-1,1})for(int width=3;width<=6;width++){
            var p=origin.relative(forward,z).relative(forward.getClockWise(),width*side).above();
            if(states.containsKey(p)||states.containsKey(p.above()))continue;
            var below=states.get(p.below());
            if(below!=null && (below.hasBlockEntity()||below.getBlock() instanceof net.minecraft.world.level.block.StairBlock))continue;
            states.putIfAbsent(p.below(),Blocks.POLISHED_ANDESITE.defaultBlockState());
            states.put(p,Blocks.DARK_OAK_SIGN.defaultBlockState().setValue(StandingSignBlock.ROTATION,
                    RotationSegment.convertToSegment(forward.getOpposite())));
            return new ScalePlate(p,label,size);
        }
        return null;
    }

    void write(ServerLevel level) {
        if(level.getBlockEntity(pos) instanceof SignBlockEntity sign){
            var face=new SignText().setMessage(0,Component.literal(reference))
                    .setMessage(1,Component.literal(dimension))
                    .setMessage(2,Component.literal("1 格 = 1 m"))
                    .setMessage(3,Component.literal("Steve 1.8 m"))
                    .setColor(DyeColor.WHITE).setHasGlowingText(true);
            sign.setText(face,true);sign.setText(face,false);sign.setChanged();
        }
    }
}