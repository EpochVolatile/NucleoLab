package com.nucleolab.engineering;

import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.*;
import net.minecraft.util.Mth;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.*;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

/** Pivot shared by the sight, ram animation, selection and hull. The server
 * holds the last paid bearing. The client eases between the same two poses. */
public final class Trunnion {
    private Trunnion() {}
    public static final double HEIGHT=1.25;

    public static Vec3 direction(BlockPos base,BlockState mount,BlockPos target){
        if(target==null)return Vec3.atLowerCornerOf(mount.getValue(HORIZONTAL_FACING).getNormal()).add(0,.21,0);
        return target.getCenter().subtract(base.getBottomCenter().add(0,HEIGHT,0));
    }
    public static float tilt(float radians){return Mth.clamp(radians,-.83f,.48f);}
    private static final int DIRECTIONS=16;
    private static final double STEP=2*Math.PI/DIRECTIONS;
    private static final ConcurrentHashMap<Integer,VoxelShape> shapes=new ConcurrentHashMap<>();

    public static VoxelShape head(BlockGetter world,BlockPos base,BlockState state){
        var dest=world.getBlockEntity(base) instanceof Works gun?gun.lastShot():null;
        Vec3 d=direction(base,state,dest);
        int yaw=Math.floorMod((int)Math.round(Math.atan2(d.x,d.z)/STEP),DIRECTIONS);
        int pitch=Math.round(tilt((float)-Math.atan2(d.y,d.horizontalDistance()))*8);
        return shapes.computeIfAbsent(yaw+pitch*DIRECTIONS,key->profile(yaw*STEP,pitch/8.0));
    }
    // Round to the nearest pixel so the shape stays compact while the two
    // trunnion caps, sight and outer end of the barrel remain selectable.
    private static VoxelShape profile(double yaw,double tilt){
        VoxelShape out=Block.box(4,0,4,12,6,12);
        for(int side:new int[]{-1,1}){
            double offset=4.45*side;
            int x=(int)Math.round(8+offset*Math.cos(yaw));
            int z=(int)Math.round(8-offset*Math.sin(yaw));
            out=Shapes.or(out,Block.box(x-2,0,z-2,x+2,6,z+2));
        }
        for(int step=-4;step<=5;step++){
            double r=step*1.17;
            int x=(int)Math.round(8+r*Math.sin(yaw)*Math.cos(tilt));
            int y=(int)Math.round(4-r*Math.sin(tilt));
            int z=(int)Math.round(8+r*Math.cos(yaw)*Math.cos(tilt));
            int radius=step<=0?3:2;
            out=Shapes.or(out,Block.box(Math.max(x-radius,0),Math.max(0,y-2),Math.max(z-radius,0),
                    Math.min(16,x+radius),y+radius,Math.min(16,z+radius)));
        }
        return out.optimize();
    }

    public static BlockPos base(Level level,BlockPos pos){
        return level.getBlockState(pos).is(com.nucleolab.NucleoLab.STATION_TOP.get())
                &&level.getBlockState(pos.below()).is(Engineering.CANNON.get()) ? pos.below():pos;
    }
}
