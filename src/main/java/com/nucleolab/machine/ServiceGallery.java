package com.nucleolab.machine;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import static net.minecraft.world.level.block.Blocks.*;

/** A pair of stairs beside a separate two-wide return lane. A landing is
 * shared with the next flight. Only the two outer edges carry railings. */
public final class ServiceGallery {
    private ServiceGallery() {}

    public static void build(Map<BlockPos,BlockState> plan, BlockPos origin,Direction along,
                             Direction outside,int length,int floors,Block trim) {
        for(int i=0;i<length;i++)for(int lane=0;lane<=5;lane++){
            var p=origin.relative(along,i).relative(outside,lane);
            var floor=lane==0||lane==5?trim:SMOOTH_STONE;
            plan.putIfAbsent(p,floor.defaultBlockState());
            if(i==0)plan.put(p,POLISHED_ANDESITE_STAIRS.defaultBlockState().setValue(StairBlock.FACING,along));
            if(i==0)continue;
            if(lane==5&&(i==1||i==length-1||i%7==0))
                for(int y=1;y<=floors*5+3;y++)plan.put(p.above(y),
                        (y%5==3?SEA_LANTERN:trim).defaultBlockState());
            for(int n=1;n<=floors;n++){
                int y=5*n;
                boolean stair=(lane==3||lane==4)&&i>=4&&i<=8;
                if(stair) {
                    plan.put(p.above(y-4+i-4),POLISHED_ANDESITE_STAIRS.defaultBlockState().setValue(StairBlock.FACING,along));
                } else {
                    plan.put(p.above(y),(lane==0||lane==5?trim:WAXED_EXPOSED_COPPER_GRATE).defaultBlockState());
                }
                if(lane==0||lane==5||i==length-1||i==1)
                    plan.putIfAbsent(p.above(y+1),IRON_BARS.defaultBlockState());
                if(i>=length-6&&i<length-1&&lane==0) {
                    for(int j=1;j<=3;j++)plan.put(p.above(y+j),LIGHT_BLUE_STAINED_GLASS_PANE.defaultBlockState());
                }
            }
            if(i>=length-6)plan.put(p.above(floors*5+4),(lane==5||lane==0?trim:WHITE_STAINED_GLASS).defaultBlockState());
        }
    }
}