package com.nucleolab.machine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Operating envelopes, in sixteenths of a block. The player places the front
 * centre tile. Positive local Z goes away from the operator. Only populated
 * tiles participate, so clear headroom, ports and walkways remain usable.
 */
public final class InstrumentLayout {
    private InstrumentLayout() {}

    public record Size(int width, int height, int depth) {}
    private static final Map<String, Size> SIZES = Map.ofEntries(
            Map.entry("absolute_activity_bench", new Size(22, 23, 21)),
            Map.entry("ads_transmutation_console", new Size(22, 28, 21)),
            Map.entry("aerospace_ndt_bench", new Size(37, 33, 32)),
            Map.entry("ams_spectrometer_console", new Size(39, 26, 30)),
            Map.entry("aneutronic_frc_console", new Size(39, 26, 21)),
            Map.entry("antimatter_trap_console", new Size(17, 40, 17)),
            Map.entry("area_radiation_monitor", new Size(12, 23, 12)),
            Map.entry("auto_crdm_controller", new Size(16, 28, 16)),
            Map.entry("beam_profiler_2d", new Size(19, 24, 16)),
            Map.entry("binding_energy_bench", new Size(21, 23, 16)),
            Map.entry("bubble_chamber_console", new Size(25, 27, 25)),
            Map.entry("clinical_calibrator_tcs_bench", new Size(18, 20, 16)),
            Map.entry("containment_safety_console", new Size(23, 24, 23)),
            Map.entry("control_room_console", new Size(38, 27, 19)),
            Map.entry("cosmic_rib_observatory", new Size(24, 25, 21)),
            Map.entry("cp1_historic_pile_console", new Size(24, 20, 20)),
            Map.entry("cyclotron", new Size(46, 36, 48)),
            Map.entry("dating_astrophysics_lab", new Size(27, 23, 18)),
            Map.entry("deep_underground_lab", new Size(22, 23, 22)),
            Map.entry("disruption_spi_console", new Size(32, 27, 20)),
            Map.entry("divertor_plasma_console", new Size(27, 26, 20)),
            Map.entry("dosimetry_primary_standard", new Size(27, 22, 18)),
            Map.entry("dosimetry_reader_oven", new Size(18, 17, 16)),
            Map.entry("double_beta_console", new Size(22, 28, 22)),
            Map.entry("emergency_drill_console", new Size(43, 28, 22)),
            Map.entry("fuel_cascade_purex_bench", new Size(31, 31, 24)),
            Map.entry("gamma_irradiator", new Size(22, 27, 24)),
            Map.entry("gas_centrifuge", new Size(15, 36, 16)),
            Map.entry("gas_detector_test_bench", new Size(21, 18, 16)),
            Map.entry("gas_tube_fabricator", new Size(28, 23, 17)),
            Map.entry("glovebox_assembly_bench", new Size(36, 32, 21)),
            Map.entry("gw_kilonova_console", new Size(31, 23, 31)),
            Map.entry("heavy_water_tower_console", new Size(23, 37, 18)),
            Map.entry("hot_cell_workstation", new Size(37, 34, 25)),
            Map.entry("industrial_irradiator_console", new Size(34, 32, 30)),
            Map.entry("iso_dosimetry_rail", new Size(44, 23, 16)),
            Map.entry("isotope_target_station", new Size(25, 29, 23)),
            Map.entry("kilopower_space_reactor", new Size(26, 31, 25)),
            Map.entry("manganese_bath_tank", new Size(21, 22, 21)),
            Map.entry("materials_pie_hotcell", new Size(35, 32, 25)),
            Map.entry("medical_cyclotron_vault_console", new Size(36, 34, 35)),
            Map.entry("metrology_characterization_bench", new Size(21, 21, 16)),
            Map.entry("modern_spectrometer_bench", new Size(18, 18, 16)),
            Map.entry("mossbauer_gravity_tower", new Size(16, 38, 16)),
            Map.entry("mri_nmr_console", new Size(35, 34, 46)),
            Map.entry("msr_chemistry_console", new Size(27, 29, 21)),
            Map.entry("muography_scanner_console", new Size(28, 33, 25)),
            Map.entry("muon_g2_ring_console", new Size(30, 27, 30)),
            Map.entry("nep_thruster_console", new Size(32, 29, 37)),
            Map.entry("neutron_calibration_hall_bench", new Size(34, 23, 16)),
            Map.entry("neutron_cross_section_bench", new Size(33, 23, 16)),
            Map.entry("neutron_detector_bench", new Size(26, 22, 17)),
            Map.entry("neutron_diffractometer_console", new Size(44, 26, 20)),
            Map.entry("nuclear_clock_console", new Size(30, 25, 23)),
            Map.entry("nuclear_cogeneration_console", new Size(31, 29, 24)),
            Map.entry("nuclear_forensics_bench", new Size(21, 18, 16)),
            Map.entry("nuclear_quiz_terminal", new Size(16, 24, 16)),
            Map.entry("nuclear_rocket_test_stand", new Size(22, 32, 24)),
            Map.entry("oklo_natural_reactor_console", new Size(24, 19, 18)),
            Map.entry("onion_collider_hall", new Size(26, 25, 26)),
            Map.entry("optical_polishing_bench", new Size(19, 17, 19)),
            Map.entry("optoelectronics_fab_bench", new Size(26, 27, 21)),
            Map.entry("penning_trap_spectrometer", new Size(34, 29, 26)),
            Map.entry("spect_camera_console", new Size(22, 23, 20)),
            Map.entry("pet_ct_scanner_console", new Size(36, 34, 43)),
            Map.entry("polymerization_bench", new Size(23, 20, 16)),
            Map.entry("radiobiology_lab_console", new Size(21, 21, 17)),
            Map.entry("radiotherapy_gantry_console", new Size(46, 45, 46)),
            Map.entry("ring_accelerator_console", new Size(35, 23, 34)),
            Map.entry("rps_voting_cabinet", new Size(22, 32, 16)),
            Map.entry("semiconductor_fab_bench", new Size(30, 31, 23)),
            Map.entry("semiconductor_test_bench", new Size(19, 16, 16)),
            Map.entry("solar_core_console", new Size(21, 22, 21)),
            Map.entry("solar_neutrino_observatory", new Size(21, 22, 21)),
            Map.entry("space_rtg_bay_console", new Size(38, 35, 41)),
            Map.entry("spallation_neutron_source", new Size(27, 21, 23)),
            Map.entry("synchrotron_light_source", new Size(32, 22, 22)),
            Map.entry("tandem_linac_injector", new Size(42, 25, 21)),
            Map.entry("tritium_fuel_plant_console", new Size(22, 32, 20)),
            Map.entry("ucn_lifetime_bottle_console", new Size(21, 28, 22)),
            Map.entry("vitrification_kiln", new Size(30, 35, 27)),
            Map.entry("wu_parity_cryostat", new Size(16, 31, 16)),
            Map.entry("zone_refining_furnace", new Size(39, 26, 19)));

    public record Piece(String finish, int x, int y, int z, int u, int v, int w) {}

    public static final class Cell {
        public final String id;
        public final BlockPos offset;
        private final String key;
        private final List<Piece> pieces = new ArrayList<>();
        private final Map<Direction, VoxelShape> shapes = new ConcurrentHashMap<>();

        Cell(String id, BlockPos offset) {
            this.id = id;
            this.offset = offset;
            this.key = id + "_" + (offset.getX()+1) + "_" + offset.getY() + "_" + offset.getZ();
        }

        public String key() { return key; }

        public BlockPos delta(Direction face) {
            return BlockPos.ZERO.relative(face.getClockWise(), offset.getX())
                    .relative(face.getOpposite(), offset.getZ()).above(offset.getY());
        }

        public void describe(InstrumentGeometry.Parts target) {
            for (var p : pieces) target.part(p.x, p.y, p.z, p.u, p.v, p.w, p.finish, 0);
        }

        public VoxelShape shape(Direction face) {
            return shapes.computeIfAbsent(face, front -> {
                VoxelShape result = Shapes.empty();
                for (var p : pieces) {
                    var piece = switch (front) {
                        case EAST -> Block.box(16-p.w,p.y,p.x,16-p.z,p.v,p.u);
                        case SOUTH -> Block.box(16-p.u,p.y,16-p.w,16-p.x,p.v,16-p.z);
                        case WEST -> Block.box(p.z,p.y,16-p.u,p.w,p.v,16-p.x);
                        default -> Block.box(p.x,p.y,p.z,p.u,p.v,p.w);
                    };
                    result = Shapes.joinUnoptimized(result, piece, BooleanOp.OR);
                }
                return result.optimize();
            });
        }
    }

    private static final Map<String, Map<BlockPos, Cell>> LAYOUTS = new LinkedHashMap<>();
    private static final Map<String, Cell> SECTIONS = new LinkedHashMap<>();

    static {
        SIZES.keySet().stream().sorted().forEach(id -> {
            var cells = new LinkedHashMap<BlockPos, Cell>();
            var size = SIZES.get(id);
            int left = Math.floorDiv(16 - size.width, 2);
            int front = Math.max(0, (16 - size.depth) / 2);
            InstrumentGeometry.describe(id, (x,y,z,u,v,w,finish,tilt) -> {
                int x0 = left + scale(x,size.width), x1 = left + scale(u,size.width);
                int y0 = scale(y,size.height), y1 = scale(v,size.height);
                int z0 = front + scale(z,size.depth), z1 = front + scale(w,size.depth);
                if (x0 >= x1 || y0 >= y1 || z0 >= z1) return;
                for (int a = x0 >> 4; a <= (x1-1) >> 4; a++)
                    for (int b = y0 >> 4; b <= (y1-1) >> 4; b++)
                        for (int c = z0 >> 4; c <= (z1-1) >> 4; c++) {
                            var cell = cells.computeIfAbsent(new BlockPos(a,b,c), pos -> new Cell(id,pos));
                            cell.pieces.add(new Piece(finish,
                                    Math.max(x0-16*a,0), Math.max(y0-16*b,0), Math.max(z0-16*c,0),
                                    Math.min(x1-16*a,16), Math.min(y1-16*b,16), Math.min(z1-16*c,16)));
                        }
            });
            LAYOUTS.put(id,Collections.unmodifiableMap(cells));
            for (var cell : cells.values())
                if (!cell.offset.equals(BlockPos.ZERO)) SECTIONS.put(cell.key(),cell);
        });
    }

    private static int scale(float value, int span) {
        return Math.round(value * span / 16f);
    }

    public static Map<BlockPos,Cell> of(String id) { return LAYOUTS.get(id); }
    public static Map<String,Cell> sections() { return Collections.unmodifiableMap(SECTIONS); }
    public static Size size(String id) { return SIZES.get(id); }
}
