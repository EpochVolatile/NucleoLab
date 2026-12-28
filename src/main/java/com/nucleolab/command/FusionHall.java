package com.nucleolab.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.fusionlab.*;
import com.nucleolab.power.PowerContent;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.BlockState;
import static com.nucleolab.fusionlab.FusionDesign.*;
import static net.minecraft.world.level.block.Blocks.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

/** Service steel is independent of the interlocked machine drawing. */
final class FusionHall {
    private final FusionDemoBuilder builder;
    private final FusionInstallation site;
    private final FusionEnvelope envelope;
    private final int center;
    private static final Block GRATE=WAXED_EXPOSED_COPPER_GRATE, TRIM=WAXED_CUT_COPPER;
    private static final int[] SIDES={-1,1};

    static int single(CommandSourceStack source, FusionDesign design,boolean preview) throws CommandSyntaxException {
        var b=new FusionDemoBuilder(source);
        var e=FusionEnvelope.of(design);
        int top=design==NIF?23:e.top();
        if(preview){
            source.sendSuccess(()->Component.translatable("nucleolab.scale.size",design.id,e.half(),
                    e.half(),top+1,e.end()+5,0),false);
            return 1;
        }
        new FusionHall(b,design,0,5);
        return b.finish(design.id,b.at(0,1,5),b.at(-3,1,3),e.half(),e.end()+5,top);
    }

    static int rear(){
        return Math.max(40,ScaleSites.halls("fusion_park").stream().mapToInt(h->h.plan().depth()).max().orElse(0)+8);
    }

    static int campus(CommandSourceStack source) throws CommandSyntaxException {
        var b=new FusionDemoBuilder(source);
        int row=rear();
        new FusionHall(b,NIF,0,5);
        new FusionHall(b,ITER,-46,row);
        new FusionHall(b,Z,5,row);
        new FusionHall(b,CRAFT,51,row);
        new FusionHall(b,W7X,-53,row+56);
        new FusionHall(b,EAST,-19,row+56);
        new FusionHall(b,ST,15,row+56);
        new FusionHall(b,MIRROR,51,row+56);
        new FusionHall(b,SPARC,-48,row+94);
        new FusionHall(b,JTEXT,-14,row+94);
        new FusionHall(b,RFP,20,row+94);
        for(int z=2;z<=row+94;z++)for(int x=-2;x<=2;x++)
            b.put(x,-1,z,Math.abs(x)==2?TRIM:POLISHED_ANDESITE);
        for(int z:new int[]{row,row+56,row+94})for(int x=-62;x<=62;x++)for(int i=2;i<=5;i++)
            b.put(x,-1,z-i,i==5&&x%6==0?SEA_LANTERN:SMOOTH_STONE);
        return b.finish("fusion_park",b.at(0,1,5),b.at(-3,1,3),70,row+124,33);
    }

    private FusionHall(FusionDemoBuilder b,FusionDesign design,int x,int z){
        builder=b;
        site=new FusionInstallation(design,b.at(x,1,z),b.forward.getOpposite(),true);
        envelope=site.scale;center=envelope.center();
        int r=envelope.radius();
        for(int i=-envelope.half();i<=envelope.half();i++)for(int k=-3;k<=envelope.end();k++){
            double a=Math.hypot(i,k-center);
            if(a<=r+7.4||Math.abs(i)<=5)
                b.put(x+i,-1,z+k,a>r+6.5?POLISHED_DEEPSLATE:Math.abs(i)==4?TRIM:SMOOTH_STONE);
        }
        int floors=switch(design){
            case ITER -> 5;
            case NIF,CRAFT -> 3;
            case EAST,ST -> 2;
            default -> 1;
        };
        for(int j=1;j<=floors;j++)gallery(r,j*5);
        if(design==NIF||design==CRAFT)hallRoof(r,design==NIF?22:17);
        for(var p:site.parts())b.blocks.put(p.pos(),p.state());
        b.blocks.put(site.controller,FusionInstallation.control(design).defaultBlockState().setValue(HORIZONTAL_FACING,site.front));
        b.blocks.put(site.at(0,0,-1),PowerContent.BUFFER.get().defaultBlockState());
        b.plaque(site.at(3,1,-2),site.front,design.label,"原型 / Ref.",envelope.label());
        b.stations.add(site);
    }
    private void set(int x,int y,int z,Block block){set(x,y,z,block.defaultBlockState());}
    private void set(int x,int y,int z,BlockState state){builder.blocks.put(site.at(x,y,z+center),state);}

    private void gallery(int r,int floor) {
        int outer=r+6;
        // Keep the first observation ring continuous in tall halls. Upper
        // galleries terminate at guarded bays so the cutaway stays visible.
        int bay=switch(site.design){
            case ITER -> floor==10||floor==20?12:0;
            case NIF -> floor>5?9:0;
            case EAST,ST -> floor==10?6:4;
            case W7X,MIRROR,CRAFT -> r;
            case Z -> 0;
            default -> 5;
        };
        SlabBlock rim=(SlabBlock)switch(site.design){
            case EAST,NIF -> SMOOTH_QUARTZ_SLAB;
            case ST,SPARC -> WAXED_WEATHERED_CUT_COPPER_SLAB;
            case JTEXT,CRAFT -> WAXED_CUT_COPPER_SLAB;
            case Z,W7X -> POLISHED_DEEPSLATE_SLAB;
            default -> POLISHED_ANDESITE_SLAB;
        };
        for(int x=-outer;x<=outer;x++)for(int z=-outer;z<=outer;z++){
            double a=Math.hypot(x,z);
            if(a<r+1.5||a>outer+.5||z<0&&Math.abs(x)<bay)continue;
            boolean inside=a<r+2.85, outside=a>=outer-.85;
            boolean edge=bay>0&&z<0&&Math.abs(x)==bay;
            if(outside||edge)set(x,floor-1,z,rim.defaultBlockState().setValue(SlabBlock.TYPE,SlabType.TOP));
            else set(x,floor-1,z,inside?POLISHED_ANDESITE:GRATE);
            if((inside||outside||edge)&&!(z>0&&Math.abs(x)<=4&&outside))set(x,floor,z,IRON_BARS);
        }
        // Two parallel stair lanes return to a two-block-wide landing at every turn.
        for(int x=-5;x<=4;x++)for(int z=outer-1;z<=outer+3;z++){
            if(x< -3||x>1||z<=outer)set(x,floor-1,z,GRATE);
            if(z==outer+3||(x==-5||x==4)&&z>outer)set(x,floor,z,IRON_BARS);
        }
        for(int i=0;i<5;i++)for(int lane=1;lane<=2;lane++)
            set(i-3,floor-5+i,outer+lane,POLISHED_ANDESITE_STAIRS.defaultBlockState()
                    .setValue(StairBlock.FACING,builder.right));
        for(int s:SIDES)for(int t:SIDES) {
            int x=s*(r+6),z=t*2;
            for(int y=floor-5;y<floor;y++)set(x,y,z,y==floor-2?SEA_LANTERN:POLISHED_DEEPSLATE);
        }
    }

    private void hallRoof(int r,int top){
        for(int s:SIDES){
            for(int z=-r-2;z<=r+2;z++){
                if((z+r+2)%4==0)for(int y=0;y<top;y++)
                    set(s*(r+6),y,z,y%5==3?SEA_LANTERN:POLISHED_ANDESITE);
                set(s*(r+6),top,z,TRIM);
            }
        }
        for(int x=-r-6;x<=r+6;x++)for(int z=-r-2;z<=r+2;z++){
            if(Math.abs(z)==4||Math.abs(z)==r+2)set(x,top,z,POLISHED_DEEPSLATE);
            else if(Math.abs(z)>4)set(x,top,z,LIGHT_BLUE_STAINED_GLASS);
            if(Math.abs(z)==1)set(x,top-1,z,TRIM);
        }
        if(site.design==CRAFT)for(int y=top-7;y<top;y++)set(0,y,0,y==top-7?SEA_LANTERN:CHAIN);
    }
}