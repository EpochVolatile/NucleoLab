package com.nucleolab.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.field.Field;
import com.nucleolab.machine.Vault;
import com.nucleolab.machine.ArcSection;
import com.nucleolab.oncology.Station;
import com.nucleolab.physics.field.FieldPhysics;
import java.util.*;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.*;
import net.minecraft.world.Container;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import static com.nucleolab.field.Field.*;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;

public final class FieldSites {
    private final BlockPos base;
    private final Direction forward;
    public final Map<BlockPos,BlockState> blocks=new LinkedHashMap<>();
    private final Vault vault;
    public FieldSites(BlockPos base,Direction forward){
        this.base=base;this.forward=forward;
        vault=new Vault(forward,(x,y,z,state)->blocks.put(at(x,y,z),state));
    }
    public BlockPos at(int x,int y,int z){return base.relative(forward,z).relative(forward.getClockWise(),x).above(y);}
    private void put(int x,int y,int z,Block b){
        var s=b.defaultBlockState();
        if(b instanceof Station)s=s.setValue(Station.FACE,forward.getOpposite());
        blocks.put(at(x,y,z),s);
        if (com.nucleolab.oncology.StationTop.needed(s))
            blocks.put(at(x,y+1,z),com.nucleolab.NucleoLab.STATION_TOP.get().defaultBlockState());
    }
    private void deck(int x,int z,int r,Block trim){
        for(int i=-r;i<=r;i++)for(int k=-r;k<=r;k++){
            double d=hypot(i,k);
            if(d<=r+.45)put(i+x,0,z+k,d>r-.65?trim:d>r-1.4?POLISHED_ANDESITE:SMOOTH_QUARTZ);
        }
    }
    private void dome(int x,int z,int r,Vault.Finish finish){
        deck(x,z,r,finish.band());
        for(int i=-r;i<=r;i++)for(int k=-r;k<=r;k++){
            if(abs(hypot(i,k)-r)>.56 || abs(i)<2 && k<0)continue;
            for(int y=1;y<=4;y++)put(x+i,y,z+k,y==1?finish.band():y==4?finish.frame():finish.glass());
        }
        for(int i=0;i<12;i++){
            if(i==9)continue;
            double a=i*PI/6;
            vault.column(x+(int)round(r*cos(a)),z+(int)round(r*sin(a)),1,4,finish);
        }
        vault.lantern(x,4,z,r,r,r-1,1,12,0,finish);
        vault.ring(x,5,z,r+.18,r+.18);
        put(x,3+r,z,SEA_LANTERN);
        vault.bow(x,1,z-r,2.1,3.6,false,false);
    }
    private void encounter(String name){
        if(name.equals("oklo_ruins")){
            deck(0,8,5,POLISHED_DEEPSLATE);
            for(int x=-5;x<=5;x++)for(int z=-5;z<=5;z++){
                double r=hypot(x,z);
                if(r<4.6){
                    put(x,0,8+z,r<2?RED_SANDSTONE:r<3?BLACKSTONE:TUFF);
                    for(int h=1;h<=4;h++)put(x,h,8+z,AIR);
                }
                if(r>=4.6 && r<5.4 && z>=-3)
                    for(int h=1;h<=2+Math.floorMod(x+z,3);h++)put(x,h,8+z,h==2?RAW_COPPER_BLOCK:DEEPSLATE_TILES);
            }
            for(int z=7;z<=10;z++){
                put(-1,1,z,RAW_IRON_BLOCK);put(1,1,z,RED_SANDSTONE);
                put(0,1,z,OKLO.get());
            }
            for(int x:new int[]{-3,3}){put(x,1,8,FLUOR.get());put(x,2,8,AMETHYST_CLUSTER);}
            vault.bow(0,1,11,3,3,false,false);vault.ring(0,1,8,3.55,3.55);
            put(0,1,4,AIR);put(0,1,5,AIR);
            com.nucleolab.machine.ScaleReference.install(blocks,at(1,1,6),forward,"lens");
        }else{
            boolean muon=name.equals("muon_dome");
            if(muon)muonStation();else weatherStation();
            put(2,1,9,muon?com.nucleolab.centennial.CentennialContent.MUOGRAPHY_SCANNER_CONSOLE.get():
                com.nucleolab.climate.ClimateContent.Kind.OBSERVER.get());
        }
        put(-2,1,9,BARREL);
    }
    public void stock(LevelAccessor l,String name){
        if(!(l.getBlockEntity(at(-2,1,9)) instanceof Container box))return;
        if(name.equals("muon_dome")){box.setItem(0,Field.LOG.toStack());box.setItem(1,CASE.toStack());}
        else if(name.equals("field_dome")){
            box.setItem(0,NOTES.toStack());box.setItem(1,PROBE.toStack());box.setItem(2,BROKEN.toStack());
        }else if(name.equals("oklo_ruins")){box.setItem(0,CASE.toStack());box.setItem(1,DAMAGED.toStack());}
    }
    private void greenhouse(){
        dome(0,11,8,new Vault.Finish(QUARTZ_PILLAR,WAXED_OXIDIZED_CUT_COPPER,GLASS));
        for(int side:new int[]{-1,1})for(int x=2;x<=5;x++)for(int z=7;z<=15;z++){
            put(side*x,0,z,x==4?WATER:FARMLAND);
            if(x==4)continue;
            var crop=(side<0?(z<12?GRAIN:TUBER):(z<12?ROOT:TREE)).get();
            blocks.put(at(side*x,1,z),crop.getStateForAge(z%4==0?5:7));
        }
        com.nucleolab.machine.ScaleReference.install(blocks,at(-2,1,6),forward,"seedlings");
        put(0,1,13,BREED.get());put(0,1,14,SEA_LANTERN);
        for(int x:new int[]{-1,1})put(x,1,14,COMPOSTER);
    }
    private void fusion(){
        deck(0,21,18,BLUE_TERRACOTTA);
        for(int i=0;i<20;i++){
            double a=i*PI/10;
            int x=(int)round(10*cos(a)),z=21+(int)round(10*sin(a));
            for(int y=1;y<=10;y++)put(x,y,z,y%4==0?SEA_LANTERN:WAXED_CUT_COPPER);
            vault.strut(x,10,z,x*.55,14,21+(z-21)*.55,SMOOTH_QUARTZ);
            vault.strut(x,1,z,x*.55,1,21+(z-21)*.55,SMOOTH_QUARTZ);
        }
        for(int h=2;h<=10;h++)for(int x=-9;x<=9;x++)for(int z=-9;z<=9;z++){
            double d=hypot(x,z);
            if(abs(d-8)<.64)put(x,h,21+z,h==6?SEA_LANTERN:h==5||h==7?CYAN_STAINED_GLASS:POLISHED_DEEPSLATE);
            if(d<2.7)put(x,h,21+z,WAXED_CUT_COPPER);
        }
        for(int h:new int[]{2,5,7,10})vault.ring(0,h,21,9.4,9.4);
        vault.lantern(0,10,21,11,11,5,3,20,0,Vault.CLINIC);
        vault.ring(0,1,21,14,14);
        for(int z=4;z<=10;z++)for(int x=-1;x<=1;x++)put(x,1,z,AIR);
        put(0,1,8,DEMO.get());put(1,1,8,com.nucleolab.climate.ClimateContent.Kind.DAC.get());
        // Feed and return above the pedestrian route. Only the two original
        // adjacent machines transfer energy, the surrounding plant is a cutaway.
        for(int s:new int[]{-1,1}){
            for(int x=3;x<=7;x++)for(int z=6;z<=10;z++)
                put(x*s,0,z,s>0?CYAN_TERRACOTTA:POLISHED_ANDESITE);
            vault.column(s*7,8,1,4,s<0?Vault.AMBER:Vault.CLINIC);
            vault.strut(0,4,8,s*7,4,8,s<0?WAXED_CUT_COPPER:OXIDIZED_COPPER);
            vault.strut(0,4,9,s*7,4,9,IRON_BARS);
            vault.bow(5*s,4,8,2,1.64,true,false);
        }
        for(int x=-6;x<=-4;x++){
            put(x,1,8,POLISHED_DEEPSLATE);
            put(x,2,8,WAXED_CUT_COPPER);
            put(x,3,8,LIGHT_BLUE_STAINED_GLASS);
            put(x,1,7,IRON_BLOCK);
            put(x,2,7,x==-5?SEA_LANTERN:GRAY_CONCRETE);
        }
        com.nucleolab.machine.FieldMeshes.draw("contactbed",forward,
                (p,s)->blocks.put(at(5+p.getX(),1+p.getY(),8+p.getZ()),s));
    }
    private void muonStation(){
        deck(0,8,5,BLUE_TERRACOTTA);
        // Three separate horizontal tracker planes with staggered readout edges.
        for(int y:new int[]{2,4,6}){
            for(int x=-2;x<=2;x++)for(int z=10;z<=12;z++)
                put(x,y,z,abs(x)==2?WAXED_CUT_COPPER:z==10?CYAN_CONCRETE:TINTED_GLASS);
            put(y==4?-2:2,y,10,SEA_LANTERN);
        }
        for(int side:new int[]{-1,1}){
            for(int z:new int[]{8,11})vault.column(3*side,z,1,6,Vault.STEEL);
            for(int z=8;z<=11;z++)put(side*3,6,z,BLUE_CONCRETE);
            vault.strut(side*4,1,7,side*3,5,8,POLISHED_ANDESITE);
        }
        for(int z:new int[]{8,11})vault.bow(0,6,z,3,2,false,false);
        for(int z=8;z<=11;z++)put(0,8,z,SEA_LANTERN);
        vault.ring(0,1,7,3.4,2.8);
        for(int x=-1;x<=1;x++)for(int z=3;z<=5;z++)blocks.remove(at(x,1,z));
        put(0,1,10,POLISHED_DEEPSLATE);
        com.nucleolab.machine.ScaleReference.install(blocks,at(0,1,6),forward,"tracker");
    }
    private void mast(BlockPos pos,String kind,Direction face){
        blocks.put(pos,com.nucleolab.NucleoLab.ARC_SECTION.get().defaultBlockState()
                .setValue(ArcSection.FACE,face).setValue(ArcSection.PART,"mast_"+kind));
    }
    private void weatherStation(){
        deck(0,8,5,WAXED_OXIDIZED_CUT_COPPER);
        // Low windbreak, photovoltaic shade on one side, exposed sampler and mast on the other.
        for(int x=-4;x<=4;x++)for(int z=7;z<=13;z++){
            double d=hypot(x,z-8);
            if(d<4.5||d>5.4)continue;
            put(x,1,z,SMOOTH_QUARTZ);
            put(x,2,z,LIGHT_BLUE_STAINED_GLASS);
            put(x,3,z,WAXED_OXIDIZED_CUT_COPPER_SLAB);
        }
        for(int x:new int[]{-4,0})for(int z:new int[]{7,11})
            vault.column(x,z,1,3,Vault.IVORY);
        for(int x=-4;x<=0;x++)for(int z=6;z<=12;z++){
            put(x,4,z,x%4==0||z%3==0?WAXED_CUT_COPPER:BLUE_STAINED_GLASS);
            if(x%4!=0&&z%3!=0)put(x,5,z,DAYLIGHT_DETECTOR);
        }
        for(int h=1;h<=7;h++)mast(at(3,h,7),switch(h){
            case 1 -> "foot";
            case 6 -> "vane";
            case 7 -> "head";
            default -> h%2==0?"band":"post";
        },forward);
        for(var f:Direction.Plane.HORIZONTAL)mast(at(3,7,7).relative(f),"cup",f);
        put(-1,3,7,SEA_LANTERN);put(0,1,10,RELAY.get());
        put(2,1,11,CAULDRON);
        com.nucleolab.machine.ScaleReference.install(blocks,at(2,1,6),forward,"screen");
    }
    private ScalePlate fieldNote;
    private void mineLab(){
        deck(0,11,9,YELLOW_TERRACOTTA);
        // A raised stratigraphic section cannot dig into the ground under a player's build.
        for(int x=-8;x<=-4;x++)for(int y=1;y<=4;y++){
            var layer=y==4?MOSS_BLOCK:y==3?TERRACOTTA:y==2?TUFF:DEEPSLATE;
            put(x,y,5,x==-6?y==1?SEA_LANTERN:IRON_BLOCK:layer);
            put(x,y,6,layer);
        }
        for(int y=1;y<=4;y++)put(-6,y,4,y==1?YELLOW_CONCRETE:CHAIN);
        put(-6,5,4,POLISHED_DEEPSLATE);
        put(-6,5,5,WAXED_CUT_COPPER);
        put(-6,6,5,IRON_BARS);
        for(int x=-8;x<=-7;x++){
            for(int h=1;h<=3;h++){
                for(int y=1;y<h;y++)put(x,y,17-h,POLISHED_ANDESITE);
                blocks.put(at(x,h,17-h),SMOOTH_QUARTZ_STAIRS.defaultBlockState().setValue(StairBlock.FACING,forward.getOpposite()));
            }
            for(int z=9;z<=13;z++){
                put(x,3,z,WAXED_COPPER_GRATE);
                if(x==-8)put(x,4,z,IRON_BARS);
                if(z!=10&&z!=12)for(int y=1;y<=2;y++)put(x,y,z,POLISHED_ANDESITE);
            }
        }
        com.nucleolab.machine.FieldMeshes.draw("crank",forward,(p,s)->
                blocks.put(at(-7+p.getX(),4+p.getY(),12+p.getZ()),s));
        fieldNote=new ScalePlate(at(-3,1,4),"Well log","井下剖面","示意 · 无深标","Cutaway");
        // Open headframe with a hoist wheel and separate assay shed.
        for(int s:new int[]{-1,1})for(int z:new int[]{8,13}){
            vault.strut(-4+s*2,1,z,-4+s,9,11+(z==8?-1:1),YELLOW_CONCRETE);
            vault.strut(-4+s*2,4,z,-4-s,7,z==8?10:12,IRON_BARS);
        }
        for(int x=-6;x<=-2;x++)for(int z=9;z<=13;z++)
            put(x,9,z,x==-4?IRON_BARS:ORANGE_CONCRETE);
        vault.bow(-4,10,10,1.7,1.7,false,true);
        put(-4,10,10,IRON_BLOCK);
        for(int s:new int[]{-1,1}){
            put(-4+s,10,10,IRON_BARS);
            put(-4,10+s,10,IRON_BARS);
        }
        for(int h=3;h<10;h++)put(-4,h,10,CHAIN);
        for(int x:new int[]{0,6})for(int z:new int[]{7,15})vault.column(x,z,1,4,Vault.AMBER);
        for(int z=7;z<=15;z++)for(int x=0;x<=6;x++)
            put(x,5+(6-x)/3,z,z%4==3?YELLOW_CONCRETE:x%3==1?ORANGE_STAINED_GLASS:POLISHED_DEEPSLATE);
        for(int z=7;z<=15;z++)put(0,5,z,IRON_BLOCK);
        for(int x=0;x<=6;x++)for(int h=1;h<=4;h++)
            put(x,h,15,h==3?ORANGE_STAINED_GLASS:POLISHED_DEEPSLATE);
        for(int x=0;x<=6;x+=3)put(x,4,11,SEA_LANTERN);
        for(int x=-5;x<=5;x++)put(x,0,6,x%2==0?BLACK_CONCRETE:YELLOW_CONCRETE);
        put(-4,1,10,RIG.get());put(-1,1,10,INJECT.get());put(0,1,10,ISL.get());
        put(3,1,10,PGNA.get());put(5,1,10,TOWER.get());
        for(int i=0;i<4;i++){
            put(1+i,1,13,new Block[]{MONAZITE.get(),ZIRCON.get(),FLUOR.get(),BRINE.get()}[i]);
            put(1+i,2,13,TOWER.get());
        }
    }
    private void disposalGallery(){
        deck(0,11,9,GRANITE);
        for(int side:new int[]{-1,1}){
            for(int i=0;i<4;i++){
                int x=side*(4+i);
                for(int y=1;y<=4;y++){
                    Block layer=y==4?MOSS_BLOCK:y==3?TUFF:y==2?CALCITE:GRANITE;
                    put(x,y,6,i==1?y%2==0?CYAN_TERRACOTTA:SMOOTH_QUARTZ:layer);
                }
            }
            put(side*5,5,6,WAXED_CUT_COPPER);
            put(side*5,6,6,END_ROD);
            com.nucleolab.machine.FieldMeshes.draw("cablepost",forward,(p,s)->
                    blocks.put(at(side*5+p.getX(),1+p.getY(),5+p.getZ()),s));
        }
        fieldNote=new ScalePlate(at(3,1,4),"Depth model","纵深压缩","WIPP 示例","≈655 m");
        // Cutaway berm. Leave the front open so the clay bed and inspection wells are visible.
        for(int x=-8;x<=8;x++)for(int z=7;z<=16;z++){
            int rise=(int)round(6*sqrt(max(0,1.-x*x/72.)));
            int top=1+rise-(z==7||z==16?1:0);
            int lower=abs(x)>=6||z==16?1:max(4,top-1);
            for(int h=lower;h<=top;h++)
                put(x,h,z,h==top?MOSS_BLOCK:h>=5?TERRACOTTA:h==3?TUFF:h==2?RED_SANDSTONE:GRANITE);
        }
        for(int z:new int[]{7,10,14}){
            vault.bow(0,1,z,6,5,false,false);
            for(int s:new int[]{-1,1})put(5*s,3,z,SEA_LANTERN);
        }
        for(int x=-2;x<=2;x++)put(x,1,8,POLISHED_GRANITE_SLAB);

        for(int x=-3;x<=3;x++)for(int z=9;z<=13;z++){put(x,0,z,GRANITE);put(x,1,z,Field.CLAY.get());}
        for(int x=-2;x<=2;x+=2){put(x,2,11,REPO.get());put(x,2,12,WELL.get());}
        for(int s:new int[]{-1,1}){
            for(int z=7;z<=15;z++)for(int h=1;h<=3;h++)put(s*7,h,z,h==2&&z%3==0?SEA_LANTERN:GRANITE);
            put(s*4,1,11,RELAY.get());
        }
    }
    private void imagingLab(){
        deck(0,11,9,CYAN_CONCRETE);
        // Split the circular sample rotunda from the rectilinear shielded readout wing.
        for(int x=-8;x<=0;x++)for(int z=7;z<=15;z++){
            if(abs(hypot(x+4,z-11)-4)>.55||abs(x+4)<2&&z<10||x>=-1&&z<13)continue;
            for(int y=1;y<=4;y++)put(x,y,z,y==1?CYAN_CONCRETE:y==4?SMOOTH_QUARTZ:
                    x==-8||z==15?QUARTZ_PILLAR:LIGHT_BLUE_STAINED_GLASS);
        }
        vault.lantern(-4,4,11,4,4,3,1,8,0,Vault.CLINIC);
        vault.ring(-4,4,11,4.3,4.3);
        vault.bow(-4,1,7,2.35,3.4,false,false);
        for(int z=8;z<=15;z++)for(int x=0;x<=6;x++){
            put(x,4,z,z==8||x==6?CYAN_CONCRETE:x%3==0?SEA_LANTERN:SMOOTH_QUARTZ);
            if(z==15||x==6)for(int y=1;y<=3;y++)
                put(x,y,z,y==2?CYAN_STAINED_GLASS:SMOOTH_QUARTZ);
        }
        for(int x=0;x<=6;x++)put(x,5,9,SMOOTH_QUARTZ_SLAB);
        vault.column(0,8,1,3,Vault.CLINIC);
        vault.bow(3,1,8,3,3,false,false);
        for(int x:new int[]{-4,-2})put(x,1,12,HYDRO.get());
        for(int x=1;x<=5;x++)for(int y=1;y<=3;y++)put(x,y,13,y==2?com.nucleolab.radiation.RadiationContent.LEAD_GLASS.get():SMOOTH_QUARTZ);
        put(3,1,11,RADIO.get());put(1,1,11,RELAY.get());put(5,1,11,NANO.get());
        // Keep the approach to all five stations clear. The light trap has two offset openings.
        for(int d=9;d<=13;d++)for(int j=1;j<=3;j++){
            if(d!=10)blocks.putIfAbsent(at(-6,j,d),(j==2?TINTED_GLASS:BLACK_CONCRETE).defaultBlockState());
            if(d>=12)blocks.putIfAbsent(at(-1,j,d),(j==2?RED_STAINED_GLASS:POLISHED_DEEPSLATE).defaultBlockState());
        }
        for(int x=-6;x<=-2;x++)for(int d=10;d<=13;d++)
            blocks.putIfAbsent(at(x,4,d),(x==-4?RED_TERRACOTTA:BLACK_CONCRETE).defaultBlockState());
        for(int x=1;x<=5;x++)blocks.putIfAbsent(at(x,3,12),(x%2==0?SEA_LANTERN:CYAN_CONCRETE).defaultBlockState());
        com.nucleolab.machine.FieldMeshes.draw("vialrack",forward,(p,s)->blocks.putIfAbsent(at(-3+p.getX(),1+p.getY(),14+p.getZ()),s));
    }
    // Racetrack interpretation of the 454.5 m booster. The 177 m straights flank
    // the injector, with a flyover at the storage-ring crossing to keep its dipoles clear.
    private void booster(int crossing){
        for(int z=-266;z<=-43;z++)for(int x=-21;x<=21;x++){
            int end=z-Math.clamp(z,-243,-66);
            double d=hypot(x,end)-16;
            if(abs(d)>4.5)continue;
            boolean inside=abs(z-crossing)<11;
            if(inside){
                if(abs(d)<.7)put(x,5,z,WAXED_CUT_COPPER);
                continue;
            }
            put(x,0,z,abs(d)>3.6?CYAN_TERRACOTTA:POLISHED_ANDESITE);
            if(abs(d)<.62 && abs(x)>2){
                put(x,1,z,IRON_BLOCK);
                put(x,2,z,(x+z)%6==0?MAGNET.get():WAXED_CUT_COPPER);
            }
            if(abs(d)>3.4 && abs(x)>2)for(int y=1;y<5;y++)put(x,y,z,y==1?WHITE_CONCRETE:
                    (x+z)%9==0?QUARTZ_PILLAR:LIGHT_BLUE_STAINED_GLASS);
            int roof=abs(d)<2.7?6:5;
            put(x,roof,z,abs(d)<1.4?LIGHT_BLUE_STAINED_GLASS:SMOOTH_QUARTZ);
        }
        // Sawtooth skylights distinguish the straight injector from the circular storage hall.
        for(int z=-145;z<=-90;z++){
            int phase=Math.floorMod(z+145,8);
            int h=5+phase/2;
            for(int x=-6;x<=6;x++){
                put(x,h,z,abs(x)==6||phase==0?BLUE_CONCRETE:phase==7?SEA_LANTERN:SMOOTH_QUARTZ);
                if(phase==0&&z!=-145)for(int y=6;y<=8;y++)
                    put(x,y,z,x%3==0?IRON_BLOCK:CYAN_STAINED_GLASS);
                if(abs(x)==6)for(int y=5;y<h;y++)put(x,y,z,phase%4==0?IRON_BLOCK:LIGHT_BLUE_STAINED_GLASS);
            }
        }
        for(int z=-145;z<=-90;z+=8)vault.bow(0,2,z,6,3,false,false);
        for(int z=-145;z<=-90;z++)for(int x=-6;x<=6;x++){
            put(x,0,z,SMOOTH_STONE);
            if(abs(x)==6)for(int y=1;y<5;y++)put(x,y,z,y==1?CYAN_TERRACOTTA:z%7==0?SEA_LANTERN:LIGHT_BLUE_STAINED_GLASS);
        }
        station(-3,-93,1);station(3,-93,0);
        for(int side:new int[]{-1,1})com.nucleolab.machine.FieldMeshes.draw(side<0?"scan3":"scan4",forward,
                (p,s)->blocks.putIfAbsent(at(5*side,1+p.getY(),-93),s));
        put(-3,1,-96,CDI.get());put(3,1,-96,NANO.get());
        for(int side:new int[]{-1,1})for(int z=-147;z<=-87;z+=10)
            put(side*4,1,z,MAGNET.get());
    }
    // Tangents start just outboard of the dipoles. Bearings are chosen for the game plot.
    private void beamlines(int radius,int z0){
        int[] bearings={0,25,47,77,103,129,154,180,206,231,257,294,315,337};
        for(int n=0;n<bearings.length;n++){
            double a=toRadians(bearings[n]);
            int end=n==0||n==7?256:n==2?299:239;
            int x=(int)round(end*cos(a)),z=z0+(int)round(end*sin(a));
            double start=a-acos((radius+2.)/end);
            double x0=(radius+2)*cos(start),zz=z0+(radius+2)*sin(start);
            int steps=(int)ceil(hypot(x-x0,z-zz));
            // Connected conduit, service pavement and raised optical benches.
            int lastX=(int)round(x0),lastZ=(int)round(zz);
            for(int j=0;j<=steps-3;j++){
                double t=(double)j/steps;
                int u=(int)round(x0+t*(x-x0)),v=(int)round(zz+t*(z-zz));
                if(u!=lastX&&v!=lastZ)put(u,2,lastZ,WAXED_CUT_COPPER);
                for(int k=-2;k<=2;k++){
                    int dx=abs(x-x0)>abs(z-zz)?0:k,dz=dx==0?k:0;
                    blocks.putIfAbsent(at(u+dx,0,v+dz),(abs(k)==2?CYAN_TERRACOTTA:SMOOTH_STONE).defaultBlockState());
                }
                if(j%5==0)blocks.put(at(u,1,v),com.nucleolab.machine.BeamSections.cell("xe_spindle",forward));
                put(u,2,v,j%17==0?SEA_LANTERN:j%5==0?POLISHED_DEEPSLATE:WAXED_CUT_COPPER);
                lastX=u;lastZ=v;
            }
            if(n==0)nanoHall(x,z);
            else if(n==7)diffractionHall(x,z);
            else sampleHutch(x,z,n);
            // Leave the front of both live machines open for interaction.
            com.nucleolab.machine.FieldMeshes.draw("heps"+n,forward,(p,s)->
                    blocks.put(at(x+p.getX(),1+p.getY(),z+2+p.getZ()),s));
            put(x,1,z,n%2==0?NANO.get():CDI.get());
            put(x+2,1,z,RELAY.get());
        }
    }

    private void station(int x,int z,int type){
        com.nucleolab.machine.FieldMeshes.draw("station"+type,forward,(p,s)->
                blocks.put(at(x+p.getX(),1+p.getY(),z+p.getZ()),s));
    }
    private void nanoHall(int x,int z){
        // Octagonal clean enclosure with a raised glazed lantern and separate control bay.
        deck(x,z,8,CYAN_CONCRETE);
        for(int u=-7;u<=7;u++)for(int v=-7;v<=7;v++){
            int edge=max(abs(u),abs(v));
            if(edge>6||abs(u)+abs(v)>9)continue;
            if((edge==6||abs(u)+abs(v)==9)&&!(abs(u)<=1&&v<0)&&!(u<0&&v<0))
                for(int h=1;h<=4;h++)put(x+u,h,z+v,h==1?CYAN_CONCRETE:h==4?SMOOTH_QUARTZ:
                        (u+v)%3==0?QUARTZ_PILLAR:LIGHT_BLUE_STAINED_GLASS);
            if(hypot(u,v)>4.6)put(x+u,5,z+v,SMOOTH_QUARTZ);
        }
        vault.lantern(x,5,z,5,5,3,1,12,0,Vault.CLINIC);
        vault.ring(x,5,z,5.3,5.3);
        vault.bow(x,1,z-6,2.2,3.5,false,false);
        for(int u=-3;u<=3;u++){
            put(x+u,1,z+3,SMOOTH_QUARTZ);
            put(x+u,2,z+3,u%3==0?SEA_LANTERN:CYAN_STAINED_GLASS);
            put(x+u,3,z+3,LIGHT_BLUE_STAINED_GLASS);
        }
        put(x-2,1,z,SMOOTH_QUARTZ);
        put(x-2,2,z,END_ROD);
        put(x-1,2,z,AMETHYST_BLOCK);
    }
    private void diffractionHall(int x,int z){
        // Long flight gallery, roof ribs and an accessible detector carriage.
        for(int u=-6;u<=6;u++)for(int v=-10;v<=10;v++){
            put(x+u,0,z+v,abs(u)==6?POLISHED_DEEPSLATE:abs(u)==2?YELLOW_CONCRETE:SMOOTH_STONE);
            if(abs(u)==6&&!(u<0&&v>=0&&v<=4))for(int y=1;y<=4;y++)
                put(x+u,y,z+v,y==1?POLISHED_DEEPSLATE:v%5==0?WAXED_CUT_COPPER:ORANGE_STAINED_GLASS);
        }
        vault.barrel(x,4,z-10,6,4,20,5,false,Vault.AMBER);
        for(int u:new int[]{-4,4})vault.column(x+u,z-9,1,6,Vault.AMBER);
        for(int v=3;v<=8;v++){
            put(x-1,1,z+v,IRON_BLOCK);put(x+1,1,z+v,IRON_BLOCK);
        }
        for(int u=-2;u<=2;u++)for(int h=1;h<=5;h++)
            put(x+u,h,z+7,abs(u)==2||h==1||h==5?POLISHED_DEEPSLATE:u==0&&h==3?SEA_LANTERN:CYAN_CONCRETE);
    }
    private void sampleHutch(int x,int z,int n){
        var finish=switch(n%3){case 0->Vault.MAGNET;case 1->Vault.IVORY;default->Vault.STEEL;};
        deck(x,z,5,finish.band());
        for(int side:new int[]{-1,1}){
            for(int v:new int[]{-3,3})vault.column(x+side*3,z+v,1,4,finish);
            for(int u=-3;u<=3;u++)put(x+u,4,z+side*3,finish.frame());
        }
        if(n==1||n==5||n==10||n==12) {
            vault.lantern(x,4,z,4,4,n==5?4:3,1,8,0,finish);
            vault.ring(x,4,z,4,4);
        }else{
            vault.barrel(x,4,z-3,3,n==2||n==4||n==8?3:2,6,n==3||n==13?2:3,false,finish);
        }
        for(int u=-2;u<=2;u++)put(x+u,1,z+3,u==0?SEA_LANTERN:finish.band());
        if(n==2)vault.bow(x,1,z-4,3,4,false,false);
    }

    private List<Runnable> hepsSections(){
        int r=(int)round(FieldPhysics.HEPS.radius()),z0=54;
        List<Runnable> work=new ArrayList<>();
        for(int x=-r-11;x<=r+11;x++){
            int column=x;
            work.add(()->hepsColumn(column,r,z0));
        }
        work.add(()->hepsRoof(r,z0));
        work.add(()->hepsInjector(r,z0));
        work.add(()->beamlines(r,z0));
        work.add(()->hepsBooster(r,z0));
        return work;
    }
    private void hepsColumn(int x,int r,int z0){
        for(int z=-r-11;z<=r+11;z++){
            double d=hypot(x,z)-r;
            if(abs(d)>10.45)continue;
            double phi=atan2(z,x);
            boolean rib=abs(IEEEremainder(phi,PI/48))*r<.72;
            int h=7+(int)round(4*sqrt(max(0,1-d*d/110)));
            int k=z0+z;
            put(x,0,k,abs(d)>9?POLISHED_ANDESITE:abs(d+5)<.55?YELLOW_TERRACOTTA:SMOOTH_STONE);
            if(abs(d)<.65){put(x,1,k,POLISHED_DEEPSLATE);put(x,2,k,WAXED_CUT_COPPER);}
            if(abs(d)>9.3 && min(abs(x),abs(z))>4 && !(z<0 && abs(abs(x)-16)<4)){
                for(int y=1;y<=h;y++)put(x,y,k,y==1||y==6?CYAN_TERRACOTTA:rib?QUARTZ_PILLAR:
                    y==5?SEA_LANTERN:y>=7?WHITE_CONCRETE:LIGHT_BLUE_STAINED_GLASS);
            }
            boolean skylight=abs(d)<2.8||abs(d+6)<1.2;
            put(x,h,k,rib?IRON_BLOCK:skylight?LIGHT_BLUE_STAINED_GLASS:SMOOTH_QUARTZ);
            if(d>10 && d<10.45 && rib)put(x,6,k,SEA_LANTERN);
            if(rib)put(x,h-1,k,SEA_LANTERN);
        }
    }
    private void hepsRoof(int r,int z0){
        for(int s:new int[]{-1,1}){
            vault.ring(0,8,z0,r+s*10.6,r+s*10.6);
            vault.ring(0,12,z0,r+s*3.4,r+s*3.4);
        }
        for(int n=0;n<48;n++)for(int b=0;b<7;b++){
            double a=2*PI*(n+(b+1)/8.)/48;
            int x=(int)round(r*cos(a)),z=(int)round(r*sin(a));
            var tangent=abs(cos(a))>abs(sin(a))?forward:forward.getClockWise();
            blocks.put(at(x,2,z0+z),MAGNET.get().defaultBlockState().setValue(Station.FACE,tangent));
        }
    }
    private void hepsInjector(int r,int z0){
        // Injector gallery, with an enclosed linac and a shielded booster return.
        for(int z=-r-105;z<=-r+9;z++)for(int x=-8;x<=8;x++){
            int k=z0+z;
            put(x,0,k,abs(x)==7?WAXED_CUT_COPPER:SMOOTH_STONE);
            if(abs(x)==8)for(int h=1;h<=5;h++)put(x,h,k,h==1||z%9==0?SMOOTH_QUARTZ:LIGHT_BLUE_STAINED_GLASS);
            if(abs(x)==3 && z< -r-1){put(x,1,k,IRON_BLOCK);put(x,2,k,z%4==0?MAGNET.get():WAXED_CUT_COPPER);}
        }
        vault.barrel(0,5,z0-r-105,8,3,95,9,false,Vault.IVORY);
    }
    private void hepsBooster(int r,int z0){
        booster(z0-r);
        for(int z=z0-r+9;z<=0;z++)for(int x=-2;x<=2;x++)
            if(z< -1)put(x,0,z,abs(x)==2?CYAN_TERRACOTTA:SMOOTH_STONE);
    }
    private BeamGallery gallery;
    public void draw(String name){
        switch(name){
            case "heps_ring"->hepsSections().forEach(Runnable::run);
            case "flash","hiaf","lhaaso"->{
                gallery=new BeamGallery(this,forward);
                gallery.draw(name);
            }
            case "demo_grid"->fusion();
            case "breeding_dome"->greenhouse();
            case "mine_lab"->mineLab();
            case "repository"->disposalGallery();
            case "imaging_lab"->imagingLab();
            default->encounter(name);
        }
        if(Set.of("mine_lab","imaging_lab","repository","field_dome","muon_dome").contains(name)) {
            if(fieldNote!=null)blocks.put(fieldNote.pos(),DARK_OAK_SIGN.defaultBlockState().setValue(
                    net.minecraft.world.level.block.StandingSignBlock.ROTATION,
                    net.minecraft.world.level.block.state.properties.RotationSegment.convertToSegment(forward.getOpposite())));
            int front=name.endsWith("_dome")?3:2;
            for(int x=-1;x<=1;x++)blocks.put(at(x,0,front),POLISHED_ANDESITE_STAIRS.defaultBlockState()
                    .setValue(StairBlock.FACING,forward));
        }
    }
    private BlockPos occupant(net.minecraft.server.level.ServerLevel l,String name){
        for(var entity:l.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,
                new net.minecraft.world.phys.AABB(base).inflate(name.equals("heps_ring")?365:gallery!=null?165:45),e->!e.isSpectator())){
            var box=entity.getBoundingBox();
            for(var p:BlockPos.betweenClosed(BlockPos.containing(box.minX,box.minY,box.minZ),BlockPos.containing(box.maxX,box.maxY,box.maxZ))){
                if(!blocks.containsKey(p))continue;
                return p.immutable();
            }
        }
        return null;
    }
    public static int place(CommandSourceStack source,String name,boolean size)throws CommandSyntaxException{
        var player=source.getPlayerOrException();var l=player.serverLevel();
        var site=new FieldSites(player.blockPosition(),player.getDirection());
        if(!size && name.equals("heps_ring") && PlannedPlacement.drawInStages(site.blocks,site.hepsSections(),
                (int)FieldPhysics.HEPS.radius()*32,()->site.occupant(l,name))){
            return PlannedPlacement.finish(()->{source.sendSuccess(()->msg("built",name),true);return 1;});
        }
        site.draw(name);
        if(size){
            var x=new IntSummaryStatistics();var z=new IntSummaryStatistics();int h=0;
            for(var p:site.blocks.keySet()){
                var delta=p.subtract(site.base);
                x.accept(delta.getX()*site.forward.getClockWise().getStepX()+delta.getZ()*site.forward.getClockWise().getStepZ());
                z.accept(delta.getX()*site.forward.getStepX()+delta.getZ()*site.forward.getStepZ());h=max(h,delta.getY());
            }
            var message=msg("size",name,x.getMin(),x.getMax(),h,z.getMin(),z.getMax());
            source.sendSuccess(()->message,false);return 1;
        }
        for(var p:site.blocks.keySet())if(!l.isLoaded(p)||!l.mayInteract(player,p)){
            source.sendFailure(net.minecraft.network.chat.Component.translatable("command.nucleolab.blocked",p.getX(),p.getY(),p.getZ()));
            return 0;
        }
        var conflict=site.occupant(l,name);
        if(conflict!=null){
            source.sendFailure(net.minecraft.network.chat.Component.translatable("command.nucleolab.blocked",
                    conflict.getX(),conflict.getY(),conflict.getZ()));
            return 0;
        }
        if(!PlannedPlacement.place(source,l,site.blocks))return 0;
        return PlannedPlacement.finish(() -> {
            if(site.fieldNote!=null)site.fieldNote.write(l);
            if(site.gallery!=null)site.gallery.stock(l);
            if(name.endsWith("_dome")&&!name.equals("breeding_dome")||name.equals("oklo_ruins"))site.stock(l,name);
            source.sendSuccess(()->msg("built",name),true);return 1;
        });
    }
}
