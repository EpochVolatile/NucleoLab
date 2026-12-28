package com.nucleolab.geometry;

import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import org.joml.Quaternionf;

import static java.lang.Math.*;

/** The structure scanner locates the floor axis. Both the mesh and the server-side
 * voxelizer interpret the same primitives in this frame, with +Z facing the operator. */
public abstract class FittingGeometry {
    private static final int IRON = 0x53657a, BLACK = 0x172333, WHITE = 0xbacdd7, COPPER = 0xb56937;
    private static final int AMBER = 0xffb83c, RED = 0xd3463a, BLUE = 0x215cb0, CYAN = 0x23e7ff;
    private static final int GREEN = 0x30bd94, VIOLET = 0x9457da, TEAL = 0x14616b, WOOD = 0x835531;
    private static final int[] SIGNS = {-1, 1};
    private static final int STEEL = 0x7891a8, GRAPHITE = 0x243346, RIM = 0xd4e4eb, COIL_COPPER = 0xd8824f;
    private final Quaternionf rot = new Quaternionf();
    private final double t;
    private final boolean animation;
    private static final int SENSOR_COUNT = 20;
    public static final int FACETS = 24;

    protected FittingGeometry(boolean animation, double time) {
        this.animation = animation;
        this.t = time;
    }

    protected abstract void push();
    protected abstract void pop();
    protected abstract void translate(double x, double y, double z);
    protected abstract void scale(float x, float y, float z);
    protected abstract void rotate(Quaternionf rotation);
    protected abstract void box(double x, double y, double z, double w, double h, double d, int color);
    protected abstract void drum(double x, double low, double z, double r, double high, int color);
    protected abstract void band(double r, double y, double endR, double endY, int color, boolean split, double arc);
    protected abstract void glow();

    public final void draw(MonumentalKind kind, boolean variant) {
        switch (kind) {
            case ONION_COLLIDER_1TO1 -> calorimeter();
            case CONTAINMENT_DOME_1TO1 -> containment();
            case PROTON_GANTRY_1TO1 -> treatment();
            case JUNO_SPHERE_1TO1 -> observatory();
            case NTR_ROCKET_STAND_1TO1 -> testStand();
            case ADS_CORE_1TO1 -> transmuter();
            case LINAC_RING_1TO1 -> accelerator(false);
            case FUEL_CASCADE_1TO1 -> canyon();
            case CSNS_SPALLATION_1TO1 -> targetStation();
            case SSRF_UNDULATOR_1TO1 -> accelerator(true);
            case METROLOGY_HALL_1TO1 -> calibration();
            case PET_CT_SUITE_1TO1 -> scanner();
            case BUBBLE_CHAMBER_1TO1 -> bubble();
            case SUPER_K_TANK_1TO1 -> waterTank(variant ? 11 : 13, variant ? 6.05 : 7.12);
            case POUND_REBKA_TOWER_1TO1 -> redshift();
            case PENNING_TRAP_1TO1 -> electrodes();
            case WU_CRYOSTAT_1TO1 -> cryostat();
            case GAMMA_BUNKER_1TO1 -> labyrinth(variant ? 6 : 7, variant ? 4 : 5);
            case MMRTG_CHAMBER_1TO1 -> vacuum();
            case MUOGRAPHY_TELESCOPE_1TO1 -> telescope();
            case TRITIUM_TOWER_1TO1 -> column();
            case OKLO_REACTOR_1TO1 -> outcrop();
            case CP1_PILE_1TO1 -> graphite();
            case AMS_FACILITY_1TO1 -> spectrometer();
            case NEUTRON_SANS_1TO1 -> scattering();
            case UCN_BOTTLE_1TO1 -> bottle();
            case LIGO_KILONOVA_1TO1 -> interferometer();
            case SOLAR_CORE_1TO1 -> scintillator();
            case MSR_CHEMISTRY_LOOP_1TO1 -> saltLoop();
            case DIVERTOR_TESTBED_1TO1 -> testBed();
            case LEGEND_GE76_1TO1 -> germanium();
            case RADIOBIOLOGY_LAB_1TO1 -> microscope();
            case NUCLEAR_DESALINATION_1TO1 -> evaporator();
            case MRI_3T_SUITE_1TO1 -> {
                jacket(6, RIM, 0x26dfed);
                push();
                translate(0, 3, 0);
                rotate(rot.rotationX((float)toRadians(90)));
                flange(1.34, 1.69, -1.23, .28, RIM, 0x1edce4);
                flange(1.34, 1.69, .95, .28, RIM, 0x1edce4);
                band(1.4, -1, 1.4, 1, STEEL, true, PI);
                pop();
            }
            case MUON_G2_RING_1TO1 -> {
                jacket(4, STEEL, 0x8cfba6);
                flange(1.26, 1.89, 1.64, .29, STEEL, 0x62f8c2);
                band(1.84, 1.94, 1.84, 2.52, COIL_COPPER, true);
                flange(.32, .86, .03, .17, GRAPHITE, 0x8cfba6);
            }
            case ANEUTRONIC_FRC_1TO1 -> {
                jacket(6, GRAPHITE, 0xff9042);
                for (int i = 0; i < 5; i++) {
                    double y = .14 + i * 1.3;
                    flange(1.65, 1.92, y, .27, COIL_COPPER, 0xffad56);
                }
            }
            case ALPHA_G_TOWER_1TO1 -> {
                flange(.77, 1.91, .05, .47, STEEL, 0xff6ebe);
                flange(.99, 2.18, 8.02, .31, GRAPHITE, 0xf882ec);
                for (int i = 0; i < 4; i++) flange(1.23, 1.55, 1.31 + i * 1.71, .23, COIL_COPPER, 0xd67aff);
            }
            case HEAVY_WATER_TOWER_1TO1 -> {
                push();
                scale(1.6f, 1, 1);
                flange(1.49, 1.92, 7.01, .18, STEEL, 0x5cdeff);
                for (int i = 0; i < 3; i++) flange(1.26, 1.46, 1 + i * 2.3, .14, COIL_COPPER, 0xff9c3c);
                pop();
            }
            case NEP_THRUSTER_BAY_1TO1 -> {
                push();
                translate(0, 3, -1.5);
                rotate(rot.rotationX((float)toRadians(90)));
                flange(.23, 1.52, 0, .21, STEEL, 0x86f9ff);
                band(1.23, .2, .81, .79, GRAPHITE, true);
                band(.45, .2, .58, .79, 0x2c96c9, false);
                flange(.56, .89, .77, .18, COIL_COPPER, 0x29efff);
                pop();
            }
            case TH229_NUCLEAR_CLOCK_1TO1, SPI_MITIGATOR_1TO1 -> {
                boolean clock = kind == MonumentalKind.TH229_NUCLEAR_CLOCK_1TO1;
                int accent = clock ? 0xc096ff : 0x72edff;
                flange(2.29, 3.41, 6.01, .18, GRAPHITE, accent);
                push();
                translate(0, 3, 0);
                rotate(rot.rotationZ((float)toRadians(-90)));
                if (clock) {
                    flange(.86, 1.31, -2.46, .31, STEEL, accent);
                    flange(.86, 1.31, 2.15, .31, STEEL, accent);
                    for (int i = 0; i < 3; i++) flange(1.19, 1.32, -1.54 + i * 1.5, .08, GRAPHITE, accent);
                } else {
                    band(1.26, -2.5, .48, -.63, STEEL, true);
                    flange(.37, .68, -.8, .23, GRAPHITE, accent);
                    flange(1.88, 2.28, 2.22, .24, STEEL, accent);
                }
                pop();
            }
            case MEDICAL_CYCLOTRON_1TO1 -> {
                flange(2.14, 3.46, 6.01, .16, STEEL, 0x72d7ff);
                band(2.15, .04, 2.15, 2.33, STEEL, true);
                flange(.08, 2.23, 2.35, .23, GRAPHITE, 0x71fcff);
                band(2.21, 1.18, 2.21, 1.45, COIL_COPPER, false);
            }
        }
    }

    private void jacket(double h, int metal, int accent) {
        // Keep the two-block-high entry free. The upper jacket follows the outside of the voxel wall.
        band(3.84, 2.06, 3.84, h + .03, metal, true);
        band(3.86, h - .51, 3.86, h - .26, GRAPHITE, false);
        band(3.87, h - .46, 3.87, h - .41, accent, false);
        flange(1.69, 3.87, h + .02, .17, metal, accent);
        band(1.69, h + .02, 1.69, h - .6, GRAPHITE, true);
        band(2.31, h + .2, 2.54, h + .2, STEEL, false);
        band(2.34, h + .21, 2.43, h + .21, accent, true);
    }

    protected final void flange(double inner, double outer, double y, double height, int metal, int accent) {
        flange(inner, outer, y, height, metal, accent, 2 * PI);
    }

    protected void flange(double inner, double outer, double y, double height, int metal, int accent, double arc) {
        double top = y + height;
        double d = min((outer - inner) * .23, height * .35);
        band(inner, y, outer, y, GRAPHITE, false, arc);
        band(outer, y, outer, top - d, STEEL, false, arc);
        band(outer, top - d, outer - d, top, RIM, false, arc);
        band(outer - d, top, inner + d, top, metal, true, arc);
        band(inner + d, top, inner, top - d, accent, false, arc);
        band(inner, top - d, inner, y, GRAPHITE, false, arc);
    }

    /** Revolve an edge of the cross-section, shading the bevels and recessed panel joints. */
    private void band(double r, double y, double endR, double endY, int rgb, boolean split) {
        band(r, y, endR, endY, rgb, split, 2 * PI);
    }

    private void beam(double x, double y, double z, double u, double v, double w, double r, int color) {
        double dx = u-x, dy = v-y, dz = w-z, len = sqrt(dx*dx + dy*dy + dz*dz);
        if (len < .001) return;
        push();
        translate(x, y, z);
        rotate(rot.rotationTo(0, 1, 0, (float)dx, (float)dy, (float)dz));
        box(0, len/2, 0, 2*r, len + .2*r, 2*r, color);
        pop();
    }

    private void hoop(double r, double y, double thickness, int color) {
        band(r, y, r, y+thickness, color, false);
        band(r, y+thickness, r-thickness, y+thickness, color, false);
    }

    private void vertical(double x, double y, double z, double inner, double outer, double depth, int color, int edge) {
        push();
        translate(x, y, z);
        rotate(rot.rotationX((float)toRadians(90)));
        flange(inner, outer, 0, depth, color, edge);
        pop();
    }

    // Leave a walk-through cutout at the bottom of the detector endcaps.
    private void openEnd(double y, double z, double inner, double outer, int metal, int rim) {
        push();
        translate(0,y,z);
        rotate(rot.rotationX((float)toRadians(90)));
        rotate(rot.rotationY((float)toRadians(-120)));
        flange(inner,outer,0,.27,metal,rim,5*PI/3);
        pop();
    }

    private void brace(double x, double z, double low, double high, int count, int color) {
        for (int i = 0; i < count; i++) {
            double a = low + (high-low)*i/count, b = low + (high-low)*(i+1)/count;
            double side = i%2 == 0 ? z : -z;
            for (int sign : SIGNS) beam(sign*x, a, side, sign*x, b, -side, .115, color);
        }
    }

    private void ribs(double r, double y, double h, int color) {
        for (int i = 0; i < 8; i++) {
            double a = PI*i/4;
            for (int j = 0; j < 6; j++) {
                double b = PI*j/12, c = PI*(j+1)/12;
                beam(r*cos(a)*cos(b),y+h*sin(b),r*sin(a)*cos(b),
                        r*cos(a)*cos(c),y+h*sin(c),r*sin(a)*cos(c),.105,color);
            }
        }
    }

    private void calorimeter() {
        // The exposed front endcap reads from the beam bore outwards.
        openEnd(5.5,4.51,4.08,5.79,RED,WHITE);
        openEnd(5.5,3.56,3.24,4.39,IRON,CYAN);
        vertical(0,5.5,3.49,2.45,3.16,.26,COPPER,AMBER);
        vertical(0,5.5,2.54,1.49,2.41,.34,TEAL,CYAN);
        vertical(0,5.5,2.89,.69,1.33,.18,BLACK,WHITE);
        for (int i=0;i<12;i++) {
            if (i==9) continue;
            double a = i*PI/6;
            beam(4.5*cos(a),5.5+4.5*sin(a),4.83,5.57*cos(a),5.5+5.57*sin(a),4.83,.115,BLACK);
            box(5*cos(a),5.5+5*sin(a),4.98,.23,.23,.12,AMBER);
        }
        for (int s : SIGNS) box(s*4.9,2.1,0,.62,4.2,7,IRON);
    }

    private void containment() {
        band(8.02,3.13,8.02,10,0x9da9af,true);
        hoop(8.12,3.2,.3,IRON);
        hoop(8.15,9,.42,BLUE);
        hoop(8.18,9.46,.12,CYAN);
        for(int i=0;i<6;i++){
            double a=i*PI/12,b=(i+1)*PI/12;
            band(8.04*cos(a),10+7.27*sin(a),8.04*cos(b),10+7.27*sin(b),WHITE,true);
        }
        ribs(8.09,10,7.31,IRON);
        drum(0,17.23,0,1,17.57,BLUE);
        for(int s:SIGNS)box(1.8*s,1.6,7.55,.46,3.2,1.3,AMBER);
        box(0,3.32,7.83,4.2,.5,1.15,BLACK);
    }

    private void treatment() {
        openEnd(4.5,3.51,3.82,5.58,WHITE,0x14bebf);
        vertical(0,4.5,-3.87,3.86,5.53,.32,IRON,WHITE);
        for(int s:SIGNS) {
            box(4.7*s,1.35,0,1.2,2.7,7.4,TEAL);
            beam(4.9*s,5,3,4.9*s,5,-3,.24,IRON);
        }
        if (animation) {
            push();
            translate(0,4.5,0);
            rotate(rot.rotationZ((float)toRadians(48*sin(t*.32))));
            box(0,3.1,0,1.6,1.5,2.6,WHITE);
            drum(0,1.88,0,.55,2.48,TEAL);
            pop();
        }
        box(0,1.13,.6,1.46,.22,4.9,0x29bcb4);
    }

    private void observatory() {
        ribs(6,5.5,5.99,WHITE);
        for (int i=-2;i<=2;i++) {
            double a=i*PI/7, r=6*cos(a), y=5.5+6*sin(a);
            hoop(r,y,.14,i==0?CYAN:IRON);
            for(int j=0;j<16;j++){
                double theta=PI*(j+.5)/8;
                drum(r*cos(theta),y-.17,r*sin(theta),.19,y+.21,AMBER);
            }
        }
        for(int s:SIGNS) for(int v:SIGNS)
            beam(s*4.7,.1,v*4.7,s*3.65,5.52,v*3.65,.25,TEAL);
        drum(0,11,0,.78,12.5,WHITE);
        hoop(.87,12.12,.24,BLUE);
    }

    private void testStand() {
        brace(3.56,3,.4,11,4,RED);
        for(int s:SIGNS) box(s*3,11.3,0,1,.65,7.4,AMBER);
        box(0,11.7,-2.9,7.85,.54,.83,RED);
        band(1.92,1.15,.71,3.66,IRON,true);
        band(.71,3.66,1.78,4.74,COPPER,false);
        hoop(1.98,1.05,.17,BLACK);
        band(2.19,4.1,2.19,8.25,IRON,true);
        hoop(2.26,6.6,.36,AMBER);
        band(2.18,8.25,2.18,10.6,WHITE,false);
        band(2.18,10.6,.47,12.6,WHITE,false);
        for(int i=0;i<3;i++)hoop(2.23,4.22+i*.53,.14,COPPER);
    }

    private void transmuter() {
        flange(1.32,3.59,5,.35,IRON,AMBER);
        band(2.58,5.35,1.71,6.15,WHITE,true);
        for(int i=0;i<5;i++) {
            box(0,6.45+i*.84,0,3.66,.4,1.48,i%2==0?BLUE:TEAL);
            box(0,6.45+i*.84,.76,2.28,.13,.1,CYAN);
        }
        for(int s:SIGNS){
            drum(s*2.56,0,1.92,.47,6.72,COPPER);
            beam(s*2.56,6.68,1.92,s*1.35,6.68,0,.19,IRON);
        }
    }

    private void accelerator(boolean light) {
        double r = light ? 6.2 : 6.64;
        hoop(r+.48,2.07,.26,BLACK);
        hoop(r-.28,2.09,.25,IRON);
        hoop(r,2.24,.14,light ? AMBER : CYAN);
        for(int i=0;i<16;i++) {
            double a=2*PI*i/16;
            push();
            rotate(rot.rotationY((float)a));
            box(r,2.47,0,1.42,.54,1.14,light?GREEN:BLUE);
            box(r,2.78,0,1.03,.13,.42,WHITE);
            if (light && i%4==1) {
                box(r,2.48,-3.18,.45,.49,5.3,IRON);
                box(r,2.75,-3.18,.22,.1,4.9,AMBER);
            }
            pop();
        }
        if (animation) box(r*cos(t*2),2.88,r*sin(t*2),.41,.19,.41,CYAN);
        if(light) {
            for(int i=-4;i<=4;i++)box(i*.69,3.5,7,.54,.93,1.38,i%2==0?RED:BLUE);
        } else {
            for(int i=-5;i<=5;i++)box(i,2.27,7,.68,.51,1.36,i%2==0?COPPER:IRON);
            for(int s:SIGNS) {
                drum(3*s,0,0,.82,4.9,IRON);
                for(int i=0;i<5;i++)drum(3*s,2+i*.64,0,1,2.23+i*.64,COPPER);
            }
        }
    }

    private void canyon() {
        for(int i=0;i<3;i++){
            double x=-5+i*2;
            for(int j=-1;j<=1;j++) {
                drum(x,.12,j*3,.79,5.11,WHITE);
                drum(x,4.73,j*3,.85,5.02,BLUE);
                drum(x,5.11,j*3,.48,5.44,IRON);
            }
            beam(x,5.5,-3,x,5.5,3,.14,BLUE);
            for(int s:SIGNS) {
                drum(2+2*i,0,2*s,.81,6.17,TEAL);
                for(int j=1;j<=3;j++)drum(2+2*i,j*1.75,2*s,.84,j*1.75+.23,COPPER);
                drum(2+2*i,6.17,2*s,.32,6.68,IRON);
            }
        }
        for(int s:SIGNS)box(4,6.7,s*2,4.6,.3,.35,AMBER);
        box(-3,5.53,-3,4.4,.32,.43,IRON);
    }

    private void targetStation() {
        band(4.1,2.1,4.1,5.83,IRON,true);
        flange(1.78,4.26,6.01,.35,WHITE,RED);
        drum(0,5.77,0,1.36,6.67,BLACK);
        hoop(1.44,6.2,.29,RED);
        for(int i=0;i<8;i++) {
            push();
            rotate(rot.rotationY((float)toRadians(i*45)));
            box(5.58,2.55,0,3.02,.66,1.08,i%2==0?TEAL:BLUE);
            box(5.58,2.94,0,2.78,.15,.19,CYAN);
            box(7,1.64,0,.69,3.28,1.5,IRON);
            pop();
        }
    }

    private void calibration() {
        for(int i=-1;i<=1;i++) {
            double z=3.85*i;
            for(int s:SIGNS)beam(s*7.36,6,z,0,7.92,z,.21,IRON);
            box(0,6.24,z,14.56,.24,.25,WHITE);
            for(int j=-3;j<=3;j++)beam(1.86*j,6.3,z,1.86*j,7.9-abs(j)*.48,z,.072,AMBER);
        }
        box(0,8.04,0,.59,.28,10.28,BLUE);
        // Graduated scales and a travelling sight on the exposed comparator truss.
        box(0,6.33,5.63,13.89,.73,.23,WHITE);
        for(int i=-13;i<=13;i++) {
            double tick=i%5==0?.68:i%2==0?.45:.24;
            box(.5*i,6.66-tick*.5,5.77,.11,tick,.08,BLACK);
        }
        box(-2,6.97,5.65,1.48,.24,.65,BLUE);
        vertical(-2,7.46,5.43,.28,.53,.58,IRON,AMBER);
        vertical(-2,7.46,6.01,.02,.28,.09,TEAL,CYAN);
        for(int s:SIGNS){
            box(s*6.9,6.19,0,1.2,.37,10.85,TEAL);
            box(s*3.92,4.25,5.6,4.21,.48,.25,CYAN);
            box(s*1.75,1.7,5.59,.41,3.4,.46,AMBER);
        }
        box(0,3.42,5.73,4.5,.53,1.12,IRON);
        for(int i=-5;i<=5;i++)if (Math.abs(i)>1) box(i,2.25,1,.12,.5,.19,AMBER);
    }

    private void scanner() {
        vertical(0,2,.52,1.24,2.66,.55,WHITE,0x28cbb2);
        vertical(0,2,-3.98,1.25,2.68,.47,TEAL,WHITE);
        for(int s:SIGNS) {
            box(s*2.34,1.81,-1.5,.63,3.62,3.94,WHITE);
            box(s*2.68,2.31,-1.5,.09,.36,3.75,TEAL);
        }
        box(0,4.13,-1.5,3.82,.42,4.04,WHITE);
        box(0,4.37,-1.5,3.4,.11,.62,TEAL);
        // The console occupies the next cell. Stop the couch at the last support.
        box(0,1.08,.79,1.21,.25,3.21,BLUE);
        if (animation) box(1.87*cos(t),2+1.87*sin(t),1.1,.32,.32,.12,AMBER);
    }

    private void bubble() {
        // The dewar controls project into the lower ring. Leave a service notch
        // centred on +Z and keep the viewing port above the operator's head.
        push();
        rotate(rot.rotationY((float)toRadians(-120)));
        flange(1.49,3.56,.1,.83,COPPER,AMBER,5*PI/3);
        band(3.61,.34,3.61,.54,BLACK,false,5*PI/3);
        band(3.61,.54,3.41,.54,BLACK,false,5*PI/3);
        pop();
        flange(1.49,3.56,5.1,.83,COPPER,AMBER);
        hoop(3.61,5.34,.2,BLACK);
        vertical(0,3.63,2.51,1.13,1.57,.24,IRON,CYAN);
        for(int i=-1;i<=1;i++){
            drum(1.32*i,6,0,.49,6.8,BLACK);
            drum(1.32*i,6.8,0,.36,6.93,CYAN);
        }
    }

    private void waterTank(int height, double radius) {
        band(radius,3.12,radius,height,0x215479,true);
        for(int i=0;i<4;i++)hoop(radius+.05,3.16+i*(height-3.66)/3,.26,WHITE);
        flange(radius-2.74,radius+.12,height,.31,TEAL,CYAN);
        for(int i=0;i<SENSOR_COUNT;i++){
            double a=2*PI*i/SENSOR_COUNT;
            for(int j=1;j<=3;j++){
                double r=radius-3.15;
                drum(r*cos(a),height-1.57*j,r*sin(a),.26,height-1.57*j+.4,AMBER);
            }
        }
        box(0,height+.7,0,2*radius+.3,.58,.85,AMBER);
        if (animation) box(sin(t*.26)*3,height+1.17,0,1.66,.39,1.21,IRON);
    }

    private void redshift() {
        brace(2.57,2,0,18.6,6,WHITE);
        for(int i=0;i<4;i++) {
            double y=4.35*i+4;
            box(0,y,2.41,5.62,.42,.58,RED);
            for(int s:SIGNS)beam(2*s,y,2.21,0,y+2.18,2.21,.1,IRON);
        }
        drum(0,.5,0,.56,18,IRON);
        beam(0,.34,.57,0,18.64,.57,.073,AMBER);
        for(int s:SIGNS)box(2.05*s,19.43,0,.48,.86,4.58,RED);
        drum(0,19,0,.72,20.22,WHITE);
    }

    private void electrodes() {
        band(3.61,3.12,3.61,6,BLACK,true);
        hoop(3.67,3.22,.7,COPPER);
        hoop(3.71,4.03,.18,AMBER);
        flange(1.38,3.69,6,.3,IRON,AMBER);
        for(int i=0;i<3;i++) {
            flange(.63,1.19,5.86+i*.64,.32,COPPER,AMBER);
        }
        drum(0,5.86,0,.18,7.53,CYAN);
        for(int s:SIGNS)box(s*2.33,1.72,2.54,.51,3.44,.3,COPPER);
    }

    private void cryostat() {
        flange(.84,3.41,6.03,.4,WHITE,CYAN);
        band(2.56,6.44,1.15,7.35,TEAL,true);
        drum(0,7.31,0,.85,8.61,IRON);
        for(int i=0;i<4;i++)hoop(1,7.42+i*.3,.14,COPPER);
        for(int s:SIGNS){
            drum(s*2.65,.18,.8,.61,5.55,BLUE);
            beam(s*2.65,5.5,.8,s*2.65,6.95,.8,.16,WHITE);
            beam(s*2.65,6.95,.8,0,7.81,0,.16,WHITE);
        }
        vertical(0,4.43,2.52,.8,1.31,.37,WHITE,CYAN);
    }

    private void labyrinth(int h,int r) {
        for(int i=-r;i<=r;i+=2) {
            box(i,h+.18,0,.76,.36,2*r+1.06,IRON);
            box(i,h+.38,r-.85,.62,.1,1.52,AMBER);
        }
        for(int s:SIGNS) {
            box(s*r,h+.53,0,.44,.44,2*r+1.42,AMBER);
            box(s*r,h*.49,r+.62,.95,h*.98,.32,IRON);
        }
        box(0,h+1.1,0,2*r+.92,1.08,.67,AMBER);
        box(0,h+1.77,0,2.2,.35,1.18,BLACK);
        // Hoist and cable drums above the removable roof shielding.
        for(int s:SIGNS) {
            beam(s*1.72,h+1.62,0,s*.95,h+2.69,0,.19,IRON);
            vertical(s*.83,h+2.49,-.44,.21,.73,.91,BLACK,AMBER);
            vertical(s*.83,h+2.49,.47,.04,.21,.12,IRON,WHITE);
        }
        box(0,h+3.33,0,3.28,.17,1.34,AMBER);
        box(0,h*.62,r+.61,2*r,.6,.25,AMBER);
        for(int i=-r+1;i<r;i++)
            beam(i-.19,h*.62-.3,r+.78,i+.19,h*.62+.3,r+.78,.11,BLACK);
    }

    private void vacuum() {
        openEnd(3.68,3.54,1.84,2.91,IRON,AMBER);
        for(int s:SIGNS) {
            for(int i=0;i<6;i++)box(3.96*s,3.35,-2.65+i*1.08,1.12,5.24,.2,IRON);
            box(3.96*s,3.31,0,.23,.53,6.95,COPPER);
        }
        flange(1.72,3.38,6,.43,BLACK,AMBER);
        ribs(2.3,6.39,1.32,COPPER);
    }

    private void telescope() {
        brace(3.53,3,0,8,3,IRON);
        for(int j=0;j<3;j++) {
            double y=2.18+j*3;
            box(0,y,0,6.21,.28,6.21,TEAL);
            for(int i=-4;i<=4;i++) {
                double a=i*.64;
                box(a,y+.16,0,.48,.08,5.98,i%2==0?BLUE:CYAN);
            }
            for(int s:SIGNS)box(0,y,s*3.13,6.93,.32,.21,WHITE);
        }
        beam(-1,9,-1,1,1,1,.057,AMBER);
    }

    private void column() {
        brace(2.58,2,0,12,4,TEAL);
        drum(0,.25,0,1.42,12.18,WHITE);
        for(int i=0;i<8;i++)hoop(1.58,.52+i*1.52,.27,i%2==0?BLUE:CYAN);
        for(int s:SIGNS) {
            drum(s*1.3,0,2.55,.29,13.57,COPPER);
            beam(s*1.3,13.5,2.55,0,13.55,0,.25,COPPER);
        }
        drum(0,13,0,.84,14.52,BLUE);
    }

    private void outcrop() {
        // Broken sediment horizons and a water seam, deliberately unlike a built vessel.
        for(int i=0;i<12;i++) {
            push();
            rotate(rot.rotationY((float)toRadians(i*30)));
            double h=4.8+1.42*sin(i*2.37);
            if(i!=0) {
                box(0,h*.5,3.31,1.91,h,1.21,0x925532);
                box(0,h*.62,3.93,1.93,.65,.48,0xba8950);
                box(0,h*.32,3.82,2.02,.36,.61,0x473332);
                box(0,h+.15,3.27,1.91,.36,1.29,0x71834a);
            }
            box(0,6.13,2.86,1.59,.31,1.49,0x765039);
            pop();
        }
        for(int s:SIGNS)beam(1.65*s,.2,3.35,2.87*s,4.41,2.88,.18,0x4099b3);
    }

    private void graphite() {
        for(int s:SIGNS) {
            for(int z=-3;z<=3;z+=2)box(3.58*s,3.21,z,.31,6.42,.4,WOOD);
            for(int j=0;j<3;j++)box(3.73*s,1+j*2,0,.28,.24,7.11,0xcd8e4c);
            beam(3.92*s,.2,-3,3.92*s,5.66,3,.16,WOOD);
            for(int j=0;j<3;j++){
                box(0,2.67+j*.86,3.61*s,7.85,.28,.27,WOOD);
                box(-1.7+j*1.61,3.05+j*.85,3.96*s,.18,.18,1.75,WHITE);
            }
        }
        for(int j=-2;j<=2;j++)box(0,6.22,j,5.02,.43,.85,BLACK);
        box(0,6.62,0,3.38,.37,3.12,0x353638);
    }

    private void spectrometer() {
        for(int s:SIGNS) {
            box(s*2,2.34,.44,1.31,.66,4.66,s<0?BLUE:TEAL);
            for(int i=0;i<5;i++)box(s*2,2.36,1.94-i*.79,1.65,1.04,.24,COPPER);
            vertical(2*s,2.36,2.24,.29,.88,.27,WHITE,CYAN);
        }
        for(int j=0;j<2;j++) {
            push();
            translate(0,4.09+j*.57,-1.76);
            band(2.59,0,2.59,.5,j==0?RED:IRON,true,PI);
            band(2.59,.5,1.04,.5,j==0?BLACK:RED,false,PI);
            pop();
        }
        box(0,4.31,-2.97,4.93,.59,.87,RED);
    }

    private void scattering() {
        push();
        translate(0,2.66,-3.42);
        rotate(rot.rotationX((float)toRadians(90)));
        band(2.41,0,1.53,5.59,TEAL,true);
        for(int i=0;i<6;i++)hoop(2.5-i*.166,.17+i*1.05,.23,WHITE);
        pop();
        vertical(0,2.66,2.26,.72,1.72,.42,IRON,CYAN);
        vertical(0,2.66,2.69,.34,.71,.21,BLACK,AMBER);
        box(0,4.59,-3.76,5.48,.45,1.41,IRON);
    }

    private void bottle() {
        band(3.61,2.18,3.61,5.21,0x304a66,true);
        for(int i=0;i<4;i++)hoop(3.69,2.39+i*.71,.29,i%2==0?COPPER:RED);
        flange(1.22,3.59,6,.31,WHITE,BLUE);
        band(2.1,6.34,.94,7.17,TEAL,false);
        hoop(1.06,7.19,.26,CYAN);
        for(int s:SIGNS)beam(1.61*s,6.43,0,1.61*s,7.52,0,.12,IRON);
        box(0,7.55,0,3.48,.21,.29,BLACK);
    }

    private void interferometer() {
        // Perpendicular optical arms above the vacuum ducts.
        beam(-4,2.49,-3,4,2.49,-3,.37,WHITE);
        beam(-4,2.49,-3,-4,2.49,2,.37,WHITE);
        beam(-4,2.89,-3,4,2.89,-3,.055,RED);
        beam(-4,2.89,-3,-4,2.89,2,.055,RED);
        for(int i=0;i<7;i++)box(-3+i,2.46,-3,.17,1.1,1.05,BLUE);
        for(int i=0;i<4;i++)box(-4,2.46,-2+i,1.05,1.1,.17,BLUE);
        for(int s:SIGNS){
            drum(4*s,1.9,-3,.88,4.16,IRON);
            drum(4*s,4.16,-3,.68,4.39,CYAN);
            drum(4*s,1.9,2,.87,3.32,IRON);
        }
        for(int i=0;i<=4;i++) {
            box(-4,2.63,i-2,1.22,.92,.74,WHITE);
            box(-4,3.11,i-2,.94,.09,.16,BLUE);
        }
        beam(-4,3.54,-3,4,3.54,-3,.088,RED);
        beam(-4,3.54,-3,-4,3.54,2,.088,RED);
        box(-4,3.54,-3,.55,.65,.55,CYAN);
        beam(-3.49,3.5,-2.48,-1.26,3.5,-.25,.095,AMBER);
        box(-.94,3.5,.12,.73,1.11,.58,BLACK);
        beam(-.94,0,.12,-.94,3.5,.12,.14,IRON);
    }

    private void scintillator() {
        band(3.95,2.22,3.95,6,0x253c61,true);
        hoop(4.02,2.37,.23,AMBER);
        hoop(4.02,5.58,.31,COPPER);
        ribs(3.97,6,2.73,COPPER);
        if (!animation) return;
        push();
        translate(0,6.81,0);
        glow();
        for(int i=0;i<12;i++){
            double a=PI*i/6+t*.17;
            box(2.31*cos(a),.29*sin(3*a),2.31*sin(a),.33,.34,.33,0xff7c2a);
        }
        pop();
    }

    private void saltLoop() {
        brace(2.55,2,0,7,3,TEAL);
        for(int s:SIGNS) {
            drum(1.12*s,.34,0,.81,6.49,s<0?IRON:TEAL);
            for(int i=0;i<4;i++)drum(1.12*s,.7+i*1.68,0,.93,1+i*1.68,COPPER);
            beam(1.12*s,6.48,0,1.12*s,7.62,0,.25,AMBER);
            beam(1.12*s,3.34,0,1.12*s,3.34,2.69,.24,BLUE);
        }
        beam(-1.12,7.62,0,1.12,7.62,0,.25,AMBER);
        beam(-1.12,3.34,2.69,1.12,3.34,2.69,.24,BLUE);
        drum(.2,7.42,0,.46,8.13,IRON);
        // Offset expansion pots and two exposed return bends on opposite sides.
        for (int s : SIGNS) {
            int tube=s<0?COPPER:BLUE;
            double x=s*3.03, top=s<0?8.18:7.39;
            drum(x,1.32,.71,.58,top,TEAL);
            drum(x,top,.71,.66,top+.24,WHITE);
            for(int i=0;i<4;i++)drum(x,1.4+i*1.58,.71,.64,1.64+i*1.58,tube);
            beam(x,top+.24,.71,x,top+.84,.71,.18,tube);
            beam(x,top+.84,.71,s*1.12,top+.84,.71,.18,tube);
            beam(s*1.12,top+.84,.71,s*1.12,7.34,0,.18,tube);
            beam(x,1.48,.71,x,1.48,2.9,.19,tube);
            beam(x,1.48,2.9,x,4.49,2.9,.19,tube);
            beam(x,4.49,2.9,s*1.24,4.49,2.9,.19,tube);
            beam(s*1.24,4.49,2.9,s*1.24,3.34,2.69,.19,tube);
            vertical(x,3.18,3.03,.29,.47,.16,AMBER,WHITE);
            box(x,3.18,3.1,.76,.11,.18,AMBER);
            box(x,3.18,3.1,.11,.76,.18,AMBER);
        }
    }

    private void testBed() {
        flange(1.7,3.96,6,.28,IRON,CYAN);
        for(int s:SIGNS) {
            for(int i=-3;i<=3;i++)beam(.21*s,6.52,i*.52,2.14*s,7.74,i*.52,.22,0x485061);
            box(2.22*s,7.72,0,.34,.35,4.04,COPPER);
            box(2.76*s,4.46,2.85,.88,2.94,1.21,IRON);
        }
        beam(0,6.56,-1.93,0,6.56,1.93,.18,0xff7d41);
        beam(0,6.73,-1.93,0,6.73,1.93,.065,0xffdf74);
    }

    private void germanium() {
        band(4.1,2.51,4.1,5.87,0x234764,true);
        hoop(4.17,2.57,.31,COPPER);
        flange(1.79,4.27,6,.37,WHITE,TEAL);
        for(int i=0;i<6;i++) {
            double a=i*PI/3;
            double x=1.3*cos(a),z=1.3*sin(a);
            drum(x,5.63,z,.11,8.71,COPPER);
            for(int j=0;j<3;j++)drum(x,6.43+j*.66,z,.4,6.9+j*.66,j%2==1?VIOLET:COPPER);
        }
        drum(0,8.71,0,1.88,8.95,IRON);
        drum(0,8.95,0,.51,9.66,WHITE);
    }

    private void microscope() {
        for(int s:SIGNS){
            box(2.87*s,6.25,0,1.24,.52,5.35,TEAL);
            box(3.51*s,4.43,0,.39,3.91,4.68,WHITE);
        }
        box(0,6.08,-1.98,5.86,.24,.79,IRON);
        beam(-2.71,6.56,-1.47,-2.71,8.86,-1.47,.44,WHITE);
        beam(-2.71,8.86,-1.47,0,8.86,0,.39,WHITE);
        drum(0,7.71,0,.62,9.41,BLACK);
        drum(0,7.41,0,.4,7.72,COPPER);
        drum(0,6.04,0,1.29,6.41,TEAL);
        drum(0,6.41,0,.99,6.56,0x59e7bb);
        beam(0,6.52,0,0,7.49,0,.067,CYAN);
        box(0,6,-.81,1,.17,2.71,IRON);
        box(0,4.16,2.62,6.31,.35,.26,TEAL);
    }

    private void evaporator() {
        for(int i=0;i<3;i++) {
            double x=2.23*(i-1), h=9-i*.69;
            drum(x,6,-.36,.98,h,WHITE);
            drum(x,h,-.36,1.06,h+.29,TEAL);
            drum(x,h+.29,-.36,.33,h+.7,IRON);
            beam(x,h-.58,-.36,x,h-.58,2.3,.165,BLUE);
            beam(x,h-.58,2.3,x,6.38,2.3,.165,BLUE);
        }
        box(0,6.29,2.29,5.38,.44,.5,CYAN);
        for(int s:SIGNS){
            box(3.56*s,3.87,0,.36,4.32,5.81,TEAL);
            for(int i=0;i<5;i++)box(3.77*s,2.24+i*.82,0,.26,.29,5.74,WHITE);
        }
        box(0,4.34,3.56,6.91,.55,.22,BLUE);
    }
}
