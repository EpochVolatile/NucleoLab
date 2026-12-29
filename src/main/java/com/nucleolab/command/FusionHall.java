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
public final class FusionHall {
    private final FusionDrawing builder;
    private final FusionInstallation site;
    private final FusionEnvelope envelope;
    private final int center;
    private static final Block GRATE=WAXED_EXPOSED_COPPER_GRATE, TRIM=WAXED_CUT_COPPER;
    private static final int[] SIDES={-1,1};

    static int single(CommandSourceStack source, FusionDesign design,boolean preview) throws CommandSyntaxException {
        return single(source,design,preview,FusionWorkshops.plot(design));
    }

    static int single(CommandSourceStack source, FusionDesign design,boolean preview,
                      FusionWorkshops.Plot expansion) throws CommandSyntaxException {
        var b=new FusionDemoBuilder(source);
        var e=FusionEnvelope.of(design);
        var bounds=expansion!=null?expansion:new FusionWorkshops.Plot(
                e.half(),e.half(),design==NIF?23:e.top(),e.end()+5);
        if(preview){
            source.sendSuccess(()->Component.translatable("nucleolab.scale.size",design.id,bounds.left(),
                    bounds.right(),bounds.top()+1,bounds.end(),0),false);
            return 1;
        }
        new FusionHall(b,design,0,5);
        if(expansion!=null)new FusionWorkshops(b,design);
        String comparison=switch(design){
            case EAST -> "east";
            case JTEXT -> "returnyoke";
            case MIRROR -> "mirror";
            case ST -> "exhaust";
            case W7X -> "nozzle";
            default -> null;
        };
        if(comparison!=null)com.nucleolab.machine.ScaleReference.install(b.blocks,b.at(2,0,6),b.forward,comparison);
        return b.finish(design.id,b.at(0,1,5),b.at(-3,1,3),
                bounds.left(),bounds.right(),bounds.end(),bounds.top());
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
        HeatingGallery.draw(b,50,row+94);
        for(int z=2;z<=row+94;z++)for(int x=-2;x<=2;x++)
            b.put(x,-1,z,Math.abs(x)==2?TRIM:POLISHED_ANDESITE);
        for(int z:new int[]{row,row+56,row+94})for(int x=-62;x<=62;x++)for(int i=2;i<=5;i++)
            b.put(x,-1,z-i,i==5&&x%6==0?SEA_LANTERN:SMOOTH_STONE);
        return b.finish("fusion_park",b.at(0,1,5),b.at(-3,1,3),70,row+124,33);
    }

    public static void draw(FusionDesign design,net.minecraft.core.Direction forward,
                            java.util.Map<BlockPos,BlockState> out){
        var floor=new FusionDrawing(BlockPos.ZERO,forward);
        new FusionHall(floor,design,0,0);
        out.putAll(floor.blocks);
    }

    private FusionHall(FusionDrawing b,FusionDesign design,int x,int z){
        builder=b;
        site=new FusionInstallation(design,b.at(x,1,z),b.forward.getOpposite(),true);
        envelope=site.scale;center=envelope.center();
        int r=envelope.radius();
        for(int i=-envelope.half();i<=envelope.half();i++)for(int k=-3;k<=envelope.end();k++){
            double a=Math.hypot(i,k-center);
            if(a<=r+7.4||Math.abs(i)<=5)
                b.put(x+i,-1,z+k,a>r+6.5?POLISHED_DEEPSLATE:Math.abs(i)==4?TRIM:SMOOTH_STONE);
        }
        switch(design){
            case SPARC -> highFieldHall();
            case RFP -> pinchLab();
            case W7X -> stellaratorHall();
            case NIF -> targetHall();
            case ITER -> iterPit();
            case EAST -> eastLab();
            case JTEXT -> copperLab();
            case ST -> mastCell();
            case MIRROR -> mirrorLine();
            case Z -> pulseFloor();
            case CRAFT -> craftShop();
        }
        for(var p:site.parts())b.blocks.put(p.pos(),p.state());
        b.blocks.put(site.controller,FusionInstallation.control(design).defaultBlockState().setValue(HORIZONTAL_FACING,site.front));
        b.blocks.put(site.at(0,0,-1),PowerContent.BUFFER.get().defaultBlockState());
        if(!(b instanceof FusionDemoBuilder demo))return;
        demo.plaque(site.at(3,1,-2),site.front,design.label,"原型 / Ref.",switch(design){
            case SPARC -> "R1.85 a0.57 m";
            case RFP -> "R1.4 a0.4 m";
            case JTEXT -> "R1.05 a0.25 m";
            case ST -> "VV Ø4×4.4 m";
            case MIRROR -> "Mirrors 7 m";
            case CRAFT -> "Ø6.5×9.2 m";
            case ITER -> "Ø~29×29 m";
            default -> envelope.label();
        });
        demo.stations.add(site);
    }
    private void set(int x,int y,int z,Block block){set(x,y,z,block.defaultBlockState());}
    private void set(int x,int y,int z,BlockState state){builder.blocks.put(site.at(x,y,z+center),state);}

    private Vault frame(){
        return new Vault(builder.forward,(x,y,z,s)->set(x,y,z,s));
    }

    private void detail(String key,int x,int y,int z){
        com.nucleolab.machine.FieldMeshes.draw(key,builder.forward,
                (p,s)->set(x+p.getX(),y+p.getY(),z+p.getZ(),s));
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
        // Split support cradle. The front pair straddles the open cut.
        for(int s:SIDES){
            for(int z:new int[]{-2,2}){
                v.column(s*4,z,0,6,Vault.STEEL);
                v.strut(s*4,6,z,s*3,8,z,BLUE_CONCRETE);
                v.strut(s*4,2,z,s*3,0,z,IRON_BLOCK);
                set(s*4,4,z,WAXED_CUT_COPPER);
                set(s*4,5,z,LIGHT_GRAY_CONCRETE);
            }
            for(int z=-2;z<=2;z++)set(s*3,8,z,BLUE_CONCRETE);
        }
        v.ring(0,8,0,3.54,3.54);
        v.ring(0,0,0,4.15,4.15);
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
        // Insulated bus terminals and clamping straps on the return side.
        for(int s:SIDES){
            for(int x=2;x<=6;x++)set(s*x,0,2,POLISHED_DEEPSLATE);
            detail("terminal",4*s,1,2);
            set(s*6,2,2,WAXED_CUT_COPPER);
            for(int z:new int[]{-1,1}){
                v.column(s*3,z,0,3,Vault.MAGNET);
                set(s*2,3,z,TRIM);
            }
        }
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
        // Opposed colour-separated paths approach the target from above and below.
        for(int s:SIDES){
            detail("arm",s*8,12,-1);
            for(int z:new int[]{-3,1})v.column(s*8,z,10,11,Vault.STEEL);
            v.strut(s*8,13,-3,s*4,15,-2,LIGHT_BLUE_STAINED_GLASS);
            v.strut(s*8,12,1,s*4,7,2,PURPLE_STAINED_GLASS);
        }
    }

    private void iterPit(){
        var v=frame();
        // Five levels only around the back and sides. Leave the full section visible.
        for(int level=5;level<=25;level+=5)gallery(14,level);
        for(int s:SIDES){
            for(int z:new int[]{-10,0,10}){
                v.column(17*s,z,0,30,Vault.STEEL);
                v.strut(17*s,27,z,12*s,30,z,YELLOW_CONCRETE);
            }
            for(int z=-10;z<=10;z++)set(17*s,30,z,POLISHED_DEEPSLATE);
            for(int x=-17;x<=17;x++)set(x,31,s*3,x%5==0?SEA_LANTERN:YELLOW_CONCRETE);
            for(int z=-3;z<=3;z++)set(s*6,31,z,IRON_BLOCK);
            for(int x=12;x<=16;x++){
                set(s*x,14,0,BLUE_CONCRETE);
                set(s*x,15,0,TRIM);
            }
        }
        // Stepped buttresses and three penetration frames flank the open sector.
        for(int s:SIDES){
            for(int z:new int[]{-6,6}){
                v.strut(s*16,0,z,s*13,4,z,POLISHED_DEEPSLATE);
                v.strut(s*16,1,z,s*13,5,z,TRIM);
            }
            for(int h:new int[]{8,14,20}){
                for(int x=8;x<=12;x++){
                    set(s*x,h,-11,TRIM);
                    set(s*x,h+3,-11,IRON_BLOCK);
                }
                for(int i=1;i<3;i++){
                    set(s*8,h+i,-11,IRON_BLOCK);
                    set(s*12,h+i,-11,BLUE_CONCRETE);
                }
            }
            for(int y=1;y<=25;y++)set(s*11,y,-12,y%6==2?SEA_LANTERN:POLISHED_DEEPSLATE);
        }
        v.ring(0,29,0,13.75,13.75);
        for(int z=-14;z<=-7;z++)for(int x=-3;x<=3;x++)
            if(Math.hypot(x,z)<14)set(x,1,z,POLISHED_ANDESITE);
        for(int z=-17;z<=-15;z++)for(int x=-2;x<=2;x++)
            set(x,z==-15?1:0,z,z==-16?SMOOTH_QUARTZ.defaultBlockState():SMOOTH_QUARTZ_STAIRS.defaultBlockState().setValue(StairBlock.FACING,builder.forward));
    }

    private void eastLab(){
        var v=frame();
        for(int s:SIDES){
            for(int z=-5;z<=6;z++){
                v.column(8*s,z,0,11,z==-5||z==0||z==6?Vault.CLINIC:Vault.STEEL);
                if(z!=-5&&z!=0&&z!=6)for(int y=2;y<=9;y++)
                    set(8*s,y,z,y==6?CYAN_CONCRETE:LIGHT_BLUE_STAINED_GLASS);
                set(8*s,12,z,QUARTZ_PILLAR);
            }
            for(int z=-2;z<=4;z++){
                set(6*s,5,z,GRATE);set(7*s,5,z,GRATE);set(6*s,6,z,IRON_BARS);
            }
            for(int y=0;y<5;y++)set(7*s,y,-2,IRON_BLOCK);
            for(int z=-8;z<=-3;z++)for(int x=6;x<=7;x++)
                set(x*s,z+8,z,POLISHED_ANDESITE_STAIRS.defaultBlockState().setValue(StairBlock.FACING,builder.forward));
            for(int x=4;x<=7;x++)for(int y:new int[]{3,8})set(s*x,y,1,y==3?TRIM:CYAN_CONCRETE);
        }
        for(int z:new int[]{-5,1,6})v.bow(0,12,z,8,2,false,false);
        for(int x=-8;x<=8;x++)set(x,12,0,x%4==0?SEA_LANTERN:YELLOW_CONCRETE);
        v.ring(0,11,0,3,3);
    }

    private void copperLab(){
        var v=frame();
        for(int s:SIDES){
            for(int z=-4;z<=4;z++){
                set(s*6,0,z,DEEPSLATE_TILES);
                set(s*6,1,z,s<0?TRIM:LIGHT_GRAY_CONCRETE);
                if(z%4==0)v.column(s*6,z,0,5,Vault.MAGNET);
                else if(s<0)set(s*6,2,z,z%2==0?SEA_LANTERN:WAXED_COPPER_BULB);
                set(s*6,5,z,TRIM);
                set(s*5,6,z,DEEPSLATE_TILES);
            }
            for(int x=2;x<=4;x++)set(s*x,-1,0,TRIM);
        }
        for(int z:new int[]{-4,0,4})v.bow(0,5,z,6,2,false,false);
        for(int x=-6;x<=6;x++)for(int y=0;y<6;y++)set(x,y,5,
                x%3==0?POLISHED_DEEPSLATE:y==0?TRIM:y==4?OXIDIZED_COPPER:CYAN_STAINED_GLASS);
        for(int z=-4;z<=4;z++)set(0,7,z,z%2==0?SEA_LANTERN:SMOOTH_QUARTZ);
    }

    private void mastCell(){
        var v=frame();
        // Paired tangent beam boxes under a short domed diagnostic gallery.
        for(int s:SIDES){
            for(int z:new int[]{-5,5}){
                v.column(6*s,z,0,7,Vault.IVORY);
                v.strut(6*s,7,z,4*s,9,z*.75,CYAN_CONCRETE);
            }
            for(int x=4;x<=6;x++)for(int z=2;z<=3;z++){
                set(s*x,4,s*z,SMOOTH_QUARTZ);
                if(x==6)for(int y=0;y<=3;y++)set(s*x,y,s*z,y==2?ORANGE_CONCRETE:POLISHED_DEEPSLATE);
            }
        }
        v.lantern(0,7,0,8,8,3,3,12,0,Vault.CLINIC);
        for(int x=-7;x<=7;x++)for(int z=0;z<=8;z++){
            double r=Math.hypot(x,z);
            if(r>=7.3&&r<8.25)for(int y=0;y<7;y++)
                set(x,y,z,y==0||y==4?CYAN_CONCRETE:y==6?QUARTZ_PILLAR:LIGHT_BLUE_STAINED_GLASS);
        }
    }

    private void mirrorLine(){
        var v=frame();
        for(int z=-9;z<=9;z++){
            for(int s:SIDES){
                set(2*s,0,z,POLISHED_DEEPSLATE);
                set(6*s,6,z,BLUE_CONCRETE);
                if(z%9==0)v.column(6*s,z,0,6,Vault.STEEL);
                if(z%3==0)set(2*s,0,z,TRIM);
            }
            for(int y=0;y<=5;y++)set(6,y,z,y==0?DEEPSLATE_TILES:y==4?BLUE_CONCRETE:
                    z%3==0?QUARTZ_PILLAR:LIGHT_BLUE_STAINED_GLASS);
            set(0,8,z,z%3==0?SEA_LANTERN:YELLOW_CONCRETE);
        }
        for(int z=-9;z<=9;z+=9)v.bow(0,6,z,6,2,false,false);
        // Keep the cut faces visible from the gallery.
        for(int z:new int[]{-7,7})for(int x=-2;x<=2;x++)set(x,-1,z,TRIM);
        for(int s:SIDES)for(int x=2;x<=4;x++)set(x,0,2*s,TRIM);
    }

    private void pulseFloor(){
        var v=frame();
        for(int s:SIDES){
            for(int z:new int[]{-13,13})v.column(17*s,z,0,9,Vault.AMBER);
            for(int z=-13;z<=13;z++)set(17*s,9,z,IRON_BLOCK);
            for(int x=-17;x<=17;x++)set(x,10,8+s,x%5==0?SEA_LANTERN:YELLOW_CONCRETE);
        }
        // Straight instrument bridge with access stairs at both ends.
        for(int x=-21;x<=21;x++)for(int z=-2;z<=0;z++){
            set(x,6,z,GRATE);
            if(z!= -1 && Math.abs(x)>3&&Math.abs(x)<=18)set(x,7,z,IRON_BARS);
            if(Math.abs(x)>=19)for(int y=0;y<6;y++)set(x,y,z,POLISHED_ANDESITE);
        }
        for(int s:SIDES)for(int i=0;i<7;i++)for(int x=19;x<=21;x++)
            set(s*x,i,-9+i,SMOOTH_QUARTZ_STAIRS.defaultBlockState().setValue(StairBlock.FACING,builder.forward));
        v.ring(0,6,0,3,3);
        // A greatly enlarged wire array above the far lip leaves the bridge clear.
        for(int x=-2;x<=2;x++)for(int z=1;z<=3;z++)set(x,6,z,TRIM);
        detail("wirearray",0,7,2);
        for(int s:SIDES){
            for(int i=1;i<4;i++)set(s*i,7,-2,IRON_BARS);
            v.strut(3*s,6,1,s,7,2,IRON_BLOCK);
        }
        // The ring crosses the walking lane at x = ±3.
        for(int z=-2;z<=0;z++)for(int x=-3;x<=3;x++)
            set(x,6,z,x==0&&z==0?SEA_LANTERN:LIGHT_BLUE_STAINED_GLASS);
    }

    private void craftShop(){
        var v=frame();
        // Tall assembly mast behind the three independent qualification stations.
        for(int s:SIDES){
            for(int z:new int[]{-6,4,10})v.column(13*s,z,0,20,Vault.STEEL);
            for(int z=-6;z<=10;z++)set(13*s,20,z,IRON_BLOCK);
            for(int x=-13;x<=13;x++)set(x,21,4+s,x%6==0?SEA_LANTERN:YELLOW_CONCRETE);
            for(int y=0;y<=19;y++)set(5*s,y,8,y%5==4?TRIM:POLISHED_ANDESITE);
            for(int y:new int[]{4,10,16})v.strut(5*s,y,8,2*s,y,6,IRON_BLOCK);
            v.column(2*s,-2,3,5,Vault.AMBER);
            for(int x=-2;x<=2;x++)set(x,5,-2,TRIM);
        }
        for(int y=3;y<=4;y++)set(0,y,-2,END_ROD);
        for(int z=-3;z<=3;z++){
            set(8,0,z,DEEPSLATE_TILES);
            set(8,6,z,TRIM);
            if(Math.abs(z)==3)v.column(8,z,1,5,Vault.MAGNET);
        }
        v.strut(8,6,0,5,7,-1,ORANGE_CONCRETE);
        v.strut(5,7,-1,5,4,1,IRON_BLOCK);
        v.strut(5,4,1,6,3,1,POLISHED_DEEPSLATE);
        for(int z:new int[]{-4,4})v.bow(-7,0,z,4,11,false,false);
        for(int z:new int[]{-3,3}){
            v.strut(3,0,z,6,6,z,IRON_BLOCK);
            v.strut(10,0,z,8,6,z,TRIM);
        }
        for(int i=1;i<4;i++)v.ring(-7,9+i,0,3.8-.62*i,3.8-.62*i);
    }

    private void gallery(int r,int floor) {
        int outer=r+6;
        // Keep the first observation ring continuous in tall halls. Upper
        // galleries terminate at guarded bays so the cutaway stays visible.
        int bay=site.design==ITER?15:floor>5?9:6;
        SlabBlock rim=(SlabBlock)(site.design==ITER?POLISHED_ANDESITE_SLAB:SMOOTH_QUARTZ_SLAB);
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

}
