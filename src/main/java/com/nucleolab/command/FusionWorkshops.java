package com.nucleolab.command;

import com.nucleolab.fusionlab.FusionDesign;
import com.nucleolab.machine.FieldMeshes;
import com.nucleolab.machine.Vault;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;

/** Independent extensions to the two single-site fusion drawings. The central machine,
 * its service envelope and the campus-sized cutaway all retain their old addresses. */
final class FusionWorkshops {
    record Plot(int left,int right,int top,int end) {}
    static final Plot LASERS=new Plot(40,40,23,156), ASSEMBLY=new Plot(18,43,30,68);

    static Plot plot(FusionDesign d) {
        return switch(d) {
            case NIF -> LASERS;
            case CRAFT -> ASSEMBLY;
            default -> null;
        };
    }

    private final FusionDemoBuilder b;
    private final Vault v;
    private static final Block STEEL=POLISHED_ANDESITE, BASE=POLISHED_DEEPSLATE,
            STRIPE=WAXED_CUT_COPPER, SEA=WAXED_OXIDIZED_COPPER;
    private static final int[] SIDES={-1,1};

    FusionWorkshops(FusionDemoBuilder builder,FusionDesign d) {
        b=builder;
        v=new Vault(b.forward,this::add);
        if(d==FusionDesign.NIF)lasers();
        else if(d==FusionDesign.CRAFT)assembly();
        else throw new IllegalArgumentException(d.id);
    }

    private void add(int x,int y,int z,BlockState state) {
        b.blocks.putIfAbsent(b.at(x,y,z),state);
    }
    private void set(int x,int y,int z,Block block){add(x,y,z,block.defaultBlockState());}
    private void post(int x,int z,int lo,int hi,Block block){
        for(int y=lo;y<=hi;y++)set(x,y,z,block);
    }
    private void rail(int x,int y,int lo,int hi,Block block){
        for(int z=lo;z<=hi;z++)set(x,y,z,block);
    }
    private void span(int lo,int hi,int y,int z,Block block){
        for(int x=lo;x<=hi;x++)set(x,y,z,block);
    }
    private void part(String id,int x,int y,int z){
        FieldMeshes.draw(id,b.forward,(p,s)->{
            var pos=b.at(x+p.getX(),y+p.getY(),z+p.getZ());
            if(b.blocks.putIfAbsent(pos,s)!=null)
                throw new IllegalStateException("Occupied "+id+" section "+pos);
        });
    }

    private void steps(int x,int z,int rise){
        for(int i=0;i<rise;i++)for(int j=-1;j<=1;j++){
            add(x+j,i,z+i,SMOOTH_QUARTZ_STAIRS.defaultBlockState().setValue(StairBlock.FACING,b.forward));
            post(x+j,z+i,0,i-1,STEEL);
        }
    }

    private void lasers(){
        // A pair of 122 m laser bays. Each has two clusters of six eight-beam bundles.
        for(int s:SIDES){
            for(int x=0;x<=40;x++)for(int z=x<14?31:11;z<=156;z++){
                boolean walk=x<3||x==18||x==33;
                set(s*x,-1,z,walk?(z%8==0?SEA_LANTERN:SMOOTH_QUARTZ):x%10==2?SEA:STEEL);
            }
            for(int cluster=0;cluster<2;cluster++){
                int axis=10+16*cluster;
                for(int i=-5;i<=5;i+=2)bundle(s*(axis+i));
                // Bridge the open fan-out to the two elevated routing galleries.
                int z=cluster==0?34:17;
                for(int dx=-5;dx<=5;dx+=2){
                    int x=s*(axis+dx);
                    rail(x,4,z,34,WHITE_CONCRETE);
                    rail(x,5,z,34,LIGHT_BLUE_STAINED_GLASS);
                    post(x,z,0,3,STEEL);
                    post(x,z,6,13,SMOOTH_QUARTZ);
                    set(x,14,z,SEA_LANTERN);
                }
                for(int y:new int[]{6,14}){
                    for(int x=cluster==0?5:11;x<axis+5;x++)set(s*x,y,z,y==14?CYAN_CONCRETE:BLUE_TERRACOTTA);
                    if(cluster==0)v.strut(s*9,y,z,s*5,y==14?15:7,22,STRIPE);
                    else v.strut(s*11,y,z,s*5,y==14?15:7,18,STRIPE);
                }
            }
            // The switchyard frames stand outside the target chamber's original gallery.
            for(int z:new int[]{11,21,31}){
                v.column(36*s,z,0,18,Vault.CLINIC);
                v.column(14*s,z,0,18,Vault.CLINIC);
                v.bow(25*s,18,z,11,4,false,false);
                span(min(14*s,36*s),max(14*s,36*s),18,z,SMOOTH_QUARTZ);
            }
            for(int x:new int[]{14,25,36})rail(x*s,x==25?22:18,11,31,SEA);
            laserRoof(s);
            for(int x:new int[]{18,33}){
                steps(s*x,36,3);
                for(int j=-1;j<=1;j++)rail(s*x+j,2,39,152,j==0?SMOOTH_QUARTZ:WAXED_EXPOSED_COPPER_GRATE);
                for(int z=39;z<=152;z++){
                    for(int j:SIDES)set(s*x+j,3,z,IRON_BARS);
                    if(z%8==4)for(int j:SIDES)post(s*x+j,z,0,1,STEEL);
                }
                for(int i=0;i<3;i++)for(int j=-1;j<=1;j++){
                    add(s*x+j,2-i,153+i,SMOOTH_QUARTZ_STAIRS.defaultBlockState()
                            .setValue(StairBlock.FACING,b.forward.getOpposite()));
                    post(s*x+j,153+i,0,1-i,STEEL);
                }
            }
        }
        b.plaque(b.at(-2,1,35),b.forward.getOpposite(),"NIF  01","激光大厅","122 m / 96");
        b.plaque(b.at(2,1,35),b.forward.getOpposite(),"NIF  02","激光大厅","122 m / 96");
    }

    private void bundle(int x){
        for(int z=35;z<=156;z++){
            int u=z-35;
            boolean optic=u==0||u==24||u==54||u==65||u==105||u==121;
            boolean slabs=u>=8&&u<=13||u>=84&&u<=94;
            // Two evacuated stretches between lens banks, with a narrow waist.
            boolean waist=u==39||u==40||u==73||u==74;
            part(optic?"lensbank":slabs?"slabs":"duct",x,4,z);
            set(x,3,z,waist?GOLD_BLOCK:slabs?STRIPE:BASE);
            if(waist||optic||slabs&&u%3==0){
                set(x,6,z,optic?SEA_LANTERN:waist?STRIPE:STEEL);
                post(x,z,0,2,optic?QUARTZ_PILLAR:STEEL);
            }else if(u%8==0){
                post(x,z,0,2,BLUE_TERRACOTTA);
                set(x,1,z+1,SEA_LANTERN);
                set(x,0,z+1,IRON_BLOCK);
            }
        }
    }

    private void laserRoof(int s){
        // Partial glazing keeps an overhead view of the optics and a clear central nave.
        for(int z=35;z<=156;z++){
            for(int x:new int[]{3,35})set(s*x,10,z,SEA);
            set(19*s,15,z,SMOOTH_QUARTZ);
            if(z%12==0){
                for(int x:new int[]{3,35}){
                    v.column(s*x,z,0,10,Vault.CLINIC);
                    v.strut(s*x,7,z,s*(x==3?7:31),10,z,STEEL);
                }
                v.bow(s*19,10,z,16,5,false,false);
                span(min(s*3,s*35),max(s*3,s*35),10,z,WHITE_CONCRETE);
                for(int x:new int[]{10,18,26})set(x*s,9,z,SEA_LANTERN);
            }else if(z%12==1||z%12==11){
                for(int x:new int[]{3,35})post(s*x,z,0,2,STEEL);
            }
            if(z%12!=0)for(int x=0;x<=5;x++)
                set((35-x)*s,10+(int)round(5*sqrt(1-pow((16-x)/16.,2))),z,
                        x==5?STEEL:LIGHT_BLUE_STAINED_GLASS);
            if(z%16<9){
                post(38*s,z,0,2,BLUE_TERRACOTTA);
                set(38*s,3,z,z%4==0?SEA_LANTERN:IRON_BLOCK);
                set(39*s,0,z,STEEL);
            }
        }
    }

    private void assembly(){
        // The stand and upper crane remain in their original 1/8-sector test bay.
        // Only the winding line and case below use the separate workshop references.
        for(int x=-17;x<=42;x++)for(int z=5;z<=68;z++){
            boolean strip=z>=44 && (z==46||z==64) || x==18 || x==19;
            set(x,-1,z,strip?YELLOW_CONCRETE:x>19?LIGHT_GRAY_CONCRETE:STEEL);
        }
        testBuilding();
        windingLine();
        transferDeck();
        b.plaque(b.at(21,1,5),b.forward.getOpposite(),"TF / 08","绕线展示","56 m");
        b.plaque(b.at(10,1,42),b.forward.getOpposite(),"TF","水平装配","21 × 12 m");
    }

    private void testBuilding(){
        for(int z=6;z<=38;z+=8){
            for(int s:SIDES){
                v.column(16*s,z,0,24,Vault.STEEL);
                v.strut(s*16,18,z,s*10,24,z,STRIPE);
                for(int h:new int[]{6,12,18})set(15*s,h,z,SEA_LANTERN);
            }
            v.bow(0,24,z,16,6,false,false);
            if(z!=6)span(-16,16,24,z,STEEL);
        }
        rail(0,30,6,38,IRON_BLOCK);
        for(int s:SIDES){
            for(int h:new int[]{5,13,23,24})rail(16*s,h,6,38,h==13?YELLOW_CONCRETE:STEEL);
            for(int z=7;z<38;z++){
                if(z%8!=6)for(int x=11;x<=16;x++){
                    int h=24+(int)round(6*sqrt(1-pow(x/16.,2)));
                    set(x*s,h,z,x==11?STEEL:CYAN_STAINED_GLASS);
                }
                if(z%8!=6 && (s<0||z<14||z>30)){
                    post(16*s,z,0,2,BASE);
                    post(16*s,z,14,17,LIGHT_BLUE_STAINED_GLASS);
                }
            }
        }
        // High-level transfer crane, independent of the original yellow bridge.
        for(int z:new int[]{34,36}){
            span(-15,15,22,z,YELLOW_CONCRETE);
            span(-15,15,23,z,BASE);
        }
        for(int x=-3;x<=3;x++)rail(x,23,34,36,ORANGE_CONCRETE);
        for(int x:SIDES)post(x,35,10,22,CHAIN);
        span(-1,1,9,35,YELLOW_CONCRETE);
        post(-1,35,7,8,BASE);
        span(-1,0,7,35,BASE);
    }

    private void windingLine(){
        // A 56 x 22 m clear shop floor, open to the transfer apron at the south end.
        int x=31;
        part("supplyreel",x,0,9);
        part("straightener",x,0,16);
        part("straightener",x,0,31);
        for(int z=11;z<=37;z++){
            set(x,1,z,STRIPE);
            if(z>=20&&z<=27){
                for(int s:SIDES){
                    set(x+s,0,z,SEA);
                    set(x+s,1,z,CYAN_STAINED_GLASS);
                    set(x+s,2,z,IRON_BLOCK);
                }
                if(z%2==0)v.bow(x,2,z,1.5,1.5,false,false);
                set(x,0,z,BASE);
            }
        }
        // Bender and a D-shaped turntable with a straight inboard limb.
        for(int dx:new int[]{-3,3}){
            v.column(x+dx,36,0,3,Vault.AMBER);
            v.ring(x+dx,2,36,1.5,1.5);
        }
        v.strut(x,1,37,x-5,1,42,STRIPE);
        for(int dx=-9;dx<=9;dx++)for(int dz=-11;dz<=11;dz++){
            double r=hypot(dx/9.,dz/11.);
            int z=49+dz;
            if(r<1)set(x+dx,0,z,r>.88?BASE:STEEL);
            double u=dx+2;
            double d=u<0?hypot(u/4,max(0,abs(dz)-6)/4.5):hypot(u/8,dz/10.5);
            if(d<=1&&d>=.75)set(x+dx,1,z,STRIPE);
            else if(r>.81&&r<.92&&dz%3==0)set(x+dx,1,z,YELLOW_CONCRETE);
        }
        v.ring(x,1,49,2.5,2.5);
        for(int j=0;j<=7;j++){
            int z=5+j*8;
            for(int dx:new int[]{-12,11})v.column(x+dx,z,0,10,Vault.CLINIC);
            v.bow(x,10,z,11,4,false,false);
            if(j%2==0)span(19,42,10,z,STEEL);
        }
        for(int dx:new int[]{-12,11})rail(x+dx,10,5,61,SEA);
        rail(x,14,5,61,WHITE_CONCRETE);
        for(int z=6;z<=60;z++){
            // Open the roof over the mandrel to expose the D-profile.
            if(z%8!=5)for(int dx=6;dx<=11;dx++){
                int h=10+(int)round(4*sqrt(1-pow(dx/11.,2)));
                set(x+dx,h,z,dx==6?SEA:WHITE_STAINED_GLASS);
            }
            post(42,z,0,2,STEEL);
            if(z<37)post(42,z,3,6,LIGHT_BLUE_STAINED_GLASS);
        }
    }

    private void transferDeck(){
        // The 21 m coil is carried horizontally. Leave a bypass each side of the bed.
        for(int z:new int[]{47,55,63}){
            for(int x:new int[]{-5,0,5})part("bogie",x,0,z);
            span(-6,6,1,z,BLUE_TERRACOTTA);
        }
        for(int x=-6;x<=6;x++)rail(x,1,45,65,abs(x)==6?YELLOW_CONCRETE:STEEL);
        part("tfcase",0,2,55);
        for(int z:new int[]{44,66}){
            for(int s:SIDES){
                for(int x=10;x<=12;x++)post(s*x,z,0,1,BASE);
                v.column(s*11,z,2,12,Vault.AMBER);
                v.strut(s*11,8,z,s*7,12,z,ORANGE_CONCRETE);
                rail(s*11,12,44,66,STEEL);
            }
            span(-11,11,12,z,YELLOW_CONCRETE);
        }
        for(int z:new int[]{52,58}){
            span(-11,11,13,z,YELLOW_CONCRETE);
            span(-11,11,14,z,STEEL);
            for(int s:SIDES){
                post(s*4,z,8,12,CHAIN);
                span(4*s-1,4*s+1,7,z,ORANGE_CONCRETE);
                v.strut(4*s,7,z,s*6,5,z,BASE);
            }
        }
        // Side inspection gallery and stepped access, outside the travelling gantry.
        steps(-15,39,6);
        for(int dx=-16;dx<=-14;dx++){
            rail(dx,5,45,66,WAXED_EXPOSED_COPPER_GRATE);
            if(dx!=-15)rail(dx,6,45,66,IRON_BARS);
            for(int z=45;z<=66;z+=7)if(dx!=-15)post(dx,z,0,4,BASE);
        }
        span(-16,-14,6,66,IRON_BARS);
    }
}
