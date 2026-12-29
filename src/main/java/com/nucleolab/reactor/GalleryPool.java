package com.nucleolab.reactor;

import com.nucleolab.radiation.RadiationContent;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.nucleolab.reactor.PoolStructure.Fault;
import static com.nucleolab.reactor.ReactorContent.*;

/** The larger tank uses the same three-cell lesson and telemetry as the classroom.
 * Origin at the console, x increases towards the reader's right on the blueprint.
 * The extra water is a physical exhibit, not a change of the simulator parameters. */
public final class GalleryPool {
    private GalleryPool() {}
    public record Part(int x,int y,int z,Block block,Fault fault) {}
    private static final Block BADGE=Blocks.CYAN_GLAZED_TERRACOTTA;

    public static boolean large(Level level,BlockPos panel) {
        // A valid small pool must have a rim or a core cell here.
        return level!=null && level.getBlockState(panel.below()).is(BADGE);
    }

    public static BlockPos at(BlockPos panel,Direction front,int x,int y,int z){
        return panel.relative(front.getClockWise(),x).relative(front.getOpposite(),z).above(y-9);
    }

    public static List<Part> parts(){return Drawing.PARTS;}

    private static final class Drawing {
        private static final List<Part> PARTS=draw();
        private static List<Part> draw(){
            List<Part> t=new ArrayList<>();
            for(int x=-2;x<=3;x++)for(int z=0;z<=10;z++){
                t.add(new Part(x,0,z,GRID.get(),Fault.FLOOR));
                if(x==-2||x==3||z==0||z==10){
                    for(int h=1;h<=9;h++){
                        boolean cutaway=h>=2&&h<=7&&z>=2&&z<=8&&z!=5;
                        Block b=cutaway?RadiationContent.LEAD_GLASS.get():WALL.get();
                        if(x==0&&z==0&&h==8)b=BADGE;
                        if(x==0&&z==0&&h==9)b=CONTROLLER.get();
                        t.add(new Part(x,h,z,b,Fault.RIM));
                    }
                }else if(x==2||z<4||z>6)t.add(new Part(x,1,z,WALL.get(),Fault.CORE));
            }
            for(var p:PoolBlueprint.layer(1)){
                Fault f=p.block()==FUEL.get()?Fault.MISSING_FUEL:p.block()==CONTROL.get()?Fault.MISSING_ROD:Fault.CORE;
                t.add(new Part(p.x()-1,1,p.z()+4,p.block(),f));
            }
            // Fill only after every wall and every floor tile is in place.
            for(int x=-1;x<=2;x++)for(int z=1;z<=9;z++){
                for(int h=2;h<=9;h++)t.add(new Part(x,h,z,Blocks.WATER,Fault.WATER));
                t.add(new Part(x,10,z,Blocks.AIR,Fault.OPEN_TOP));
            }
            return List.copyOf(t);
        }
    }

    static PoolStructure inspect(ServerLevel level,BlockPos panel,Direction front){
        var missing=com.nucleolab.server.LoadedArea.missing(level,at(panel,front,-2,0,0),at(panel,front,3,0,10));
        if(missing!=null)return PoolStructure.fault(3,Fault.UNLOADED,missing);
        for(var p:parts()){
            var pos=at(panel,front,p.x,p.y,p.z);
            if(!level.isLoaded(pos))return PoolStructure.fault(3,Fault.UNLOADED,pos);
            var s=level.getBlockState(pos);
            if(p.fault==Fault.OPEN_TOP?!s.isAir():!s.is(p.block)||p.fault==Fault.WATER&&!s.getFluidState().isSource())
                return PoolStructure.fault(3,p.fault,pos);
        }
        return new PoolStructure(3,PoolStructure.REFERENCE,Fault.NONE,panel);
    }
}
