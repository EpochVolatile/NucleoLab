package com.nucleolab.frontier;

import com.nucleolab.machine.InstrumentBlock;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static net.minecraft.world.level.block.Blocks.*;

/**
 * Physical exhibits in the same local frame as the original demonstrations.
 * One unit is a block. The original consoles retain their addresses and setup.
 * Parts are ordinary blocks, including the cutaways, bridges and sample ports.
 */
public final class HumanScaleLayout {
    public record Plan(Map<BlockPos,BlockState> blocks, Map<BlockPos,Block> hardware,
                       int left, int right, int height, int depth) {
        public int width() { return right - left + 1; }
    }

    private static final Map<MonumentalKind,Plan> ORIGINAL = new ConcurrentHashMap<>();
    private static final Map<MonumentalKind,Plan> REFERENCE = new ConcurrentHashMap<>();
    private static final Map<MonumentalKind,Plan> ALL = new ConcurrentHashMap<>();
    private static final Map<MonumentalKind,Plan> CURRENT = new ConcurrentHashMap<>();
    private static final Map<MonumentalKind,Plan> EXHIBITS = new ConcurrentHashMap<>();
    public static Plan of(MonumentalKind kind) {
        return SurveyHalls.revised(kind) ? EXHIBITS.computeIfAbsent(kind, k -> SurveyHalls.draw(k, earlier(k))) : earlier(kind);
    }

    static Plan earlier(MonumentalKind kind) {
        return CURRENT.computeIfAbsent(kind,k -> ArchiveHalls.revised(k) ? ArchiveHalls.draw(k)
                : IndustrialHalls.revised(k) ? IndustrialHalls.draw(k)
                : BeamlineHalls.revised(k) ? BeamlineHalls.draw(k)
                : ParticleHalls.revised(k) ? ParticleHalls.draw(k)
                : PlasmaHalls.revised(k) ? PlasmaHalls.draw(k) : k==MonumentalKind.MEDICAL_CYCLOTRON_1TO1
                ? FacilityLayout.uprightCyclotron() : ClinicalRooms.revised(k) ? ClinicalRooms.draw(k) : FacilityLayout.upgrade(k,prior(k)));
    }

    public static Plan prior(MonumentalKind kind) {
        return ALL.computeIfAbsent(kind, k -> new HumanScaleLayout(k).build(false, true));
    }

    /** Earlier blue plinths keep their drawings, including the 32 unmodified halls in 23.7. */
    public static Plan reference(MonumentalKind kind) {
        return REFERENCE.computeIfAbsent(kind, k -> new HumanScaleLayout(k).build(false, false));
    }

    /** 23.4 worlds keep their original positions and their own repair drawings. */
    public static Plan original(MonumentalKind kind) {
        return ORIGINAL.computeIfAbsent(kind, k -> new HumanScaleLayout(k).build(true, false));
    }

    private static final Block DARK = POLISHED_DEEPSLATE, STEEL = POLISHED_ANDESITE,
            PALE = SMOOTH_QUARTZ, WHITE = WHITE_CONCRETE, BLUE = BLUE_TERRACOTTA,
            TEAL = CYAN_CONCRETE, COPPER = WAXED_CUT_COPPER, GLASS = LIGHT_BLUE_STAINED_GLASS,
            AMBER = YELLOW_TERRACOTTA, LIGHT = SEA_LANTERN, RED = RED_CONCRETE;
    private static final int[] SIDES = {-1, 1};
    private final Map<BlockPos,BlockState> blocks = new LinkedHashMap<>();
    private final Map<BlockPos,Block> hardware = new LinkedHashMap<>();
    private final MonumentalKind kind;
    private final MonumentalLayout.Plan classroom;
    private final Block[] parts;
    private int half = 6, end = 16, focus = 10;

    private HumanScaleLayout(MonumentalKind kind) {
        this.kind = kind;
        classroom = MonumentalLayout.of(kind);
        parts = new Block[kind.requiredSubsystems];
        for (var state : classroom.blocks().values()) {
            int bit = MonumentalScanner.matchBit(kind, state.getBlock());
            if (bit >= 0 && !state.hasBlockEntity() && parts[bit] == null) parts[bit] = state.getBlock();
        }
    }

    private void put(int x, int y, int z, Block block) {
        var p = new BlockPos(x,y,z);
        blocks.put(p,block.defaultBlockState());
        hardware.put(p,block);
    }

    private void box(int x, int y, int z, int w, int h, int d, Block block) {
        for (int j=0; j<h; j++) for (int k=0; k<d; k++) for (int i=0; i<w; i++)
            put(x+i,y+j,z+k,block);
    }

    private void trim(int x, int y, int z, Block block) {
        blocks.putIfAbsent(new BlockPos(x,y,z),block.defaultBlockState());
    }

    private void stair(int x,int y,int z) {
        blocks.put(new BlockPos(x,y,z),SMOOTH_QUARTZ_STAIRS.defaultBlockState()
                .setValue(StairBlock.FACING,Direction.SOUTH));
    }

    // Odd diameters have a centre pixel, even diameters straddle a grid line.
    private void circle(int x,int y,int z,int diameter,int wall,boolean vertical,Block block) {
        double r=diameter*.5, inner=Math.max(0,r-wall);
        for (int i=0;i<diameter;i++) for (int j=0;j<diameter;j++) {
            double u=i+.5-r, v=j+.5-r, q=u*u+v*v;
            if (q>r*r || q<inner*inner) continue;
            int a=i-diameter/2, b=j-diameter/2;
            put(x+a,vertical?y:y+b,vertical?z+b:z,block);
        }
    }

    private void drum(int x,int y,int z,int diameter,int height,Block block) {
        for (int k=0;k<height;k++) circle(x,y+k,z,diameter,
                k==0 || k==height-1 ? diameter : 1,true,block);
    }

    private void hoop(int x,int y,int z,int diameter,int wall,Block block) {
        circle(x,y,z,diameter,wall,false,block);
    }

    private void beam(int from,int to,int y,int z,Block pipe,Block magnet) {
        for(int x=from;x<=to;x++) {
            int i=x-from;
            if(i%6==1 || i%6==2) {
                box(x,y-1,z-1,1,3,3,magnet);
                if(y>2) box(x,1,z,1,y-2,1,DARK);
            }
            put(x,y,z,pipe);
            if(i%6==4) {
                put(x,y+1,z,AMBER);
                box(x,1,z,1,y-1,1,STEEL);
            }
        }
    }

    private void portal(int x,int z,int span,int top,Block paint) {
        for(int s:SIDES) {
            int dx=x+s*span;
            box(dx,1,z,1,top-1,1,STEEL);
            put(dx,1,z,DARK);
            put(dx,top-1,z,LIGHT);
            put(dx-s,top-1,z,paint);
        }
        box(x-span,top,z,span*2+1,1,1,paint);
    }

    private void bay(int radius,int depth,int center) {
        half=radius;
        end=depth;
        focus=center;
    }

    private Plan build(boolean original, boolean current) {
        if (original || !referenceModel()) switch (kind) {
            case ONION_COLLIDER_1TO1 -> collider();
            case CONTAINMENT_DOME_1TO1 -> containment();
            case PROTON_GANTRY_1TO1 -> gantry();
            case JUNO_SPHERE_1TO1 -> sphere(35,41);
            case NTR_ROCKET_STAND_1TO1 -> rocket();
            case ADS_CORE_1TO1 -> transmuter();
            case LINAC_RING_1TO1 -> accelerator();
            case FUEL_CASCADE_1TO1 -> processHall();
            case CSNS_SPALLATION_1TO1 -> spallation();
            case SSRF_UNDULATOR_1TO1 -> lightSource();
            case METROLOGY_HALL_1TO1 -> calibration();
            case PET_CT_SUITE_1TO1 -> scanner(false);
            case BUBBLE_CHAMBER_1TO1 -> bubbleChamber();
            case SUPER_K_TANK_1TO1 -> waterTank();
            case POUND_REBKA_TOWER_1TO1 -> gravityTower();
            case PENNING_TRAP_1TO1 -> trap();
            case WU_CRYOSTAT_1TO1 -> lowTemperature();
            case GAMMA_BUNKER_1TO1 -> bunker();
            case MMRTG_CHAMBER_1TO1 -> thermalVacuum();
            case MUOGRAPHY_TELESCOPE_1TO1 -> telescope();
            case TRITIUM_TOWER_1TO1 -> distillation(false);
            case OKLO_REACTOR_1TO1 -> seam();
            case CP1_PILE_1TO1 -> pile();
            case AMS_FACILITY_1TO1 -> spectrometer();
            case NEUTRON_SANS_1TO1 -> scattering();
            case UCN_BOTTLE_1TO1 -> neutronBottle();
            case MUON_G2_RING_1TO1 -> muonRing();
            case ALPHA_G_TOWER_1TO1 -> verticalTrap();
            case LIGO_KILONOVA_1TO1 -> interferometer();
            case SOLAR_CORE_1TO1 -> sphere(9,14);
            case MEDICAL_CYCLOTRON_1TO1 -> cyclotron();
            case MSR_CHEMISTRY_LOOP_1TO1 -> saltLoop();
            case DIVERTOR_TESTBED_1TO1 -> divertor();
            case LEGEND_GE76_1TO1 -> germanium();
            case NEP_THRUSTER_BAY_1TO1 -> propulsion();
            case SPI_MITIGATOR_1TO1 -> tokamak();
            case MRI_3T_SUITE_1TO1 -> scanner(true);
            case RADIOBIOLOGY_LAB_1TO1 -> microbeam();
            case TH229_NUCLEAR_CLOCK_1TO1 -> clock();
            case HEAVY_WATER_TOWER_1TO1 -> distillation(true);
            case ANEUTRONIC_FRC_1TO1 -> fieldReversed();
            case NUCLEAR_DESALINATION_1TO1 -> cogeneration();
        }

        // Work aprons and access stairs are optional for structural recognition.
        for(int x=-half;x<=half;x++) for(int z=2;z<=end;z++) {
            // Long beamlines and rings use service aprons rather than a solid
            // rectangular slab. Continue the pavement under raised equipment.
            if (half>28 && !blocks.containsKey(new BlockPos(x,1,z))) {
                boolean pave=switch (kind) {
                    case LINAC_RING_1TO1 -> x>=-36 && x<=20 && (x>=-20 || z<=26);
                    case LIGO_KILONOVA_1TO1 -> Math.abs(z-focus)<=3 || Math.abs(x+30)<=3 && z>=focus
                            || Math.abs(x)<=3 && z<focus;
                    default -> Math.abs(x)<=3 || Math.abs(z-focus)<=2 && Math.abs(x)<=31;
                };
                if (!pave) continue;
            }
            Block b=SMOOTH_STONE;
            if (Math.abs(x)==half || z==end) b=DARK;
            else if (Math.abs(x)==half-1 || z==2) b=(x+z)%6==0 ? LIGHT : STEEL;
            else if (Math.abs(x)==2 && z<focus) b=z%4==0 ? AMBER : DEEPSLATE_TILES;
            else if (Math.floorMod(x,6)==0 || z%6==0) b=POLISHED_ANDESITE;
            trim(x,0,z,b);
        }
        for (int x=-2;x<=2;x++) stair(x,0,1);
        // The directional inlay belongs to the console plinth. It records the
        // construction frame without a block entity, world flag or saved index.
        Block inlay = original ? CYAN_GLAZED_TERRACOTTA
                : current && equipment() ? LIGHT_BLUE_GLAZED_TERRACOTTA : BLUE_GLAZED_TERRACOTTA;
        classroom.blocks().forEach((p,s) -> {
            if (!(s.getBlock() instanceof InstrumentBlock)) return;
            blocks.put(p,s);
            hardware.put(p,s.getBlock());
            blocks.put(p.below(),inlay.defaultBlockState()
                    .setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH));
            hardware.put(p.below(),inlay);
        });
        if(!original && current) ExhibitionShell.draw(kind,blocks,half,end);
        int left=Integer.MAX_VALUE,right=Integer.MIN_VALUE,height=0,depth=0;
        for(var p:blocks.keySet()) {
            left=Math.min(left,p.getX());
            right=Math.max(right,p.getX());
            height=Math.max(height,p.getY()+1);
            depth=Math.max(depth,p.getZ());
        }
        return new Plan(Collections.unmodifiableMap(blocks), Collections.unmodifiableMap(hardware),
                left,right,height,depth);
    }

    // Rounded reference envelopes are unchanged. Keep the visitor aisles clear
    // and keep the two previous drawings available for repairs in older saves.
    private boolean equipment() {
        switch (kind) {
            case ONION_COLLIDER_1TO1 -> {
                // Front endcap pulled out on rails, with an open beam aperture.
                for (int s : SIDES) {
                    box(s*5,1,5,1,1,23,STEEL);
                    box(s*5,2,5,1,5,1,DARK);
                    box(s*9,1,10,1,3,5,BLUE);
                    box(s*9,4,10,1,1,5,TEAL);
                    box(s*9,4,14,3,1,1,COPPER);
                }
                hoop(0,10,5,13,1,RED);
                hoop(0,10,5,11,1,parts[5]);
                hoop(0,10,5,9,1,parts[3]);
                for (int z : new int[]{6,28,29}) put(0,10,z,GLASS);
            }
            case CONTAINMENT_DOME_1TO1 -> {
                // Paired return legs, elevated service decks and a polar crane.
                for (int s : SIDES) {
                    box(Math.min(s*8,0),10,focus-3,9,1,1,COPPER);
                    box(8*s,10,focus-2,1,1,3,COPPER);
                    box(0,10,focus-2,1,1,2,COPPER);
                    box(8*s-1,7,focus-4,3,3,2,parts[2]);
                    circle(8*s,15,focus,9,1,true,STEEL);
                    box(12*s,15,focus,1,15,1,TEAL);
                    box(Math.min(8*s,12*s),29,focus,5,1,1,parts[1]);
                    box(15*s,39,focus-8,1,1,17,DARK);
                }
                box(-15,40,focus-2,31,1,1,AMBER);
                box(-15,40,focus+2,31,1,1,AMBER);
                box(-2,41,focus-2,5,1,5,STEEL);
                box(0,33,focus,1,8,1,IRON_BARS);
                put(0,32,focus,AMBER);
            }
            case PROTON_GANTRY_1TO1 -> {
                // Rear transport, turning yoke and a two-sided imaging pair.
                box(-6,7,16,7,1,1,COPPER);
                for (int x : new int[]{-6,-3}) {
                    box(x,1,16,1,6,1,STEEL);
                    box(x,6,15,1,3,3,parts[1]);
                }
                box(0,7,15,3,1,2,parts[1]);
                put(2,8,15,parts[1]);
                for (int s : SIDES) {
                    box(s*3,2,9,1,1,3,STEEL);
                    box(s*2,3,9,1,2,2,WHITE);
                    put(s*2,4,9,TEAL);
                }
                put(0,5,8,COPPER);
            }
            case JUNO_SPHERE_1TO1 -> {
                // Cutaway pool rim, access bridge and overhead tracker planes.
                for (int y=2;y<=6;y++) circle(0,y,focus,44,1,true,y==6?TEAL:parts[2]);
                for (int s : SIDES) {
                    box(22*s,1,focus,1,45,1,STEEL);
                    box(22*s,45,focus-6,1,1,13,AMBER);
                }
                for (int z=focus-6;z<=focus+6;z+=6) {
                    box(-22,46,z,45,1,1,DARK);
                    for (int x=-19;x<=19;x+=2) box(x,47,z-1,1,1,3,parts[1]);
                }
            }
            case ADS_CORE_1TO1 -> {
                // Equipment racks beside the linac and a cutaway service gallery.
                for (int x=-94;x<=98;x+=12) {
                    box(x,1,focus-3,3,3,1,WHITE);
                    box(x,3,focus-3,3,1,1,TEAL);
                    box(x+1,3,focus-2,1,1,2,COPPER);
                }
                for (int y : new int[]{5,10}) circle(107,y,focus,11,1,true,STEEL);
                for (int s : SIDES) box(107,1,focus+5*s,1,10,1,TEAL);
            }
            case LINAC_RING_1TO1 -> {
                // Bridge the cyclotron outlet to the ring, with a real dump
                // on a branch within the ring console's detection radius.
                box(-12,3,16,1,1,14,parts[0]);
                box(-12,2,29,6,1,1,parts[0]);
                for (int z : new int[]{18,22,26}) {
                    box(-12,1,z,1,2,1,STEEL);
                    put(-12,4,z,parts[1]);
                }
                box(7,2,13,1,1,17,parts[0]);
                for (int z=15;z<27;z+=4) put(7,1,z,STEEL);
                box(6,1,10,3,3,3,com.nucleolab.accelerator.AcceleratorContent.BEAM_DUMP_SHIELD.get());
                box(6,4,10,3,1,3,AMBER);
            }
            case FUEL_CASCADE_1TO1 -> {
                // Museum mock-up. Suspended crane cabs, glazed viewing gallery
                // and sealed display bays, without reproducing plant piping.
                for (int x : new int[]{-90,6,80}) {
                    box(x,25,12,3,3,2,TEAL);
                    box(x,26,12,3,1,1,GLASS);
                    box(x,21,15,3,1,3,AMBER);
                }
                for (int x=-144;x<=144;x+=16) {
                    box(x-4,1,11,9,1,1,DARK);
                    box(x-4,2,11,9,5,1,GLASS);
                    box(x-4,7,11,9,1,1,TEAL);
                    for (int s : SIDES) box(x+4*s,2,11,1,5,1,STEEL);
                    put(x,6,11,LIGHT);
                }
            }
            case CSNS_SPALLATION_1TO1 -> {
                // Tie extraction to the target and expose the guide ends.
                box(-36,2,focus,7,1,1,parts[1]);
                for (int x : new int[]{-35,-32}) put(x,1,focus,STEEL);
                for (int j=-3;j<=3;j++) {
                    double a=j*Math.PI/7;
                    int x=(int)Math.round(Math.sin(a)*27), z=focus+(int)Math.round(Math.cos(a)*27);
                    put(x,3,z,GLASS);
                    put(x,4,z,TEAL);
                    put(x,5,z,LIGHT);
                }
                box(-16,2,18,1,1,3,parts[1]);
                box(-16,3,19,1,1,2,COPPER);
            }
            case SSRF_UNDULATOR_1TO1 -> {
                // Distinct optics housings on each of the seven tangents.
                for (int j=0;j<7;j++) {
                    double a=j*Math.PI*2/7;
                    for (int k : new int[]{12,20}) {
                        int x=(int)Math.round(Math.sin(a)*68+Math.cos(a)*k);
                        int z=focus+(int)Math.round(Math.cos(a)*68-Math.sin(a)*k);
                        box(x-1,3,z-1,3,1,3,TEAL);
                        put(x,4,z,AMBER);
                        put(x,1,z,STEEL);
                    }
                }
                box(-13,1,focus-4,25,1,1,STEEL);
                for (int x=-12;x<=10;x+=4) box(x,2,focus-4,2,2,1,BLUE);
            }
            case METROLOGY_HALL_1TO1 -> {
                // Rail carriage, detector head and a movable shadow-cone stand.
                box(-1,3,18,3,1,1,TEAL);
                put(0,4,18,parts[2]);
                put(0,5,18,COPPER);
                box(0,3,13,1,2,1,STEEL);
                box(0,5,12,1,1,3,DARK);
                put(0,5,15,AMBER);
                for (int s : SIDES) {
                    box(5*s,1,19,1,4,3,WHITE);
                    put(5*s,4,19,BLUE);
                    box(5*s,5,19,1,1,3,TEAL);
                }
            }
            default -> experimentalEquipment();
        }
        return true;
    }

    // The remaining reference halls in 23.8. Keep the old blue drawings
    // intact. Each installation has a physical readout lamp and its own
    // service equipment. Only the lamp's lit state changes when operating.
    private void pilot(int x, int y, int z) { put(x,y,z,WAXED_COPPER_BULB); }

    private void experimentalEquipment() {
        switch (kind) {
            case NTR_ROCKET_STAND_1TO1 -> {
                // Thrust stand load head, deflector and a remote service mast.
                box(-1,9,9,3,1,1,STEEL);
                for (int s : SIDES) {
                    box(s*2,1,8,1,2,5,DARK);
                    box(s*3,5,9,1,1,3,TEAL);
                }
                box(3,1,7,1,9,1,BLUE);
                box(1,9,7,3,1,4,COPPER);
                box(-1,1,6,3,1,4,STEEL);
                pilot(3,6,6);
            }
            case PET_CT_SUITE_1TO1 -> {
                // Split gantry backs expose the crystal readout and CT arch.
                hoop(0,2,10,3,1,parts[1]);
                for (int s : SIDES) {
                    put(s,2,8,TEAL);
                    put(s*2,1,10,STEEL);
                    box(s*2,2,10,1,1,2,WHITE);
                }
                box(2,1,5,2,1,1,DARK);
                put(3,2,5,BLUE);
                pilot(2,2,5);
            }
            case BUBBLE_CHAMBER_1TO1 -> {
                // Stereo camera pair, upper piston and pressure head.
                for (int s : SIDES) {
                    box(3*s,1,7,1,4,1,STEEL);
                    box(3*s,5,7,1,1,2,DARK);
                    put(s*2,5,8,GLASS);
                }
                box(0,6,10,1,4,1,COPPER);
                circle(0,7,10,3,1,true,STEEL);
                pilot(3,4,6);
            }
            case SUPER_K_TANK_1TO1 -> {
                // Two circular fields of photo-detectors and calibration ports.
                for (int x=-16;x<=16;x+=2) for (int z=-16;z<=16;z+=2) {
                    if (x*x+z*z>270) continue;
                    put(x,2,focus+z,parts[0]);
                    if (z>=2) put(x,40,focus+z,parts[0]);
                }
                for (int s : SIDES) {
                    box(s*7,29,focus,1,12,1,STEEL);
                    put(s*7,28,focus,LIGHT);
                    box(13*s,1,focus-16,1,8,1,TEAL);
                }
                pilot(13,5,focus-17);
            }
            case POUND_REBKA_TOWER_1TO1 -> {
                // Source drive and receiver are at 1 and 24 above the base.
                for (int y : new int[]{1,24}) {
                    put(0,y,focus-1,parts[0]);
                    box(-1,y,focus-2,3,1,1,BLUE);
                    put(1,y,focus-2,COPPER);
                }
                box(-2,1,focus-3,1,24,1,DARK);
                box(-4,1,focus-2,2,3,2,TEAL);
                pilot(-3,3,focus-3);
            }
            case PENNING_TRAP_1TO1 -> {
                // Cold head, end electrodes and the external pickup amplifier.
                put(-2,2,9,TEAL);
                put(1,2,9,STEEL);
                box(-3,2,9,1,3,1,WHITE);
                put(-3,4,10,COPPER);
                box(2,1,9,1,3,1,DARK);
                pilot(2,2,8);
            }
            case WU_CRYOSTAT_1TO1 -> {
                box(-3,1,9,1,4,1,PALE);
                box(-3,4,9,4,1,1,COPPER);
                put(0,4,9,TEAL);
                box(2,1,8,1,2,1,DARK);
                put(1,2,8,GLASS);
                pilot(2,3,8);
            }
            case GAMMA_BUNKER_1TO1 -> {
                // Sample carrier on a U-shaped overhead track behind the maze.
                for (int s : SIDES) box(s,4,9,1,1,4,DARK);
                box(-1,4,9,3,1,1,STEEL);
                box(-1,2,10,1,2,1,TEAL);
                box(-3,1,5,1,4,1,AMBER);
                box(-3,4,5,2,1,1,STEEL);
                pilot(-3,3,4);
            }
            case MMRTG_CHAMBER_1TO1 -> {
                // Fins, radiator shroud and pump skid beside the test vessel.
                for (int s : SIDES) {
                    box(s<0?-2:1,2,focus-1,1,3,2,COPPER);
                    box(s*5,1,focus-5,2,2,2,BLUE);
                    box(s*5,3,focus-5,1,1,6,STEEL);
                }
                circle(0,7,focus,6,1,true,TEAL);
                pilot(5,2,focus-6);
            }
            case MUOGRAPHY_TELESCOPE_1TO1 -> {
                // Coincidence cables follow four staggered planes.
                for (int k=0;k<4;k++) {
                    int z=6+2*k;
                    box(2,1,z,1,2+k/2,1,TEAL);
                    box(k/2,3+k/2,z,3-k/2,1,1,COPPER);
                }
                box(3,1,6,1,1,7,DARK);
                box(3,2,6,1,2,1,BLUE);
                pilot(3,3,5);
            }
            case TRITIUM_TOWER_1TO1 -> {
                // Museum cutaway with insulated jackets and two inspection bays.
                for (int s : SIDES) {
                    box(s*2,3,focus-1,1,3,1,GLASS);
                    box(s*4,1,focus-2,1,4,2,PALE);
                    put(s*4,5,focus-2,TEAL);
                    box(s*3,1,focus-3,1,2,1,STEEL);
                }
                pilot(3,3,focus-3);
            }
            case OKLO_REACTOR_1TO1 -> {
                // Narrow section through the host rock, exposed water lens
                // and a survey mast alongside the geological exhibit.
                for (int z=6;z<=23;z++) {
                    int layer=3+(z-6)/5;
                    put(-6,layer-1,z,z%5==0?BLUE:LIGHT_BLUE_STAINED_GLASS);
                    if (z%4==0) put(-6,layer,z,parts[1]);
                }
                box(-8,1,8,1,5,1,STEEL);
                box(-8,5,8,3,1,1,AMBER);
                put(-6,4,8,COPPER);
                pilot(-8,3,7);
            }
            case CP1_PILE_1TO1 -> {
                // Historical gallery rail, support truss and counting station.
                for (int s : SIDES) {
                    box(s*5,1,focus-3,1,7,1,STRIPPED_SPRUCE_LOG);
                    box(s*5,7,focus-3,1,1,5,SPRUCE_PLANKS);
                }
                box(-5,7,focus-3,11,1,1,SPRUCE_PLANKS);
                box(-6,1,focus-4,3,1,1,DARK);
                box(-6,2,focus-4,3,1,1,STEEL);
                put(-4,3,focus-4,BLUE);
                pilot(-5,3,focus-4);
            }
            case AMS_FACILITY_1TO1 -> {
                // Side injection and separate downstream analysis magnet.
                box(-15,1,6,2,2,2,parts[0]);
                box(-14,2,8,1,1,4,COPPER);
                for (int x : new int[]{-13,-10,9,12}) {
                    put(x,3,focus,TEAL);
                    put(x,1,focus-1,DARK);
                }
                box(11,1,5,3,2,1,BLUE);
                pilot(12,3,5);
            }
            case NEUTRON_SANS_1TO1 -> {
                // Collimator, sample table, detector carriage and side window.
                box(-14,2,focus-1,13,1,1,TEAL);
                box(-1,1,focus-1,3,1,3,DARK);
                put(0,3,focus-1,GLASS);
                box(8,2,focus-1,3,1,1,GLASS);
                for (int x : new int[]{7,11}) box(x,1,focus-2,1,1,5,STEEL);
                put(13,2,focus-1,COPPER);
                pilot(13,2,focus-2);
            }
            case UCN_BOTTLE_1TO1 -> {
                for (int s : SIDES) {
                    put(s,3,9,TEAL);
                    put(2*s,4,9,AMBER);
                    put(3*s,2,9,DARK);
                    put(3*s,2,8,GLASS);
                }
                box(-3,1,8,1,1,2,STEEL);
                pilot(3,3,8);
            }
            case MUON_G2_RING_1TO1 -> {
                // Inner local readout stations. Keep the bridge landing open.
                for (int k=0;k<12;k++) {
                    double angle=k*Math.PI/6;
                    int x=(int)Math.round(5*Math.sin(angle)),z=focus+(int)Math.round(5*Math.cos(angle));
                    put(x,1,z,DARK);
                    put(x,2,z,TEAL);
                    put(x,3,z,GLASS);
                }
                box(9,2,focus-9,1,1,10,COPPER);
                for (int z=focus-9;z<focus;z+=3) put(9,1,z,STEEL);
                pilot(9,3,focus-9);
            }
            case ALPHA_G_TOWER_1TO1 -> {
                box(-1,2,10,3,3,1,GLASS);
                for (int s : SIDES) {
                    for (int y : new int[]{2,4}) put(s,y,9,COPPER);
                    put(s,3,9,BLUE);
                    box(3*s,1,9,1,2,1,STEEL);
                }
                pilot(3,3,9);
            }
            case LIGO_KILONOVA_1TO1 -> {
                // Optical table, suspended test masses and corner readout.
                for (int k : new int[]{0,64}) {
                    for (int s : SIDES) {
                        box(-30+s,2,focus+k,1,3,1,COPPER);
                        box(-30+k,2,focus+s,1,3,1,COPPER);
                    }
                    put(-30,2,focus+k,GLASS);
                    put(-30+k,2,focus,GLASS);
                }
                box(-26,1,focus-2,5,1,3,STEEL);
                box(-26,2,focus-1,5,1,1,TEAL);
                put(-26,2,focus,GLASS);
                box(-3,1,focus-1,1,2,1,BLUE);
                pilot(-3,3,focus-1);
            }
            case SOLAR_CORE_1TO1 -> {
                // Open outer arch and an inner transparent balloon.
                for (int y=-3;y<=3;y++) circle(0,11+y,focus,Math.abs(y)==3?3:7,1,true,GLASS);
                for (int s : SIDES) {
                    box(8*s,1,focus-3,1,9,1,STEEL);
                    box(s<0?-8:5,10,focus-3,4,1,1,TEAL);
                    put(s*8,2,focus-4,BLUE);
                }
                pilot(8,3,focus-4);
            }
            case MEDICAL_CYCLOTRON_1TO1 -> {
                // Small self-shielded magnet. Separate target port and rack.
                box(-3,1,10,1,2,3,WHITE);
                box(1,1,10,2,1,1,DARK);
                put(1,2,10,COPPER);
                put(2,2,10,AMBER);
                put(2,2,11,TEAL);
                box(3,1,7,1,3,2,BLUE);
                pilot(3,3,6);
            }
            case MSR_CHEMISTRY_LOOP_1TO1 -> {
                box(-4,1,9,1,3,2,TEAL);
                box(-1,1,10,1,2,1,STEEL);
                box(-1,2,9,4,1,1,COPPER);
                box(1,1,8,2,1,1,GLASS);
                put(-2,2,9,GLASS);
                pilot(-4,3,8);
            }
            case DIVERTOR_TESTBED_1TO1 -> {
                // Carriage feet, inclined ends and a traversing scan head.
                for (int x : new int[]{-4,0,4}) {
                    box(x,1,focus-2,1,1,3,COPPER);
                    put(x,2,focus-1,TEAL);
                    put(x,2,focus+2,DARK);
                }
                box(-5,6,focus,11,1,1,STEEL);
                put(0,4,focus,GLASS);
                pilot(0,5,focus-1);
            }
            case LEGEND_GE76_1TO1 -> {
                // Strings below a suspension lid, visible through a narrow cut.
                box(-1,2,focus-2,2,5,1,GLASS);
                for (int x=-1;x<=0;x++) for(int y=2;y<=7;y++)
                    put(x,y,focus-1,y%2==0?COPPER:AMBER);
                box(-6,1,focus-3,1,9,1,TEAL);
                box(-6,9,focus-3,6,1,1,STEEL);
                box(-1,9,focus-3,1,1,3,COPPER);
                pilot(-6,4,focus-4);
            }
            case NEP_THRUSTER_BAY_1TO1 -> {
                for (int s : SIDES) {
                    box(3*s,1,8,1,3,2,STEEL);
                    box(2*s,3,9,1,1,2,COPPER);
                    for (int z : new int[]{13,18,23}) box(3*s,2,z,1,3,1,TEAL);
                }
                hoop(0,4,23,3,1,BLUE);
                box(-1,2,8,3,1,1,DARK);
                pilot(3,4,8);
            }
            case SPI_MITIGATOR_1TO1 -> {
                // Port, diagnostic head and twin support columns at the cut.
                for (int s : SIDES) {
                    box(11*s,12,focus-15,1,1,8,parts[0]);
                    box(11*s,1,focus-15,1,11,1,STEEL);
                    box(11*s-1,10,focus-16,3,3,1,BLUE);
                    put(11*s,11,focus-16,GLASS);
                    box(11*s,4,focus-16,1,6,1,COPPER);
                }
                pilot(11,5,focus-17);
            }
            case MRI_3T_SUITE_1TO1 -> {
                // Open face, gradient cabinet, service line and RF screen.
                box(-2,4,10,5,1,1,TEAL);
                box(2,1,10,1,3,2,STEEL);
                box(-3,1,11,2,3,1,BLUE);
                put(-2,3,10,COPPER);
                box(3,1,5,1,2,1,PALE);
                pilot(3,3,5);
            }
            case RADIOBIOLOGY_LAB_1TO1 -> {
                box(-3,1,8,1,3,1,TEAL);
                box(-3,3,9,1,1,2,COPPER);
                box(-4,1,10,1,6,1,DARK);
                box(-4,6,10,4,1,1,BLUE);
                put(-1,6,9,GLASS);
                pilot(-3,3,7);
            }
            case TH229_NUCLEAR_CLOCK_1TO1 -> {
                // One beam path with end mirrors and a perpendicular branch.
                box(-2,1,8,5,1,1,DARK);
                for (int s : SIDES) {
                    put(s*2,2,8,GLASS);
                    put(s*2,2,9,COPPER);
                }
                put(0,2,8,BLUE);
                box(-4,1,9,1,3,1,TEAL);
                pilot(-4,3,8);
            }
            case HEAVY_WATER_TOWER_1TO1 -> {
                // Historic front elevation with a service lift and galleries.
                box(-1,1,focus+3,2,35,1,STEEL);
                for (int y : new int[]{4,16,28,34}) {
                    box(-2,y,focus+2,4,1,2,DARK);
                    box(-2,y+1,focus+2,4,1,1,IRON_BARS);
                }
                box(-1,6,focus+2,2,3,1,AMBER);
                box(-1,7,focus+1,2,1,1,GLASS);
                box(7,1,focus-3,1,4,3,TEAL);
                pilot(7,3,focus-4);
            }
            case ANEUTRONIC_FRC_1TO1 -> {
                // Two offset injection heads meet the horizontal chamber.
                for (int s : SIDES) {
                    for(int j=0;j<=4;j++) {
                        int x=s*(2+j),z=focus+s*j;
                        put(x,4,z,COPPER);
                        if (j>2) box(x,1,z,1,3,1,STEEL);
                    }
                    box(6*s-1,3,focus+4*s,3,3,1,BLUE);
                    put(6*s,4,focus+4*s,GLASS);
                }
                pilot(-6,5,focus-5);
            }
            case NUCLEAR_DESALINATION_1TO1 -> {
                // Visitor windows and stacked trays in one of four towers.
                for (int y=4;y<=34;y++) {
                    box(-8,y,focus-12,2,1,1,GLASS);
                    if (y%5==0) circle(-7,y,focus-7,8,4,true,STEEL);
                }
                for (int x : new int[]{-2,2}) {
                    box(x,1,focus-4,1,3,1,BLUE);
                    box(x,3,focus-4,1,1,5,TEAL);
                }
                box(-2,3,focus,5,1,1,COPPER);
                pilot(2,3,focus-5);
            }
            default -> throw new IllegalStateException(kind.toString());
        }
    }

    // CMS longitudinal cut, 15 m outside diameter over 21 m of barrel.
    private void collider() {
        bay(12,30,17);
        for (int z=7;z<=27;z++) {
            for (int k=0;k<6;k++) {
                int radius=k==5?7:k+1;
                if(k<5 || z%5!=1) hoop(0,10,z,2*radius+1,k==5?2:1,parts[k]);
            }
            if(z%5==2 || z==27) hoop(0,10,z,15,1,RED);
            if(z%5==3) {
                box(-7,2,z,15,1,1,STEEL);
                for(int s:SIDES) box(6*s,1,z,1,6,1,DARK);
            }
            put(0,10,z,GLASS);
        }
        for(int s:SIDES) {
            box(8*s,2,7,1,1,21,DARK);
            box(8*s,3,7,1,1,21,IRON_BARS);
        }
        portal(0,16,10,20,AMBER);
        box(-1,18,16,3,2,1,DARK);
    }

    // Half-open steel containment. The cylindrical length includes both heads.
    private void containment() {
        bay(23,52,28);
        for(int y=0;y<66;y++) {
            double t=Math.max(0,Math.abs(y-32.5)-13);
            double r=Math.sqrt(400-t*t);
            for(int x=-20;x<20;x++) for(int z=-20;z<20;z++) {
                double d=Math.hypot(x+.5,z+.5);
                if(d>r || d<r-1.25 || (z<0 && x>=-9 && x<9 && y>3 && y<51)) continue;
                put(x,y+1,focus+z,y%8==0?STEEL:y>46?PALE:parts[0]);
            }
        }
        for(int y: new int[]{8,23,39,52}) circle(0,y,focus,40,1,true,parts[1]);
        drum(0,5,focus,9,3,parts[3]);
        drum(0,8,focus,5,12,STEEL);
        for(int s:SIDES) {
            drum(8*s,6,focus,5,16,parts[4]);
            box(s*8,22,focus,1,7,1,parts[2]);
            box(Math.min(0,s*8),18,focus,9,1,1,parts[1]);
            box(9*s,1,focus-18,1,50,1,AMBER);
            box(9*s-1,1,focus-19,3,2,3,DARK);
        }
        for (int y=1;y<5;y++) circle(0,y,focus,22+2*y,2,true,STEEL);
        box(-12,4,focus-5,25,1,11,DARK);
        for(int s:SIDES) box(10*s,1,focus,1,3,1,STEEL);
    }

    private void gantry() {
        bay(9,19,12);
        for(int z=8;z<17;z++) {
            hoop(0,7,z,11,1,parts[0]);
            if(z==8 || z==16) hoop(0,7,z,11,1,PALE);
            if(z%3==0) hoop(0,7,z,9,1,TEAL);
        }
        for(int z=7;z<=15;z++) box(2,9,z,2,2,1,parts[1]);
        box(0,9,7,3,2,2,parts[1]);
        box(-1,7,7,3,2,2,WHITE);
        put(0,6,7,TEAL);
        box(-1,1,6,3,1,8,STEEL);
        box(0,2,5,1,1,9,parts[2]);
        for(int s:SIDES) box(5*s,1,8,1,5,9,DARK);
    }

    private void sphere(int inner,int outer) {
        int r=outer/2;
        bay(r+5,outer+13,r+8);
        int cy=r+4;
        for(int x=-r;x<=r;x++) for(int z=-r;z<=r;z++) for(int y=-r;y<=r;y++) {
            double u=x+(outer%2==0?.5:0), v=y+(outer%2==0?.5:0), w=z+(outer%2==0?.5:0);
            double q=Math.sqrt(u*u+v*v+w*w);
            boolean cut=z<0 && Math.abs(x)<r*.52 && y>-r*.6 && y<r*.6;
            if(q<=inner*.5 && q>inner*.5-1.15)
                put(x,cy+y,focus+z,cut?GLASS:parts[0]);
            if(q>outer*.5-1.18 && q<=outer*.5 && !cut) {
                double phi=Math.atan2(u,w)*8/Math.PI;
                boolean rib=Math.abs(phi-Math.rint(phi))*Math.hypot(u,w)<1.9 || y%5==0;
                Block finish=rib?STEEL:(x+y+z)%3==0?AMBER:parts[1];
                put(x,cy+y,focus+z,finish);
            }
        }
        for(int s:SIDES) for(int t:SIDES) {
            int a=Math.max(2,r/2);
            box(a*s,1,focus+a*t,1,cy,1,DARK);
            box(a*s-1,1,focus+a*t-1,3,1,3,parts.length==3?parts[2]:STEEL);
        }
        circle(0,cy,focus,outer,1,true,TEAL);
        drum(0,cy+r,focus,3,4,STEEL);
        circle(0,1,focus,outer+4,2,true,parts.length==3?parts[2]:BLUE);
        for(int k=0;k<4;k++) put(0,cy+r+k,focus,parts[1]);
    }

    private void rocket() {
        bay(8,18,11);
        for(int s:SIDES) for(int t:SIDES) {
            box(s*4,1,focus+t*3,1,21,1,parts[1]);
            for(int y:new int[]{3,9,15,21}) box(-4,y,focus+t*3,9,1,1,y==21?RED:STEEL);
        }
        for(int y=0;y<6;y++) circle(0,2+y,focus,7-2*(y/2),1,true,parts[0]);
        drum(0,8,focus,5,7,PALE);
        drum(0,15,focus,3,4,COPPER);
        box(0,19,focus,1,3,1,DARK);
        for(int y:new int[]{9,14,21}) box(-4,y,focus,9,1,1,parts[1]);
        box(-4,21,focus-3,1,1,7,RED);
        box(4,21,focus-3,1,1,7,RED);
    }

    private void transmuter() {
        bay(15,21,12);
        drum(6,1,focus,9,9,parts[1]);
        drum(6,10,focus,7,2,STEEL);
        drum(6,12,focus,3,2,AMBER);
        beam(-13,5,5,focus,parts[0],BLUE);
        box(5,5,focus,2,9,2,parts[0]);
        for(int i:new int[]{1,4,9,11}) circle(6,i,focus,9,1,true,DARK);
    }

    // The radius is the nominal beam centreline, not the outer shielding.
    private void storage(int x,int z,double radius,int y,Block guide,Block bends,Block frame) {
        int r=(int)Math.ceil(radius)+(radius>20?7:3);
        for(int a=-r;a<=r;a++) for(int b=-r;b<=r;b++) {
            double d=Math.hypot(a,b)-radius;
            if (radius>20 && Math.abs(d)>2.65 && Math.abs(d)<6.2) {
                Block road=Math.abs(d)>5.3?DARK:Math.abs(d)<3.6?AMBER:SMOOTH_STONE;
                trim(x+a,0,z+b,road);
            }
            if(Math.abs(d)>2.65) continue;
            int arc=(int)Math.round(Math.atan2(a,b)*radius);
            int phase=Math.floorMod(arc,8);
            put(x+a,0,z+b,Math.abs(d)>1.9?DARK:STEEL);
            if(Math.abs(d)<.67) {
                put(x+a,y,z+b,guide);
                if(phase<5) put(x+a,y+1,z+b,bends);
                if(phase==0 || phase==4) box(x+a,1,z+b,1,y-1,1,frame);
            } else if(Math.abs(d)<1.55 && phase<5) {
                put(x+a,y,z+b,bends);
                put(x+a,y-1,z+b,frame);
            }
            if(phase==0 && Math.abs(d)>1.9) put(x+a,0,z+b,LIGHT);
        }
        // Clearance underneath a raised service bridge on the near side.
        int near=z-(int)Math.round(radius);
        for(int i=0;i<=y+1;i++) for(int u=-1;u<=1;u++) {
            stair(x+u,i,near-y-5+i);
            int far=near+y+5-i;
            blocks.put(new BlockPos(x+u,i,far),SMOOTH_QUARTZ_STAIRS.defaultBlockState()
                    .setValue(StairBlock.FACING,Direction.NORTH));
            if(i>0) for(int v=0;v<i;v++) {
                trim(x+u,v,near-y-5+i,DARK);
                trim(x+u,v,far,DARK);
            }
        }
        for(int k=-3;k<=3;k++) for(int u=-2;u<=2;u++) {
            put(x+u,y+2,near+k,STEEL);
            if(Math.abs(u)==2) trim(x+u,y+3,near+k,IRON_BARS);
        }
    }

    private void accelerator() {
        bay(38,42,29);
        storage(0,focus,48/(2*Math.PI),2,parts[0],parts[1],DARK);
        beam(-18,17,2,focus+8,parts[0],parts[1]);
        for(int x:new int[]{-16,-11,12,17}) box(x,1,18,2,6,2,parts[2]);
        portal(12,15,4,7,BLUE);
        // A separate research cyclotron. The two magnetic pole faces span
        // 18 blocks. One sector stays open to show the median plane.
        for(int y=1;y<=9;y++) for(int x=-9;x<9;x++) for(int z=-9;z<9;z++) {
            double radius=Math.hypot(x+.5,z+.5);
            if(radius>9 || (z<0 && Math.abs(x)<3 && y>2 && y<8)) continue;
            if(y==5 && radius>7.7) continue;
            put(x-26,y,z+15,y==5?GLASS:y==4||y==6?COPPER:y==1||y==9?DARK:parts[1]);
        }
        // Six sector magnets with radial breaks, a central hub, and a
        // partially open return yoke visible from the visitor entrance.
        for(int x=-9;x<9;x++) for(int z=-9;z<9;z++) {
            double r=Math.hypot(x+.5,z+.5);
            if(r>9) continue;
            double sector=Math.cos(6*Math.atan2(x+.5,z+.5));
            put(x-26,9,z+15,r>8?STEEL:sector<-.6?COPPER:DARK);
            if(r<7.7 && r>2.1 && sector>-.5) {
                put(x-26,10,z+15,r>6.8?TEAL:PALE);
                if(r<6.5 && sector>.5) put(x-26,11,z+15,STEEL);
            }
            if(r>7.9 && sector>.4 && (z>0 || Math.abs(x)>=4))
                box(x-26,2,z+15,1,7,1,STEEL);
        }
        drum(-26,10,15,4,2,COPPER);
        circle(-26,12,15,2,1,true,TEAL);
        for(int x=-16;x<=-4;x++) {
            put(x,5,15,x%4==0?COPPER:parts[0]);
            if(x%4==0) box(x,1,15,1,4,1,STEEL);
        }
        for(int z=15;z<=22;z++) put(-4,5,z,parts[0]);
        box(-4,2,22,1,3,1,TEAL);
        box(-26,5,15,15,1,1,parts[0]);
        box(-12,1,15,1,5,1,parts[2]);
    }

    private void processHall() {
        bay(12,24,13);
        for(int x:new int[]{-8,-5,-2}) for(int z=7;z<=20;z+=3) {
            box(x,1,z,1,4,1,parts[0]);
            put(x,5,z,AMBER);
            box(x,6,z,1,1,3,STEEL);
        }
        for(int x:new int[]{4,8}) {
            drum(x,1,focus,3,11,parts[1]);
            circle(x,8,focus,5,1,true,STEEL);
        }
        box(4,11,focus,5,1,1,COPPER);
        for(int z:new int[]{6,21}) portal(0,z,10,14,TEAL);
        for(int s:SIDES) box(10*s,14,6,1,1,16,PALE);
    }

    private void spallation() {
        bay(42,92,51);
        storage(0,focus,228/(2*Math.PI),2,parts[1],BLUE,STEEL);
        drum(0,1,focus,13,8,parts[0]);
        drum(0,9,focus,9,2,AMBER);
        for(int i=-3;i<=3;i++) {
            double angle=i*Math.PI/7;
            for(int j=5;j<=27;j++) {
                int x=(int)Math.round(Math.sin(angle)*j), z=focus+(int)Math.round(Math.cos(angle)*j);
                put(x,2,z,parts[1]);
                if(j%4==0) put(x,1,z,DARK);
                for(int u=-2;u<=2;u++) for(int v=-2;v<=2;v++) trim(x+u,0,z+v,STEEL);
                if(j==27) {
                    drum(x,1,z,5,4,parts[2]);
                    circle(x,5,z,5,1,true,TEAL);
                }
            }
        }
        beam(-30,0,2,focus,parts[1],parts[2]);
    }

    private void lightSource() {
        bay(76,165,90);
        storage(0,focus,432/(2*Math.PI),2,parts[0],parts[1],parts[2]);
        for(int i=0;i<7;i++) {
            double angle=i*Math.PI*2/7;
            for(int j=0;j<30;j++) {
                int x=(int)Math.round(Math.sin(angle)*68+Math.cos(angle)*j);
                int z=focus+(int)Math.round(Math.cos(angle)*68-Math.sin(angle)*j);
                put(x,2,z,j%2==0?COPPER:parts[0]);
                if(j%4==0) put(x,1,z,STEEL);
                for(int u=-2;u<=2;u++) for(int v=-2;v<=2;v++) trim(x+u,0,z+v,STEEL);
                if(j==29) {
                    box(x-2,1,z-2,5,3,5,parts[2]);
                    box(x-2,4,z-2,5,1,5,TEAL);
                }
            }
        }
        beam(-27,27,2,focus,parts[0],parts[1]);
        for(int x=28;x<=65;x++) {
            put(x,2,focus,parts[0]);
            if(x%5==0) box(x,1,focus,1,3,1,COPPER);
            for(int dz=-2;dz<=2;dz++) trim(x,0,focus+dz,STEEL);
        }
        box(66,2,focus,4,1,1,parts[0]);
    }

    private void calibration() {
        bay(8,25,15);
        for(int s:SIDES) {
            box(7*s,1,6,1,4,18,parts[0]);
            box(6*s,4,6,1,1,18,LIGHT);
            for(int z=8;z<24;z+=4) box(4*s,1,z,1,1,1,DARK);
            box(4*s,2,8,1,1,15,STEEL);
        }
        for(int x=-1;x<=1;x++) {
            stair(x,1,5);
            trim(x,1,6,DARK);
            stair(x,2,6);
        }
        box(-2,1,7,5,2,3,STEEL);
        box(0,1,11,1,1,11,DARK);
        for(int z=11;z<=21;z++) put(0,2,z,z%2==0?WHITE:COPPER);
        box(-1,1,21,3,3,2,parts[0]);
        for(int z=12;z<=19;z++) put(2,1,z,AMBER);
        portal(0,21,6,6,TEAL);
    }

    private void scanner(boolean mri) {
        bay(6,15,10);
        int rear=mri?12:11;
        for(int z=10;z<=rear;z++) {
            hoop(0,2,z,3,1,z==10?parts[0]:WHITE);
        }
        box(-1,1,9,3,1,1,parts[1]);
        box(0,1,6,1,1,4,PALE);
        for(int z=6;z<=9;z++) trim(0,2,z,SMOOTH_QUARTZ_SLAB);
        box(-4,1,8,1,2,2,parts[0]);
        box(3,1,7,2,2,1,parts[1]);
        for(int s:SIDES) {
            box(s*5,1,5,1,1,10,DARK);
            box(s*5,2,5,1,2,10,GLASS);
            box(s*5,4,5,1,1,10,mri?TEAL:BLUE);
        }
        box(-4,1,14,9,3,1,WHITE);
        box(-4,3,14,9,1,1,LIGHT);
        box(-2,0,9,5,1,4,parts[1]);
    }

    private void bubbleChamber() {
        bay(7,16,10);
        drum(0,1,focus,5,6,parts[0]);
        for(int y:new int[]{1,2,6,7}) circle(0,y,focus,7,2,true,parts[1]);
        for(int s:SIDES) {
            box(s*4,1,focus,1,8,1,STEEL);
            box(s*2,8,focus,1,2,1,COPPER);
        }
        portal(0,focus,5,10,BLUE);
        box(-2,8,focus,5,1,1,DARK);
    }

    private void waterTank() {
        bay(23,50,27);
        for(int y=1;y<=41;y++) {
            for(int x=-19;x<=19;x++) for(int z=-19;z<=19;z++) {
                double r=Math.hypot(x,z);
                if (r>19.5) continue;
                if (y==1 || (y==41 && z>=0)) {
                    put(x,y,focus+z,y==1?BLUE:STEEL);
                } else if (r>18.28 && (z>=0 || Math.abs(x)>=13)) {
                    put(x,y,focus+z,y%5==0?STEEL:parts[1]);
                } else if (r>17.1 && r<=18.28 && (z>=0 || Math.abs(x)>=13)) {
                    put(x,y,focus+z,y%3==0?DARK:parts[0]);
                    if (y%3==1 && (x+z)%3==0) put(x,y,focus+z,AMBER);
                }
            }
        }
        for(int y:new int[]{1,40,41}) circle(0,y,focus,39,1,true,STEEL);
        for(int y=3;y<40;y+=6) for(int s:SIDES) put(s*13,y,focus-14,LIGHT);
        box(-19,41,focus-1,39,1,3,TEAL);
        box(-18,42,focus-1,37,1,1,IRON_BARS);
        box(-18,42,focus+1,37,1,1,IRON_BARS);
    }

    private void gravityTower() {
        bay(6,14,9);
        for(int s:SIDES) for(int t:SIDES)
            box(s*2,1,focus+2*t,1,25,1,parts[1]);
        box(0,1,focus,1,24,1,parts[0]);
        for(int y=1;y<=25;y+=4) circle(0,y,focus,7,1,true,RED);
        for(int y:new int[]{1,24}) box(-1,y,focus-1,3,1,3,AMBER);
        box(-2,25,focus-2,5,1,5,STEEL);
        for(int y=1;y<=24;y++) put(2,y,focus-3,y%5==0?LIGHT:WHITE);
    }

    private void trap() {
        bay(7,14,9);
        beam(-5,5,2,focus,parts[0],parts[1]);
        box(-2,1,focus-1,5,1,3,STEEL);
        box(-1,2,focus-1,3,2,3,parts[1]);
        box(0,4,focus,1,2,1,TEAL);
        for(int x:new int[]{-3,2,4}) put(x,3,focus,parts[0]);
        box(-5,1,12,11,2,1,DARK);
    }

    private void lowTemperature() {
        drum(0,1,focus,3,4,parts[0]);
        circle(0,4,focus,3,1,true,COPPER);
        box(0,5,focus,1,2,1,parts[1]);
        portal(0,focus,3,7,TEAL);
        for(int s:SIDES) {
            box(s*2,1,focus-1,1,3,3,parts[1]);
            box(s*4,1,focus-3,1,2,2,parts[0]);
        }
        box(-2,1,focus-2,5,1,1,STEEL);
    }

    private void bunker() {
        bay(9,19,12);
        for(int s:SIDES) box(7*s,1,6,1,6,12,parts[0]);
        box(-6,1,17,13,6,1,parts[0]);
        box(-7,1,6,10,4,1,parts[0]);
        box(-2,1,9,10,4,1,parts[1]);
        box(-7,7,12,15,1,6,PALE);
        drum(0,1,13,3,3,AMBER);
        for(int x:new int[]{-4,4}) box(x,1,12,1,1,4,DARK);
        box(-6,4,16,13,1,1,LIGHT);
    }

    private void thermalVacuum() {
        for(int z=8;z<=12;z++) hoop(0,3,z,5,1,parts[0]);
        hoop(0,3,7,5,1,STEEL);
        for(int s:SIDES) {
            box(2*s,1,8,1,1,5,DARK);
            box(4*s,1,8,1,3,6,parts[1]);
        }
        box(0,2,7,1,1,6,STEEL);
        box(0,3,8,1,1,2,BLUE);
    }

    private void telescope() {
        bay(6,14,9);
        for(int k=0;k<4;k++) {
            int x=k-2,z=6+2*k;
            box(x-1,2+k,z,3,3,1,parts[0]);
            for(int s:SIDES) box(x+2*s,1,z,1,k+5,1,parts[1]);
            box(x-1,k+5,z,3,1,1,AMBER);
        }
        box(-4,1,6,8,1,1,STEEL);
    }

    private void distillation(boolean tall) {
        bay(10,18,11);
        for(int s:SIDES) {
            int h=tall?(s<0?32:23):(s<0?14:18);
            int x=4*s;
            drum(x,1,focus,3,h,parts[0]);
            for(int y=3;y<h;y+=5) {
                circle(x,y,focus,5,1,true,parts[1]);
                put(x-2,y+1,focus,LIGHT);
            }
            box(x+2*s,1,focus+1,1,h,1,STEEL);
            box(x,h+1,focus,1,2,1,tall?TEAL:AMBER);
            box(Math.min(x,x+2*s),h,focus+1,3,1,1,DARK);
        }
        for(int y:new int[]{3,9,13}) box(-3,y,focus,7,1,1,y==9?STEEL:COPPER);
        box(-3,10,focus,7,1,1,IRON_BARS);
    }

    private void seam() {
        bay(10,15,9);
        for(int z=0;z<7;z++) for(int x=-8;x<=8;x++) {
            int h=2+z/2+Math.max(0,(x+5)/4);
            for(int y=1;y<=h;y++) put(x,y,7+z,
                    y==h?parts[0]:y==h-1?RED:y==h-2?parts[1]:y%2==0?TERRACOTTA:SANDSTONE);
        }
        for(int x:new int[]{-6,3,7}) box(x,1,6,1,2,1,STEEL);
    }

    private void pile() {
        bay(8,16,10);
        for(int y=1;y<=6;y++) {
            int width=(y==1 || y==6)?6:8;
            drum(0,y,focus,width,1,parts[0]);
            if(y%2==0) box(-6,y,focus-1,12,1,1,parts[1]);
        }
        for(int s:SIDES) box(s*5,1,focus+1,1,7,1,STRIPPED_SPRUCE_LOG);
        box(-5,7,focus+1,11,1,1,SPRUCE_PLANKS);
    }

    private void spectrometer() {
        bay(13,16,10);
        beam(-11,11,2,focus,parts[1],parts[0]);
        box(-4,1,focus-1,8,3,3,PALE);
        for(int x:new int[]{-4,3}) box(x,1,focus-1,1,3,3,COPPER);
        for(int i=0;i<5;i++) {
            put(6+i,2,focus-i,parts[1]);
            put(6+i,1,focus-i,STEEL);
        }
        box(9,1,5,3,3,2,parts[0]);
    }

    private void scattering() {
        bay(18,15,10);
        box(-15,2,focus,30,1,1,parts[0]);
        for(int x=-15;x<15;x+=3) put(x,1,focus,parts[1]);
        box(3,1,focus-1,12,3,3,parts[1]);
        for(int x:new int[]{3,7,11,14}) box(x,1,focus-1,1,3,3,TEAL);
        box(0,1,focus,1,4,1,COPPER);
        for(int x:new int[]{-14,-10,-6,-2}) box(x,1,focus,1,3,1,parts[0]);
    }

    private void neutronBottle() {
        bay(7,14,9);
        box(-3,1,focus-1,7,1,3,parts[1]);
        box(-2,2,focus,5,1,1,parts[0]);
        for(int s:SIDES) {
            box(-2,2,focus+s,5,2,1,parts[0]);
            box(3*s,1,focus,1,4,1,STEEL);
        }
        box(-3,5,focus,7,1,1,AMBER);
        box(1,3,focus,1,2,1,parts[1]);
    }

    private void muonRing() {
        bay(12,32,20);
        storage(0,focus,7.62,2,parts[1],parts[0],STEEL);
        for(int x:new int[]{-4,4}) box(x,1,focus,1,2,1,TEAL);
        box(-4,3,focus,9,1,1,PALE);
    }

    private void verticalTrap() {
        bay(6,14,9);
        box(-2,1,focus-1,5,1,3,STEEL);
        drum(0,2,focus,3,3,parts[0]);
        circle(0,2,focus,3,1,true,COPPER);
        box(0,5,focus,1,3,1,parts[1]);
        for(int s:SIDES) box(3*s,1,focus,1,7,1,parts[1]);
        box(-3,8,focus,7,1,1,TEAL);
    }

    private void interferometer() {
        bay(37,78,10);
        for(int k=0;k<=64;k++) {
            put(k-30,2,focus,parts[0]);
            put(-30,2,focus+k,parts[0]);
            if(k%4==0) {
                put(k-30,1,focus,STEEL);
                put(-30,1,focus+k,STEEL);
            }
        }
        for(int x:new int[]{-30,34}) drum(x,1,focus,5,5,parts[1]);
        drum(-30,1,focus+64,5,5,parts[1]);
        for(int k:new int[]{0,64}) {
            circle(-30,5,focus+k,5,1,true,AMBER);
            circle(k-30,5,focus,5,1,true,AMBER);
        }
    }

    private void cyclotron() {
        bay(6,15,9);
        // Two opposed shields and a narrow extraction port inside the vault.
        for(int s:SIDES) {
            box(s,1,focus-1,1,2,3,parts[0]);
            box(s*4,1,6,1,3,8,parts[0]);
            box(2*s,1,focus,1,2,1,STEEL);
        }
        box(0,1,focus-1,1,2,3,parts[1]);
        put(0,2,focus-2,COPPER);
        box(-3,1,13,7,3,1,parts[0]);
        box(-3,2,13,7,1,1,TEAL);
        box(-3,1,6,2,3,1,parts[0]);
        box(-4,4,13,9,1,1,LIGHT);
    }

    private void saltLoop() {
        bay(8,16,10);
        drum(-3,1,focus,5,5,parts[0]);
        drum(3,1,focus,3,7,parts[1]);
        for(int y:new int[]{2,5}) box(-2,y,focus,6,1,1,COPPER);
        circle(-3,4,focus,5,1,true,AMBER);
        box(-3,6,focus,1,2,1,STEEL);
        box(-1,1,focus-3,3,2,1,DARK);
    }

    private void divertor() {
        bay(7,16,10);
        for(int x=-4;x<=4;x+=4) {
            box(x-2,1,focus,4,1,3,parts[1]);
            for(int i=-2;i<=1;i++) box(x+i,2,focus,1,i==-2 || i==1?2:1,3,parts[0]);
        }
        portal(0,focus,6,7,AMBER);
        box(0,5,focus,1,2,1,TEAL);
        box(-6,1,focus-3,13,1,1,STEEL);
    }

    private void germanium() {
        bay(9,18,11);
        drum(0,1,focus,9,2,parts[1]);
        for(int y=3;y<=11;y++) {
            circle(0,y,focus,9,1,true,y%4==0?STEEL:GLASS);
            circle(0,y,focus,5,1,true,parts[0]);
            for(int x=-1;x<=1;x++) put(x,y,focus-2,y%2==0?COPPER:GLASS);
        }
        drum(0,12,focus,7,1,parts[1]);
        drum(0,13,focus,3,3,STEEL);
    }

    private void propulsion() {
        bay(8,28,15);
        for(int z=7;z<25;z++) {
            hoop(0,4,z,5,1,(z-7)%4==0?STEEL:parts[1]);
            if(z%4==0) box(-1,1,z,3,1,1,DARK);
        }
        hoop(0,4,9,3,1,parts[0]);
        put(0,4,9,LIGHT);
        hoop(0,4,24,5,5,parts[1]);
        for(int s:SIDES) box(4*s,1,7,1,2,18,BLUE);
    }

    private void tokamak() {
        bay(19,40,22);
        for(int y=1;y<=29;y++) {
            for(int x=-15;x<=15;x++) for(int z=-15;z<=15;z++) {
                double r=Math.hypot(x+.5,z+.5);
                if(r>15) continue;
                double q=Math.hypot((r-8)/5,(y-15)/9.0);
                double a=9*Math.atan2(z+.5,x+.5)/Math.PI;
                if((y<3 || y>27 || r>13.8) && (z>=0 || y<3 || y%7==0)) put(x,y,focus+z,parts[1]);
                else if (q<1.25 && q>.91 && Math.abs(a-Math.rint(a))<.26) put(x,y,focus+z,COPPER);
                else if (q<.91 && q>.68) put(x,y,focus+z,TEAL);
                else if (r<2.5) put(x,y,focus+z,y%3==0?AMBER:STEEL);
            }
        }
        for(int y:new int[]{3,26,28}) circle(0,y,focus,30,2,true,STEEL);
        for(int s:SIDES) {
            box(s*11,1,focus-8,1,12,1,DARK);
            box(Math.min(0,11*s),12,focus-8,12,2,2,parts[0]);
        }
    }

    private void microbeam() {
        bay(7,14,9);
        beam(-5,2,2,focus,parts[1],STEEL);
        box(1,1,focus-1,4,1,3,parts[0]);
        box(3,2,focus,1,3,1,parts[0]);
        box(2,4,focus,2,1,1,WHITE);
        put(2,3,focus,LIGHT);
        box(-5,1,12,10,2,1,TEAL);
    }

    private void clock() {
        bay(7,14,9);
        for(int s:SIDES) for(int t:SIDES) put(4*s,1,focus+t,DARK);
        box(-5,2,focus-1,11,1,3,parts[1]);
        box(-2,3,focus,5,1,1,parts[0]);
        for(int x:new int[]{-5,-3,3,5}) {
            put(x,3,focus,TEAL);
            put(x,3,focus-1,LIGHT);
        }
        box(4,1,12,2,4,1,parts[1]);
        box(-5,1,12,2,4,1,BLUE);
    }

    private void fieldReversed() {
        bay(17,16,10);
        box(-14,3,focus,29,1,1,parts[1]);
        for(int x=-14;x<=14;x+=2) {
            int r=Math.abs(x)<6?2:1;
            for(int z=-r;z<=r;z++) for(int y=-r;y<=r;y++) {
                if(Math.abs(Math.hypot(y,z)-r)<.52) put(x,3+y,focus+z,x%4==0?COPPER:parts[0]);
            }
            box(x,1,focus,1,2,1,STEEL);
        }
        box(-14,1,focus-2,29,1,1,DARK);
    }

    private void cogeneration() {
        bay(14,20,12);
        for(int x=-10;x<=10;x+=5) {
            int h=5+(10-x)/5;
            drum(x,1,focus,3,h,parts[0]);
            circle(x,h-1,focus,3,1,true,TEAL);
            box(x,1,focus-3,1,3,2,parts[1]);
        }
        box(-10,3,focus-3,21,1,1,COPPER);
        box(-10,4,focus+1,21,1,1,parts[1]);
        for(int s:SIDES) box(s*11,1,focus+3,1,7,1,WHITE);
        box(-11,8,focus+3,23,1,1,BLUE);
    }

    // Physical envelopes, rounded to the nearest usable block (or slab).
    // The unmodified 23.4 methods above are also the repair plans for cyan plinths.
    private boolean referenceModel() {
        switch (kind) {
            case PROTON_GANTRY_1TO1 -> beamGantry();
            case NTR_ROCKET_STAND_1TO1 -> engineStand();
            case ADS_CORE_1TO1 -> drivenSystem();
            case FUEL_CASCADE_1TO1 -> canyon();
            case CSNS_SPALLATION_1TO1 -> pulsedSource();
            case SSRF_UNDULATOR_1TO1 -> doubleRing();
            case METROLOGY_HALL_1TO1 -> lowScatterHall();
            case PET_CT_SUITE_1TO1 -> imagingRoom(false);
            case PENNING_TRAP_1TO1, WU_CRYOSTAT_1TO1, UCN_BOTTLE_1TO1, ALPHA_G_TOWER_1TO1,
                 RADIOBIOLOGY_LAB_1TO1, TH229_NUCLEAR_CLOCK_1TO1 -> laboratory();
            case GAMMA_BUNKER_1TO1 -> irradiationRoom();
            case MMRTG_CHAMBER_1TO1 -> vacuumTest();
            case MUOGRAPHY_TELESCOPE_1TO1 -> trackingPlanes();
            case TRITIUM_TOWER_1TO1 -> coldColumn();
            case OKLO_REACTOR_1TO1 -> outcrop();
            case AMS_FACILITY_1TO1 -> tandem();
            case MEDICAL_CYCLOTRON_1TO1 -> compactVault();
            case MSR_CHEMISTRY_LOOP_1TO1 -> chemistryStand();
            case DIVERTOR_TESTBED_1TO1 -> cassette();
            case LEGEND_GE76_1TO1 -> shieldTank();
            case SPI_MITIGATOR_1TO1 -> fusionSection();
            case MRI_3T_SUITE_1TO1 -> imagingRoom(true);
            case HEAVY_WATER_TOWER_1TO1 -> towerPair();
            case ANEUTRONIC_FRC_1TO1 -> frc();
            case NUCLEAR_DESALINATION_1TO1 -> distillers();
            default -> { return false; }
        }
        return true;
    }

    private void beamGantry() {
        bay(8,18,11);
        for (int z=8;z<=14;z++) {
            hoop(0,7,z,10,1,z==8||z==14 ? PALE : parts[0]);
            if (z%2==0) hoop(0,7,z,8,1,TEAL);
            box(2,8,z,1,2,1,parts[1]);
        }
        box(-1,9,8,4,1,2,parts[1]);
        box(-1,7,8,2,2,2,WHITE);
        box(-1,6,8,2,1,1,TEAL);
        box(-2,1,6,4,1,9,DARK);
        box(0,2,5,1,1,8,parts[2]);
        for(int s:SIDES) box(s*5,1,9,1,4,5,STEEL);
    }

    private void engineStand() {
        bay(7,15,10);
        for (int a:new int[]{8,12}) portal(0,a,4,12,RED);
        for (int s:SIDES) box(s*4,12,8,1,1,5,RED);
        box(-4,10,10,9,1,1,STEEL);
        circle(0,3,10,3,1,true,parts[0]);
        put(0,4,10,COPPER);
        drum(0,5,10,3,3,PALE);
        circle(0,6,10,3,1,true,parts[1]);
        drum(0,8,10,1,2,parts[0]);
        for(int s:SIDES) box(s,8,10,1,2,1,STEEL);
        box(-2,1,8,5,1,5,DARK);
    }

    private void serviceStrip(int start, int length, int z) {
        for (int x=start;x<start+length;x++) for(int dz=-4;dz<=4;dz++) {
            trim(x,0,z+dz,Math.abs(dz)==4 ? (x%8==0?LIGHT:AMBER)
                    : Math.abs(dz)==3 ? DARK : STEEL);
        }
        for(int x=start+3;x<start+length;x+=12) {
            box(x,1,z+3,1,5,1,STEEL);
            box(x,6,z-1,1,1,5,TEAL);
            put(x,5,z,LIGHT);
        }
    }

    private void drivenSystem() {
        bay(112,25,15);
        // The 198 m accelerator and its 13 m front end are distinct spans.
        serviceStrip(-109,222,focus);
        beam(-109,-97,2,focus,parts[0],COPPER);
        beam(-96,101,2,focus,parts[0],BLUE);
        for(int x=-96;x<=101;x+=6) {
            box(x,1,focus-1,1,3,3,PALE);
            put(x,2,focus-1,TEAL);
        }
        drum(107,1,focus,9,9,parts[1]);
        drum(107,10,focus,7,2,STEEL);
        drum(107,12,focus,3,2,AMBER);
        box(102,2,focus,6,1,1,parts[0]);
        box(107,3,focus,1,10,1,parts[0]);
        for(int y:new int[]{1,4,9}) circle(107,y,focus,9,1,true,DARK);
    }

    private void pulsedSource() {
        // 240-block open tunnel in front of the ring. Allow people to cross
        // under the raised section without a break in the line.
        spallation();
        half=120;
        serviceStrip(-120,240,8);
        beam(-120,-79,3,8,parts[1],BLUE);
        for (int x=-78;x<=118;x++) {
            put(x,3,8,parts[1]);
            if (x%9==0 && Math.abs(x)>2) box(x,1,8,1,2,1,STEEL);
            if (x%13==0) put(x,4,8,COPPER);
        }
        for (int x=-120;x<120;x++) {
            trim(x,0,3,STEEL);
            trim(x,0,13,STEEL);
            if ((x+120)%12==0 && Math.abs(x)>2) {
                for (int s:SIDES) box(x,1,8+4*s,1,6,1,STEEL);
                box(x,7,4,1,1,9,STEEL);
            }
        }
        box(119,2,7,1,3,3,AMBER);
        box(-16,3,9,1,1,10,parts[1]);
        put(-16,2,18,TEAL);
    }

    private void doubleRing() {
        lightSource();
        // Preserve the extraction stations. Replace the schematic central
        // beamline by an injection linac, booster, and transfer to the outer ring.
        for(int x=-30;x<=65;x++) for(int z=focus-1;z<=focus+1;z++) for(int y=1;y<=4;y++) {
            var p=new BlockPos(x,y,z);
            blocks.remove(p);
            hardware.remove(p);
        }
        storage(0,focus,180/(2*Math.PI),2,parts[0],BLUE,STEEL);
        beam(-10,9,2,focus,parts[0],COPPER);
        for (int i=10;i<=68;i++) {
            put(i,2,focus,parts[0]);
            if(i%6==0) box(i,1,focus,1,1,1,DARK);
            for(int dz=-2;dz<=2;dz++) trim(i,0,focus+dz,STEEL);
        }
    }

    private void canyon() {
        // Full 1,000 ft front elevation, including the depth normally buried.
        bay(154,30,17);
        for(int x=-152;x<=152;x++) {
            for(int z=8;z<=26;z++) trim(x,0,z,STEEL);
            box(x,1,26,1,32,1,x%8==0?DARK:STEEL);
            box(x,32,18,1,1,8,PALE);
            if (Math.abs(x)==152) box(x,1,8,1,32,19,STEEL);
            if (x%12==0) {
                box(x,1,8,1,31,1,STEEL);
                box(x,31,8,1,1,18,AMBER);
                put(x,30,12,LIGHT);
            }
            for (int y:new int[]{12,25}) {
                box(x,y,8,1,1,3,y==12 ? RED : TEAL);
                put(x,y+1,8,IRON_BARS);
            }
            if(x%16==0) {
                drum(x,1,18,5,13,parts[1]);
                circle(x,9,18,5,1,true,COPPER);
                box(x-4,1,15,2,8,6,parts[0]);
                box(x-2,15,14,5,1,1,STEEL);
            }
            put(x,27,13,DARK);
            put(x,27,22,DARK);
        }
        for(int x:new int[]{-90,6,80}) {
            box(x,28,12,4,2,12,AMBER);
            box(x+1,22,16,1,6,1,DARK);
        }
    }

    private void lowScatterHall() {
        calibration();
        bay(11,30,17);
        // Leave an unobstructed 17 x 23 x 18 interior, roof mostly cut away.
        for (int s : SIDES) {
            box(9*s,1,6,1,18,23,GLASS);
            for(int a:new int[]{6,11,17,23,28}) box(9*s,1,a,1,19,1,STEEL);
            box(s*9,19,6,1,1,23,TEAL);
        }
        for(int a:new int[]{6,17,28}) {
            box(-9,19,a,19,1,1,TEAL);
            box(-5,20,a,11,1,1,PALE);
        }
        box(-9,1,29,19,18,1,WHITE);
        for(int y=3;y<=18;y+=3) box(-8,y,28,17,1,1,STEEL);
    }

    private void imagingRoom(boolean mri) {
        bay(6,14,10);
        // The nearest playable bore is one block. A short PET ring and two
        // axial MRI sections keep the two couch clearances distinct.
        hoop(0,2,9,3,1,parts[0]);
        if(mri) hoop(0,2,10,3,1,WHITE);
        box(-1,1,8,3,1,1,parts[1]);
        box(0,1,6,1,1,3,PALE);
        for(int z=6;z<=8;z++) trim(0,2,z,SMOOTH_QUARTZ_SLAB);
        for(int s:SIDES) {
            box(4*s,1,5,1,1,8,DARK);
            box(4*s,2,5,1,2,8,GLASS);
            box(4*s,4,5,1,1,8,mri ? TEAL : BLUE);
        }
        box(-4,1,13,9,3,1,WHITE);
        box(-3,3,12,7,1,1,LIGHT);
        box(-3,1,7,1,2,2,parts[1]);
        box(3,1,7,1,2,1,parts[0]);
        box(-2,0,8,5,1,4,parts[1]);
    }

    private void laboratory() {
        bay(6,13,9);
        // Shared room furniture is separate from the envelope being measured.
        box(-5,1,12,11,1,1,DARK);
        box(-5,2,12,11,1,1,STEEL);
        for(int s:SIDES) {
            box(5*s,1,9,1,4,3,STEEL);
            box(5*s,5,9,1,1,3,TEAL);
            box(4*s,1,7,1,2,2,parts[1]);
            put(s*5,4,8,LIGHT);
        }
        switch(kind) {
            case PENNING_TRAP_1TO1 -> {
                box(-1,1,9,2,1,1,parts[0]);
                put(-1,2,9,COPPER);
                put(0,2,9,parts[1]);
                box(-3,1,10,1,3,1,BLUE);
                box(2,1,10,1,2,1,STEEL);
            }
            case WU_CRYOSTAT_1TO1 -> {
                box(-1,1,9,3,1,1,DARK);
                put(0,2,9,parts[0]);
                put(0,3,9,SMOOTH_QUARTZ_SLAB);
                for (int s:SIDES) put(s,2,9,parts[1]);
                portal(0,10,2,4,TEAL);
            }
            case UCN_BOTTLE_1TO1 -> {
                box(-3,1,9,7,1,1,STEEL);
                for(int s:SIDES) {
                    put(s,2,9,COPPER);
                    box(s*2,2,9,1,2,1,parts[1]);
                }
                put(0,2,9,parts[0]);
                box(-1,2,10,3,1,1,GLASS);
            }
            case ALPHA_G_TOWER_1TO1 -> {
                box(-1,1,9,3,1,2,STEEL);
                box(0,2,9,1,3,1,parts[0]);
                for(int s:SIDES) box(2*s,1,9,1,5,1,parts[1]);
                box(-2,6,9,5,1,1,TEAL);
                box(0,5,9,1,1,1,COPPER);
            }
            case RADIOBIOLOGY_LAB_1TO1 -> {
                box(-2,1,9,1,4,1,parts[1]);
                box(-3,5,8,5,1,3,STEEL);
                box(-2,6,9,1,1,1,parts[0]);
                box(0,6,9,1,3,1,WHITE);
                box(-2,8,9,2,1,1,WHITE);
                put(-2,7,9,LIGHT);
                box(1,1,9,1,4,1,DARK);
                for(int i=0;i<=4;i++) {
                    stair(2,i+1,5+i);
                    for(int y=1;y<=i;y++) trim(2,y,5+i,STEEL);
                }
            }
            case TH229_NUCLEAR_CLOCK_1TO1 -> {
                for (int s:SIDES) {
                    box(s,1,9,1,1,1,STEEL);
                    put(s,2,9,parts[1]);
                    box(3*s,1,10,1,3,1,BLUE);
                    put(3*s,3,9,LIGHT);
                }
                put(0,2,9,parts[0]);
                box(-2,2,11,5,1,1,COPPER);
            }
            default -> throw new IllegalStateException(kind.toString());
        }
    }

    private void irradiationRoom() {
        bay(8,16,11);
        for(int s:SIDES) box(s*3,1,8,1,5,7,parts[0]);
        box(-3,1,14,7,5,1,parts[0]);
        box(-3,1,8,5,5,1,parts[0]);
        box(-1,1,5,7,4,1,parts[1]);
        box(5,1,6,1,4,8,parts[0]);
        box(-2,5,11,5,1,3,PALE);
        box(-2,6,11,5,1,3,SMOOTH_QUARTZ_SLAB);
        box(0,1,11,1,2,1,AMBER);
        box(-2,4,13,5,1,1,LIGHT);
    }

    private void vacuumTest() {
        bay(9,22,14);
        for(int y=1;y<=16;y++) {
            circle(0,y,focus,8,1,true,y%4==0?STEEL:parts[0]);
            if(y>=3 && y<=12) box(-2,y,focus-4,4,1,1,GLASS);
        }
        circle(0,16,focus,8,8,true,PALE);
        circle(0,17,focus,5,1,true,STEEL);
        circle(0,1,focus,8,8,true,DARK);
        box(-1,2,focus-1,2,3,2,parts[1]);
        for(int s:SIDES) {
            box(s*6,1,focus-2,1,15,1,STEEL);
            for(int y=3;y<16;y+=4) box(Math.min(0,s*6),y,focus,7,1,1,TEAL);
        }
    }

    private void trackingPlanes() {
        bay(6,13,9);
        for(int k=0;k<4;k++) {
            int x=k/2-1, z=6+2*k;
            put(x,k/2+2,z,parts[0]);
            for(int s:SIDES) box(x+s,1,z,1,k/2+2,1,parts[1]);
            box(x-1,k/2+3,z,3,1,1,AMBER);
        }
        box(-2,1,6,4,1,7,STEEL);
    }

    private void coldColumn() {
        bay(7,15,10);
        for(int s:SIDES) {
            box(s*2,1,focus,1,7,1,parts[0]);
            box(s*3,1,focus+1,1,7,1,STEEL);
            box(s*2,1,focus+1,1,7,1,parts[1]);
        }
        for(int y:new int[]{2,6}) box(-2,y,focus-1,5,1,1,COPPER);
        portal(0,12,4,9,TEAL);
        box(-2,8,focus+1,5,1,1,STEEL);
    }

    private void outcrop() {
        bay(10,28,16);
        for(int z=0;z<20;z++) for(int x=-6;x<6;x++) {
            int y=3+z/5;
            box(x,1,6+z,1,y-1,1,SANDSTONE);
            put(x,y,6+z,(x+z)%5==0?parts[1]:parts[0]);
            if (x>1 || z>16) put(x,y+1,6+z,TERRACOTTA);
        }
        for(int x:new int[]{-6,0,5}) box(x,1,5,1,2,1,RED);
    }

    private void tandem() {
        bay(17,17,11);
        beam(-15,14,2,focus,parts[1],STEEL);
        for(int x=-7;x<=7;x++) {
            box(x,1,focus-1,1,3,3,Math.abs(x)%6==1?COPPER:PALE);
            put(x,2,focus,parts[0]);
        }
        for(int a=0;a<=5;a++) {
            put(10+a,2,focus-a,parts[1]);
            put(10+a,1,focus-a,DARK);
        }
        box(14,1,5,3,3,2,parts[0]);
    }

    private void compactVault() {
        bay(7,16,10);
        // 8 x 6 clear floor, 3.5-block wall; access and removable shield separate.
        for(int s:SIDES) {
            box(s*4,1,6,1,3,9,parts[0]);
            box(s*4,4,6,1,1,9,SMOOTH_QUARTZ_SLAB);
        }
        box(-3,1,14,7,3,1,parts[0]);
        box(-3,4,14,7,1,1,SMOOTH_QUARTZ_SLAB);
        box(-3,1,6,2,3,1,parts[0]);
        box(-3,2,13,7,1,1,TEAL);
        box(-1,1,9,2,2,2,parts[1]);
        for(int s:SIDES) box(s*2,1,9,1,2,2,STEEL);
        put(0,2,8,COPPER);
    }

    private void chemistryStand() {
        bay(7,15,10);
        box(-3,1,focus,2,2,2,parts[0]);
        box(-3,3,focus,2,1,2,SMOOTH_QUARTZ_SLAB);
        box(1,1,focus,3,1,1,STEEL);
        box(1,2,focus,3,1,1,parts[1]);
        box(-2,2,focus+1,6,1,1,COPPER);
        box(3,1,focus-1,1,3,1,TEAL);
        box(-4,1,focus-2,9,1,1,DARK);
        portal(0,12,5,6,AMBER);
    }

    private void cassette() {
        bay(8,16,10);
        for(int x:new int[]{-4,0,4}) {
            box(x-1,1,focus,3,1,2,parts[1]);
            box(x-1,2,focus,3,1,2,parts[0]);
            for(int s:SIDES) put(x+s,3,focus,SMOOTH_QUARTZ_SLAB);
            box(x-1,1,focus+2,3,1,1,STEEL);
        }
        portal(0,focus+1,6,7,AMBER);
        box(0,5,focus,1,2,1,TEAL);
        box(-6,1,focus-3,13,1,1,STEEL);
    }

    private void shieldTank() {
        bay(9,21,13);
        for(int y=1;y<=8;y++) {
            circle(0,y,focus,10,y==1?10:1,true,y%4==0?STEEL:parts[1]);
            circle(0,y,focus,4,1,true,parts[0]);
            if (y>=2 && y<=7) box(-3,y,focus-5,6,1,1,GLASS);
        }
        circle(0,8,focus,9,3,true,STEEL);
        drum(0,9,focus,3,2,COPPER);
        box(-1,2,focus-1,2,5,2,AMBER);
    }

    private void fusionSection() {
        tokamak();
        // The machine is shown with its cryostat open. Add the perimeter
        // gallery and the pair of maintenance girders behind the injection arm.
        circle(0,3,focus,34,2,true,DARK);
        circle(0,4,focus,34,1,true,TEAL);
        for(int s:SIDES) for(int t:SIDES) box(11*s,1,focus+t*11,1,2,1,STEEL);
        for(int a:new int[]{focus,focus+6}) portal(0,a,17,33,AMBER);
        for(int s:SIDES) box(s*17,33,focus,1,1,7,STEEL);
    }

    private void towerPair() {
        bay(10,19,11);
        for(int s:SIDES) {
            int x=s*4, width=s<0?3:4;
            drum(x,1,focus,width,36,parts[0]);
            circle(x,37,focus,width,width,true,SMOOTH_QUARTZ_SLAB);
            for(int y=4;y<36;y+=6) {
                circle(x,y,focus,width+2,1,true,parts[1]);
                put(x,y+1,focus-3,LIGHT);
            }
            box(x+3*s,1,focus,1,36,1,STEEL);
        }
        for(int y:new int[]{4,16,28,34}) {
            box(-3,y,focus,7,1,2,STEEL);
            box(-3,y+1,focus,7,1,1,IRON_BARS);
        }
    }

    private void frc() {
        bay(15,16,10);
        box(-12,4,focus,24,1,1,parts[1]);
        for(int x=-12;x<=11;x++) {
            int r=Math.abs(x+.5)<6 ? 2 : 1;
            for(int z=-r;z<=r;z++) for(int y=-r;y<=r;y++) {
                if(Math.abs(Math.hypot(y,z)-r)<.52)
                    put(x,4+y,focus+z,x%3==0?COPPER:parts[0]);
            }
            if(x%3==0) box(x,1,focus,1,3,1,STEEL);
        }
        box(-12,1,focus-2,24,1,1,DARK);
        for(int x:new int[]{-5,4}) {
            box(x,1,focus-3,1,6,1,TEAL);
            box(x,7,focus-3,1,1,7,STEEL);
            box(x,1,focus+3,1,6,1,TEAL);
        }
    }

    private void distillers() {
        bay(17,37,20);
        for(int s:SIDES) for(int t:SIDES) {
            int x=7*s, z=focus+7*t, width=s==t ? 11 : 9;
            drum(x,1,z,width,39,parts[0]);
            for(int k=1;k<=7;k++) circle(x,k*5,z,width,1,true,k%2==0 ? TEAL : STEEL);
            box(x+6*s,1,z,1,39,1,parts[1]);
            box(Math.min(x,x+6*s),39,z,7,1,1,STEEL);
        }
        for(int y:new int[]{3,21,36}) {
            box(-7,y,focus-7,15,1,1,COPPER);
            box(7,y,focus-7,1,1,15,parts[1]);
            box(-7,y,focus+7,15,1,1,COPPER);
        }
        portal(0,focus,14,10,TEAL);
    }
}
