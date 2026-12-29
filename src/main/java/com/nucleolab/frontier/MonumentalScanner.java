package com.nucleolab.frontier;

import com.nucleolab.accelerator.AcceleratorContent;
import com.nucleolab.machine.ArcSection;
import net.minecraft.world.level.block.state.BlockState;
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
import com.nucleolab.metrology.MetrologyContent;
import com.nucleolab.nobel.NobelContent;
import com.nucleolab.quantum.QuantumContent;
import com.nucleolab.physics.frontier.MonumentalStructureModel;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.physics.frontier.MonumentalStructureModel.ScanSummary;
import com.nucleolab.radiation.RadiationContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.nucleolab.frontier.FrontierContent.*;

/** Chunk-safe server scanner validating true 1:1 Steve-scale monumental multiblocks around 6.0-10.1 consoles. */
public final class MonumentalScanner {
    private MonumentalScanner() {}

    record Part(BlockPos position, Block block, int subsystem, String sector) {
        Part(BlockPos p,Block b,int bit) { this(p,b,bit,null); }
        boolean matches(BlockState actual,Direction forward) {
            return actual.is(block) && (sector==null || sector.equals(ArcSection.key(actual))
                    && actual.getValue(ArcSection.FACE)==forward);
        }
    }
    record Shape(List<Part> parts, List<Part> consoles, int centerX, int centerZ, boolean variant) {}
    private static final Map<MonumentalKind, List<Shape>> SHAPES = new ConcurrentHashMap<>();

    private static final Map<MonumentalKind, Shape> PHYSICAL = new ConcurrentHashMap<>();

    private static final Map<MonumentalKind,Shape> REFERENCE = new ConcurrentHashMap<>();
    private static final Map<MonumentalKind,Shape> ORIGINAL = new ConcurrentHashMap<>();

    private static final Map<MonumentalKind,Shape> PRIOR = new ConcurrentHashMap<>();
    private static final Map<MonumentalKind,Shape> LEGACY_CLINICS = new ConcurrentHashMap<>();
    private static final class Camera {
        static final Shape CURRENT=outline(MonumentalKind.PET_CT_SUITE_1TO1,ClinicalRooms.spect());
        static final Shape SHAPE=outline(MonumentalKind.PET_CT_SUITE_1TO1,FacilityLayout.spect());
    }

    public static HumanScaleLayout.Plan planAt(Level level, BlockPos center, MonumentalKind kind) {
        var base = level.getBlockState(center.below());
        if (base.is(net.minecraft.world.level.block.Blocks.CYAN_GLAZED_TERRACOTTA)) return HumanScaleLayout.original(kind);
        if (base.is(net.minecraft.world.level.block.Blocks.BLUE_GLAZED_TERRACOTTA)) return HumanScaleLayout.reference(kind);
        if (base.is(Blocks.LIGHT_BLUE_GLAZED_TERRACOTTA)) return HumanScaleLayout.prior(kind);
        if (base.is(Blocks.PINK_GLAZED_TERRACOTTA) && kind==MonumentalKind.PET_CT_SUITE_1TO1) return FacilityLayout.spect();
        if(base.is(Blocks.PURPLE_GLAZED_TERRACOTTA) && kind==MonumentalKind.PET_CT_SUITE_1TO1)return ClinicalRooms.spect();
        if(base.is(Blocks.MAGENTA_GLAZED_TERRACOTTA) && legacyEquipment(kind))return ClinicalRooms.previous(kind);
        if (SurveyHalls.revised(kind) && !base.is(Blocks.ORANGE_GLAZED_TERRACOTTA))
            return HumanScaleLayout.earlier(kind);
        return HumanScaleLayout.of(kind);
    }

    private static boolean legacyEquipment(MonumentalKind kind){
        return ArchiveHalls.revised(kind) || IndustrialHalls.revised(kind) || BeamlineHalls.revised(kind) || kind==MonumentalKind.LEGEND_GE76_1TO1 || kind==MonumentalKind.DIVERTOR_TESTBED_1TO1 || ClinicalRooms.revised(kind) || kind==MonumentalKind.MEDICAL_CYCLOTRON_1TO1;
    }

    private static final java.util.Map<MonumentalKind,Shape> EARLIER = new java.util.concurrent.ConcurrentHashMap<>();

    static Shape assembly(MonumentalKind kind, Block plinth, boolean variant, boolean previous) {
        if (plinth == null) {
            var plans = SHAPES.computeIfAbsent(kind, MonumentalScanner::shapes);
            if(variant && previous && ClassroomLayout.separate(kind))return plans.get(1);
            return variant ? plans.getLast() : plans.getFirst();
        }
        if (plinth == net.minecraft.world.level.block.Blocks.CYAN_GLAZED_TERRACOTTA)
            return ORIGINAL.computeIfAbsent(kind, k -> outline(k, HumanScaleLayout.original(k)));
        if (plinth == net.minecraft.world.level.block.Blocks.BLUE_GLAZED_TERRACOTTA)
            return REFERENCE.computeIfAbsent(kind, k -> outline(k, HumanScaleLayout.reference(k)));
        if (plinth==Blocks.LIGHT_BLUE_GLAZED_TERRACOTTA)
            return PRIOR.computeIfAbsent(kind,k -> outline(k,HumanScaleLayout.prior(k)));
        if (plinth==Blocks.PINK_GLAZED_TERRACOTTA && kind==MonumentalKind.PET_CT_SUITE_1TO1) return Camera.SHAPE;
        if(plinth==Blocks.PURPLE_GLAZED_TERRACOTTA && kind==MonumentalKind.PET_CT_SUITE_1TO1)return Camera.CURRENT;
        if(plinth==Blocks.MAGENTA_GLAZED_TERRACOTTA && legacyEquipment(kind))
            return LEGACY_CLINICS.computeIfAbsent(kind,k->outline(k,ClinicalRooms.previous(k)));
        if (SurveyHalls.revised(kind) && plinth != Blocks.ORANGE_GLAZED_TERRACOTTA)
            return EARLIER.computeIfAbsent(kind,k -> outline(k, HumanScaleLayout.earlier(k)));
        return PHYSICAL.computeIfAbsent(kind, k -> outline(k, HumanScaleLayout.of(k)));
    }

    private static Shape physicalShape(Level level, BlockPos center, MonumentalKind kind) {
        return assembly(kind, level.getBlockState(center.below()).getBlock(), false, false);
    }

    private static Shape outline(MonumentalKind kind, HumanScaleLayout.Plan plan) {
        var parts = new java.util.ArrayList<Part>();
        var consoles = new java.util.ArrayList<Part>();
        plan.hardware().forEach((p, block) -> {
            String sector=block instanceof ArcSection && (block instanceof ArcSection.Field || kind==MonumentalKind.MUON_G2_RING_1TO1
                    || kind==MonumentalKind.MEDICAL_CYCLOTRON_1TO1 && ArcSection.key(plan.blocks().get(p)).startsWith("field_")
                    || kind==MonumentalKind.NEP_THRUSTER_BAY_1TO1)?ArcSection.key(plan.blocks().get(p)):null;
            var item = new Part(p,block,matchBit(kind,block),sector);
            parts.add(item);
            if (block instanceof com.nucleolab.machine.InstrumentBlock) consoles.add(item);
        });
        return new Shape(List.copyOf(parts),List.copyOf(consoles),0,0,false);
    }

    public static Direction physicalFacing(Level level, BlockPos console) {
        var floor = level.getBlockState(console.below());
        if (floor.is(Blocks.ORANGE_GLAZED_TERRACOTTA)) {
            var kind=com.nucleolab.nobel.BlueprintScaleInspectorItem.kindFor(level.getBlockEntity(console));
            if(kind==null || !SurveyHalls.revised(kind))return null;
        } else if (!ClinicalRooms.current(floor.getBlock()) && !floor.is(Blocks.PINK_GLAZED_TERRACOTTA) && !floor.is(Blocks.MAGENTA_GLAZED_TERRACOTTA)
                && !floor.is(net.minecraft.world.level.block.Blocks.CYAN_GLAZED_TERRACOTTA)
                && !floor.is(net.minecraft.world.level.block.Blocks.LIGHT_BLUE_GLAZED_TERRACOTTA)
                && !floor.is(net.minecraft.world.level.block.Blocks.BLUE_GLAZED_TERRACOTTA)) return null;
        return floor.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING);
    }

    private static List<Shape> shapes(MonumentalKind kind) {
        var demo = MonumentalLayout.of(kind);
        if(ClassroomLayout.separate(kind))
            return List.of(shape(kind,demo),shape(kind,ClassroomLayout.firstEdition(kind)),shape(kind,ClassroomLayout.of(kind)));
        if(ClassroomLayout.revised(kind))
            return List.of(shape(kind,demo),shape(kind,ClassroomLayout.of(kind)));
        var campus = MonumentalLayout.campus(kind);
        return demo == campus ? List.of(shape(kind, demo)) : List.of(shape(kind, demo), shape(kind, campus));
    }

    private static Shape shape(MonumentalKind kind, MonumentalLayout.Plan plan) {
        var parts = new java.util.ArrayList<Part>();
        var consoles = new java.util.ArrayList<Part>();
        plan.blocks().forEach((pos, state) -> {
            int bit = matchBit(kind, state.getBlock());
            // Keep the removable sample rack on the placement drawing but out of
            // the magnet interlock. Earlier classroom magnets have no such rack.
            boolean section = state.getBlock() instanceof ArcSection
                    && !(kind==MonumentalKind.MRI_3T_SUITE_1TO1 && ArcSection.key(state).startsWith("field_rfbench_"));
            var part = new Part(pos,state.getBlock(),bit,section?ArcSection.key(state):null);
            if (bit >= 0 || section) parts.add(part);
            if (state.hasBlockEntity()) consoles.add(part);
        });
        // Three campuses use offset or smaller structures. Some older plans have a
        // command origin at zero and supply their instrument axis to a nested builder.
        boolean variant = plan != MonumentalLayout.of(kind);
        int x = variant ? switch (kind) {
            case NTR_ROCKET_STAND_1TO1 -> -10;
            case GAMMA_BUNKER_1TO1 -> plan.centerZ()==0?-9:0;
            default -> 0;
        } : 0;
        int z = switch (kind) {
            case NTR_ROCKET_STAND_1TO1 -> variant ? 13 : 7;
            case ADS_CORE_1TO1 -> 7;
            case PET_CT_SUITE_1TO1 -> 6;
            case SUPER_K_TANK_1TO1 -> plan.centerZ()==0 ? 11 : plan.centerZ();
            case GAMMA_BUNKER_1TO1 -> plan.centerZ()==0 ? 10 : plan.centerZ();
            default -> plan.centerZ();
        };
        return new Shape(List.copyOf(parts), List.copyOf(consoles), x, z, variant);
    }

    /** Match the demo's structural members at their rotated offsets from the actual console.
     * Decorative paving, lighting and furnishings are optional. Never load a missing chunk. */
    public static ScanSummary scan(Level level, BlockPos center, MonumentalKind kind) {
        return locate(level, center, kind).summary;
    }

    public record Match(ScanSummary summary, Direction forward, BlockPos offset, boolean variant, boolean physical, boolean campusTank) {
        public Match(ScanSummary summary, Direction forward, BlockPos offset, boolean variant, boolean physical) {
            this(summary,forward,offset,variant,physical,false);
        }
        public boolean cutaway(MonumentalKind kind) {
            return variant && !campusTank && ClassroomLayout.revised(kind);
        }
        public Match(ScanSummary summary, Direction forward, BlockPos offset, boolean variant) {
            this(summary,forward,offset,variant,false);
        }
    }

    /** The same rotation and anchor used for validation also position the visual chamber. */
    public static Match locate(Level level, BlockPos center, MonumentalKind kind) {
        var empty = new Match(MonumentalStructureModel.evaluate(kind, 0, 0), null, BlockPos.ZERO, false);
        if (level == null || !level.isLoaded(center)
                || com.nucleolab.nobel.BlueprintScaleInspectorItem.kindFor(level.getBlockEntity(center)) != kind)
            return empty;
        var best = empty;
        Direction physical = physicalFacing(level,center);
        for (var shape : SHAPES.computeIfAbsent(kind, MonumentalScanner::shapes)) {
            var scan = scanLayout(level, center, kind, shape, null);
            if (scan.summary.fullOneToOneScale()) return scan;
            if (scan.summary.structuralBlocksFound() > best.summary.structuralBlocksFound()) best = scan;
        }
        if (physical != null) {
            var large = physicalShape(level,center,kind);
            return scanLayout(level,center,kind,large,physical);
        }
        return best;
    }

    private static Match scanLayout(Level level, BlockPos center, MonumentalKind kind, Shape shape, Direction physical) {
        int best = 0, subsystems = 0;
        var cursor = new BlockPos.MutableBlockPos();
        for (var anchor : shape.consoles) {
            if (!level.getBlockState(center).is(anchor.block)) continue;
            for (Direction forward : Direction.Plane.HORIZONTAL) {
                if (physical != null && forward != physical) continue;
                var right = forward.getClockWise();
                int count = 0, mask = 0;
                for (var part : shape.parts) {
                    int x = part.position.getX() - anchor.position.getX();
                    int z = part.position.getZ() - anchor.position.getZ();
                    cursor.set(center.getX() + right.getStepX() * x + forward.getStepX() * z,
                            center.getY() + part.position.getY() - anchor.position.getY(),
                            center.getZ() + right.getStepZ() * x + forward.getStepZ() * z);
                    if (level.isLoaded(cursor) && part.matches(level.getBlockState(cursor),forward)) {
                        count++;
                        if (part.subsystem >= 0) mask |= 1 << part.subsystem;
                    }
                }
                if (count > best) {
                    best = count;
                    subsystems = Integer.bitCount(mask);
                }
                if (best == shape.parts.size()) {
                    if (physical != null) {
                        return new Match(MonumentalStructureModel.evaluate(kind,best,subsystems),forward,BlockPos.ZERO,false,true);
                    }
                    var offset = BlockPos.ZERO.relative(forward, shape.centerZ - anchor.position.getZ())
                            .relative(right, shape.centerX - anchor.position.getX()).above(1 - anchor.position.getY());
                    return new Match(MonumentalStructureModel.evaluate(kind, best, subsystems), forward, offset, shape.variant,
                            false,kind==MonumentalKind.SUPER_K_TANK_1TO1 && shape.centerZ==11
                                    || kind==MonumentalKind.GAMMA_BUNKER_1TO1 && shape.centerX==-9);
                }
            }
        }
        return new Match(MonumentalStructureModel.evaluate(kind, best, subsystems, false), null, BlockPos.ZERO, false);
    }

    /** First missing member on the lowest unfinished layer. Facing is chosen by the builder,
     * so an empty site and a symmetric partial layout never cause the suggested rotation to flip. */
    public record Missing(BlockPos pos, Block expected, int layer, int sameType, int remaining, boolean loaded) {}

    public static Missing nextPart(Level level, BlockPos center, MonumentalKind kind, Direction forward) {
        if (!level.isLoaded(center)) return null;
        var physical = physicalFacing(level,center);
        var base=level.getBlockState(center.below());
        var live=level.getBlockEntity(center) instanceof HallConsole c && c.classroomVariant()?c:null;
        boolean compact=ClassroomLayout.revised(kind) && (base.is(Blocks.LIME_GLAZED_TERRACOTTA)
                || ClassroomLayout.separate(kind) && base.is(Blocks.YELLOW_GLAZED_TERRACOTTA) || live!=null);
        boolean earlier=live!=null?live.firstClassroom():base.is(Blocks.LIME_GLAZED_TERRACOTTA);
        var shape = physical == null ? assembly(kind,null,compact,earlier)
                : physicalShape(level,center,kind);
        if (physical != null) forward=physical;
        var right = forward.getClockWise();
        for (var anchor : shape.consoles) {
            if (!level.getBlockState(center).is(anchor.block)) continue;
            var needed = new java.util.TreeMap<Integer, Map<Block, List<BlockPos>>>();
            int remaining = 0;
            for (var part : shape.parts) {
                var offset = part.position.subtract(anchor.position);
                var pos = center.relative(right, offset.getX()).above(offset.getY()).relative(forward, offset.getZ());
                if (level.isLoaded(pos) && part.matches(level.getBlockState(pos),forward)) continue;
                remaining++;
                needed.computeIfAbsent(offset.getY(), y -> new java.util.LinkedHashMap<>())
                        .computeIfAbsent(part.block, b -> new java.util.ArrayList<>()).add(pos);
            }
            if (needed.isEmpty()) return null;
            var layer = needed.firstEntry();
            var group = layer.getValue().entrySet().iterator().next();
            var pos = group.getValue().getFirst();
            return new Missing(pos, group.getKey(), layer.getKey(), group.getValue().size(), remaining, level.isLoaded(pos));
        }
        return null;
    }

    public static int matchBit(MonumentalKind kind, Block b) {
        return switch (kind) {
            case ONION_COLLIDER_1TO1 -> b == VERTEX_SILICON_BARREL.get() ? 0
                    : b == GEM_TRACKER_SHELL.get() ? 1
                    : b == CRYSTAL_ECAL_RING.get() ? 2
                    : b == HADRON_HCAL_IRON.get() ? 3
                    : b == SOLENOID_CRYOSTAT_RING.get() ? 4
                    : b == MUON_CHAMBER_PLATE.get() ? 5 : -1;
            case CONTAINMENT_DOME_1TO1 -> b == CONTAINMENT_CONCRETE_DOME.get() ? 0
                    : b == STEEL_LINER_WALL.get() ? 1
                    : b == PAR_RECOMBINER_UNIT.get() ? 2
                    : b == CORE_CATCHER_CRUCIBLE.get() ? 3
                    : b == PRHR_GRAVITY_TANK.get() ? 4 : -1;
            case PROTON_GANTRY_1TO1 -> b == GANTRY_STEEL_DRUM.get() ? 0
                    : b == SUPERCONDUCTING_BENDING_MAGNET.get() ? 1
                    : b == TREATMENT_COUCH_BLOCK.get() ? 2 : -1;
            case LINAC_RING_1TO1 -> b == SRF_CRYOMODULE_BLOCK.get() ? 0
                    : b == FODO_DIPOLE_MAGNET.get() ? 1
                    : b == RF_KLYSTRON_TOWER.get() ? 2 : -1;
            case JUNO_SPHERE_1TO1 -> b == ACRYLIC_VESSEL_SHELL.get() ? 0
                    : b == PMT_ARRAY_WALL.get() ? 1
                    : b == WATER_SHIELD_VETO_WALL.get() ? 2 : -1;
            case FUEL_CASCADE_1TO1 -> b == CENTRIFUGE_ROTOR_COLUMN.get() ? 0
                    : b == PUREX_PULSE_COLUMN.get() ? 1 : -1;
            case NTR_ROCKET_STAND_1TO1 -> b == NTR_GRAPHITE_NOZZLE.get() ? 0
                    : b == STEEL_LINER_WALL.get() ? 1 : -1;
            case ADS_CORE_1TO1 -> b == SRF_CRYOMODULE_BLOCK.get() ? 0
                    : b == STEEL_LINER_WALL.get() || b == HADRON_HCAL_IRON.get() ? 1 : -1;
            case CSNS_SPALLATION_1TO1 -> b == HADRON_HCAL_IRON.get() || b == CONTAINMENT_CONCRETE_DOME.get() ? 0
                    : b == SRF_CRYOMODULE_BLOCK.get() || b == SOLENOID_CRYOSTAT_RING.get() ? 1
                    : b == STEEL_LINER_WALL.get() || b == AcceleratorContent.BEAM_DUMP_SHIELD.get() ? 2 : -1;
            case SSRF_UNDULATOR_1TO1 -> b == FODO_DIPOLE_MAGNET.get() ? 0
                    : b == SUPERCONDUCTING_BENDING_MAGNET.get() || b == RF_KLYSTRON_TOWER.get() ? 1
                    : b == RadiationContent.LEAD_GLASS.get() || b == STEEL_LINER_WALL.get() ? 2 : -1;
            case METROLOGY_HALL_1TO1 -> b == CONTAINMENT_CONCRETE_DOME.get() || b == STEEL_LINER_WALL.get() ? 0
                    : b == WATER_SHIELD_VETO_WALL.get() || b == MetrologyContent.MANGANESE_BATH_TANK.get() ? 1
                    : b == MetrologyContent.ISO_DOSIMETRY_RAIL.get()
                    || b == RadiationContent.PARAFFIN.get() ? 2 : -1;
            case PET_CT_SUITE_1TO1 -> b == MedicineContent.PET_LYSO_DETECTOR_RING.get() ? 0
                    : b == MedicineContent.CT_HELICAL_GANTRY_ARCH.get() || b == TREATMENT_COUCH_BLOCK.get() ? 1 : -1;
            case BUBBLE_CHAMBER_1TO1 -> b == NobelContent.BUBBLE_CHAMBER_WINDOW.get() ? 0
                    : b == SOLENOID_CRYOSTAT_RING.get() || b == STEEL_LINER_WALL.get() ? 1 : -1;
            case SUPER_K_TANK_1TO1 -> b == PMT_ARRAY_WALL.get() ? 0
                    : b == WATER_SHIELD_VETO_WALL.get() || b == STEEL_LINER_WALL.get() ? 1 : -1;
            case POUND_REBKA_TOWER_1TO1 -> b == NobelContent.MOSSBAUER_TOWER_COLUMN.get() ? 0
                    : b == STEEL_LINER_WALL.get() || b == CONTAINMENT_CONCRETE_DOME.get() ? 1 : -1;
            case PENNING_TRAP_1TO1 -> b == QuantumContent.PENNING_ELECTRODE_RING.get() ? 0
                    : b == SOLENOID_CRYOSTAT_RING.get() || b == STEEL_LINER_WALL.get() ? 1 : -1;
            case WU_CRYOSTAT_1TO1 -> b == QuantumContent.ADIABATIC_CRYOSTAT_WALL.get() ? 0
                    : b == SOLENOID_CRYOSTAT_RING.get() || b == STEEL_LINER_WALL.get() ? 1 : -1;
            case GAMMA_BUNKER_1TO1 -> b == AppliedContent.IRRADIATOR_MAZE_CONCRETE.get() ? 0
                    : b == WATER_SHIELD_VETO_WALL.get() || b == STEEL_LINER_WALL.get() ? 1 : -1;
            case MMRTG_CHAMBER_1TO1 -> b == AppliedContent.THERMAL_VAC_CHAMBER_WALL.get() ? 0
                    : b == SPACE_RADIATOR_PANEL.get() || b == STEEL_LINER_WALL.get() ? 1 : -1;
            case MUOGRAPHY_TELESCOPE_1TO1 -> b == CentennialContent.MUON_HODOSCOPE_PLANE.get() ? 0
                    : b == STEEL_LINER_WALL.get() || b == SOLENOID_CRYOSTAT_RING.get() ? 1 : -1;
            case TRITIUM_TOWER_1TO1 -> b == CentennialContent.CRYO_DISTILLATION_COLUMN.get() ? 0
                    : b == STEEL_LINER_WALL.get() || b == SOLENOID_CRYOSTAT_RING.get() ? 1 : -1;
            case OKLO_REACTOR_1TO1 -> b == HistoryContent.OKLO_SANDSTONE_MATRIX.get() ? 0
                    : b == WATER_SHIELD_VETO_WALL.get() || b == STEEL_LINER_WALL.get() ? 1 : -1;
            case CP1_PILE_1TO1 -> b == HistoryContent.CP1_GRAPHITE_BRICK.get() ? 0
                    : b == STEEL_LINER_WALL.get() || b == CONTAINMENT_CONCRETE_DOME.get() ? 1 : -1;
            case AMS_FACILITY_1TO1 -> b == HistoryContent.AMS_MAGNET_YOKE.get() ? 0
                    : b == SRF_CRYOMODULE_BLOCK.get() || b == STEEL_LINER_WALL.get() ? 1 : -1;
            case NEUTRON_SANS_1TO1 -> b == PrecisionContent.NEUTRON_SUPERMIRROR_GUIDE.get() ? 0
                    : b == STEEL_LINER_WALL.get() || b == SOLENOID_CRYOSTAT_RING.get() ? 1 : -1;
            case UCN_BOTTLE_1TO1 -> b == PrecisionContent.UCN_MAGNETIC_TRAP_COIL.get() ? 0
                    : b == SOLENOID_CRYOSTAT_RING.get() || b == STEEL_LINER_WALL.get() ? 1 : -1;
            case MUON_G2_RING_1TO1 -> b == PrecisionContent.MUON_STORAGE_MAGNET.get() ? 0
                    : b == SOLENOID_CRYOSTAT_RING.get() || b == STEEL_LINER_WALL.get() ? 1 : -1;
            case ALPHA_G_TOWER_1TO1 -> b == CosmosContent.ANTIPROTON_DECELERATOR_RING.get() ? 0
                    : b == SOLENOID_CRYOSTAT_RING.get() || b == STEEL_LINER_WALL.get() ? 1 : -1;
            case LIGO_KILONOVA_1TO1 -> b == CosmosContent.LIGO_VACUUM_BEAM_TUBE.get() ? 0
                    : b == STEEL_LINER_WALL.get() || b == CONTAINMENT_CONCRETE_DOME.get() ? 1 : -1;
            case SOLAR_CORE_1TO1 -> b == CosmosContent.BOREXINO_SCINTILLATOR_DOME.get() ? 0
                    : b == PMT_ARRAY_WALL.get() || b == STEEL_LINER_WALL.get() ? 1 : -1;
            case MEDICAL_CYCLOTRON_1TO1 -> b == EngFrontierContent.CYCLOTRON_SELF_SHIELD_WALL.get() ? 0
                    : b == SOLENOID_CRYOSTAT_RING.get() || b == STEEL_LINER_WALL.get() ? 1 : -1;
            case MSR_CHEMISTRY_LOOP_1TO1 -> b == EngFrontierContent.HASTELLOY_SALT_VESSEL.get() ? 0
                    : b == STEEL_LINER_WALL.get() || b == CONTAINMENT_CONCRETE_DOME.get() ? 1 : -1;
            case DIVERTOR_TESTBED_1TO1 -> b == EngFrontierContent.TUNGSTEN_MONOBLOCK_TILE.get() ? 0
                    : b == SOLENOID_CRYOSTAT_RING.get() || b == STEEL_LINER_WALL.get() ? 1 : -1;
            case LEGEND_GE76_1TO1 -> b == Grand20Content.ENRICHED_GE76_CRYOSTAT.get() ? 0
                    : b == SOLENOID_CRYOSTAT_RING.get() || b == STEEL_LINER_WALL.get() ? 1 : -1;
            case NEP_THRUSTER_BAY_1TO1 -> b == Grand20Content.XENON_HALL_THRUSTER_RING.get() ? 0
                    : b == SPACE_RADIATOR_PANEL.get() || b == STEEL_LINER_WALL.get() ? 1 : -1;
            case SPI_MITIGATOR_1TO1 -> b == Grand20Content.SHATTERED_PELLET_GUN_WALL.get() ? 0
                    : b == SOLENOID_CRYOSTAT_RING.get() || b == STEEL_LINER_WALL.get() ? 1 : -1;
            case MRI_3T_SUITE_1TO1 -> b == QuantumBioContent.SUPERCONDUCTING_MRI_BORE.get() ? 0
                    : b == SOLENOID_CRYOSTAT_RING.get() || b == STEEL_LINER_WALL.get() ? 1 : -1;
            case RADIOBIOLOGY_LAB_1TO1 -> b == QuantumBioContent.MICROBEAM_CELL_CHAMBER.get() ? 0
                    : b == STEEL_LINER_WALL.get() || b == CONTAINMENT_CONCRETE_DOME.get() ? 1 : -1;
            case TH229_NUCLEAR_CLOCK_1TO1 -> b == QuantumBioContent.TH229_VUV_CAVITY_WALL.get() ? 0
                    : b == SOLENOID_CRYOSTAT_RING.get() || b == STEEL_LINER_WALL.get() ? 1 : -1;
            case HEAVY_WATER_TOWER_1TO1 -> b == Civ22Content.GIRDLER_SULFIDE_COLUMN.get() ? 0
                    : b == STEEL_LINER_WALL.get() || b == WATER_SHIELD_VETO_WALL.get() ? 1 : -1;
            case ANEUTRONIC_FRC_1TO1 -> b == Civ22Content.FRC_DIRECT_CONVERTER_RING.get() ? 0
                    : b == SOLENOID_CRYOSTAT_RING.get() || b == STEEL_LINER_WALL.get() ? 1 : -1;
            case NUCLEAR_DESALINATION_1TO1 -> b == Civ22Content.MED_DESALINATION_EVAPORATOR.get() ? 0
                    : b == STEEL_LINER_WALL.get() || b == WATER_SHIELD_VETO_WALL.get() ? 1 : -1;
        };
    }
}
