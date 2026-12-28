package com.nucleolab.frontier;

import com.nucleolab.accelerator.AcceleratorContent;
import com.nucleolab.advancedeng.AdvancedEngContent;
import com.nucleolab.applied.AppliedContent;
import com.nucleolab.centennial.CentennialContent;
import com.nucleolab.history.HistoryContent;
import com.nucleolab.precision.PrecisionContent;
import com.nucleolab.cosmos.CosmosContent;
import com.nucleolab.engfrontier.EngFrontierContent;
import com.nucleolab.grand20.Grand20Content;
import com.nucleolab.quantumbio.QuantumBioContent;
import com.nucleolab.civ22.Civ22Content;
import com.nucleolab.medicine.MedicineContent;
import com.nucleolab.megascience.MegascienceContent;
import com.nucleolab.metrology.MetrologyContent;
import com.nucleolab.nobel.NobelContent;
import com.nucleolab.quantum.QuantumContent;
import com.nucleolab.radiation.RadiationContent;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Collections;
import java.util.concurrent.ConcurrentHashMap;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.frontier.FrontierContent.*;

/** Shared local block coordinates for construction and orientation-aware structural checks. */
public final class MonumentalLayout {
    public record Plan(Map<BlockPos, BlockState> blocks, int centerZ) {}
    private static final Map<MonumentalKind, Plan> PLANS = new ConcurrentHashMap<>();
    private final Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();
    private final int cz;

    private MonumentalLayout(int centerZ) { cz = centerZ; }

    public static Plan of(MonumentalKind kind) {
        return PLANS.computeIfAbsent(kind, MonumentalLayout::create);
    }

    private void put(int x, int y, int z, BlockState state) {
        blocks.put(new BlockPos(x, y, z), state);
    }

    private static Plan create(MonumentalKind kind) {
        Plan plan = switch (kind) {
            case ONION_COLLIDER_1TO1 -> build(8, MonumentalLayout::buildOnion);
            case CONTAINMENT_DOME_1TO1 -> build(10, MonumentalLayout::buildContainment);
            case PROTON_GANTRY_1TO1 -> build(8, MonumentalLayout::buildGantry);
            case JUNO_SPHERE_1TO1 -> build(8, MonumentalLayout::buildJuno);
            case NTR_ROCKET_STAND_1TO1 -> build(0, MonumentalLayout::buildNtr);
            case ADS_CORE_1TO1 -> build(0, MonumentalLayout::buildAds);
            case LINAC_RING_1TO1 -> build(11, MonumentalLayout::buildLinacRing);
            case FUEL_CASCADE_1TO1 -> build(8, MonumentalLayout::buildFuelCanyon);
            case CSNS_SPALLATION_1TO1 -> build(9, MonumentalLayout::buildCsnsHall);
            case SSRF_UNDULATOR_1TO1 -> build(10, MonumentalLayout::buildSsrfRing);
            case METROLOGY_HALL_1TO1 -> build(8, MonumentalLayout::buildMetrologyHall);
            case PET_CT_SUITE_1TO1 -> build(0, MonumentalLayout::buildPetCtSuite);
            case BUBBLE_CHAMBER_1TO1 -> build(6, MonumentalLayout::buildBubbleChamber);
            case SUPER_K_TANK_1TO1 -> build(9, MonumentalLayout::buildSuperKTank);
            case POUND_REBKA_TOWER_1TO1 -> build(6, MonumentalLayout::buildPoundRebkaTower);
            case PENNING_TRAP_1TO1 -> build(6, MonumentalLayout::buildPenningTrap);
            case WU_CRYOSTAT_1TO1 -> build(6, MonumentalLayout::buildWuCryostat);
            case GAMMA_BUNKER_1TO1 -> build(8, MonumentalLayout::buildGammaBunker);
            case MMRTG_CHAMBER_1TO1 -> build(7, MonumentalLayout::buildMmrtgChamber);
            case MUOGRAPHY_TELESCOPE_1TO1 -> build(7, MonumentalLayout::buildMuographyTelescope);
            case TRITIUM_TOWER_1TO1 -> build(7, MonumentalLayout::buildTritiumPlant);
            case OKLO_REACTOR_1TO1 -> build(7, MonumentalLayout::buildOkloReactor);
            case CP1_PILE_1TO1 -> build(8, MonumentalLayout::buildCp1Pile);
            case AMS_FACILITY_1TO1 -> build(7, MonumentalLayout::buildAmsFacility);
            case NEUTRON_SANS_1TO1 -> build(7, MonumentalLayout::buildNeutronSans);
            case UCN_BOTTLE_1TO1 -> build(7, MonumentalLayout::buildUcnBottle);
            case MUON_G2_RING_1TO1 -> build(7, MonumentalLayout::buildMuonG2Ring);
            case ALPHA_G_TOWER_1TO1 -> build(7, MonumentalLayout::buildAlphaGTower);
            case LIGO_KILONOVA_1TO1 -> build(7, MonumentalLayout::buildLigoKilonova);
            case SOLAR_CORE_1TO1 -> build(7, MonumentalLayout::buildSolarCoreLab);
            case MEDICAL_CYCLOTRON_1TO1 -> build(7, MonumentalLayout::buildMedicalCyclotron);
            case MSR_CHEMISTRY_LOOP_1TO1 -> build(7, MonumentalLayout::buildMsrChemistryLoop);
            case DIVERTOR_TESTBED_1TO1 -> build(7, MonumentalLayout::buildDivertorTestbed);
            case LEGEND_GE76_1TO1 -> build(7, MonumentalLayout::buildLegendGe76);
            case NEP_THRUSTER_BAY_1TO1 -> build(7, MonumentalLayout::buildNepThrusterBay);
            case SPI_MITIGATOR_1TO1 -> build(7, MonumentalLayout::buildSpiMitigator);
            case MRI_3T_SUITE_1TO1 -> build(7, MonumentalLayout::buildMri3TSuite);
            case RADIOBIOLOGY_LAB_1TO1 -> build(7, MonumentalLayout::buildRadiobiologyLab);
            case TH229_NUCLEAR_CLOCK_1TO1 -> build(7, MonumentalLayout::buildTh229NuclearClock);
            case HEAVY_WATER_TOWER_1TO1 -> build(7, MonumentalLayout::buildHeavyWaterTower);
            case ANEUTRONIC_FRC_1TO1 -> build(7, MonumentalLayout::buildAneutronicFrc);
            case NUCLEAR_DESALINATION_1TO1 -> build(7, MonumentalLayout::buildNuclearDesalination);
        };
        return withAccess(kind, plan);
    }

    // Optional walkways also appear in the notebook. They are not structural
    // members, so adding them does not change recognition of existing builds.
    private static Plan withAccess(MonumentalKind kind, Plan plan) {
        var access = new MonumentalLayout(plan.centerZ);
        access.blocks.putAll(plan.blocks);
        int front = plan.blocks.keySet().stream().filter(p -> p.getY() == 0)
                .mapToInt(BlockPos::getZ).min().orElseThrow();
        int entrance = switch (kind) {
            case GAMMA_BUNKER_1TO1, CSNS_SPALLATION_1TO1 -> -3;
            default -> 0;
        };
        for (int x = entrance - 1; x <= entrance + 1; x++) {
            access.stair(x, 0, front - 1, Direction.SOUTH);
        }
        if (kind == MonumentalKind.LINAC_RING_1TO1 || kind == MonumentalKind.SSRF_UNDULATOR_1TO1)
            access.ringBridge();
        if (kind == MonumentalKind.METROLOGY_HALL_1TO1) {
            for (int x = -1; x <= 1; x++) {
                access.stair(x, 1, 5, Direction.SOUTH);
                access.put(x, 1, 6, Blocks.POLISHED_ANDESITE.defaultBlockState());
                access.stair(x, 2, 6, Direction.SOUTH);
            }
        }
        return new Plan(Collections.unmodifiableMap(access.blocks), plan.centerZ);
    }

    // Local +Z is forward and +X is right. Face uphill in this frame.
    private void stair(int x, int y, int z, Direction uphill) {
        put(x, y, z, Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, uphill));
    }

    /** Cross above the magnets on the service side. Keep the injector and
     * the shielded optics hutch intact, then descend into the ring. */
    private void ringBridge() {
        var support = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
        for (int step = 1; step <= 4; step++) {
            for (int y = 1; y < step; y++) put(-8, y, step + 3, support);
            stair(-8, step, step + 3, Direction.SOUTH);
        }
        for (int z = 8; z <= 9; z++) {
            for (int y = 1; y <= 3; y++) put(-8, y, z, support);
            for (int x = -8; x <= -5; x++)
                put(x, 4, z, (x == -8 ? Blocks.SEA_LANTERN : Blocks.POLISHED_ANDESITE).defaultBlockState());
            for (int step = 4; step >= 1; step--) {
                for (int y = 1; y < step; y++) put(-step, y, z, support);
                stair(-step, step, z, Direction.WEST);
            }
        }
        for (int x = -8; x <= -5; x++) {
            put(x, 5, 10, Blocks.IRON_BARS.defaultBlockState());
            if (x > -8) put(x, 5, 7, Blocks.IRON_BARS.defaultBlockState());
        }
    }

    private static Plan build(int centerZ, java.util.function.Consumer<MonumentalLayout> compose) {
        var layout = new MonumentalLayout(centerZ);
        compose.accept(layout);
        return new Plan(Collections.unmodifiableMap(layout.blocks), centerZ);
    }

    private void buildOnion() {
        var floor = RadiationContent.CONCRETE.get().defaultBlockState();
        for (int rx = -6; rx <= 6; rx++) for (int rz = 2; rz <= 14; rz++) put(rx, 0, rz, floor);

        // Build 6 concentric cylindrical shells centered at (0, 6, 8) along Z axis (rz = 4..12) with front inspection cutaway!
        int cy = 6;
        for (int dz = -4; dz <= 4; dz++) {
            for (int dx = -5; dx <= 5; dx++) {
                for (int dy = -5; dy <= 5; dy++) {
                    if (cy + dy < 1) continue;
                    // Front-bottom inspection walkway cutaway so Steve can walk right inside!
                    if (dz <= -2 && Math.abs(dx) <= 1 && dy <= -2) continue;
                    double r = Math.hypot(dx, dy);
                    BlockState layer = null;
                    if (r >= 4.4 && r <= 5.3) layer = MUON_CHAMBER_PLATE.get().defaultBlockState();
                    else if (r >= 3.5 && r < 4.4 && Math.abs(dz) <= 3) layer = SOLENOID_CRYOSTAT_RING.get().defaultBlockState();
                    else if (r >= 2.7 && r < 3.5 && Math.abs(dz) <= 3) layer = HADRON_HCAL_IRON.get().defaultBlockState();
                    else if (r >= 2.0 && r < 2.7 && Math.abs(dz) <= 2) layer = CRYSTAL_ECAL_RING.get().defaultBlockState();
                    else if (r >= 1.3 && r < 2.0 && Math.abs(dz) <= 2) layer = GEM_TRACKER_SHELL.get().defaultBlockState();
                    else if (r >= 0.7 && r < 1.3 && Math.abs(dz) <= 1) layer = VERTEX_SILICON_BARREL.get().defaultBlockState();
                    if (layer != null) put(dx, cy + dy, cz + dz, layer);
                }
            }
        }
        put(0, 1, 3, MegascienceContent.ONION_COLLIDER_HALL.get().defaultBlockState());
    }

    private void buildContainment() {
        var conc = CONTAINMENT_CONCRETE_DOME.get().defaultBlockState();
        var liner = STEEL_LINER_WALL.get().defaultBlockState();
        var par = PAR_RECOMBINER_UNIT.get().defaultBlockState();
        var catcher = CORE_CATCHER_CRUCIBLE.get().defaultBlockState();
        var prhr = PRHR_GRAVITY_TANK.get().defaultBlockState();
        int cz = 10;

        for (int dx = -7; dx <= 7; dx++) {
            for (int dz = -7; dz <= 7; dz++) {
                double r = Math.hypot(dx, dz);
                if (r <= 7.4) put(dx, 0, cz + dz, r <= 2.4 ? catcher : RadiationContent.CONCRETE.get().defaultBlockState());
                // Vertical double-wall cylinder (y = 1..10) with walkable front airlock doorway (dz <= -5, |dx|<=1, y<=3)
                for (int y = 1; y <= 10; y++) {
                    if (dz <= -5 && Math.abs(dx) <= 1 && y <= 3) continue;
                    if (r >= 6.3 && r <= 7.4) put(dx, y, cz + dz, conc);
                    else if (r >= 5.0 && r <= 5.9 && y <= 9) put(dx, y, cz + dz, liner);
                }
                // Hemispherical concrete dome cap (y = 11..16)
                for (int y = 11; y <= 16; y++) {
                    double dy = y - 10.0;
                    double rad3 = Math.sqrt(dx * dx + dz * dz + dy * dy);
                    if (rad3 >= 6.0 && rad3 <= 7.3) put(dx, y, cz + dz, conc);
                }
            }
        }
        // Wall-mounted Passive Autocatalytic Recombiner (PAR) hydrogen racks + Roof PRHR Gravity Water Tank
        for (int s : new int[]{-4, 4}) {
            put(s, 3, cz, par);
            put(s, 4, cz, par);
            put(0, 3, cz + s, par);
        }
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
            put(dx, 11, cz + dz, prhr);
            put(dx, 12, cz + dz, prhr);
        }
        put(0, 1, cz - 5, AdvancedEngContent.CONTAINMENT_SAFETY_CONSOLE.get().defaultBlockState());
    }

    private void buildGantry() {
        var floor = RadiationContent.CONCRETE.get().defaultBlockState();
        for (int dx = -5; dx <= 5; dx++) for (int rz = 2; rz <= 13; rz++) put(dx, 0, rz, floor);

        int cy = 5;
        for (int dz = -3; dz <= 3; dz++) {
            for (int dx = -5; dx <= 5; dx++) {
                for (int dy = -4; dy <= 5; dy++) {
                    if (cy + dy < 1) continue;
                    double r = Math.hypot(dx, dy);
                    if (r >= 4.2 && r <= 5.2 && Math.abs(dz) == 3) {
                        put(dx, cy + dy, cz + dz, GANTRY_STEEL_DRUM.get().defaultBlockState());
                    } else if (r >= 3.2 && r < 4.2 && Math.abs(dz) <= 1 && dy >= 0) {
                        put(dx, cy + dy, cz + dz, SUPERCONDUCTING_BENDING_MAGNET.get().defaultBlockState());
                    }
                }
            }
        }
        for (int dz = -1; dz <= 1; dz++) put(0, 1, cz + dz, TREATMENT_COUCH_BLOCK.get().defaultBlockState());
        put(0, 1, 3, AcceleratorContent.RADIOTHERAPY_GANTRY.get().defaultBlockState());
    }

    private void buildJuno() {
        var water = WATER_SHIELD_VETO_WALL.get().defaultBlockState();
        var pmt = PMT_ARRAY_WALL.get().defaultBlockState();
        var acrylic = ACRYLIC_VESSEL_SHELL.get().defaultBlockState();
        int cy = 6;
        for (int dx = -5; dx <= 5; dx++) for (int rz = 2; rz <= 14; rz++) put(dx, 0, rz, water);

        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                for (int dy = -5; dy <= 5; dy++) {
                    if (cy + dy < 1) continue;
                    if (dz <= -3 && Math.abs(dx) <= 1 && dy <= -2) continue; // Walkable front portal
                    double r = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    if (r >= 4.4 && r <= 5.3) put(dx, cy + dy, cz + dz, pmt);
                    else if (r >= 2.8 && r <= 3.6) put(dx, cy + dy, cz + dz, acrylic);
                }
            }
        }
        put(0, 1, 3, MegascienceContent.DEEP_UNDERGROUND_LAB.get().defaultBlockState());
    }

    private void buildNtr() {
        buildNtrAt(0, 7);
    }

    private void buildAds() {
        buildAdsAt(0, 7);
    }

    private void buildLinacRing() {
        var floor = RadiationContent.CONCRETE.get().defaultBlockState();
        var srf = SRF_CRYOMODULE_BLOCK.get().defaultBlockState();
        var fodo = FODO_DIPOLE_MAGNET.get().defaultBlockState();
        var kly = RF_KLYSTRON_TOWER.get().defaultBlockState();
        var dump = AcceleratorContent.BEAM_DUMP_SHIELD.get().defaultBlockState();
        for (int dx = -8; dx <= 8; dx++) for (int dz = -8; dz <= 8; dz++) put(dx, 0, cz + dz, floor);
        // 15 m Diameter FODO Synchrotron Bending Storage Ring (r = 6..7.5)
        for (int dx = -7; dx <= 7; dx++) {
            for (int dz = -7; dz <= 7; dz++) {
                double r = Math.hypot(dx, dz);
                if (r >= 6.0 && r <= 7.2) {
                    put(dx, 1, cz + dz, fodo);
                    if ((Math.abs(dx) + Math.abs(dz)) % 3 == 0) put(dx, 2, cz + dz, fodo);
                }
            }
        }
        // 2 K Nb SRF Cryomodule Linear Injector Tunnel feeding tangentially into the ring
        for (int dx = -5; dx <= 5; dx++) {
            put(dx, 1, cz - 7, srf);
            if (Math.abs(dx) % 2 == 0) put(dx, 2, cz - 7, srf);
        }
        // Four High-Power RF Klystron Towers + Heavy Lead Beam Dump Extraction Vault
        for (int sx : new int[]{-3, 3}) {
            for (int y = 1; y <= 5; y++) put(sx, y, cz, kly);
        }
        for (int dx = 6; dx <= 8; dx++) for (int y = 1; y <= 3; y++) put(dx, y, cz - 7, dump);
        put(0, 1, cz, AcceleratorContent.RING_ACCELERATOR_CONSOLE.get().defaultBlockState());
        put(0, 1, cz - 5, AcceleratorContent.TANDEM_LINAC_INJECTOR.get().defaultBlockState());
    }

    private void buildFuelCanyon() {
        var floor = RadiationContent.CONCRETE.get().defaultBlockState();
        var rotor = CENTRIFUGE_ROTOR_COLUMN.get().defaultBlockState();
        var purex = PUREX_PULSE_COLUMN.get().defaultBlockState();
        var glass = RadiationContent.LEAD_GLASS.get().defaultBlockState();
        for (int dx = -7; dx <= 7; dx++) for (int dz = -6; dz <= 6; dz++) put(dx, 0, cz + dz, floor);
        // Left Canyon Wing: 3x3 Supercritical UF6 Gas Centrifuge Cascade Columns (height 5 m)
        for (int rx : new int[]{-5, -3, -1}) {
            for (int rz : new int[]{-3, 0, 3}) {
                for (int y = 1; y <= 5; y++) put(rx, y, cz + rz, rotor);
            }
        }
        // Right Canyon Wing: 3x2 PUREX 30% TBP Counter-Current Pulse Extraction Columns (height 6 m) behind Lead-Glass Gallery
        for (int rx : new int[]{2, 4, 6}) {
            for (int rz : new int[]{-2, 2}) {
                for (int y = 1; y <= 6; y++) put(rx, y, cz + rz, purex);
            }
        }
        for (int dx = -6; dx <= 6; dx++) {
            if (Math.abs(dx) > 1) {
                put(dx, 1, cz - 5, floor);
                put(dx, 2, cz - 5, glass);
                put(dx, 3, cz - 5, glass);
            }
        }
        put(0, 1, cz - 4, AdvancedEngContent.FUEL_CASCADE_PUREX_BENCH.get().defaultBlockState());
    }

    private void buildCsnsHall() {
        var floor = RadiationContent.CONCRETE.get().defaultBlockState();
        var iron = HADRON_HCAL_IRON.get().defaultBlockState();
        var conc = CONTAINMENT_CONCRETE_DOME.get().defaultBlockState();
        var cryo = SOLENOID_CRYOSTAT_RING.get().defaultBlockState();
        var srf = SRF_CRYOMODULE_BLOCK.get().defaultBlockState();
        var steel = STEEL_LINER_WALL.get().defaultBlockState();
        var dump = AcceleratorContent.BEAM_DUMP_SHIELD.get().defaultBlockState();
        for (int dx = -7; dx <= 7; dx++) for (int dz = -7; dz <= 7; dz++) put(dx, 0, cz + dz, floor);
        // Central 7x7x6 Heavy Iron/Concrete Spallation Target Monolith with 20 K H2 Cryostat core
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                double r = Math.hypot(dx, dz);
                if (r >= 2.2 && r <= 3.4) {
                    for (int y = 1; y <= 6; y++) {
                        if (dz <= -2 && Math.abs(dx) <= 1 && y <= 2) continue; // front beam window
                        put(dx, y, cz + dz, y <= 3 ? iron : conc);
                    }
                } else if (r <= 1.2) {
                    put(dx, 2, cz + dz, cryo);
                    put(dx, 3, cz + dz, cryo);
                }
            }
        }
        // Incoming 1.6 GeV Proton Beamline (north/back) + 2 Radial TOF Neutron Beamline Guides (east/west)
        for (int dz = 4; dz <= 7; dz++) { put(0, 2, cz + dz, srf); put(0, 1, cz + dz, steel); }
        for (int dx = 4; dx <= 7; dx++) {
            put(dx, 2, cz, steel); put(dx, 1, cz, dump);
            put(-dx, 2, cz, steel); put(-dx, 1, cz, dump);
        }
        put(0, 1, cz - 4, MegascienceContent.SPALLATION_NEUTRON_SOURCE.get().defaultBlockState());
    }

    private void buildSsrfRing() {
        var floor = RadiationContent.CONCRETE.get().defaultBlockState();
        var fodo = FODO_DIPOLE_MAGNET.get().defaultBlockState();
        var bend = SUPERCONDUCTING_BENDING_MAGNET.get().defaultBlockState();
        var kly = RF_KLYSTRON_TOWER.get().defaultBlockState();
        var steel = STEEL_LINER_WALL.get().defaultBlockState();
        var glass = RadiationContent.LEAD_GLASS.get().defaultBlockState();
        for (int dx = -8; dx <= 8; dx++) for (int dz = -8; dz <= 8; dz++) put(dx, 0, cz + dz, floor);
        // 15 m SSRF/HEPS Electron Storage Ring + Periodic Halbach Undulator Straight Sections
        for (int dx = -7; dx <= 7; dx++) {
            for (int dz = -7; dz <= 7; dz++) {
                double r = Math.hypot(dx, dz);
                if (r >= 5.6 && r <= 6.8) {
                    put(dx, 1, cz + dz, Math.abs(dz) <= 1 ? bend : fodo);
                    if ((Math.abs(dx) + Math.abs(dz)) % 4 == 0) put(dx, 2, cz + dz, kly);
                }
            }
        }
        // Tangent Experimental Bragg Optics Hutch (Radiation-shielded steel + lead-glass observation wall)
        for (int dx = -3; dx <= 3; dx++) {
            put(dx, 1, cz - 7, steel);
            put(dx, 2, cz - 7, glass);
            put(dx, 3, cz - 7, steel);
        }
        put(0, 1, cz, MegascienceContent.SYNCHROTRON_LIGHT_SOURCE.get().defaultBlockState());
    }

    private void buildMetrologyHall() {
        var conc = CONTAINMENT_CONCRETE_DOME.get().defaultBlockState();
        var steel = STEEL_LINER_WALL.get().defaultBlockState();
        var veto = WATER_SHIELD_VETO_WALL.get().defaultBlockState();
        var para = RadiationContent.PARAFFIN.get().defaultBlockState();
        var grate = Blocks.IRON_BARS.defaultBlockState();
        // Thick Concrete Vault Perimeter (17x8x13) with Low-Scatter Elevated Iron-Grating Catwalk & 1 m MnSO4 Pit
        for (int dx = -7; dx <= 7; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                boolean wall = Math.abs(dx) == 7 || Math.abs(dz) == 5;
                put(dx, 0, cz + dz, RadiationContent.CONCRETE.get().defaultBlockState());
                if (wall) {
                    for (int y = 1; y <= 6; y++) {
                        if (dz == -5 && Math.abs(dx) <= 1 && y <= 3) continue; // entry doorway
                        put(dx, y, cz + dz, y <= 2 ? conc : steel);
                    }
                } else if (Math.abs(dz) <= 1 && Math.abs(dx) <= 5) {
                    put(dx, 2, cz + dz, Math.abs(dx) <= 1 ? steel : grate); // Low-scatter raised calibration catwalk!
                }
            }
        }
        // Water-Veto & Paraffin Backstop Wall + 1 m Manganese Bath Vault Pit + ISO 4037 Rail Gallery
        for (int dx = -4; dx <= 4; dx++) {
            put(dx, 1, cz + 4, veto);
            put(dx, 2, cz + 4, veto);
            put(dx, 3, cz + 4, para);
        }
        put(-4, 1, cz - 3, MetrologyContent.MANGANESE_BATH_TANK.get().defaultBlockState());
        put(4, 1, cz - 3, MetrologyContent.ISO_DOSIMETRY_RAIL.get().defaultBlockState());
        put(0, 3, cz, MetrologyContent.NEUTRON_CALIBRATION_HALL.get().defaultBlockState());
    }

    private void buildPetCtSuite() {
        buildPetCtAt(0, 6);
    }

    private void buildBubbleChamber() {
        var floor = RadiationContent.CONCRETE.get().defaultBlockState();
        var win = NobelContent.BUBBLE_CHAMBER_WINDOW.get().defaultBlockState();
        var coil = SOLENOID_CRYOSTAT_RING.get().defaultBlockState();
        var steel = STEEL_LINER_WALL.get().defaultBlockState();
        for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) put(dx, 0, cz + dz, floor);
        // 7x7x7 Superconducting Liquid-H2 Bubble Chamber Cylinder (translucent front viewing windows + magnet yoke!)
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                boolean rim = Math.abs(dx) == 2 || Math.abs(dz) == 2;
                if (!rim) continue;
                for (int y = 1; y <= 6; y++) {
                    if (y == 1 || y == 6) put(dx, y, cz + dz, coil);
                    else put(dx, y, cz + dz, dz <= 0 ? win : steel);
                }
            }
        }
        put(0, 1, cz - 3, NobelContent.BUBBLE_CHAMBER_CONSOLE.get().defaultBlockState());
    }

    private void buildSuperKTank() {
        var pmt = PMT_ARRAY_WALL.get().defaultBlockState();
        var veto = WATER_SHIELD_VETO_WALL.get().defaultBlockState();
        var floor = RadiationContent.CONCRETE.get().defaultBlockState();
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                double r = Math.hypot(dx, dz);
                if (r <= 6.4) put(dx, 0, cz + dz, r <= 4.5 ? pmt : floor);
                for (int y = 1; y <= 13; y++) {
                    if (dz <= -4 && Math.abs(dx) <= 1 && y <= 3) continue; // front cutaway gallery
                    if (r >= 5.3 && r <= 6.4) put(dx, y, cz + dz, veto);
                    else if (r >= 4.2 && r < 5.3 && y <= 12) put(dx, y, cz + dz, pmt);
                }
            }
        }
        put(0, 1, cz - 5, NobelContent.SOLAR_NEUTRINO_OBSERVATORY.get().defaultBlockState());
    }

    private void buildPoundRebkaTower() {
        var col = NobelContent.MOSSBAUER_TOWER_COLUMN.get().defaultBlockState();
        var steel = STEEL_LINER_WALL.get().defaultBlockState();
        var floor = RadiationContent.CONCRETE.get().defaultBlockState();
        for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) put(dx, 0, cz + dz, floor);
        // Towering 19-meter vertical Harvard Jefferson Mössbauer Gravitational Redshift Shaft!
        for (int y = 1; y <= 18; y++) {
            for (int sx : new int[]{-2, 2}) for (int sz : new int[]{-2, 2}) put(sx, y, cz + sz, steel);
            if (y % 2 == 1) {
                put(-1, y, cz + 1, col);
                put(1, y, cz + 1, col);
                put(0, y, cz + 2, col);
            }
        }
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) put(dx, 19, cz + dz, col);
        put(0, 1, cz - 2, NobelContent.MOSSBAUER_GRAVITY_TOWER.get().defaultBlockState());
    }

    private void buildPenningTrap() {
        var floor = RadiationContent.CONCRETE.get().defaultBlockState();
        var gold = QuantumContent.PENNING_ELECTRODE_RING.get().defaultBlockState();
        var coil = SOLENOID_CRYOSTAT_RING.get().defaultBlockState();
        var steel = STEEL_LINER_WALL.get().defaultBlockState();
        for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) put(dx, 0, cz + dz, floor);
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (Math.abs(dx) != 2 && Math.abs(dz) != 2) continue;
                for (int y = 1; y <= 6; y++) {
                    if (dz == -2 && Math.abs(dx) <= 1 && y <= 3) continue;
                    put(dx, y, cz + dz, (y == 3 || y == 4) ? gold : (y == 1 || y == 6 ? coil : steel));
                }
            }
        }
        put(0, 1, cz - 3, QuantumContent.PENNING_TRAP_SPECTROMETER.get().defaultBlockState());
    }

    private void buildWuCryostat() {
        var floor = RadiationContent.CONCRETE.get().defaultBlockState();
        var wall = QuantumContent.ADIABATIC_CRYOSTAT_WALL.get().defaultBlockState();
        var coil = SOLENOID_CRYOSTAT_RING.get().defaultBlockState();
        for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) put(dx, 0, cz + dz, floor);
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (Math.abs(dx) != 2 && Math.abs(dz) != 2) continue;
                for (int y = 1; y <= 6; y++) {
                    if (dz == -2 && Math.abs(dx) <= 1 && y <= 3) continue;
                    put(dx, y, cz + dz, (y == 1 || y == 6) ? coil : wall);
                }
            }
        }
        put(0, 1, cz - 3, QuantumContent.WU_PARITY_CRYOSTAT.get().defaultBlockState());
    }

    private void buildGammaBunker() {
        var maze = AppliedContent.IRRADIATOR_MAZE_CONCRETE.get().defaultBlockState();
        var pool = WATER_SHIELD_VETO_WALL.get().defaultBlockState();
        var steel = STEEL_LINER_WALL.get().defaultBlockState();
        for (int dx = -5; dx <= 5; dx++) for (int dz = -5; dz <= 5; dz++) put(dx, 0, cz + dz, Math.hypot(dx, dz) <= 2.3 ? pool : maze);
        // 1:1 11x9x11 Thick Concrete Labyrinth Maze Bunker with internal baffle wall!
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                boolean rim = Math.abs(dx) == 5 || Math.abs(dz) == 5;
                boolean baffle = dz == -2 && dx >= -3 && dx <= 2;
                if (!rim && !baffle) continue;
                for (int y = 1; y <= 7; y++) {
                    if (dz == -5 && dx >= -4 && dx <= -2 && y <= 3) continue; // Offset labyrinth entry portal!
                    put(dx, y, cz + dz, y == 7 ? steel : maze);
                }
            }
        }
        put(0, 1, cz - 6, AppliedContent.INDUSTRIAL_IRRADIATOR_CONSOLE.get().defaultBlockState());
    }

    private void buildMmrtgChamber() {
        var wall = AppliedContent.THERMAL_VAC_CHAMBER_WALL.get().defaultBlockState();
        var rad = SPACE_RADIATOR_PANEL.get().defaultBlockState();
        var floor = RadiationContent.CONCRETE.get().defaultBlockState();
        for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) put(dx, 0, cz + dz, floor);
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                if (Math.abs(dx) != 3 && Math.abs(dz) != 3) continue;
                for (int y = 1; y <= 6; y++) {
                    if (dz == -3 && Math.abs(dx) <= 1 && y <= 3) continue;
                    put(dx, y, cz + dz, (y == 3 || y == 4) && Math.abs(dx) == 3 ? rad : wall);
                }
            }
        }
        put(0, 1, cz - 4, AppliedContent.SPACE_RTG_BAY_CONSOLE.get().defaultBlockState());
    }

    private void buildMuographyTelescope() {
        var plane = CentennialContent.MUON_HODOSCOPE_PLANE.get().defaultBlockState();
        var steel = STEEL_LINER_WALL.get().defaultBlockState();
        var floor = RadiationContent.CONCRETE.get().defaultBlockState();
        for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) put(dx, 0, cz + dz, floor);
        // 3 stacked large-area scintillator hodoscope planes held by 4 corner steel gantries!
        for (int sx : new int[]{-3, 3}) for (int sz : new int[]{-3, 3}) {
            for (int y = 1; y <= 8; y++) put(sx, y, cz + sz, steel);
        }
        for (int y : new int[]{2, 5, 8}) {
            for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
                if (Math.abs(dx) == 2 || Math.abs(dz) == 2) put(dx, y, cz + dz, plane);
            }
        }
        put(0, 1, cz - 4, CentennialContent.MUOGRAPHY_SCANNER_CONSOLE.get().defaultBlockState());
    }

    private void buildTritiumPlant() {
        var col = CentennialContent.CRYO_DISTILLATION_COLUMN.get().defaultBlockState();
        var steel = STEEL_LINER_WALL.get().defaultBlockState();
        var coil = SOLENOID_CRYOSTAT_RING.get().defaultBlockState();
        var floor = RadiationContent.CONCRETE.get().defaultBlockState();
        for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) put(dx, 0, cz + dz, floor);
        // 1:1 9x13x9 Cryogenic 24 K Tritium Fractional Distillation Tower!
        for (int y = 1; y <= 12; y++) {
            for (int sx : new int[]{-2, 2}) for (int sz : new int[]{-2, 2}) put(sx, y, cz + sz, steel);
            if (y % 2 == 1) {
                put(-1, y, cz + 1, col);
                put(1, y, cz + 1, col);
                put(0, y, cz + 2, col);
            } else {
                put(0, y, cz - 1, coil);
            }
        }
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) put(dx, 13, cz + dz, col);
        put(0, 1, cz - 3, CentennialContent.TRITIUM_FUEL_PLANT_CONSOLE.get().defaultBlockState());
    }

    private void buildOkloReactor() {
        var okloMat = HistoryContent.OKLO_SANDSTONE_MATRIX.get().defaultBlockState();
        var waterWall = WATER_SHIELD_VETO_WALL.get().defaultBlockState();
        var floor = Blocks.SMOOTH_SANDSTONE.defaultBlockState();
        for (int dx = -5; dx <= 5; dx++) for (int dz = -5; dz <= 5; dz++) put(dx, 0, cz + dz, floor);
        for (int y = 1; y <= 6; y++) {
            for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
                double r = Math.hypot(dx, dz);
                if (r >= 2.2 && r <= 3.3 && !(dz == -3 && Math.abs(dx) <= 1 && y <= 2)) {
                    put(dx, y, cz + dz, (y == 3 || y == 4) && Math.abs(dx) == 3 ? waterWall : okloMat);
                }
            }
        }
        // Keep the spring inside the outcrop, clear of the console and neighbouring paths.
        put(0, 1, cz - 2, Blocks.SMOOTH_SANDSTONE_SLAB.defaultBlockState());
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) put(dx, 1, cz + dz, Blocks.WATER.defaultBlockState());
        put(0, 1, cz - 4, HistoryContent.OKLO_REACTOR_CONSOLE.get().defaultBlockState());
    }

    private void buildCp1Pile() {
        var grap = HistoryContent.CP1_GRAPHITE_BRICK.get().defaultBlockState();
        var steel = STEEL_LINER_WALL.get().defaultBlockState();
        var floor = RadiationContent.CONCRETE.get().defaultBlockState();
        for (int dx = -6; dx <= 6; dx++) for (int dz = -6; dz <= 6; dz++) put(dx, 0, cz + dz, floor);
        for (int y = 1; y <= 6; y++) {
            int rad = (y == 1 || y == 6) ? 2 : 3;
            for (int dx = -rad; dx <= rad; dx++) for (int dz = -rad; dz <= rad; dz++) {
                if (Math.abs(dx) == rad || Math.abs(dz) == rad) {
                    if (dz == -rad && Math.abs(dx) <= 1 && y <= 2) continue;
                    put(dx, y, cz + dz, (y == 6 && Math.abs(dx) == 2 && Math.abs(dz) == 2) ? steel : grap);
                }
            }
        }
        put(0, 1, cz - 4, HistoryContent.CP1_PILE_CONSOLE.get().defaultBlockState());
    }

    private void buildAmsFacility() {
        var yoke = HistoryContent.AMS_MAGNET_YOKE.get().defaultBlockState();
        var srf = SRF_CRYOMODULE_BLOCK.get().defaultBlockState();
        var steel = STEEL_LINER_WALL.get().defaultBlockState();
        var floor = RadiationContent.CONCRETE.get().defaultBlockState();
        for (int dx = -5; dx <= 5; dx++) for (int dz = -4; dz <= 4; dz++) put(dx, 0, cz + dz, floor);
        for (int dz = -2; dz <= 3; dz++) {
            put(-2, 1, cz + dz, srf);
            put(-2, 2, cz + dz, steel);
        }
        for (int dx = -1; dx <= 2; dx++) for (int y = 1; y <= 4; y++) {
            put(dx, y, cz + 2, yoke);
            put(dx, y, cz + 3, yoke);
        }
        for (int dz = -2; dz <= 1; dz++) {
            put(2, 1, cz + dz, steel);
            put(2, 2, cz + dz, yoke);
        }
        put(0, 1, cz - 4, HistoryContent.AMS_SPECTROMETER_CONSOLE.get().defaultBlockState());
    }

    private void buildNeutronSans() {
        var guide = PrecisionContent.NEUTRON_SUPERMIRROR_GUIDE.get().defaultBlockState();
        var steel = STEEL_LINER_WALL.get().defaultBlockState();
        var floor = RadiationContent.CONCRETE.get().defaultBlockState();
        for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) put(dx, 0, cz + dz, floor);
        for (int dz = -2; dz <= 4; dz++) {
            for (int y = 1; y <= 3; y++) { put(-1, y, cz + dz, guide); put(1, y, cz + dz, guide); }
            put(0, 3, cz + dz, steel);
        }
        for (int dx = -2; dx <= 2; dx++) for (int y = 1; y <= 4; y++) put(dx, y, cz + 4, steel);
        put(0, 1, cz - 4, PrecisionContent.NEUTRON_DIFFRACTOMETER_CONSOLE.get().defaultBlockState());
    }

    private void buildUcnBottle() {
        var coil = PrecisionContent.UCN_MAGNETIC_TRAP_COIL.get().defaultBlockState();
        var cryo = SOLENOID_CRYOSTAT_RING.get().defaultBlockState();
        var floor = RadiationContent.CONCRETE.get().defaultBlockState();
        for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) put(dx, 0, cz + dz, floor);
        for (int y = 1; y <= 6; y++) {
            for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
                if (Math.abs(dx) == 2 || Math.abs(dz) == 2) {
                    if (dz == -2 && dx == 0 && y <= 2) continue;
                    put(dx, y, cz + dz, (y == 2 || y == 4) ? coil : cryo);
                }
            }
        }
        put(0, 1, cz - 4, PrecisionContent.UCN_LIFETIME_BOTTLE_CONSOLE.get().defaultBlockState());
    }

    private void buildMuonG2Ring() {
        var mag = PrecisionContent.MUON_STORAGE_MAGNET.get().defaultBlockState();
        var cryo = SOLENOID_CRYOSTAT_RING.get().defaultBlockState();
        var floor = RadiationContent.CONCRETE.get().defaultBlockState();
        for (int dx = -5; dx <= 5; dx++) for (int dz = -5; dz <= 5; dz++) put(dx, 0, cz + dz, floor);
        for (int y = 1; y <= 4; y++) {
            for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
                double r = Math.hypot(dx, dz);
                if (r >= 2.2 && r <= 3.3 && !(dz == -3 && Math.abs(dx) <= 1 && y <= 2)) {
                    put(dx, y, cz + dz, (y == 2 || y == 3) ? mag : cryo);
                }
            }
        }
        put(0, 1, cz - 4, PrecisionContent.MUON_G2_RING_CONSOLE.get().defaultBlockState());
    }

    private void buildAlphaGTower() {
        var adRing = CosmosContent.ANTIPROTON_DECELERATOR_RING.get().defaultBlockState();
        var cryo = SOLENOID_CRYOSTAT_RING.get().defaultBlockState();
        var floor = Blocks.POLISHED_BLACKSTONE.defaultBlockState();
        for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) put(dx, 0, cz + dz, floor);
        for (int y = 1; y <= 8; y++) {
            for (int sx : new int[]{-2, 2}) for (int sz : new int[]{-2, 2}) put(sx, y, cz + sz, (y % 2 == 0) ? adRing : cryo);
            if (y == 4 || y == 8) {
                for (int d = -1; d <= 1; d++) { put(d, y, cz + 2, adRing); put(d, y, cz - 2, adRing); }
            }
        }
        put(0, 1, cz - 4, CosmosContent.ANTIMATTER_TRAP_CONSOLE.get().defaultBlockState());
    }

    private void buildLigoKilonova() {
        var tube = CosmosContent.LIGO_VACUUM_BEAM_TUBE.get().defaultBlockState();
        var steel = STEEL_LINER_WALL.get().defaultBlockState();
        var floor = RadiationContent.CONCRETE.get().defaultBlockState();
        for (int dx = -5; dx <= 5; dx++) for (int dz = -4; dz <= 5; dz++) put(dx, 0, cz + dz, floor);
        for (int dx = -4; dx <= 4; dx++) {
            put(dx, 1, cz + 3, tube); put(dx, 2, cz + 3, tube);
            if (Math.abs(dx) == 4) { put(dx, 3, cz + 3, steel); put(dx, 4, cz + 3, steel); }
        }
        for (int dz = -2; dz <= 3; dz++) {
            put(-4, 1, cz + dz, tube); put(-4, 2, cz + dz, tube);
            put(4, 1, cz + dz, steel); put(4, 2, cz + dz, tube);
        }
        put(0, 1, cz - 4, CosmosContent.GW_KILONOVA_CONSOLE.get().defaultBlockState());
    }

    private void buildSolarCoreLab() {
        var dome = CosmosContent.BOREXINO_SCINTILLATOR_DOME.get().defaultBlockState();
        var pmt = PMT_ARRAY_WALL.get().defaultBlockState();
        var floor = Blocks.POLISHED_BLACKSTONE.defaultBlockState();
        for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) put(dx, 0, cz + dz, floor);
        for (int y = 1; y <= 6; y++) {
            for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
                double r = Math.hypot(dx, dz);
                if (r >= 2.2 && r <= 3.3 && !(dz == -3 && Math.abs(dx) <= 1 && y <= 2)) {
                    put(dx, y, cz + dz, (y == 3 || y == 4) ? dome : pmt);
                }
            }
        }
        put(0, 1, cz - 4, CosmosContent.SOLAR_CORE_CONSOLE.get().defaultBlockState());
    }

    private void buildMedicalCyclotron() {
        var shield = EngFrontierContent.CYCLOTRON_SELF_SHIELD_WALL.get().defaultBlockState();
        var steel = STEEL_LINER_WALL.get().defaultBlockState();
        var cryo = SOLENOID_CRYOSTAT_RING.get().defaultBlockState();
        var floor = RadiationContent.CONCRETE.get().defaultBlockState();
        for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) put(dx, 0, cz + dz, floor);
        for (int y = 1; y <= 6; y++) {
            for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
                boolean wall = Math.abs(dx) == 3 || Math.abs(dz) == 3;
                if (wall && !(dz == -3 && Math.abs(dx) <= 1 && y <= 2)) {
                    put(dx, y, cz + dz, y == 6 ? steel : shield);
                }
            }
        }
        put(0, 1, cz, cryo);
        put(0, 2, cz, cryo);
        put(0, 1, cz - 4, EngFrontierContent.MEDICAL_CYCLOTRON_CONSOLE.get().defaultBlockState());
    }

    private void buildMsrChemistryLoop() {
        var hastelloy = EngFrontierContent.HASTELLOY_SALT_VESSEL.get().defaultBlockState();
        var steel = STEEL_LINER_WALL.get().defaultBlockState();
        var floor = RadiationContent.CONCRETE.get().defaultBlockState();
        for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) put(dx, 0, cz + dz, floor);
        for (int y = 1; y <= 7; y++) {
            for (int sx : new int[]{-2, 2}) for (int sz : new int[]{-2, 2}) {
                put(sx, y, cz + sz, (y % 2 == 0) ? hastelloy : steel);
            }
            if (y == 2 || y == 5 || y == 7) {
                for (int d = -1; d <= 1; d++) {
                    put(d, y, cz + 2, hastelloy);
                    put(d, y, cz - 2, hastelloy);
                }
            }
        }
        put(0, 1, cz - 4, EngFrontierContent.MSR_CHEMISTRY_CONSOLE.get().defaultBlockState());
    }

    private void buildDivertorTestbed() {
        var tungsten = EngFrontierContent.TUNGSTEN_MONOBLOCK_TILE.get().defaultBlockState();
        var cryo = SOLENOID_CRYOSTAT_RING.get().defaultBlockState();
        var floor = RadiationContent.CONCRETE.get().defaultBlockState();
        for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) put(dx, 0, cz + dz, floor);
        for (int y = 1; y <= 6; y++) {
            for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
                double r = Math.hypot(dx, dz);
                if (r >= 2.2 && r <= 3.3 && !(dz == -3 && Math.abs(dx) <= 1 && y <= 2)) {
                    put(dx, y, cz + dz, (y <= 3) ? tungsten : cryo);
                }
            }
        }
        put(0, 1, cz - 4, EngFrontierContent.DIVERTOR_PLASMA_CONSOLE.get().defaultBlockState());
    }

    private void buildLegendGe76() {
        var geWall = Grand20Content.ENRICHED_GE76_CRYOSTAT.get().defaultBlockState();
        var cryo = SOLENOID_CRYOSTAT_RING.get().defaultBlockState();
        var floor = RadiationContent.CONCRETE.get().defaultBlockState();
        for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) put(dx, 0, cz + dz, floor);
        for (int y = 1; y <= 6; y++) {
            for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
                double r = Math.hypot(dx, dz);
                if (r >= 2.2 && r <= 3.3 && !(dz == -3 && Math.abs(dx) <= 1 && y <= 2)) {
                    put(dx, y, cz + dz, (y % 2 == 0) ? geWall : cryo);
                }
            }
        }
        put(0, 1, cz - 4, Grand20Content.DOUBLE_BETA_CONSOLE.get().defaultBlockState());
    }

    private void buildNepThrusterBay() {
        var hall = Grand20Content.XENON_HALL_THRUSTER_RING.get().defaultBlockState();
        var rad = SPACE_RADIATOR_PANEL.get().defaultBlockState();
        var steel = STEEL_LINER_WALL.get().defaultBlockState();
        var floor = RadiationContent.CONCRETE.get().defaultBlockState();
        for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) put(dx, 0, cz + dz, floor);
        for (int y = 1; y <= 6; y++) {
            for (int sx : new int[]{-3, 3}) for (int sz : new int[]{-2, 2}) {
                put(sx, y, cz + sz, y <= 3 ? rad : steel);
            }
            for (int dx = -2; dx <= 2; dx++) {
                put(dx, y, cz + 2, (y == 3 || y == 4) ? hall : steel);
            }
        }
        put(0, 1, cz - 4, Grand20Content.NEP_THRUSTER_CONSOLE.get().defaultBlockState());
    }

    private void buildSpiMitigator() {
        var spiWall = Grand20Content.SHATTERED_PELLET_GUN_WALL.get().defaultBlockState();
        var cryo = SOLENOID_CRYOSTAT_RING.get().defaultBlockState();
        var floor = RadiationContent.CONCRETE.get().defaultBlockState();
        for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) put(dx, 0, cz + dz, floor);
        for (int y = 1; y <= 6; y++) {
            for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
                boolean wall = Math.abs(dx) == 3 || Math.abs(dz) == 3;
                if (wall && !(dz == -3 && Math.abs(dx) <= 1 && y <= 2)) {
                    put(dx, y, cz + dz, (y <= 4) ? spiWall : cryo);
                }
            }
        }
        put(0, 1, cz - 4, Grand20Content.DISRUPTION_SPI_CONSOLE.get().defaultBlockState());
    }

    private void buildMri3TSuite() {
        var mri = QuantumBioContent.SUPERCONDUCTING_MRI_BORE.get().defaultBlockState();
        var cryo = SOLENOID_CRYOSTAT_RING.get().defaultBlockState();
        var floor = Blocks.WHITE_CONCRETE.defaultBlockState();
        for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) put(dx, 0, cz + dz, floor);
        for (int y = 1; y <= 6; y++) {
            for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
                double r = Math.hypot(dx, dz);
                if (r >= 2.2 && r <= 3.3 && !(dz == -3 && Math.abs(dx) <= 1 && y <= 2)) {
                    put(dx, y, cz + dz, (y <= 4) ? mri : cryo);
                }
            }
        }
        put(0, 1, cz - 4, QuantumBioContent.MRI_NMR_CONSOLE.get().defaultBlockState());
    }

    private void buildRadiobiologyLab() {
        var bioWall = QuantumBioContent.MICROBEAM_CELL_CHAMBER.get().defaultBlockState();
        var steel = STEEL_LINER_WALL.get().defaultBlockState();
        var floor = RadiationContent.CONCRETE.get().defaultBlockState();
        for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) put(dx, 0, cz + dz, floor);
        for (int y = 1; y <= 6; y++) {
            for (int dx = -3; dx <= 3; dx++) for (int dz = -2; dz <= 2; dz++) {
                boolean rim = Math.abs(dx) == 3 || Math.abs(dz) == 2;
                if (rim && !(dz == -2 && Math.abs(dx) <= 1 && y <= 2)) {
                    put(dx, y, cz + dz, (y == 3 || y == 4) ? bioWall : steel);
                }
            }
        }
        put(0, 1, cz - 4, QuantumBioContent.RADIOBIOLOGY_LAB_CONSOLE.get().defaultBlockState());
    }

    private void buildTh229NuclearClock() {
        var clkWall = QuantumBioContent.TH229_VUV_CAVITY_WALL.get().defaultBlockState();
        var cryo = SOLENOID_CRYOSTAT_RING.get().defaultBlockState();
        var floor = RadiationContent.CONCRETE.get().defaultBlockState();
        for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) put(dx, 0, cz + dz, floor);
        for (int y = 1; y <= 6; y++) {
            for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
                boolean wall = Math.abs(dx) == 3 || Math.abs(dz) == 3;
                if (wall && !(dz == -3 && Math.abs(dx) <= 1 && y <= 2)) {
                    put(dx, y, cz + dz, (y <= 4) ? clkWall : cryo);
                }
            }
        }
        put(0, 1, cz - 4, QuantumBioContent.NUCLEAR_CLOCK_CONSOLE.get().defaultBlockState());
    }

    private void buildHeavyWaterTower() {
        var gsCol = Civ22Content.GIRDLER_SULFIDE_COLUMN.get().defaultBlockState();
        var steel = STEEL_LINER_WALL.get().defaultBlockState();
        var floor = RadiationContent.CONCRETE.get().defaultBlockState();
        for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) put(dx, 0, cz + dz, floor);
        for (int y = 1; y <= 7; y++) {
            for (int dx = -3; dx <= 3; dx++) for (int dz = -2; dz <= 2; dz++) {
                boolean rim = Math.abs(dx) == 3 || Math.abs(dz) == 2;
                if (rim && !(dz == -2 && Math.abs(dx) <= 1 && y <= 2)) {
                    put(dx, y, cz + dz, (y <= 5) ? gsCol : steel);
                }
            }
        }
        put(0, 1, cz - 4, Civ22Content.HEAVY_WATER_TOWER_CONSOLE.get().defaultBlockState());
    }

    private void buildAneutronicFrc() {
        var frcRing = Civ22Content.FRC_DIRECT_CONVERTER_RING.get().defaultBlockState();
        var cryo = SOLENOID_CRYOSTAT_RING.get().defaultBlockState();
        var floor = RadiationContent.CONCRETE.get().defaultBlockState();
        for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) put(dx, 0, cz + dz, floor);
        for (int y = 1; y <= 6; y++) {
            for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
                double r = Math.hypot(dx, dz);
                if (r >= 2.2 && r <= 3.3 && !(dz == -3 && Math.abs(dx) <= 1 && y <= 2)) {
                    put(dx, y, cz + dz, (y <= 4) ? frcRing : cryo);
                }
            }
        }
        put(0, 1, cz - 4, Civ22Content.ANEUTRONIC_FRC_CONSOLE.get().defaultBlockState());
    }

    private void buildNuclearDesalination() {
        var medEvap = Civ22Content.MED_DESALINATION_EVAPORATOR.get().defaultBlockState();
        var steel = STEEL_LINER_WALL.get().defaultBlockState();
        var floor = RadiationContent.CONCRETE.get().defaultBlockState();
        for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) put(dx, 0, cz + dz, floor);
        for (int y = 1; y <= 6; y++) {
            for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
                boolean wall = Math.abs(dx) == 3 || Math.abs(dz) == 3;
                if (wall && !(dz == -3 && Math.abs(dx) <= 1 && y <= 2)) {
                    put(dx, y, cz + dz, (y <= 4) ? medEvap : steel);
                }
            }
        }
        put(0, 1, cz - 4, Civ22Content.NUCLEAR_COGENERATION_CONSOLE.get().defaultBlockState());
    }

    private void buildPetCtAt(int cx, int cz) {
        var floor = Blocks.SMOOTH_QUARTZ.defaultBlockState();
        var lyso = MedicineContent.PET_LYSO_DETECTOR_RING.get().defaultBlockState();
        var ct = MedicineContent.CT_HELICAL_GANTRY_ARCH.get().defaultBlockState();
        var couch = TREATMENT_COUCH_BLOCK.get().defaultBlockState();
        var glass = RadiationContent.LEAD_GLASS.get().defaultBlockState();
        for (int dx = -3; dx <= 3; dx++) for (int dz = -4; dz <= 4; dz++) put(cx + dx, 0, cz + dz, floor);
        // Tandem 511 keV LYSO PET Ring (dz = 0..1) + Helical CT Gantry Arch (dz = 2..3) with central patient bore!
        for (int dx = -2; dx <= 2; dx++) {
            for (int y = 1; y <= 4; y++) {
                boolean bore = Math.abs(dx) <= 1 && (y == 2 || y == 3);
                if (!bore) {
                    put(cx + dx, y, cz, lyso);
                    put(cx + dx, y, cz + 1, lyso);
                    put(cx + dx, y, cz + 2, ct);
                    put(cx + dx, y, cz + 3, ct);
                }
            }
        }
        // Motorized Robotic Patient Couch sliding cleanly through the PET/CT bore
        for (int dz = -2; dz <= 2; dz++) put(cx, 1, cz + dz, couch);
        // Shielded Control Observation Window on the right wall
        for (int dz = -2; dz <= 2; dz++) {
            put(cx + 3, 1, cz + dz, floor);
            put(cx + 3, 2, cz + dz, glass);
            put(cx + 3, 3, cz + dz, floor);
        }
        put(cx, 1, cz - 3, MedicineContent.PET_CT_SCANNER_CONSOLE.get().defaultBlockState());
    }

    private void buildAdsAt(int cx, int cz) {
        var steel = STEEL_LINER_WALL.get().defaultBlockState();
        var iron = HADRON_HCAL_IRON.get().defaultBlockState();
        var srf = SRF_CRYOMODULE_BLOCK.get().defaultBlockState();
        var conc = RadiationContent.CONCRETE.get().defaultBlockState();
        for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) put(cx + dx, 0, cz + dz, conc);
        // Subcritical LBE Fast Core Vessel (y = 1..5) + Vertical 1 GeV SRF Proton Chimney (y = 6..10)
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
            for (int y = 1; y <= 5; y++) {
                boolean rim = Math.abs(dx) == 2 || Math.abs(dz) == 2 || y == 5;
                if (rim) put(cx + dx, y, cz + dz, y % 2 == 0 ? iron : steel);
            }
        }
        for (int y = 6; y <= 10; y++) {
            put(cx, y, cz, srf);
            put(cx - 1, y, cz, srf);
            put(cx + 1, y, cz, srf);
        }
        put(cx, 1, cz - 4, ADS_TRANSMUTATION_CONSOLE.get().defaultBlockState());
    }

    private void buildNtrAt(int cx, int cz) {
        var steel = STEEL_LINER_WALL.get().defaultBlockState();
        var nozzle = NTR_GRAPHITE_NOZZLE.get().defaultBlockState();
        var conc = RadiationContent.CONCRETE.get().defaultBlockState();
        for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) put(cx + dx, 0, cz + dz, conc);
        // 4 massive steel thrust-stand towers (y = 1..11) + cross-bracing
        for (int sx : new int[]{-3, 3}) for (int sz : new int[]{-3, 3}) {
            for (int y = 1; y <= 11; y++) put(cx + sx, y, cz + sz, steel);
        }
        // Thrust deck platform at y=6 + Graphite Bell Nozzle (y=5..7) + NERVA Reactor Core & Cryo LH2 Tank (y=8..12)
        for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
            if (Math.abs(dx) == 3 || Math.abs(dz) == 3) put(cx + dx, 6, cz + dz, steel);
        }
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) {
            put(cx + dx, 5, cz + dz, nozzle);
            put(cx + dx, 6, cz + dz, nozzle);
            put(cx + dx, 7, cz + dz, steel);
            put(cx + dx, 8, cz + dz, steel);
            put(cx + dx, 9, cz + dz, Blocks.WHITE_CONCRETE.defaultBlockState());
            put(cx + dx, 10, cz + dz, Blocks.WHITE_CONCRETE.defaultBlockState());
            put(cx + dx, 11, cz + dz, Blocks.LIGHT_BLUE_CONCRETE.defaultBlockState());
        }
        put(cx, 1, cz - 4, NUCLEAR_ROCKET_TEST_STAND.get().defaultBlockState());
    }

    /** Older campuses have their own console offsets or smaller shells. */
    public static Plan campus(MonumentalKind kind) {
        return switch (kind) {
            case NTR_ROCKET_STAND_1TO1 -> build(0, MonumentalLayout::campusStand);
            case SUPER_K_TANK_1TO1 -> build(0, MonumentalLayout::campusTank);
            case GAMMA_BUNKER_1TO1 -> build(0, MonumentalLayout::campusBunker);
            default -> of(kind);
        };
    }

    private void campusStand() {
        var steel = STEEL_LINER_WALL.get().defaultBlockState();
        var nozzle = NTR_GRAPHITE_NOZZLE.get().defaultBlockState();
        int nx = -10, nz = 13;
        for (int sx : new int[]{-3, 3}) for (int sz : new int[]{-3, 3}) {
            for (int y = 1; y <= 11; y++) put(nx + sx, y, nz + sz, steel);
        }
        for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
            if (Math.abs(dx) == 3 || Math.abs(dz) == 3) put(nx + dx, 6, nz + dz, steel);
        }
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) {
            put(nx + dx, 5, nz + dz, nozzle);
            put(nx + dx, 6, nz + dz, nozzle);
            put(nx + dx, 7, nz + dz, steel);
            put(nx + dx, 8, nz + dz, steel);
            put(nx + dx, 9, nz + dz, Blocks.WHITE_CONCRETE.defaultBlockState());
            put(nx + dx, 10, nz + dz, Blocks.LIGHT_BLUE_CONCRETE.defaultBlockState());
        }
        put(-10, 1, 8, NUCLEAR_ROCKET_TEST_STAND.get().defaultBlockState());
    }

    private void campusTank() {
        int cz = 11;
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                double r = Math.hypot(dx, dz);
                for (int y = 1; y <= 11; y++) {
                    if (dz <= -3 && Math.abs(dx) <= 1 && y <= 3) continue;
                    if (r >= 4.4 && r <= 5.4) put(dx, y, cz + dz, WATER_SHIELD_VETO_WALL.get().defaultBlockState());
                    else if (r >= 3.4 && r < 4.4 && y <= 10) put(dx, y, cz + dz, PMT_ARRAY_WALL.get().defaultBlockState());
                }
            }
        }
        put(0, 1, cz - 5, NobelContent.SOLAR_NEUTRINO_OBSERVATORY.get().defaultBlockState());
    }

    private void campusBunker() {
        int lx = -9, lz = 10;
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                if (Math.hypot(dx, dz) <= 1.8) put(lx + dx, 0, lz + dz, WATER_SHIELD_VETO_WALL.get().defaultBlockState());
                boolean rim = Math.abs(dx) == 4 || Math.abs(dz) == 4;
                boolean baffle = dz == -2 && dx >= -2 && dx <= 1;
                if (!rim && !baffle) continue;
                for (int y = 1; y <= 6; y++) {
                    if (dz == -4 && dx >= -3 && dx <= -2 && y <= 3) continue;
                    put(lx + dx, y, lz + dz, y == 6 ? STEEL_LINER_WALL.get().defaultBlockState()
                            : AppliedContent.IRRADIATOR_MAZE_CONCRETE.get().defaultBlockState());
                }
            }
        }
        put(lx, 1, lz - 5, AppliedContent.INDUSTRIAL_IRRADIATOR_CONSOLE.get().defaultBlockState());
    }
}
