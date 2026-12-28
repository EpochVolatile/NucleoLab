package com.nucleolab.command;

import com.nucleolab.applied.AppliedContent;
import com.nucleolab.frontier.FrontierContent;
import com.nucleolab.machine.FieldMeshes;
import com.nucleolab.oncology.Clinic;
import com.nucleolab.oncology.Station;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import static net.minecraft.world.level.block.Blocks.*;

/** Shared local coordinates for the compact and research courts. */
record CampusStations(Map<BlockPos,BlockState> plan, BlockPos desk, Direction f) {
    private BlockPos at(int x,int y,int z){
        return desk.relative(f.getClockWise(),x).above(y).relative(f,z);
    }

    static void mesh(Map<BlockPos,BlockState> plan,BlockPos origin,Direction f,String id){
        var frame=new CampusStations(plan,origin,f);
        FieldMeshes.draw(id,f,(p,s)->plan.put(frame.at(p.getX(),p.getY(),p.getZ()),s));
    }

    static void lunar(Map<BlockPos,BlockState> plan,BlockPos desk,Direction f) {
        plan.put(desk,FrontierContent.KILOPOWER_SPACE_REACTOR.get().defaultBlockState());
        mesh(plan,desk.relative(f,2),f,"lunar");
        var frame=new CampusStations(plan,desk,f);
        for(int x=-2;x<=2;x++)for(int z=0;z<=4;z++){
            double radius=Math.hypot(x,z-2);
            if(radius<=2.3)plan.put(frame.at(x,-1,z),(radius<1.9?POLISHED_DEEPSLATE:
                    x==0||z==2?SEA_LANTERN:WAXED_CUT_COPPER).defaultBlockState());
        }
    }

    static void basement(Map<BlockPos,BlockState> plan,BlockPos desk,Direction f) {
        new CampusStations(plan,desk,f).drawRoom();
    }
    private void drawRoom(){
        plan.put(desk,AppliedContent.RADON_MITIGATION_BENCH.get().defaultBlockState());
        // The sample is two blocks behind the console. Keep the rear iron
        // inspection panel and leave the centre air volume connected.
        for(int x=-3;x<=3;x++)for(int z=1;z<=5;z++){
            boolean side=Math.abs(x)==3,wall=side||z==1||z==5;
            plan.put(at(x,-1,z),GRANITE.defaultBlockState());
            plan.put(at(x,3,z),(wall?WAXED_CUT_COPPER:x==0?SEA_LANTERN:SMOOTH_QUARTZ).defaultBlockState());
            if(!wall)continue;
            for(int y=0;y<3;y++){
                var b=y==0?GRANITE:side&&(z==1||z==5)?POLISHED_DEEPSLATE:GLASS;
                if(z==5&&Math.abs(x)<=1&&y<2)b=IRON_BLOCK;
                if(x==3&&z==2&&y==1||x==-3&&z==2&&y<2)continue;
                plan.put(at(x,y,z),b.defaultBlockState());
            }
        }
        var door=OAK_DOOR.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,f.getClockWise());
        plan.put(at(-3,0,2),door);
        plan.put(at(-3,1,2),door.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF,
                net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER));
        plan.put(at(0,-1,2),CYAN_CONCRETE.defaultBlockState());
        for(int y=0;y<=2;y++)plan.put(at(2,y,3),WAXED_COPPER_BLOCK.defaultBlockState());
        plan.put(at(2,1,2),Clinic.FAN.get().defaultBlockState().setValue(Station.FACE,f.getOpposite()));
        plan.put(at(3,1,2),LEVER.defaultBlockState().setValue(BlockStateProperties.ATTACH_FACE,AttachFace.FLOOR)
                .setValue(BlockStateProperties.HORIZONTAL_FACING,f));
        for(int x=-2;x<=2;x++)plan.put(at(x,0,4),x==0?IRON_BLOCK.defaultBlockState():GRANITE.defaultBlockState());
    }
}
