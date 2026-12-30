package com.nucleolab.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.museum.*;
import java.util.*;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import static net.minecraft.world.level.block.Blocks.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

/** Radial gallery. The command and the work order use exactly the same unoccupied cases. */
public final class ScienceMuseum {
    private static final Block STONE=SMOOTH_SANDSTONE, TRIM=POLISHED_DEEPSLATE, GOLD=WAXED_CUT_COPPER,
            RIB=PRISMARINE_BRICKS, TEAL=DARK_PRISMARINE, LAMP=SEA_LANTERN;
    private final Direction forward;
    private final BlockPos centre;
    private final Map<BlockPos,BlockState> plan;
    private final Map<BlockPos,Piece> collection=new LinkedHashMap<>();
    private ScienceMuseum(BlockPos origin,Direction d,Map<BlockPos,BlockState> cells){
        forward=d;
        centre=origin.relative(d,18);
        plan=cells;
        nave();
        observatory();
        portico();
        cabinets();
    }
    private BlockPos at(int x,int y,int z){
        return centre.relative(forward,z).relative(forward.getClockWise(),x).above(y);
    }
    private void put(int x,int y,int z,Block b){plan.put(at(x,y,z),b.defaultBlockState());}
    private void nave(){
        // Twelve slender pilasters alternate with a band of clerestory glazing.
        for(int x=-15;x<=15;x++)for(int z=-15;z<=15;z++){
            double r=Math.hypot(x,z);
            if(r>15.25)continue;
            double a=Math.atan2(x,z);
            boolean axis=x==0 || z==0;
            boolean spokes=Math.abs(Math.sin(6*a))*r<2.5;
            Block tile=r>14?TEAL:r>13?RIB:r>11.6?TRIM:r>10.6?STONE:r>9.6?TEAL:
                    r>8.5?spokes?GOLD:TEAL:r>5.1?SMOOTH_STONE:r>4.3?RIB:r>3?STONE:r>2?TRIM:TEAL;
            if(axis && r<11.5)tile=r<3?RIB:STONE;
            if(r>8 && r<9.25 && spokes)tile=LAMP;
            if(r>3 && r<4.3 && Math.abs(x)==Math.abs(z))tile=LAMP;
            put(x,0,z,tile);
            if(r>12.9 && r<=14.22){
                for(int y=1;y<=8;y++){
                    if(z<0 && Math.abs(x)<4 && y<=6-Math.abs(x)/2)continue;
                    boolean pier=Math.abs(Math.sin(6*a))*r<5;
                    Block wall=y==1?TRIM:y==2||y==6?GOLD:y==7?TEAL:y==8?RIB:
                            pier?STONE:y==5?CYAN_STAINED_GLASS:LIGHT_BLUE_STAINED_GLASS;
                    put(x,y,z,wall);
                }
            }
            if(r>=13.4 && r<15.2){
                put(x,8,z,TEAL);
                put(x,9,z,GOLD);
            }
        }
        for(int k=0;k<12;k++){
            double a=k*Math.PI/6;
            int x=(int)Math.round(Math.sin(a)*14.4),z=(int)Math.round(Math.cos(a)*14.4);
            if(z<0 && Math.abs(x)<5)continue;
            for(int y=1;y<=8;y++)put(x,y,z,y==2||y==7?RIB:y==6?LAMP:STONE);
        }
    }
    private void observatory(){
        // Copper ribs meet at an oculus above a walk-in, holographic armillary.
        double[] radii={14,13.75,13.25,12.4,11.25,9.8,8.1,5.7,3.4};
        for(int i=0;i<radii.length;i++){
            double outer=radii[i],inner=i==radii.length-1?0:radii[i+1]-.96;
            for(int x=-14;x<=14;x++)for(int z=-14;z<=14;z++){
                double r=Math.hypot(x,z);
                if(r>outer || r<inner)continue;
                double d=Math.abs(Math.sin(6*Math.atan2(x,z)))*r;
                Block pane=i==0?TEAL:i==1?RIB:i==5?TEAL:i==8?r<2?LAMP:GOLD:
                        d<3.2?GOLD:d<6.1?CYAN_STAINED_GLASS:LIGHT_BLUE_STAINED_GLASS;
                put(x,i+9,z,pane);
            }
        }
        // An empty projector belongs to the building, even in the teaching tour.
        for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++){
            int radius=x*x+z*z;
            if(radius<=2)put(x,1,z,radius==0?TRIM:radius==1?LAMP:GOLD);
            else if(radius<6)put(x,1,z,DARK_PRISMARINE_SLAB);
        }
        plan.put(at(0,2,0),Museum.PEDESTAL.get().defaultBlockState().setValue(HORIZONTAL_FACING,forward.getOpposite()));
    }
    private void portico(){
        for(int x=-6;x<=6;x++){
            int ax=Math.abs(x);
            for(int z=-18;z<=-12;z++){
                if(ax>5 && z<-16)continue;
                put(x,0,z,ax==4?GOLD:ax>4?TEAL:ax==3?TRIM:STONE);
                if(z==-18 && ax<=3)plan.put(at(x,0,z),SMOOTH_SANDSTONE_STAIRS.defaultBlockState()
                        .setValue(HORIZONTAL_FACING,forward));
                if(z<-17)continue;
                int top=ax<=1?9:ax<=3?8:ax<=4?7:6;
                if(ax==4 || ax==5 && (z==-17 || z==-13)){
                    for(int y=1;y<top;y++)put(x,y,z,y==1||y==top-1?TEAL:y==top-2?LAMP:STONE);
                }
                if(ax<=5){
                    put(x,top,z,z==-17?GOLD:TEAL);
                    put(x,top-1,z,ax==0 && z%2==0?LAMP:RIB);
                }
            }
        }
        put(0,9,-17,LAMP);
        for(int x:new int[]{-4,4}){
            for(int z=-16;z<=-14;z++){
                put(x,4,z,STONE);
                put(x,5,z,TEAL);
            }
        }
    }
    private void display(int x,int z,Direction d,Piece kind,boolean wall){
        put(x,1,z,wall?TEAL:TRIM);
        if(wall){
            var side=at(x,2,z).relative(d.getOpposite());
            for(int y=-1;y<=2;y++)plan.put(side.above(y),(y==2?TEAL:TRIM).defaultBlockState());
            var top=side.above();
            plan.put(top,GOLD.defaultBlockState());
            // The miniature arch remains visible from floor level.
            plan.put(at(x,3,z),DARK_PRISMARINE_SLAB.defaultBlockState()
                    .setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.SLAB_TYPE,
                            net.minecraft.world.level.block.state.properties.SlabType.TOP));
        }
        var pos=at(x,2,z);
        plan.put(pos,(wall?Museum.WALL:Museum.PEDESTAL).get().defaultBlockState().setValue(HORIZONTAL_FACING,d));
        collection.put(pos,kind);
    }
    private void cabinets(){
        var right=forward.getClockWise();
        // Recessed piers carry a continuous lintel. Keep the glass sight line at 1.48 m.
        for(int side:new int[]{-1,1})for(int u=-6;u<=6;u++){
            int x=side*(Math.abs(u)>=5?10:11);
            put(x,3,u,Math.abs(u)%4==2?LAMP:GOLD);
            if(u%2==0){
                for(int y=1;y<=3;y++)put(x+side,y,u,y==1?TRIM:STONE);
                put(x,1,u,DARK_PRISMARINE_SLAB);
            }
        }
        for(int x=-5;x<=5;x++){
            int z=Math.abs(x)>=4?10:11;
            put(x,3,z,Math.abs(x)==3?LAMP:GOLD);
            if(x%2!=0){
                for(int y=1;y<=3;y++)put(x,y,z+1,y==1?TRIM:STONE);
                put(x,1,z,DARK_PRISMARINE_SLAB);
            }
        }
        int i=0;
        for(int z=-5;z<=5;z+=2)display(Math.abs(z)==5?-10:-11,z,right,Piece.ALL.get(i++),true);
        for(int z=-5;z<=5;z+=2)display(Math.abs(z)==5?10:11,z,right.getOpposite(),Piece.ALL.get(i++),true);
        for(int x=-4;x<=4;x+=2)display(x,Math.abs(x)==4?10:11,forward.getOpposite(),Piece.ALL.get(i++),true);
        display(-3,-6,forward.getOpposite(),Piece.CLOUD,false);
        display(3,-6,forward.getOpposite(),Piece.BUBBLE,false);
        display(-6,-3,right,Piece.OKLO,false);
        display(6,-3,right.getOpposite(),Piece.HEALER,false);
        display(-6,3,right,Piece.POLAR,false);
        display(6,3,right.getOpposite(),Piece.ABYSS,false);
        display(-3,6,forward.getOpposite(),Piece.TOWN,false);
        display(3,6,forward.getOpposite(),Piece.HONOUR,false);
        display(-7,6,forward.getOpposite(),Piece.MOVIE,false);
        display(7,6,forward.getOpposite(),Piece.BURST,false);
        display(-7,-6,right,Piece.BOULE,false);
    }
    public static void draw(Direction d,Map<BlockPos,BlockState> out){new ScienceMuseum(BlockPos.ZERO,d,out);}
    static int build(CommandSourceStack source,boolean preview)throws CommandSyntaxException{
        var p=source.getPlayerOrException();
        var l=p.serverLevel();
        var dir=p.getDirection();
        var hall=new ScienceMuseum(p.blockPosition().relative(dir,2),dir,new LinkedHashMap<>());
        var box=BoundingBox.encapsulatingPositions(hall.plan.keySet()).orElseThrow();
        source.sendSuccess(()->Museum.text("size",box.getXSpan(),box.getYSpan(),box.getZSpan(),
                box.minX(),box.minZ(),box.maxX(),box.maxZ()),false);
        var bad=ScaleSites.obstruction(p,new BlockPos(box.minX(),box.minY(),box.minZ()),new BlockPos(box.maxX(),box.maxY(),box.maxZ()));
        if(bad!=null){
            source.sendFailure(Component.translatable("command.nucleolab.blocked",bad.getX(),bad.getY(),bad.getZ()));
            return 0;
        }
        if(preview)return 1;
        if(!PlannedPlacement.place(source,l,hall.plan))return 0;
        return PlannedPlacement.finish(()->{
            for(var e:hall.collection.entrySet()){
                if(!(l.getBlockEntity(e.getKey()) instanceof Cabinet cabinet))return 0;
                cabinet.study(e.getValue());
            }
            return 1;
        });
    }
}
