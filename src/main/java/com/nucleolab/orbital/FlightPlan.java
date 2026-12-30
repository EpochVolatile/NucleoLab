package com.nucleolab.orbital;

import com.nucleolab.facility.SitePlan;
import com.nucleolab.physics.orbital.HeatLoop;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import static net.minecraft.world.level.block.Blocks.*;
import static com.nucleolab.orbital.Orbit.*;
import static java.lang.Math.*;

/** Running deck at y=1. The keel points from the open ferry berth towards
 * the shielded power pod. The rotating service carriage runs above the fixed
 * inspection walk. No moving collision geometry or server-side forced chunks. */
public final class FlightPlan extends SitePlan {
    public static final int HUB_Z=28, ENGINE_Z=62, DECK=1, BRIDGE_Z=HUB_Z-2, RING=20, Y_LIMIT=180;
    private static final Block TILE=SMOOTH_QUARTZ, STEEL=POLISHED_ANDESITE, GLOW=SEA_LANTERN,
            BAND=WAXED_CUT_COPPER, NIGHT=POLISHED_DEEPSLATE, INK=GRAY_CONCRETE, TRIM=LIGHT_GRAY_CONCRETE,
            SEAL=BLUE_TERRACOTTA, PANE=LIGHT_BLUE_STAINED_GLASS, GLASS_SKY=CYAN_STAINED_GLASS;
    private static final Map<Direction,FlightPlan> SHIPS=new java.util.concurrent.ConcurrentHashMap<>();
    private final List<BlockPos> radiators=new ArrayList<>(HeatLoop.PANELS);
    public static FlightPlan of(Direction d){return SHIPS.computeIfAbsent(d,FlightPlan::new);}
    public static void draw(Direction d,Map<BlockPos,BlockState> out){of(d).copy(BlockPos.ZERO,out);}
    /** The dragon fight can place an exit fountain on the highest block at X=Z=0.
     * This advisory uses the oriented footprint and never creates or requests a chunk. */
    public boolean portalRisk(BlockPos origin){
        long cross=-(long)origin.getX()*right.getStepX()-(long)origin.getZ()*right.getStepZ();
        long along=-(long)origin.getX()*forward.getStepX()-(long)origin.getZ()*forward.getStepZ();
        return abs(cross)<=42 && along>=-4 && along<=ENGINE_Z+14;
    }
    public void advise(net.minecraft.world.entity.player.Player p,BlockPos origin){
        var dim=p.level().dimension();
        if(dim==net.minecraft.world.level.Level.END && portalRisk(origin)){
            p.displayClientMessage(text("fountain"),false);
        }else if(dim!=net.minecraft.world.level.Level.END && altitude.getAsBoolean() && !p.isCreative()
                && (dim!=net.minecraft.world.level.Level.OVERWORLD || origin.getY()+desk().getY()<Y_LIMIT)){
            p.displayClientMessage(text("elevation",origin.getY()+desk().getY()),false);
        }
    }
    public BlockPos desk(){return at(0,DECK+1,BRIDGE_Z);}
    public BlockPos local(int x,int y,int z){return at(x,y,z).subtract(desk());}
    public BlockPos coupler(boolean port){return local(port?4:-4,2,4);}
    public BlockPos pad(){return local(0,2,4);}
    public int repairFace(BlockPos origin,Fault fault){
        if(fault==null || fault.asleep())return 0;
        var s=specification(desk().offset(fault.pos().subtract(origin)));
        var key=net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
        return s!=null && s.hasProperty(key)?s.getValue(key).get2DDataValue()+1:0;
    }
    public BlockPos leaf(int i){return radiators.get(i);}
    public boolean inWing(BlockPos relative){
        return abs(relative.getX()*right.getStepX()+relative.getZ()*right.getStepZ())>=6 &&
                relative.getX()*forward.getStepX()+relative.getZ()*forward.getStepZ()>=ENGINE_Z-BRIDGE_Z-5;
    }
    /** For emergency telemetry after a trip. Never read an absent chunk. */
    public int exposed(net.minecraft.server.level.ServerLevel l,BlockPos root){
        int sides=0;
        for(var offset:radiators){
            var p=root.offset(offset);
            if(!l.isLoaded(p) || !l.getBlockState(p).is(PANEL.get()))continue;
            if(l.getBlockState(p.above()).isAir())sides++;
            if(l.getBlockState(p.below()).isAir())sides++;
        }
        return sides;
    }
    private FlightPlan(Direction d){
        super(d);
        for(int z=0;z<=ENGINE_Z-4;z++)for(int x=-RING-4;x<=RING+4;x++)if(roof(x,z)>0)shell(x,z);
        ring();
        berth();
        hub();
        reactor();
        downlink();
        for(int side:new int[]{-1,1})wing(side);
        finish(desk());
    }

    // Union of the drum, torus, four pressurised spokes and forward vestibule.
    // Build walls only on the outside of the union, never across a junction.
    private static int roof(int x,int z){
        int a=abs(x),v=abs(z-HUB_Z);
        double r=hypot(a,v),u=abs(r-RING);
        int top=0;
        if(r<=7.6)top=5+(int)floor(6.6*sqrt(max(0,1-r*r/(7.65*7.65))));
        if(u<=3.42)top=max(top,u<1.7?7:u<2.75?6:5);
        if(v<=2 && a<=RING)top=max(top,v<2?6:5);
        if(a<=2 && z>=11 && z<=ENGINE_Z-4)top=max(top,a<2?6:5);
        if(a<=3 && z>=6 && z<=11)top=max(top,a<3?6:5);
        if(a<=4 && z>=0 && z<=7)top=max(top,a<3?7:a==3?6:5);
        return top;
    }
    private void shell(int x,int z){
        int a=abs(x),v=abs(z-HUB_Z),low=min(min(roof(x-1,z),roof(x+1,z)),min(roof(x,z+1),roof(x,z-1)));
        double r=hypot(a,v),u=abs(r-RING);
        boolean arch=a==0 || v==0 || a==v, rib=arch || abs(2*a-v)==0 || abs(2*v-a)==0;
        boolean turret=r<7.65,ring=u<=3.42;
        boolean dock=z<8, tunnel=!ring&&!turret&&!dock;
        int top=roof(x,z);
        boolean rim=low==0;
        if(rim||tunnel || dock||turret || ring && (u<.55 || rib))
            put(x,0,z,rim?INK:arch?TRIM:u<.55?TILE:NIGHT);
        Block floor=rim?TRIM:ring?u<.57?INK:u<1.45?TILE:u<2?SEAL:STEEL:
                turret?r<2.4?NIGHT:r<3?SEAL:r<5?TILE:r<5.6?BAND:STEEL:STEEL;
        if(arch && ((a+v)%4)==0 || ring && rib && u<1.6 || turret && a==v && v==3)floor=GLOW;
        if(dock)floor=a==2?z%3==0?GLOW:BAND:a==3?INK:a==0?SEAL:STEEL;
        if(tunnel && (a==0 || v==0))floor=(z+a)%4==0?GLOW:SEAL;
        if(ring && u<.57 && !dock || a==0 && z>=8 && z<=ENGINE_Z-6 || v==0 && a<=RING)
            fit(x,DECK,z,floor);
        else put(x,DECK,z,floor);
        if(!(z==0 && a<=3)){
            for(int y=max(2,low+1);y<top;y++){
                Block wall;
                if(turret && y>=5)wall=arch?TILE:PANE;
                else if(y==2)wall=rib?BAND:TILE;
                else if(rib&&!tunnel || dock && z%3==0)wall=y==4 && (dock || arch)?GLOW:TILE;
                else wall=y==3 || y==4 ? PANE:INK;
                put(x,y,z,wall);
            }
        }
        Block cap;
        if(turret)cap=r<1.05?PANE:r<1.56?GLASS_SKY:arch?TILE:r>6.95?TRIM:PANE;
        else if(dock)cap=z%3==0?a>=3?BAND:TILE:a<3?PANE:TRIM;
        else if(tunnel)cap=(a==0 || v==0)?(z+a)%5==1?TILE:GLASS_SKY:TILE;
        else cap=rib?u<1.4?BAND:TILE:u<.6?INK:u<1.65?GLASS_SKY:u<2.72?TILE:TRIM;
        if(turret && (arch||r<1.55))fit(x,top,z,cap);
        else put(x,top,z,cap);
        if(ring && !dock && u<.57 && !rib)put(x,top+1,z,SMOOTH_QUARTZ_SLAB);
    }
    private void ring(){
        // Sixteen bearing frames support the rim above the deck.
        for(int i=0;i<16;i++){
            double t=i*PI/8;
            int x=(int)round(RING*cos(t)),z=HUB_Z+(int)round(RING*sin(t));
            var front=abs(x)>abs(z-HUB_Z)?x>0?right:right.getOpposite():z>HUB_Z?forward:forward.getOpposite();
            int y=roof(x,z)+1;
            fit(x,y,z,BEARING.get(),front);
            put(x,0,z,GLOW);
            if(x==0 || z==HUB_Z)continue;
            int sx=(int)round((RING+3)*cos(t)),sz=HUB_Z+(int)round((RING+3)*sin(t));
            put(sx,2,sz,INK);
            put(sx,3,sz,GLASS_SKY);
            put(sx,4,sz,TILE);
        }
        for(int s:new int[]{-1,1}){
            // External instrument gondolas with a pair of viewports, fore and aft.
            for(int dz=-2;dz<=2;dz++)for(int a=RING+3;a<=RING+5;a++){
                if(abs(dz)==2 && a==RING+5)continue;
                int x=s*a,z=HUB_Z+dz;
                for(int y=1;y<=5;y++){
                    Block b=y==1?INK:y==5?TILE:y==2?TRIM:abs(dz)==2?INK:PANE;
                    if(a<RING+5 && abs(dz)<2 && y>=2 && y<5)b=AIR;
                    put(x,y,z,b);
                }
            }
            put((RING+5)*s,3,HUB_Z,GLOW);
            fit((RING+4)*s,6,HUB_Z,SENSOR.get(),s<0?right.getOpposite():right);
            fit((RING+4)*s,7,HUB_Z,AIR);
        }
    }
    private void berth(){
        // Swept docking collar around a 7 m clear approach. No piston displacement of passengers.
        for(int s:new int[]{-1,1}){
            for(int z=0;z<=6;z++){
                if(z==0||z==6){
                    for(int y=1;y<=4;y++)put(s*5,y,z,y==3?GLOW:y==2?BAND:STEEL);
                    put(s*4,5,z,TILE);
                    put(s*3,6,z,BAND);
                }else put(s*5,1,z,z==3?GLOW:INK);
            }
            fit(4*s,2,4,DOCK.get(),s<0?right:right.getOpposite());
            for(int z=1;z<=5;z+=2)put(4*s,3,z,GLASS_SKY);
            fit(3*s,1,4,INK);
        }
        for(int x=-2;x<=2;x++){
            put(x,7,0,x==0?GLOW:TILE);
            put(x,0,0,SMOOTH_QUARTZ_STAIRS.defaultBlockState().setValue(
                    net.minecraft.world.level.block.StairBlock.FACING,forward));
            put(x,1,0,AIR);
            put(x,1,1,SMOOTH_QUARTZ_STAIRS.defaultBlockState().setValue(
                    net.minecraft.world.level.block.StairBlock.FACING,forward));
        }
    }
    private void hub(){
        fit(0,2,BRIDGE_Z,BRIDGE.get());
        fit(0,2,HUB_Z,HUB.get());
        for(int s:new int[]{-1,1}){
            Direction inward=s<0?right:right.getOpposite();
            for(int z=HUB_Z;z<=HUB_Z+2;z++){
                int x=s*4;
                put(x,2,z,z%2==0?INK:SEAL);
                if(z!=HUB_Z)put(x,3,z,z%2==0?GLASS_SKY:SMOOTH_QUARTZ_SLAB);
            }
            fit(s*4,3,HUB_Z,s<0?GROWER.get():SENSOR.get(),inward);
            fit(s*4,4,HUB_Z,AIR);
            for(int dz:new int[]{-3,3}){
                put(s*3,2,HUB_Z+dz,TILE);
                put(s*3,3,HUB_Z+dz,GLASS_SKY);
                put(s*3,4,HUB_Z+dz,dz>0?GLOW:GLASS_SKY);
                put(s*3,5,HUB_Z+dz,SMOOTH_QUARTZ_SLAB);
            }
        }
        // The roof above the main viewport is a reference opening, free of gear.
        fit(0,12,HUB_Z,AIR);
        // Open sky apertures on the instrument gondolas are the mission sensors.
        for(int dz:new int[]{-2,2})for(int s:new int[]{-1,1}){
            fit(s*3,7,ENGINE_Z+dz,SENSOR.get(),dz<0?forward.getOpposite():forward);
            fit(s*3,8,ENGINE_Z+dz,AIR);
        }
    }
    private void reactor(){
        // Separate transverse capsule. Shadow shield faces the crew. Internal heat pipes
        // are visible through a cutaway, with a dry inspection gallery around the centre.
        for(int x=-5;x<=5;x++)for(int dz=-5;dz<=5;dz++){
            int a=abs(x),z=ENGINE_Z+dz;
            double r=hypot(a,dz);
            if(r>5.45)continue;
            boolean port=dz<=-4 && a<=1;
            if(r<4.45)put(x,0,z,r>3.5?TRIM:NIGHT);
            if(a==0 || dz==0)fit(x,1,z,r<2?BAND:dz==-4?GLOW:STEEL);
            else put(x,1,z,r<2?BAND:r<4.25?(r>3.9?GLOW:TILE):INK);
            for(int y=2;y<=5;y++){
                if(port){put(x,y,z,AIR);continue;}
                if(r<=4.35)continue;
                var skin=y==2 || y==5?TILE:dz< -2?INK:a>3?GLASS_SKY:abs(x)==0?BAND:INK;
                if(y==3 && dz< -2)skin=PANE;
                if(dz>=4 && a!=0)skin=y==3 && a==2?GLOW:y==4?PANE:STEEL;
                put(x,y,z,skin);
            }
            Block roof=r<1.85?BAND:r<3.45?TILE:r<4.5?INK:SMOOTH_QUARTZ_SLAB;
            put(x,6,z,roof);
            if(r<3.4)put(x,7,z,r<1.72?TRIM:r<2.6?INK:TILE);
            if(r<2.5)put(x,8,z,r<.5?GLOW:r<1.76?BAND:SMOOTH_QUARTZ_SLAB);
            if(r>3.8 && r<4.4 && dz<=-2 && !port)put(x,7,z,SMOOTH_QUARTZ_SLAB);
        }
        for(int y=2;y<=5;y++)for(int x=-1;x<=1;x++)for(int dz=-1;dz<=1;dz++){
            if(abs(x)+abs(dz)==2)continue;
            fit(x,y,ENGINE_Z+dz,REACTOR.get());
        }
        for(int s:new int[]{-1,1}){
            for(int i=2;i<=5;i++)fit(i*s,4,ENGINE_Z,SPAR.get(),s<0?right.getOpposite():right);
            for(int k=0;k<=2;k++){
                int x=3*s,z=ENGINE_Z+4+k;
                put(x,2,z,STEEL);
                put(x,3,z,k==2?BAND:INK);
                put(x,4,z,k==2?TILE:INK);
                put(x+s,3,z,k==1?BAND:STEEL);
                put(x-s,3,z,k==1?BAND:STEEL);
                if(k<=1)put(x,1,z,INK);
                put(x,5,z,k==1?STEEL:SMOOTH_QUARTZ_SLAB);
            }
            fit(3*s,3,ENGINE_Z+6,DRIVE.get(),forward);
            for(int k=7;k<=10;k++)fit(3*s,3,ENGINE_Z+k,AIR);
        }
    }
    // Aft-facing communications dish. The burst monitors observe directly.
    private void downlink(){
        int z=ENGINE_Z;
        for(int i=9;i<=12;i++)put(0,i,z-1,i==10?BAND:INK);
        for(int s:new int[]{-1,1}){
            put(s,9,z-1,STEEL);
            put(s,10,z-1,STEEL);
            put(2*s,10,z,INK);
            put(2*s,11,z,INK);
        }
        for(int a=-4;a<=4;a++)for(int b=-4;b<=4;b++){
            int q=a*a+b*b;
            if(q>19)continue;
            int depth=q<6?0:q<13?1:2;
            put(a,13+b,z+depth,q==0?BAND:q>=16?TRIM:TILE);
        }
        // Narrow struts and focal feed, clear of all four rear apertures.
        for(int k=1;k<=4;k++)fit(0,13,z+k,SPAR.get(),forward);
        put(0,13,z+5,BAND);
        put(0,13,z+6,GLOW);
    }
    private void wing(int side){
        Direction outside=side<0?right.getOpposite():right;
        // Four articulated bays on either side. Each has two rows of 7 x 4
        // cold plates. Hinges live in dedicated columns, clear of both faces.
        for(int bay=0;bay<=4;bay++){
            int x=side*(6+bay*8),y=4+min(bay,3);
            for(int dz=-4;dz<=4;dz++)fit(x,y,ENGINE_Z+dz,SPAR.get());
            if(bay>0 && bay<4)fit(x,y-1,ENGINE_Z,SPAR.get(),outside);
            fit(x,y+1,ENGINE_Z,MANIFOLD.get(),outside);
            if(bay==4)break;
            for(int i=1;i<=7;i++){
                int col=x+side*i;
                fit(col,y,ENGINE_Z,SPAR.get(),outside);
                for(int bank:new int[]{-1,1})for(int lane=1;lane<=4;lane++){
                    int z=ENGINE_Z+bank*lane;
                    fit(col,y,z,PANEL.get(),bank<0?forward.getOpposite():forward);
                    fit(col,y-1,z,AIR);
                    fit(col,y+1,z,AIR);
                    radiators.add(local(col,y,z));
                }
            }
        }
    }
}
