package com.nucleolab.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.field.Field;
import com.nucleolab.machine.Vault;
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
        }else{
            boolean muon=name.equals("muon_dome");
            dome(0,8,5,muon?Vault.STEEL:Vault.IVORY);
            put(2,1,9,muon?com.nucleolab.centennial.CentennialContent.MUOGRAPHY_SCANNER_CONSOLE.get():
                com.nucleolab.climate.ClimateContent.Kind.OBSERVER.get());
            put(0,1,10,muon?MAGNET.get():RELAY.get());
            if(muon){
                for(int i=-1;i<=1;i+=2)for(int y=1;y<=3;y++)put(i,y,10,y==2?SEA_LANTERN:BLUE_TERRACOTTA);
                put(0,3,10,DAYLIGHT_DETECTOR);
            }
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
    }
    private void lab(String name){
        boolean mine=name.equals("mine_lab"),vaultRoom=name.equals("repository");
        deck(0,11,9,vaultRoom?GRANITE:CYAN_TERRACOTTA);
        var finish=mine?Vault.AMBER:vaultRoom?Vault.IVORY:Vault.CLINIC;
        vault.barrel(0,3,6,7,4,10,4,false,finish);
        for(int s:new int[]{-1,1})for(int z=6;z<=16;z++){
            if(z%5==1)vault.column(7*s,z,1,3,finish);
            else for(int h=1;h<=3;h++)put(7*s,h,z,h==1?finish.frame():finish.glass());
        }
        for(int x=-6;x<=6;x++)for(int y=1;y<=3;y++)put(x,y,16,y==2?SEA_LANTERN:vaultRoom?GRANITE:QUARTZ_BRICKS);
        for(int x=-6;x<=6;x++)for(int y=4;y<=6;y++){
            if(hypot((double)x/7,(double)(y-3)/4)>.94)continue;
            put(x,y,16,vaultRoom?POLISHED_GRANITE:LIGHT_BLUE_STAINED_GLASS);
        }
        if(mine){
            put(-4,1,10,RIG.get());put(-1,1,10,INJECT.get());put(0,1,10,ISL.get());
            put(3,1,10,PGNA.get());put(5,1,10,TOWER.get());
            for(int i=0;i<4;i++){
                put(1+i,1,13,new Block[]{MONAZITE.get(),ZIRCON.get(),FLUOR.get(),BRINE.get()}[i]);
                put(1+i,2,13,TOWER.get());
            }
        }else if(vaultRoom){
            for(int x=-3;x<=3;x++)for(int z=9;z<=13;z++){put(x,0,z,GRANITE);put(x,1,z,Field.CLAY.get());}
            for(int x=-2;x<=2;x+=2){put(x,2,11,REPO.get());put(x,2,12,WELL.get());}
            for(int s:new int[]{-1,1}){
                for(int z=7;z<=15;z++)for(int h=1;h<=3;h++)put(s*7,h,z,h==2&&z%3==0?SEA_LANTERN:GRANITE);
                put(s*4,1,11,RELAY.get());
            }
        }else{
            for(int x:new int[]{-4,-2})put(x,1,12,HYDRO.get());
            for(int x=1;x<=5;x++)for(int y=1;y<=3;y++)put(x,y,13,y==2?com.nucleolab.radiation.RadiationContent.LEAD_GLASS.get():SMOOTH_QUARTZ);
            put(3,1,11,RADIO.get());put(1,1,11,RELAY.get());put(5,1,11,NANO.get());
        }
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
        vault.barrel(0,4,-145,6,3,55,7,false,Vault.CLINIC);
        for(int z=-145;z<=-90;z++)for(int x=-6;x<=6;x++){
            put(x,0,z,SMOOTH_STONE);
            if(abs(x)==6)for(int y=1;y<5;y++)put(x,y,z,y==1?CYAN_TERRACOTTA:z%7==0?SEA_LANTERN:LIGHT_BLUE_STAINED_GLASS);
        }
        put(-3,1,-96,CDI.get());put(3,1,-96,NANO.get());
        for(int side:new int[]{-1,1})for(int z=-147;z<=-87;z+=10)
            put(side*4,1,z,MAGNET.get());
    }
    private void heps(){
        int r=(int)round(FieldPhysics.HEPS.radius());
        int z0=54;
        for(int x=-r-11;x<=r+11;x++)for(int z=-r-11;z<=r+11;z++){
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
        // Injector gallery, with an enclosed linac and a shielded booster return.
        for(int z=-r-105;z<=-r+9;z++)for(int x=-8;x<=8;x++){
            int k=z0+z;
            put(x,0,k,abs(x)==7?WAXED_CUT_COPPER:SMOOTH_STONE);
            if(abs(x)==8)for(int h=1;h<=5;h++)put(x,h,k,h==1||z%9==0?SMOOTH_QUARTZ:LIGHT_BLUE_STAINED_GLASS);
            if(abs(x)==3 && z< -r-1){put(x,1,k,IRON_BLOCK);put(x,2,k,z%4==0?MAGNET.get():WAXED_CUT_COPPER);}
        }
        vault.barrel(0,5,z0-r-105,8,3,95,9,false,Vault.IVORY);
        for(int s:new int[]{-1,1}){
            for(int i=0;i<40;i++)for(int dz=-4;dz<=4;dz++){
                int x=s*(r+i);
                put(x,0,z0+dz,dz==-3?CYAN_CONCRETE:SMOOTH_QUARTZ);
                if(dz==0 && i>1 && i<32){put(x,1,z0,IRON_BLOCK);put(x,2,z0,i%5==0?MAGNET.get():WAXED_CUT_COPPER);}
            }
            vault.barrel(s<0?-r-32:r+11,4,z0,4,3,21,6,true,Vault.CLINIC);
            int x=s*(r+39);
            dome(x,z0,7,Vault.CLINIC);
            for(int k=-1;k<=1;k++)for(int y=1;y<=3;y++)put(x-7*s,y,z0+k,AIR);
            put(x,1,z0,s==1?NANO.get():CDI.get());put(x+2,1,z0,RELAY.get());
        }
        booster(z0-r);
        for(int z=z0-r+9;z<=0;z++)for(int x=-2;x<=2;x++)
            if(z< -1)put(x,0,z,abs(x)==2?CYAN_TERRACOTTA:SMOOTH_STONE);
    }
    public void draw(String name){
        switch(name){
            case "heps_ring"->heps();
            case "demo_grid"->fusion();
            case "breeding_dome"->greenhouse();
            case "mine_lab","repository","imaging_lab"->lab(name);
            default->encounter(name);
        }
    }
    public static int place(CommandSourceStack source,String name,boolean size)throws CommandSyntaxException{
        var player=source.getPlayerOrException();var l=player.serverLevel();
        var site=new FieldSites(player.blockPosition(),player.getDirection());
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
        for(var entity:l.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,
                new net.minecraft.world.phys.AABB(site.base).inflate(name.equals("heps_ring")?290:45),e->!e.isSpectator())){
            var box=entity.getBoundingBox();
            for(var p:BlockPos.betweenClosed(BlockPos.containing(box.minX,box.minY,box.minZ),BlockPos.containing(box.maxX,box.maxY,box.maxZ))){
                if(!site.blocks.containsKey(p))continue;
                source.sendFailure(net.minecraft.network.chat.Component.translatable("command.nucleolab.blocked",p.getX(),p.getY(),p.getZ()));
                return 0;
            }
        }
        if(!PlannedPlacement.place(source,l,site.blocks))return 0;
        if(name.endsWith("_dome")&&!name.equals("breeding_dome")||name.equals("oklo_ruins"))site.stock(l,name);
        source.sendSuccess(()->msg("built",name),true);return 1;
    }
}
