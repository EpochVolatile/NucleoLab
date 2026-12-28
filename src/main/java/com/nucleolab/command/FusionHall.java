package com.nucleolab.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.fusionlab.*;
import com.nucleolab.machine.Vault;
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
        switch(design){
            case SPARC -> highFieldHall();
            case RFP -> pinchLab();
            case W7X -> stellaratorHall();
            case NIF -> targetHall();
            default -> {
                for(int j=1;j<=floors;j++)gallery(r,j*5);
                if(design==CRAFT)hallRoof(r,17);
            }
        }
        for(var p:site.parts())b.blocks.put(p.pos(),p.state());
        b.blocks.put(site.controller,FusionInstallation.control(design).defaultBlockState().setValue(HORIZONTAL_FACING,site.front));
        b.blocks.put(site.at(0,0,-1),PowerContent.BUFFER.get().defaultBlockState());
        b.plaque(site.at(3,1,-2),site.front,design.label,"原型 / Ref.",switch(design){
            case SPARC -> "R1.85 a0.57 m";
            case RFP -> "R1.4 a0.4 m";
            default -> envelope.label();
        });
        b.stations.add(site);
    }
    private void set(int x,int y,int z,Block block){set(x,y,z,block.defaultBlockState());}
    private void set(int x,int y,int z,BlockState state){builder.blocks.put(site.at(x,y,z+center),state);}

    private Vault frame(){
        return new Vault(builder.forward,(x,y,z,s)->set(x,y,z,s));
    }

    private void highFieldHall(){
        var v=frame();
        // Blue structural ribs and a rear maintenance mezzanine leave the low front open.
        for(int s:SIDES){
            for(int z=-6;z<=6;z++){
                if(z%6==0)v.column(s*8,z,0,9,Vault.STEEL);
                else for(int y=0;y<9;y++)set(s*8,y,z,y<2?DEEPSLATE_TILES:y==6?BLUE_CONCRETE:LIGHT_BLUE_STAINED_GLASS);
                set(s*8,9,z,BLUE_CONCRETE);
            }
            for(int y=0;y<=4;y++)set(6*s,y,5,POLISHED_ANDESITE);
            for(int z=0;z<=5;z++)set(s*6,4,z,GRATE);
            for(int z=-1;z<5;z++)set(s*6,5,z,IRON_BARS);
        }
        for(int z:new int[]{-6,0,6})v.bow(0,9,z,8,2,false,false);
        for(int x=-7;x<=7;x++){
            for(int z=5;z<=7;z++)set(x,4,z,GRATE);
            set(x,5,5,IRON_BARS);
            if(x<-4||x>2)set(x,5,7,IRON_BARS);
            set(x,9,2,x%4==0?SEA_LANTERN:YELLOW_CONCRETE);
        }
        for(int x=-4;x<=3;x++)for(int z=8;z<=9;z++){
            if(x>1)set(x,4,z,GRATE);
            else if(x==-4)continue;
            else set(x,x+3,z,SMOOTH_QUARTZ_STAIRS.defaultBlockState().setValue(StairBlock.FACING,builder.right));
        }
        v.ring(0,-1,0,4.15,4.15);
    }

    private void pinchLab(){
        // Open pulse-power lab. Opposite buses lead to two capacitor banks.
        var v=frame();
        for(int s:SIDES){
            for(int z=-4;z<=5;z++){
                set(s*6,0,z,POLISHED_DEEPSLATE);
                set(s*6,1,z,z%3==0?WAXED_COPPER_BULB:WAXED_CUT_COPPER);
                set(s*6,2,z,z%3==0?SEA_LANTERN:IRON_TRAPDOOR);
                if(z==-4||z%3==0)v.column(s*7,z,0,4,Vault.MAGNET);
                set(s*7,5,z,OXIDIZED_COPPER);
            }
            for(int x=3;x<=5;x++)set(s*x,0,1,TRIM);
        }
        for(int x=-7;x<=7;x++){
            for(int z=4;z<=6;z++)set(x,5,z,x%3==0?TRIM:CYAN_STAINED_GLASS);
            for(int y=0;y<5;y++)set(x,y,6,x%3==0?DEEPSLATE_TILES:y==0?TRIM:CYAN_STAINED_GLASS);
        }
        v.bow(0,5,5,7,2,false,false);
        v.bow(0,5,-4,7,2,false,false);
        for(int s:SIDES)for(int z=-4;z<=5;z++)set(5*s,6,z,TRIM);
    }

    private void stellaratorHall(){
        var v=frame();
        // Five radial ribs stand over separate support shoes, leaving the central well clear.
        for(int i=0;i<10;i++){
            double a=Math.PI*i/5;
            int x=(int)Math.round(5.5*Math.cos(a)),z=(int)Math.round(5.5*Math.sin(a));
            set(x,0,z,DEEPSLATE_TILES);set(x,1,z,IRON_BLOCK);
            if(i%2==1)continue;
            int u=(int)Math.round(11*Math.cos(a)),w=(int)Math.round(11*Math.sin(a));
            v.column(u,w,0,8,Vault.CLINIC);
            v.strut(u,8,w,x,11,z,CYAN_CONCRETE);
            set(x,11,z,SEA_LANTERN);
        }
        v.ring(0,11,0,5.5,5.5);
        v.ring(0,8,0,11,11);
        for(int x=-12;x<=12;x++)for(int z=-12;z<=12;z++){
            double r=Math.hypot(x,z);
            if(r>9.7&&r<10.45)set(x,-1,z,CYAN_TERRACOTTA);
            if(r<11.3||r>12.45||z<0)continue;
            for(int y=0;y<6;y++)set(x,y,z,y==5?CYAN_CONCRETE:y<2?POLISHED_ANDESITE:
                    x%5==0?QUARTZ_PILLAR:LIGHT_BLUE_STAINED_GLASS);
        }
    }

    private void targetHall(){
        // Three levels around the target. Omit the front sectors to expose the chamber.
        for(int j=1;j<=3;j++)gallery(6,5*j);
        var v=frame();
        for(int s:SIDES){
            for(int t:SIDES){
                v.column(s*10,t*6,0,19,Vault.IVORY);
                for(int y=2;y<=18;y++){
                    set(s*7,y,t*4,y%4==0?SEA_LANTERN:QUARTZ_PILLAR);
                    if(y%3==0)set(s*6,y,t*4,TRIM);
                }
                v.strut(s*7,18,t*4,s*3,15,t*2,SMOOTH_QUARTZ);
                v.strut(s*7,3,t*4,s*3,7,t*2,SMOOTH_QUARTZ);
                v.strut(s*5,2,t*3,s*2,7,t*2,POLISHED_ANDESITE);
            }
            for(int z=-6;z<=6;z++)set(s*10,19,z,TRIM);
            for(int x=-10;x<=10;x++)set(x,19,s*6,x%4==0?SEA_LANTERN:SMOOTH_QUARTZ);
        }
        for(int z:new int[]{-6,6})v.bow(0,19,z,10,3,false,false);
        v.ring(0,18,0,6,6);
        for(int y=0;y<11;y++)set(0,y,0,y>6?IRON_BARS:POLISHED_DEEPSLATE);
    }

    private void gallery(int r,int floor) {
        int outer=r+6;
        // Keep the first observation ring continuous in tall halls. Upper
        // galleries terminate at guarded bays so the cutaway stays visible.
        int bay=switch(site.design){
            case ITER -> floor==10||floor==20?12:0;
            case NIF -> floor>5?9:6;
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