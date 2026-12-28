package com.nucleolab.frontier;

import com.nucleolab.machine.FieldMeshes;
import com.nucleolab.machine.Vault;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.frontier.FrontierContent.*;
import static java.lang.Math.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Section through the access side. The two galleries are visitor circulation,
 * separate from the original safety equipment and its inspection addresses. */
final class ContainmentWalk {
    private ContainmentWalk() {}

    static MonumentalLayout.Plan classroom(MonumentalLayout.Plan original){
        var plan=new LinkedHashMap<>(original.blocks());
        int z=original.centerZ();
        // Leave three ribs of the crown and offset the liner cut from the concrete edge.
        plan.entrySet().removeIf(e->{
            var p=e.getKey();
            int x=p.getX(),y=p.getY(),d=p.getZ()-z;
            if(y<2||d>=0||x< -1||y>=16)return false;
            return e.getValue().is(CONTAINMENT_CONCRETE_DOME.get())&&x>=0&&x!=5
                    ||e.getValue().is(STEEL_LINER_WALL.get())&&x>=2;
        });
        plan.put(new BlockPos(0,0,z-5),LIME_GLAZED_TERRACOTTA.defaultBlockState());
        var v=new Vault(Direction.SOUTH,(x,y,d,s)->{
            if(y<1||y>17||abs(x)>8||abs(d)>8||d<=-5&&abs(x)<=1&&y<4)return;
            plan.putIfAbsent(new BlockPos(x,y,z+d),s);
        });
        for(int y:new int[]{4,10})v.ring(0,y,0,7.62,7.62);
        v.bow(0,10,0,7.48,7,false,false);
        for(int i=0;i<=5;i++){
            v.set(i,6,-4,WAXED_EXPOSED_COPPER_GRATE);
            v.set(i,6,-3,POLISHED_ANDESITE);
            if(i%2==0)v.set(i,7,-4,IRON_BARS);
        }
        for(int x:new int[]{2,5})v.column(x,-3,1,5,Vault.STEEL);
        FieldMeshes.draw("penetration",Direction.SOUTH,(p,s)->v.pen().put(-3+p.getX(),5+p.getY(),-7,s));
        return new MonumentalLayout.Plan(Collections.unmodifiableMap(plan),z);
    }

    static void hall(Map<BlockPos,BlockState> plan){
        var v=new Vault(Direction.SOUTH,(x,y,d,s)->plan.putIfAbsent(new BlockPos(x,y,d),s));
        for(int y:new int[]{1,17}){
            FieldMeshes.draw("equipmentdoor",Direction.SOUTH,(p,s)->v.pen().put(p.getX(),y+p.getY(),9,s));
            for(int dx:new int[]{-4,4}){
                v.column(y==1?dx*3/4:dx,9,y,y+6,Vault.STEEL);
                v.strut(y==1?dx*3/4:dx,y+6,9,0,y+7,9,BLUE_TERRACOTTA);
            }
        }
        // Twin flights leave the centreline free to view the cutaway.
        for(int side:new int[]{-1,1}){
            for(int i=0;i<16;i++){
                int d=8+i;
                for(int lane=4;lane<=5;lane++)
                    v.pen().put(side*lane,1+i,d,POLISHED_ANDESITE_STAIRS.defaultBlockState()
                            .setValue(StairBlock.FACING,Direction.SOUTH));
                if(i%4==3)v.column(side*6,d,1,i,Vault.STEEL);
                v.set(side*6,i+1,d,BLUE_TERRACOTTA);
                v.set(side*6,i+2,d,IRON_BARS);
            }
            for(int d=8;d<=26;d++){
                for(int lane=2;lane<=3;lane++)v.set(side*lane,16,d,d%5==0?SEA_LANTERN:WAXED_EXPOSED_COPPER_GRATE);
                if(d>=12)v.set(side,17,d,IRON_BARS);
                if(d<=21&&d>=11)v.set(side*4,17,d,IRON_BARS);
            }
            for(int d=24;d<=26;d++)for(int lane=4;lane<=5;lane++)v.set(side*lane,16,d,POLISHED_ANDESITE);
            for(int y:new int[]{10,28,36})FieldMeshes.draw("penetration",Direction.SOUTH,
                    (p,s)->v.pen().put(side*6+p.getX(),y+p.getY(),9,s));
            for(int d=14;d<=35;d++){
                v.set(side*12,24,d,POLISHED_ANDESITE);
                v.set(side*13,24,d,WAXED_EXPOSED_COPPER_GRATE);
                v.set(side*13,25,d,IRON_BARS);
            }
            for(int d:new int[]{17,28,34})v.column(side*12,d,5,23,Vault.STEEL);
            v.strut(side*6,29,10,side*12,29,20,WAXED_CUT_COPPER);
            v.strut(side*6,37,10,side*12,37,20,BLUE_TERRACOTTA);
        }
        for(int x=-4;x<=4;x++)for(int d=7;d<=11;d++){
            v.set(x,16,d,d==7?BLUE_TERRACOTTA:POLISHED_ANDESITE);
            if(d==7)v.set(x,17,d,IRON_BARS);
        }
        for(int y:new int[]{24,40})v.ring(0,y,28,17.5,17.5);
    }
}
