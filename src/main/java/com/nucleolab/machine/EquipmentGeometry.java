package com.nucleolab.machine;

import static java.lang.Math.*;

/** Shop drawings in sixteenths. Cylinders are sliced into disjoint strips so their
 * end faces never overlap, including under translucent shader passes. */
final class EquipmentGeometry {
    private static final String STEEL="alloy", PALE="ceramic", BLUE="navy", Cu="winding",
            BLACK="carbon", RIM="satin", FIN="vent", ICE="teal", GOLD="gold", LED="signal";
    private final InstrumentGeometry.Parts out;

    EquipmentGeometry(InstrumentGeometry.Parts out) { this.out=out; }

    private void b(double x,double y,double z,double u,double v,double w,String material) {
        out.part((float)x,(float)y,(float)z,(float)u,(float)v,(float)w,material,0);
    }
    private void round(boolean vertical,double x,double y,int radius,int bore,double a,double end,String material) {
        int step=radius>=4?2:1;
        for(int i=-radius;i<radius;i+=step) {
            double mid=i+step*.5;
            double r=roundHalf(sqrt(radius*radius-mid*mid));
            double gap=abs(mid)<bore?roundHalf(sqrt(bore*bore-mid*mid)):0;
            for(int s=gap==0?1:-1;s<=1;s+=2) {
                double left=x+(gap==0?-r:s<0?-r:gap),right=x+(s<0?-gap:r);
                if(vertical)b(left,a,y+i,right,end,y+i+step,material);
                else b(left,y+i,a,right,y+i+step,end,material);
            }
        }
    }
    private static double roundHalf(double v) {return Math.round(2*v)*.5;}
    private void drum(int radius,double a,double end,String m) {round(true,8,8,radius,0,a,end,m);}
    private void tube(int radius,int bore,double a,double end,String m) {round(false,8,8,radius,bore,a,end,m);}
    private void foot() {
        b(1,0,2,15,1,14,BLACK);
        b(2,1,3,14,2,13,RIM);
    }
    private void saddle(){
        b(1,0,5,15,1,11,BLUE);
        b(4,1,6,12,4,10,STEEL);
    }
    private void tank(String jacket,String edge,int radius) {
        drum(radius-1,0,1,BLACK);
        drum(radius,1,2,edge);
        drum(radius-1,2,11,jacket);
        drum(radius,11,12,edge);
        drum(radius-1,12,13,RIM);
        drum(radius-2,13,14,PALE);
        drum(2,14,15,BLACK);
        drum(3,15,16,edge);
        b(7,4,8-radius,9,10,10-radius,BLUE);
        b(7.5,5,7.75-radius,8.5,9,8-radius,LED);
    }
    private void magnet(String frame,String poles,boolean open){
        for(int i:new int[]{0,13})b(0,i,1,16,i+3,15,frame);
        b(0,3,1,3,13,15,STEEL);
        if(!open)b(13,3,1,16,13,15,STEEL);
        for(int i:new int[]{3,10}){
            b(3,i,1,13,i+3,16,poles);
            b(4.5,i+.5,0,6,i+2.5,1,RIM);
        }
        tube(2,1,0,16,RIM);
    }
    private void rack(String m,String core) {
        foot();
        for(int x:new int[]{2,12})b(x,2,4,x+2,14,12,m);
        b(2,14,3,14,15,13,RIM);
        b(4,2,8,12,14,12,FIN);
        b(5,4,4,11,12,8,core);
        b(4,2,2,12,4,8,BLUE);
        b(5,2.5,1.75,8,3.5,2,LED);
    }
    private void twistedWinding() {
        for(int k=0;k<4;k++){
            b(k,4*k,2,13+k,4*k+4,14,ICE);
            b(k+2,4*k,1,11+k,4*k+4,2,BLUE);
            b(k+2,4*k,14,11+k,4*k+4,15,Cu);
        }
    }
    private void gantry(String trim,int gap){
        tube(7,gap,2,14,PALE);
        tube(7,gap,1,2,trim);
        tube(7,gap,14,15,RIM);
        tube(gap,gap-1,1,15,BLACK);
        for(int x:new int[]{1,11})b(x,0,4,x+4,3,12,BLUE);
    }
    private void fins(String m,int n){
        for(int x=0;x<n;x++)b(2+2*x,3,2,3+2*x,13,14,m);
    }

    // A sector instrument: two opposed quadrant poles and a right-angle beam channel.
    private void sectorAnalyser() {
        for (int i=0;i<7;i++) {
            double left=15-roundHalf(sqrt(196-pow(1+2*i,2)));
            for (int y:new int[]{1,10}) {
                b(left,y,2*i+1,15,y+2,2*i+3, y==1?BLUE:Cu);
                b(left,y+2,2*i+1,15,y+4,2*i+3,y==1?Cu:BLUE);
            }
        }
        for(int x:new int[]{3,11}) b(x,0,2,x+4,1,5,BLACK);
        b(11,0,10,15,1,14,BLACK);
        b(12,5,2,15,10,5,STEEL);
        // The vacuum elbow runs from the front port to the right-hand exit.
        b(4,5,1,6,6,2,BLACK); b(3,6,0,7,9,2,RIM); b(3.5,6.5,2,6.5,8.5,6,STEEL);
        for(int i=0;i<4;i++) b(4+i,6.5,6+i,7+i,8.5,7+i,STEEL);
        b(8,6.5,10,14,8.5,12,STEEL); b(14,6,9,16,9,13,RIM);
        b(11,14,2,14,15,5,Cu); b(12,15,3,13,16,4,GOLD);
    }

    // Continuous C-shaped return yoke. The inner radius stays open along the beam.
    private void storageArc() {
        for (int z=0;z<16;z+=4) {
            int d=z==0||z==12?1:0;
            b(d,0,z,d+3,16,z+4,BLUE);
            for(int y:new int[]{0,13}) b(d+3,y,z,d+14,y+3,z+4,PALE);
            for(int y:new int[]{3,11}) b(d+4,y,z,d+13,y+2,z+4,STEEL);
            for(int y:new int[]{5,10}) b(d+4,y,z,d+15,y+1,z+4,GOLD);
            b(d+3,7,z,d+6,9,z+4,RIM);
            b(d+6,7,z,d+13,9,z+4,ICE);
        }
    }

    private void gantryBend() {
        // Staggered cryostat sections and a top valve box on the trunnion.
        for(int i=0;i<4;i++) {
            int h=i==0||i==3?7:9;
            round(false,8,h,5,2,i*4,i*4+1,STEEL);
            round(false,8,h,4,2,i*4+1,i*4+4,ICE);
        }
        b(0,0,5,16,2,11,BLUE);
        for(int x:new int[]{1,13}) {
            b(x,2,6,x+2,11,10,RIM);b(x,7,5,x+2,10,6,Cu);
        }
        b(6,13,5,10,14,8,BLACK); b(5,14,5,11,16,8,PALE);
        b(7,14,4,9,15,5,LED);
    }

    private void copperPack() {
        // Exposed flat copper turns, with the collector bars along the sides.
        for(int y:new int[]{0,14})round(true,8,8,7,3,y,y+2,BLUE);
        for(int y=2;y<14;y+=3){
            round(true,8,8,6,3,y,y+2,Cu);
            round(true,8,8,5,3,y+2,y+3,BLACK);
        }
        for(int x:new int[]{0,14}){
            b(x,2,6,x+2,14,10,STEEL); b(x,5,2,x+2,7,6,Cu);
            b(x,9,2,x+2,11,6,Cu);
        }
    }

    private void toroidalD() {
        // The straight inboard leg and the bowed outboard leg form an open D.
        b(0,0,5,3,16,11,BLUE); b(1,0,4,3,16,5,"cobalt");
        for(int i=0;i<8;i++){
            int k=min(i,7-i);
            int x=switch(k){case 0->10;case 1->13;case 2->15;default->16;};
            int inner=switch(k){case 0->3;case 1->8;case 2->11;default->12;};
            b(inner,i*2,5,x,i*2+2,11,STEEL);
            b(inner,i*2,4,x,i*2+2,5,BLUE);
            b(inner+.5,i*2,3.5,x-.5,i*2+2,4,"cobalt");
            b(inner,i*2,11,x,i*2+2,12,RIM);
        }
        for(int y:new int[]{2,12}) b(0,y,3,3,y+2,4,PALE);
    }

    private void tapeStack() {
        // Split double pancakes clamped around a vertical bore.
        for(int y:new int[]{0,14}) {
            b(0,y,0,16,y+2,4,STEEL); b(0,y,12,16,y+2,16,STEEL);
            for(int x:new int[]{0,12}) b(x,y,4,x+4,y+2,12,STEEL);
        }
        for(int x:new int[]{1,13})for(int z:new int[]{1,13})b(x,2,z,x+2,14,z+2,RIM);
        for(int y:new int[]{2,5,9,12})round(true,8,8,7,4,y,y+2,GOLD);
        for(int y:new int[]{4,11})round(true,8,8,6,4,y,y+1,BLACK);
        round(true,8,8,5,4,7,9,ICE);
        for(int x:new int[]{4,10}) b(x,7,0,x+2,9,3,Cu);
    }

    private void solenoid() {
        for(int z:new int[]{0,13})tube(7,3,z,z+3,RIM);
        for(int z=3;z<13;z+=2) {
            tube(6,3,z,z+1,ICE);tube(5,3,z+1,z+2,BLUE);
        }
        for(int x:new int[]{1,11})b(x,0,3,x+4,2,13,STEEL);
        for(int x:new int[]{6,9})b(x,14,7,x+1,16,8,Cu);
    }

    private void trackingChamber() {
        // Thin tracking planes, with a clear central beam pipe and separate readouts.
        for(int x:new int[]{0,14})b(x,1,1,x+2,15,15,STEEL);
        for(int z=1;z<15;z+=3){
            for(int y:new int[]{1,10})b(2,y,z,14,y+5,z+1,ICE);
            for(int x:new int[]{2,10})b(x,6,z,x+4,10,z+1,BLUE);
            b(4,15,z,12,16,z+1,Cu);
        }
        for(int y:new int[]{0,15})for(int x:new int[]{1,12})b(x,y,1,x+3,y+1,15,RIM);
        tube(2,1,0,16,BLACK);
    }

    private void quenchBench() {
        foot();
        round(true,6,9,5,0,2,4,BLACK);
        round(true,6,9,4,0,4,12,BLUE);
        round(true,6,9,5,0,12,13,RIM);
        for(int x:new int[]{3,7})b(x,13,8,x+2,16,10,Cu);
        b(12,2,5,15,16,12,FIN); b(11,8,3,16,15,5,STEEL);
        b(12,10,2,15,14,3,"dial");b(13,8,2,14,9,3,LED);
        b(3,3,2,5,5,4,ICE);b(3,5,2,5,11,4,ICE);
        b(3,11,2,5,12,5,ICE);
    }

    private void petRing() {
        // A thin segmented crystal crown. Leave the bed axis unobstructed.
        tube(7,5,6,9,ICE);
        tube(7,5,9,10,BLUE);
        for(int side:new int[]{0,1}) {
            for(int i=0;i<5;i++){
                int d=(i==0||i==4)?2:0;
                int edge=side==0?d:14-d;
                b(3+2*i,edge,4,4.75+2*i,edge+2,6,PALE);
                if (i>0 && i<4) b(edge,3+2*i,4,edge+2,4.75+2*i,6,RIM);
                else b(side==0?1:13,3+2*i,4,side==0?3:15,4.75+2*i,6,RIM);
            }
            int x=side==0?0:13;
            b(x,0,3,x+3,2,13,BLUE);
            b(x,2,6,x+3,3,10,STEEL);
        }
        b(1,6,10,3,11,13,GOLD);b(13,6,10,15,11,13,GOLD);
    }

    private void mriBore() {
        // Long shielded barrel with flared entrance and rear cryogen service turret.
        for(int y=0;y<16;y++) {
            double dy=y-7.5, half=roundHalf(sqrt(64-dy*dy));
            double gap=abs(dy)<5.5?roundHalf(sqrt(30.25-dy*dy)):0;
            for(int s:new int[]{-1,1}){
                double x=s<0?8-half:8+gap, u=s<0?8-gap:8+half;
                b(x,y,2,u,y+1,13,PALE);
                b(x,y,13,u,y+1,15,STEEL);
                b(x,y,1,u,y+1,2,BLUE);
                if(half-gap>1)b(x+.5,y,0,u-.5,y+1,1,ICE);
            }
        }
        for(int x:new int[]{0,13})b(x,0,3,x+3,2,13,BLUE);
        b(14,13,9,16,15,14,STEEL); b(14,15,10,15,16,13,Cu);
    }

    private void divertorCassette() {
        b(0,0,1,16,3,15,STEEL);
        for(int x:new int[]{1,12})b(x,1,0,x+3,3,1,Cu);
        for(int i=0;i<3;i++){
            int h=12-2*i;
            for(int x:new int[]{2*i,14-2*i}){
                b(x,3,2,x+2,h,14,BLUE);
                for(int z=0;z<16;z+=4)b(x,h,z,x+2,h+2,z+3.5,BLACK);
            }
        }
        b(6,3,2,10,6,14,Cu);b(7,6,2,9,7,14,RIM);
    }

    private void blanketModule() {
        // Convex first wall with ribs and two manifolds behind it.
        for(int i=0;i<8;i++){
            int z=abs(2*i-7)/2;
            b(i*2,1,z,i*2+2,15,z+2,ICE);
            for(int y=2;y<15;y+=3)b(i*2,y,z+2,i*2+2,y+2,9,GOLD);
        }
        b(1,0,9,15,16,11,STEEL);
        for(int x:new int[]{2,10}) {
            b(x,2,11,x+4,14,14,BLUE);
            for(int y:new int[]{3,11})b(x,y,14,x+4,y+2,16,Cu);
        }
    }

    void draw(String id) {
        switch(id) {
            case "beam_pipe" -> {
                tube(4,3,1,15,RIM);
                tube(5,3,0,1,BLUE); tube(5,3,15,16,STEEL);
                saddle();
            }
            case "neutron_supermirror_guide" -> {
                for(int x:new int[]{2,12})b(x,5,0,x+2,11,16,ICE);
                for(int y:new int[]{3,11})b(2,y,0,14,y+2,16,RIM);
                b(1,0,5,15,1,11,BLUE); b(5,1,6,11,3,10,STEEL);
            }
            case "srf_cryomodule_block" -> {
                tube(6,2,3,13,BLUE);
                for(int z:new int[]{2,13})tube(7,2,z,z+1,RIM);
                for(int z:new int[]{0,1,14,15})tube(4,2,z,z+1,z%2==0?STEEL:BLACK);
                b(6,14,0,10,16,16,PALE);
                b(2,0,4,14,2,12,STEEL);
            }
            case "beam_dump_shield" -> {
                foot();
                tube(6,4,0,2,STEEL);tube(6,3,2,4,Cu);tube(6,2,4,6,BLACK);
                tube(6,0,6,15,BLUE);
                for(int x:new int[]{0,14}){
                    b(x,3,2,x+2,12,4,ICE); b(x,12,2,x+2,14,16,RIM);
                }
            }
            case "ams_magnet_yoke" -> sectorAnalyser();
            case "fodo_dipole_magnet" -> magnet("oxide",Cu,false);
            case "muon_storage_magnet" -> storageArc();
            case "superconducting_bending_magnet" -> gantryBend();
            case "antiproton_decelerator_ring" -> {
                magnet(BLACK,Cu,false);
                b(0,4,0,3,12,1,ICE);b(13,4,0,16,12,1,LED);
            }
            case "electromagnet_coil" -> {
                for(int y:new int[]{0,13})round(true,8,8,7,3,y,y+3,STEEL);
                round(true,8,8,6,3,3,13,Cu);
                b(5,5,0,11,11,2,"dial");
            }
            case "ucn_magnetic_trap_coil" -> {
                for(int i=0;i<8;i++)tube(i%2==0?6:7,4,i*2,i*2+2,i%2==0?GOLD:BLUE);
                b(1,0,2,15,1,14,STEEL);
            }
            case "rf_klystron_tower" -> {
                foot();drum(5,2,5,BLUE);drum(3,5,13,Cu);drum(5,13,16,FIN);
                for(int y=6;y<13;y+=2)drum(4,y,y+1,PALE);
                b(11,7,6,16,11,10,GOLD);
            }
            case "gantry_steel_drum" -> gantry(STEEL,4);
            case "fusion_toroidal_coil" -> toroidalD();
            case "hts_rebco_coil" -> tapeStack();
            case "copper_tf_coil" -> copperPack();
            case "twisted_stellarator_coil" -> twistedWinding();
            case "superconducting_coil" -> solenoid();
            case "central_solenoid_block" -> {
                drum(5,0,16,Cu);
                for(int i=0;i<16;i+=4)drum(6,i,i+1,STEEL);
            }
            case "cryo_plant_unit" -> {
                tank(PALE,ICE,6);b(14,0,4,16,13,12,FIN);
                b(11,13,6,16,14,10,Cu);
            }
            case "laser_beamline_port" -> {
                tube(7,4,0,2,GOLD);tube(6,4,2,12,PALE);
                tube(4,0,2,3,"window");tube(5,3,12,16,BLUE);
                for(int x:new int[]{0,14})b(x,6,2,x+2,10,13,STEEL);
            }
            case "nbi_heating_injector" -> {
                tube(4,2,0,4,RIM);tube(6,2,4,6,Cu);tube(5,2,6,16,BLUE);
                for(int z=7;z<16;z+=3)tube(6,5,z,z+1,STEEL);
                for(int x:new int[]{1,12})b(x,0,7,x+3,5,14,BLACK);
            }
            case "hohlraum_target_pedestal" -> {
                foot();b(2,2,6,5,12,10,STEEL);
                b(1,8,5,6,11,11,ICE);b(4,11,7,10,12,9,PALE);
                round(true,10,8,2,1,12,16,GOLD);
            }
            case "z_pinch_wire_array" -> {
                for(int y:new int[]{0,14})drum(5,y,y+2,Cu);
                for(int x:new int[]{6,8,10})for(int z:new int[]{6,9})b(x,2,z,x+.5,14,z+.5,RIM);
                b(7,2,7,9,14,9,BLACK);
            }
            case "pulsed_capacitor_bank" -> {
                foot();
                for(int x:new int[]{5,11})for(int z:new int[]{5,11}){
                    round(true,x,z,3,0,2,12,BLUE);
                    b(x-1,12,z-1,x+1,15,z+1,PALE);
                }
                for(int x:new int[]{4,10})b(x,15,3,x+2,16,13,Cu);
            }
            case "marx_transmission_line" -> {
                b(1,1,0,15,3,16,BLUE);
                for(int x:new int[]{3,11})b(x,3,4,x+2,11,12,PALE);
                for(int y:new int[]{6,11})b(2,y,0,14,y+2,16,Cu);
                b(3,13,0,13,14,16,RIM);
            }
            case "magnet_quench_bay" -> quenchBench();
            case "blanket_breeding_rig" -> {rack(ICE,GOLD);b(6,6,2,10,10,4,"window");}
            case "divertor_heat_testbed" -> {rack(STEEL,BLACK);b(6,10,1,10,13,6,Cu);}
            case "tungsten_divertor_block" -> divertorCassette();
            case "tritium_blanket" -> blanketModule();
            case "coolant_pipe","coolant_port" -> {
                boolean glass=id.equals("coolant_pipe");
                tube(6,3,0,2,STEEL);tube(6,3,14,16,STEEL);
                tube(5,3,2,14,glass?"dial":ICE);
                if(glass)tube(3,0,2,14,"fluid");
                else tube(6,5,6,10,Cu);
            }
            case "coolant_pump" -> {
                drum(7,0,5,ICE);drum(4,5,7,RIM);drum(5,7,13,BLUE);
                for(int x:new int[]{3,11})b(x,7,4,x+2,13,12,FIN);
                drum(5,13,14,STEEL);drum(4,14,15,FIN);
                b(9,1,1,15,5,5,STEEL);b(8,0,0,16,6,1,Cu);
            }
            case "crdm_drive" -> {
                foot();
                for(int x:new int[]{5,11})for(int z:new int[]{5,11}){
                    round(true,x,z,2,0,2,15,RIM);
                    for(int y:new int[]{4,11})b(x-2.5,y,z-2.5,x+2.5,y+1,z+2.5,BLUE);
                    b(x-1,15,z-1,x+1,16,z+1,Cu);
                }
            }
            case "pressurizer_unit" -> tank(RIM,"oxide",7);
            case "steam_generator_unit" -> {
                tank(PALE,BLUE,7);
                for(int x:new int[]{0,13})b(x,2,4,x+3,6,9,STEEL);
                b(2,3,3,4,12,5,Cu);b(4,3,3,6,4,5,Cu);b(6,3,3,7,11,5,Cu);
            }
            case "intermediate_hx_unit" -> {tank(STEEL,GOLD,6);fins(RIM,2);}
            case "process_heat_reformer" -> {
                tank(PALE,Cu,5);
                for(int x:new int[]{1,13}){
                    b(x,0,6,x+2,15,10,FIN);
                    b(x,14,6,x+2,16,10,GOLD);
                }
            }
            case "freeze_plug_block" -> {
                drum(4,0,16,STEEL);drum(6,3,7,ICE);drum(5,9,12,BLUE);
                b(7,9,1,9,11,6,Cu);
                round(false,8,10,4,3,0,1,"oxide");
                b(4,9.5,0,12,10.5,1,"oxide");
            }
            case "coolant_heater_unit" -> {
                drum(5,0,16,BLUE);
                for(int i=0;i<4;i++)drum(6,1+4*i,3+4*i,Cu);
                b(13,4,4,16,12,12,PALE);
            }
            case "heat_exchanger" -> {
                foot();fins(RIM,6);
                for(int z:new int[]{1,13})b(2,2,z,14,5,z+2,Cu);
                b(1,13,2,15,15,14,ICE);
            }
            case "salt_drain_tank" -> {foot();fins(STEEL,6);drum(6,13,14,Cu);drum(3,14,16,BLACK);}
            case "online_refuel_machine" -> {
                saddle();tube(5,2,0,5,Cu);tube(6,2,5,13,STEEL);tube(4,0,13,16,ICE);
                b(5,13,5,11,16,12,BLUE);
            }
            case "condenser_basin" -> {
                b(0,0,0,16,3,16,STEEL);b(2,3,2,14,5,14,ICE);
                for(int z:new int[]{0,14})b(0,3,z,16,7,z+2,PALE);
                for(int x:new int[]{0,14})b(x,3,2,x+2,7,14,PALE);
                drum(4,5,8,BLUE);drum(3,8,10,RIM);
            }
            case "steam_turbine" -> {
                foot();tube(2,0,0,16,RIM);
                for(int i=0;i<4;i++)tube(3+i,2,2+3*i,5+3*i,i%2==0?STEEL:BLUE);
                b(5,12,8,11,15,12,Cu);
            }
            case "crystal_puller_head" -> {
                drum(6,0,2,STEEL);drum(4,2,3,GOLD);drum(2,3,7,ICE);
                drum(1,7,12,RIM);drum(4,12,15,BLUE);drum(3,15,16,FIN);
                for(int x:new int[]{1,13})b(x,1,7,x+2,14,9,STEEL);
                b(2,13,7,14,14,9,RIM);
            }
            case "hpge_detector_head" -> {
                foot();drum(3,2,5,BLUE);drum(1,5,8,Cu);drum(4,8,14,RIM);
                drum(4,14,15,GOLD);drum(3,15,16,PALE);
            }
            case "ln2_dewar_tank" -> {
                tank(ICE,STEEL,6);
                for(int x:new int[]{1,13})b(x,8,5,x+2,12,11,BLACK);
            }
            case "enriched_ge76_cryostat" -> {
                drum(7,0,2,STEEL);drum(6,2,13,BLUE);drum(7,13,15,PALE);
                b(4,2,1,12,13,4,ICE);
                for(int x:new int[]{5,9})for(int y:new int[]{3,6,9})b(x,y,.5,x+2,y+2,1,Cu);
                b(4,2,0,12,13,.5,"glass");
            }
            case "detector_chamber" -> trackingChamber();
            case "mca_lead_castle" -> {
                foot();drum(3,2,8,Cu);
                for(int x:new int[]{1,11})b(x,2,1,x+4,13,14,BLACK);
                b(5,2,10,11,13,14,STEEL);b(1,13,1,15,16,14,BLUE);
            }
            case "microbeam_cell_chamber" -> {
                foot();drum(6,2,4,ICE);drum(5,4,5,"fluid");
                round(true,8,8,6,5,4,10,"glass");
                drum(6,10,11,RIM);drum(2,11,15,Cu);drum(3,15,16,BLACK);
            }
            case "muon_hodoscope_plane" -> {
                for(int x:new int[]{0,14})b(x,0,4,x+2,16,12,STEEL);
                for(int i=0;i<6;i++){
                    b(2+2*i,0,5,3.75+2*i,16,8,ICE);
                    b(2,i*2.5,8,14,i*2.5+2.25,11,BLUE);
                }
            }
            case "penning_electrode_ring" -> {
                for(int y=0;y<8;y++){
                    int r=y<2?4:y<5?5:6;
                    for(int k:new int[]{y,15-y})round(true,8,8,r,r-1,k,k+1,y==3?PALE:GOLD);
                }
                for(int x:new int[]{1,14})b(x,0,7,x+1,16,9,STEEL);
            }
            case "th229_vuv_cavity_wall" -> {
                saddle();tube(5,2,2,14,STEEL);
                for(int z:new int[]{0,14})tube(6,2,z,z+2,GOLD);
                tube(2,0,6,10,"window");
                b(7,13,6,9,16,10,ICE);
            }
            case "treatment_couch_block" -> {
                foot();b(5,2,5,11,6,11,STEEL);
                b(3,6,4,13,8,12,ICE);b(1,8,0,15,9,16,BLACK);
                b(2,9,0,14,10,16,PALE);b(4,10,11,12,12,15,RIM);
                for(int x:new int[]{0,14})b(x,9,2,x+2,11,6,BLUE);
            }
            case "pet_lyso_detector_ring" -> petRing();
            case "ct_helical_gantry_arch" -> gantry(GOLD,6);
            case "superconducting_mri_bore" -> mriBore();
            default -> throw new IllegalArgumentException(id);
        }
    }
}