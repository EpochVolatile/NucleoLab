package com.nucleolab.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.accelerator.AcceleratorContent;
import com.nucleolab.accelerator.RadiotherapyBlockEntity;
import com.nucleolab.accelerator.RingAcceleratorBlockEntity;
import com.nucleolab.accelerator.TandemLinacBlockEntity;
import com.nucleolab.advanced.AdvancedContent;
import com.nucleolab.advancedeng.AdvancedEngContent;
import com.nucleolab.advancedeng.ContainmentSafetyBlockEntity;
import com.nucleolab.advancedeng.FuelCascadePurexBlockEntity;
import com.nucleolab.applied.AppliedContent;
import com.nucleolab.applied.IndustrialIrradiatorBlockEntity;
import com.nucleolab.applied.SpaceRtgBayBlockEntity;
import com.nucleolab.centennial.CentennialContent;
import com.nucleolab.centennial.MuographyScannerBlockEntity;
import com.nucleolab.centennial.TritiumFuelPlantBlockEntity;
import com.nucleolab.history.AmsSpectrometerBlockEntity;
import com.nucleolab.history.ChicagoPileBlockEntity;
import com.nucleolab.history.HistoryContent;
import com.nucleolab.history.OkloNaturalReactorBlockEntity;
import com.nucleolab.physics.history.AmsSpectrometerSimulator.AmsIsotope;
import com.nucleolab.physics.precision.NeutronOpticsSimulator.SampleTarget;
import com.nucleolab.physics.precision.UltracoldNeutronSimulator.MeasurementMethod;
import com.nucleolab.precision.MuonG2RingBlockEntity;
import com.nucleolab.precision.NeutronOpticsBlockEntity;
import com.nucleolab.precision.PrecisionContent;
import com.nucleolab.precision.UltracoldNeutronBlockEntity;
import com.nucleolab.cosmos.AntimatterTrapBlockEntity;
import com.nucleolab.cosmos.CosmosContent;
import com.nucleolab.cosmos.GwKilonovaBlockEntity;
import com.nucleolab.cosmos.SolarCoreBlockEntity;
import com.nucleolab.engfrontier.DivertorPlasmaBlockEntity;
import com.nucleolab.engfrontier.EngFrontierContent;
import com.nucleolab.engfrontier.MedicalCyclotronBlockEntity;
import com.nucleolab.engfrontier.MsrChemistryBlockEntity;
import com.nucleolab.physics.engfrontier.DivertorHeatFluxSimulator.ImpurityGas;
import com.nucleolab.physics.engfrontier.MedicalCyclotronSimulator.IsotopeTarget;
import com.nucleolab.physics.engfrontier.MsrChemistrySimulator.RedoxMode;
import com.nucleolab.grand20.DisruptionSpiBlockEntity;
import com.nucleolab.grand20.DoubleBetaBlockEntity;
import com.nucleolab.grand20.Grand20Content;
import com.nucleolab.grand20.NepThrusterBlockEntity;
import com.nucleolab.physics.grand20.DisruptionMitigationSimulator.InjectionMethod;
import com.nucleolab.physics.grand20.NuclearElectricPropulsionSimulator.ThrusterType;
import com.nucleolab.physics.quantumbio.NuclearMriSimulator.PulseSequence;
import com.nucleolab.physics.quantumbio.RadiobiologyLetSimulator.RadiationBeam;
import com.nucleolab.physics.quantumbio.ThoriumNuclearClockSimulator.ClockReference;
import com.nucleolab.quantumbio.NuclearMriBlockEntity;
import com.nucleolab.quantumbio.QuantumBioContent;
import com.nucleolab.civ22.AneutronicFrcBlockEntity;
import com.nucleolab.civ22.Civ22Content;
import com.nucleolab.civ22.HeavyWaterTowerBlockEntity;
import com.nucleolab.civ22.NuclearCogenerationBlockEntity;
import com.nucleolab.physics.civ22.AneutronicFrcSimulator.AneutronicFuel;
import com.nucleolab.physics.civ22.HeavyWaterSeparationSimulator.IsotopeRoute;
import com.nucleolab.physics.civ22.NuclearCogenerationSimulator.CogenMode;
import com.nucleolab.quantumbio.RadiobiologyLabBlockEntity;
import com.nucleolab.quantumbio.ThoriumClockBlockEntity;
import com.nucleolab.physics.cosmos.AntimatterFactorySimulator.ExperimentMode;
import com.nucleolab.physics.cosmos.KilonovaMultimessengerSimulator.CosmicEvent;
import com.nucleolab.detector.DetectorContent;
import com.nucleolab.frontier.AdsTransmutationBlockEntity;
import com.nucleolab.frontier.NuclearRocketBlockEntity;
import com.nucleolab.ic.IcContent;
import com.nucleolab.medicine.MedicineContent;
import com.nucleolab.medicine.PetCtScannerBlockEntity;
import com.nucleolab.megascience.DeepUndergroundBlockEntity;
import com.nucleolab.megascience.MegascienceContent;
import com.nucleolab.megascience.OnionColliderBlockEntity;
import com.nucleolab.megascience.SpallationSourceBlockEntity;
import com.nucleolab.megascience.SynchrotronLightBlockEntity;
import com.nucleolab.metrology.ManganeseBathBlockEntity;
import com.nucleolab.metrology.MetrologyContent;
import com.nucleolab.metrology.NeutronCalibrationBlockEntity;
import com.nucleolab.nobel.BubbleChamberBlockEntity;
import com.nucleolab.nobel.MossbauerTowerBlockEntity;
import com.nucleolab.nobel.NobelContent;
import com.nucleolab.nobel.SolarNeutrinoBlockEntity;
import com.nucleolab.physics.quantum.PenningTrapSimulator.TrappedIon;
import com.nucleolab.physics.applied.GammaSterilizationSimulator.ProductBatch;
import com.nucleolab.physics.applied.RtgThermoelectricSimulator.ConverterType;
import com.nucleolab.physics.applied.RtgThermoelectricSimulator.RtgIsotope;
import com.nucleolab.physics.centennial.MuographyTomographySimulator.ScanTarget;
import com.nucleolab.quantum.PenningTrapBlockEntity;
import com.nucleolab.quantum.QuantumContent;
import com.nucleolab.quantum.WuParityBlockEntity;
import com.nucleolab.physics.accelerator.RadiotherapySimulator.BeamModality;
import com.nucleolab.physics.frontier.SpaceNuclearSimulator.PropellantGas;
import com.nucleolab.physics.medicine.PetSpectTomographSimulator.ImagingModality;
import com.nucleolab.physics.medicine.PetSpectTomographSimulator.PetCrystal;
import com.nucleolab.physics.megascience.OnionColliderSimulator.PhysicsChannel;
import com.nucleolab.physics.megascience.SynchrotronLightSimulator.InsertionDevice;
import com.nucleolab.physics.metrology.NeutronStandardsSimulator.NeutronStandardSource;
import com.nucleolab.physics.nobel.BubbleChamberSimulator.BubbleEventKind;
import com.nucleolab.physics.nobel.SolarNeutrinoSimulator.ObservatoryMode;
import com.nucleolab.physics.nobel.SolarNeutrinoSimulator.RingChannel;
import com.nucleolab.radiation.RadiationContent;
import com.nucleolab.sample.SampleContent;
import java.util.LinkedHashMap;
import java.util.Map;
import com.nucleolab.frontier.MonumentalLayout;
import com.nucleolab.frontier.ClassroomLayout;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import static com.nucleolab.frontier.FrontierContent.*;

/**
 * Legacy teaching plans and their equipment settings. HumanScaleLayout supplies the larger plots.
 *  - /nucleolab demo onion_collider   (11x11x13 6-Layer Concentric ATLAS/CMS/BESIII Hall)
 *  - /nucleolab demo containment_dome (15x17x15 Gen-III+ Double Concrete Containment + PRHR + PAR + Core Catcher)
 *  - /nucleolab demo proton_gantry    (11x11x11 3-Story Rotating Proton Bragg-Peak Therapy Gantry)
 *  - /nucleolab demo juno_sphere      (11x11x11 Deep Acrylic Neutrino Sphere + 20-inch PMT Wall + Water Veto)
 *  - /nucleolab demo ntr_rocket       (9x13x9 NERVA Nuclear Thermal Rocket Static Thrust Stand)
 *  - /nucleolab demo ads_transmuter   (9x11x9 CiADS/MYRRHA Subcritical Minor-Actinide Transmutation Core)
 * Every builder checks full 3D unobstructed clearance before placing a single block and grants ZERO free discoveries!
 */
public final class MonumentalDemoBuilder {
    private final CommandSourceStack source;
    private final ServerPlayer player;
    private final ServerLevel level;
    private final Direction forward;
    private final Direction right;
    private final BlockPos origin;

    private final MonumentalKind physical;

    private MonumentalDemoBuilder(CommandSourceStack source) throws CommandSyntaxException {
        this(source, source.getPlayerOrException().blockPosition(), null);
    }

    private MonumentalDemoBuilder(CommandSourceStack source, BlockPos origin, MonumentalKind physical)
            throws CommandSyntaxException {
        this.physical = physical;
        this.source = source;
        this.player = source.getPlayerOrException();
        this.level = player.serverLevel();
        this.forward = PlannedPlacement.forward(player);
        this.right = forward.getClockWise();
        this.origin = origin;
    }

    static int atScale(CommandSourceStack source, BlockPos origin, MonumentalKind kind) throws CommandSyntaxException {
        var builder = new MonumentalDemoBuilder(source.withSuppressedOutput(),origin,kind);
        return switch (kind) {
            case ONION_COLLIDER_1TO1 -> builder.buildOnion();
            case CONTAINMENT_DOME_1TO1 -> builder.buildContainment();
            case PROTON_GANTRY_1TO1 -> builder.buildGantry();
            case JUNO_SPHERE_1TO1 -> builder.buildJuno();
            case NTR_ROCKET_STAND_1TO1 -> builder.buildNtr();
            case ADS_CORE_1TO1 -> builder.buildAds();
            case LINAC_RING_1TO1 -> builder.buildLinacRing();
            case FUEL_CASCADE_1TO1 -> builder.buildFuelCanyon();
            case CSNS_SPALLATION_1TO1 -> builder.buildCsnsHall();
            case SSRF_UNDULATOR_1TO1 -> builder.buildSsrfRing();
            case METROLOGY_HALL_1TO1 -> builder.buildMetrologyHall();
            case PET_CT_SUITE_1TO1 -> builder.buildPetCtSuite();
            case BUBBLE_CHAMBER_1TO1 -> builder.buildBubbleChamber();
            case SUPER_K_TANK_1TO1 -> builder.buildSuperKTank();
            case POUND_REBKA_TOWER_1TO1 -> builder.buildPoundRebkaTower();
            case PENNING_TRAP_1TO1 -> builder.buildPenningTrap();
            case WU_CRYOSTAT_1TO1 -> builder.buildWuCryostat();
            case GAMMA_BUNKER_1TO1 -> builder.buildGammaBunker();
            case MMRTG_CHAMBER_1TO1 -> builder.buildMmrtgChamber();
            case MUOGRAPHY_TELESCOPE_1TO1 -> builder.buildMuographyTelescope();
            case TRITIUM_TOWER_1TO1 -> builder.buildTritiumPlant();
            case OKLO_REACTOR_1TO1 -> builder.buildOkloReactor();
            case CP1_PILE_1TO1 -> builder.buildCp1Pile();
            case AMS_FACILITY_1TO1 -> builder.buildAmsFacility();
            case NEUTRON_SANS_1TO1 -> builder.buildNeutronSans();
            case UCN_BOTTLE_1TO1 -> builder.buildUcnBottle();
            case MUON_G2_RING_1TO1 -> builder.buildMuonG2Ring();
            case ALPHA_G_TOWER_1TO1 -> builder.buildAlphaGTower();
            case LIGO_KILONOVA_1TO1 -> builder.buildLigoKilonova();
            case SOLAR_CORE_1TO1 -> builder.buildSolarCoreLab();
            case MEDICAL_CYCLOTRON_1TO1 -> builder.buildMedicalCyclotron();
            case MSR_CHEMISTRY_LOOP_1TO1 -> builder.buildMsrChemistryLoop();
            case DIVERTOR_TESTBED_1TO1 -> builder.buildDivertorTestbed();
            case LEGEND_GE76_1TO1 -> builder.buildLegendGe76();
            case NEP_THRUSTER_BAY_1TO1 -> builder.buildNepThrusterBay();
            case SPI_MITIGATOR_1TO1 -> builder.buildSpiMitigator();
            case MRI_3T_SUITE_1TO1 -> builder.buildMri3TSuite();
            case RADIOBIOLOGY_LAB_1TO1 -> builder.buildRadiobiologyLab();
            case TH229_NUCLEAR_CLOCK_1TO1 -> builder.buildTh229NuclearClock();
            case HEAVY_WATER_TOWER_1TO1 -> builder.buildHeavyWaterTower();
            case ANEUTRONIC_FRC_1TO1 -> builder.buildAneutronicFrc();
            case NUCLEAR_DESALINATION_1TO1 -> builder.buildNuclearDesalination();
        };
    }

    static int onionCollider(CommandSourceStack src) throws CommandSyntaxException {
        return new MonumentalDemoBuilder(src).buildOnion();
    }

    static int containmentDome(CommandSourceStack src) throws CommandSyntaxException {
        return new MonumentalDemoBuilder(src).buildContainment();
    }

    static int protonGantry(CommandSourceStack src) throws CommandSyntaxException {
        return new MonumentalDemoBuilder(src).buildGantry();
    }

    static int junoSphere(CommandSourceStack src) throws CommandSyntaxException {
        return new MonumentalDemoBuilder(src).buildJuno();
    }

    static int ntrRocket(CommandSourceStack src) throws CommandSyntaxException {
        return new MonumentalDemoBuilder(src).buildNtr();
    }

    static int adsTransmuter(CommandSourceStack src) throws CommandSyntaxException {
        return new MonumentalDemoBuilder(src).buildAds();
    }

    static int linacRing(CommandSourceStack src) throws CommandSyntaxException {
        return new MonumentalDemoBuilder(src).buildLinacRing();
    }

    static int fuelCanyon(CommandSourceStack src) throws CommandSyntaxException {
        return new MonumentalDemoBuilder(src).buildFuelCanyon();
    }

    static int csnsHall(CommandSourceStack src) throws CommandSyntaxException {
        return new MonumentalDemoBuilder(src).buildCsnsHall();
    }

    static int ssrfRing(CommandSourceStack src) throws CommandSyntaxException {
        return new MonumentalDemoBuilder(src).buildSsrfRing();
    }

    static int metrologyHall(CommandSourceStack src) throws CommandSyntaxException {
        return new MonumentalDemoBuilder(src).buildMetrologyHall();
    }

    static int petCtSuite(CommandSourceStack src) throws CommandSyntaxException {
        return new MonumentalDemoBuilder(src).buildPetCtSuite();
    }

    static int bubbleChamber(CommandSourceStack src) throws CommandSyntaxException {
        return new MonumentalDemoBuilder(src).buildBubbleChamber();
    }

    static int superKTank(CommandSourceStack src) throws CommandSyntaxException {
        return new MonumentalDemoBuilder(src).buildSuperKTank();
    }

    static int poundRebkaTower(CommandSourceStack src) throws CommandSyntaxException {
        return new MonumentalDemoBuilder(src).buildPoundRebkaTower();
    }

    private BlockPos at(int rx, int dy, int rz) {
        return origin.relative(right, rx).above(dy).relative(forward, rz);
    }

    public static BlockState oriented(Map<BlockPos,BlockState> parts,BlockPos p,BlockState state,
                                      Direction forward,boolean physical) {
        var right=forward.getClockWise();
        var placed = state;
        if (state.getBlock() instanceof StairBlock) {
            Direction uphill = switch (state.getValue(StairBlock.FACING)) {
                case SOUTH -> forward;
                case NORTH -> forward.getOpposite();
                case EAST -> right;
                case WEST -> right.getOpposite();
                default -> throw new IllegalStateException("Vertical stair");
            };
            placed = state.setValue(StairBlock.FACING, uphill);
        }
        if(state.getBlock() instanceof com.nucleolab.machine.ArcSection) {
            var face=com.nucleolab.machine.ArcSection.FACE;
            placed=state.setValue(face,state.getValue(face)==Direction.SOUTH?forward:forward.getCounterClockWise());
        }
        if (state.is(Blocks.LIME_GLAZED_TERRACOTTA) && parts.getOrDefault(p.above(),Blocks.AIR.defaultBlockState()).is(MetrologyContent.NEUTRON_CALIBRATION_HALL.get())
                || physical && (state.is(Blocks.BLUE_GLAZED_TERRACOTTA) || state.is(Blocks.LIGHT_BLUE_GLAZED_TERRACOTTA)))
            placed = state.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING,forward);
        return placed;
    }

    private boolean place(MonumentalLayout.Plan layout) {
        Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();
        var parts = physical == null ? layout.blocks()
                : com.nucleolab.frontier.HumanScaleLayout.prior(physical).blocks();
        parts.forEach((p, state) -> {
            var placed=oriented(parts,p,state,forward,physical!=null);
            blocks.put(at(p.getX(), p.getY(), p.getZ()), placed);
        });
        // Entry treads may project one block beyond the hall's clearance box.
        for (var entry : blocks.entrySet()) {
            var pos = entry.getKey();
            if (pos.getY() == origin.getY() && entry.getValue().getBlock() instanceof StairBlock
                    && !level.getEntitiesOfClass(LivingEntity.class, new AABB(pos), e -> !e.isSpectator()).isEmpty()) {
                fail(pos);
                return false;
            }
        }
        String datum=physical==null?"":switch(physical){
            case JUNO_SPHERE_1TO1 -> "JUNO Ø35.4 m";
            case SUPER_K_TANK_1TO1 -> "SK Ø39 m";
            case ONION_COLLIDER_1TO1 -> "6 layers";
            default -> "";
        };
        var plate=datum.isEmpty()?null:ScalePlate.plan(blocks,origin,forward,datum,"Eye 1.62 m");
        if (!PlannedPlacement.place(source, level, blocks)) return false;
        return PlannedPlacement.finishCheck(() -> {
            if(plate!=null)plate.write(level);
            for (var entry : blocks.entrySet()) {
                if (entry.getValue().hasBlockEntity() && level.getBlockEntity(entry.getKey())
                        instanceof com.nucleolab.frontier.HallConsole console) {
                    console.commission(forward, physical != null);
                }
            }
            return true;
        });
    }

    private int buildOnion() {
        var blocked = checkClearance(-6, 6, 0, 12, 2, 15);
        if (blocked != null) return fail(blocked);
        if (!place(ClassroomLayout.of(MonumentalKind.ONION_COLLIDER_1TO1))) return 0;
        return PlannedPlacement.finish(() -> {
            if (level.getBlockEntity(at(0, 1, 3)) instanceof OnionColliderBlockEntity on) {
                on.configure(PhysicsChannel.HIGGS_DIPHOTON, true, true);
                on.inventory().setStackInSlot(0, new ItemStack(AdvancedContent.SDD_XRF_PROBE.get()));
                on.inventory().setStackInSlot(1, new ItemStack(AdvancedContent.GEM_TRIPLE_FOIL.get()));
                on.inventory().setStackInSlot(2, new ItemStack(AdvancedContent.LABR3_DETECTOR_PROBE.get()));
                on.inventory().setStackInSlot(3, new ItemStack(MegascienceContent.ONION_SOLENOID_COIL.get()));
            }
            var c = at(0, 1, 3);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.demo_onion_1to1", c.getX(), c.getY(), c.getZ()), false);
            return 1;
        });
    }

    private int buildContainment() {
        var blocked = checkClearance(-8, 8, 0, 17, 2, 18);
        if (blocked != null) return fail(blocked);
        var layout = ClassroomLayout.of(MonumentalKind.CONTAINMENT_DOME_1TO1);
        if (!place(layout)) return 0;
        return PlannedPlacement.finish(() -> {
            int cz = layout.centerZ();
            if (level.getBlockEntity(at(0, 1, cz - 5)) instanceof ContainmentSafetyBlockEntity cs) {
                cs.configureContainment(true, true, true);
                cs.inventory().setStackInSlot(0, new ItemStack(AdvancedEngContent.KI_IODIDE_TABLET.get(), 4));
                cs.inventory().setStackInSlot(1, SampleContent.sample("gd157"));
            }
            var c = at(0, 1, cz - 5);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.demo_containment_1to1", c.getX(), c.getY(), c.getZ()), false);
            return 1;
        });
    }

    private int buildGantry() {
        var blocked = checkClearance(-6, 6, 0, 11, 2, 14);
        if (blocked != null) return fail(blocked);
        if (!place(ClassroomLayout.of(MonumentalKind.PROTON_GANTRY_1TO1))) return 0;
        return PlannedPlacement.finish(() -> {
            if (level.getBlockEntity(at(0, 1, 3)) instanceof RadiotherapyBlockEntity rt) {
                rt.configureBragg(BeamModality.PROTON_BRAGG, 15, 147, true);
                rt.inventory().setStackInSlot(0, new ItemStack(RadiationContent.BORAX.asItem(), 4));
            }
            var c = at(0, 1, 3);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.demo_gantry_1to1", c.getX(), c.getY(), c.getZ()), false);
            return 1;
        });
    }

    private int buildJuno() {
        var blocked = checkClearance(-6, 6, 0, 12, 2, 14);
        if (blocked != null) return fail(blocked);
        if (!place(ClassroomLayout.of(MonumentalKind.JUNO_SPHERE_1TO1))) return 0;
        return PlannedPlacement.finish(() -> {
            if (level.getBlockEntity(at(0, 1, 3)) instanceof DeepUndergroundBlockEntity dl) {
                dl.configureJuno(2400, 53);
                dl.inventory().setStackInSlot(0, new ItemStack(DetectorContent.LSC_VIAL.get()));
                dl.inventory().setStackInSlot(1, SampleContent.sample("gd157"));
            }
            var c = at(0, 1, 3);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.demo_juno_1to1", c.getX(), c.getY(), c.getZ()), false);
            return 1;
        });
    }

    private int buildNtr() {
        var blocked = checkClearance(-5, 5, 0, 13, 2, 12);
        if (blocked != null) return fail(blocked);
        if (!place(ClassroomLayout.of(MonumentalKind.NTR_ROCKET_STAND_1TO1))) return 0;
        return PlannedPlacement.finish(() -> {
            initNtrAt(0, 7);
            var c = at(0, 1, 3);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.demo_ntr_1to1", c.getX(), c.getY(), c.getZ()), false);
            return 1;
        });
    }

    private int buildAds() {
        var blocked = checkClearance(-5, 5, 0, 11, 2, 12);
        if (blocked != null) return fail(blocked);
        if (!place(ClassroomLayout.of(MonumentalKind.ADS_CORE_1TO1))) return 0;
        return PlannedPlacement.finish(() -> {
            initAdsAt(0, 7);
            var c = at(0, 1, 3);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.demo_ads_1to1", c.getX(), c.getY(), c.getZ()), false);
            return 1;
        });
    }

    private int buildLinacRing() {
        var blocked = checkClearance(-9, 9, 0, 6, 2, 20);
        if (blocked != null) return fail(blocked);
        var layout = ClassroomLayout.of(MonumentalKind.LINAC_RING_1TO1);
        if (!place(layout)) return 0;
        return PlannedPlacement.finish(() -> {
            int cz = layout.centerZ();
            if (level.getBlockEntity(at(0, 1, cz)) instanceof RingAcceleratorBlockEntity ring) {
                ring.configureSynchrotron(12, 4.23, true, true);
                ring.inventory().setStackInSlot(0, new ItemStack(AcceleratorContent.FODO_QUADRUPOLE_MAGNET.get()));
            }
            if (level.getBlockEntity(at(0, 1, cz - 5)) instanceof TandemLinacBlockEntity linac) {
                linac.configureLinac(25, true, true);
                linac.inventory().setStackInSlot(0, new ItemStack(AcceleratorContent.NIOBIUM_SRF_CAVITY.get(), 4));
            }
            var c = at(0, 1, cz);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.demo_linac_ring_1to1", c.getX(), c.getY(), c.getZ()), false);
            return 1;
        });
    }

    private int buildFuelCanyon() {
        var blocked = checkClearance(-7, 7, 0, 7, 2, 15);
        if (blocked != null) return fail(blocked);
        var layout = ClassroomLayout.of(MonumentalKind.FUEL_CASCADE_1TO1);
        if (!place(layout)) return 0;
        return PlannedPlacement.finish(() -> {
            int cz = layout.centerZ();
            if (level.getBlockEntity(at(0, 1, cz - 4)) instanceof FuelCascadePurexBlockEntity fc) {
                fc.configureCascade(4.5);
                fc.inventory().setStackInSlot(0, new ItemStack(AdvancedEngContent.UF6_CYLINDER.get()));
                fc.inventory().setStackInSlot(1, new ItemStack(AdvancedEngContent.TBP_SOLVENT_REAGENT.get()));
            }
            var c = at(0, 1, cz - 4);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.demo_fuel_canyon_1to1", c.getX(), c.getY(), c.getZ()), false);
            return 1;
        });
    }

    private int buildCsnsHall() {
        var blocked = checkClearance(-7, 7, 0, 8, 2, 17);
        if (blocked != null) return fail(blocked);
        var layout = ClassroomLayout.of(MonumentalKind.CSNS_SPALLATION_1TO1);
        if (!place(layout)) return 0;
        return PlannedPlacement.finish(() -> {
            int cz = layout.centerZ();
            if (level.getBlockEntity(at(0, 1, cz - 4)) instanceof SpallationSourceBlockEntity sp) {
                sp.configure(1.6, true);
                sp.inventory().setStackInSlot(0, new ItemStack(MegascienceContent.TUNGSTEN_SPALLATION_TARGET.get()));
                sp.inventory().setStackInSlot(1, new ItemStack(DetectorContent.LIQUID_NITROGEN_CANISTER.get()));
            }
            var c = at(0, 1, cz - 4);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.demo_csns_1to1", c.getX(), c.getY(), c.getZ()), false);
            return 1;
        });
    }

    private int buildSsrfRing() {
        var blocked = checkClearance(-8, 8, 0, 7, 2, 19);
        if (blocked != null) return fail(blocked);
        var layout = ClassroomLayout.of(MonumentalKind.SSRF_UNDULATOR_1TO1);
        if (!place(layout)) return 0;
        return PlannedPlacement.finish(() -> {
            int cz = layout.centerZ();
            if (level.getBlockEntity(at(0, 1, cz)) instanceof SynchrotronLightBlockEntity sl) {
                sl.configure(InsertionDevice.UNDULATOR, 12, true);
                sl.inventory().setStackInSlot(0, new ItemStack(MegascienceContent.UNDULATOR_MAGNET_ARRAY.get()));
            }
            var c = at(0, 1, cz);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.demo_ssrf_1to1", c.getX(), c.getY(), c.getZ()), false);
            return 1;
        });
    }

    private int buildMetrologyHall() {
        var blocked = checkClearance(-8, 8, 0, 8, 2, 15);
        if (blocked != null) return fail(blocked);
        var layout = ClassroomLayout.of(MonumentalKind.METROLOGY_HALL_1TO1);
        if (!place(layout)) return 0;
        return PlannedPlacement.finish(() -> {
            int cz = layout.centerZ();
            if (level.getBlockEntity(at(0, 3, cz)) instanceof NeutronCalibrationBlockEntity nc) {
                nc.configureShadowCone(NeutronStandardSource.CF252, 150, true, false);
                nc.inventory().setStackInSlot(0, new ItemStack(IcContent.HE3_NEUTRON_TUBE.get()));
                nc.inventory().setStackInSlot(1, new ItemStack(MetrologyContent.SHADOW_CONE_ASSEMBLY.get()));
                nc.inventory().setStackInSlot(2, new ItemStack(MetrologyContent.CALIBRATION_CERTIFICATE.get()));
            }
            if (level.getBlockEntity(at(-4, 1, cz - 3)) instanceof ManganeseBathBlockEntity mb) {
                mb.inventory().setStackInSlot(0, SampleContent.sample("cf252"));
                mb.inventory().setStackInSlot(1, new ItemStack(MetrologyContent.MNSO4_BATH_SOLUTION.get()));
                mb.inventory().setStackInSlot(2, new ItemStack(MetrologyContent.CALIBRATION_CERTIFICATE.get()));
            }
            var c = at(0, 3, cz);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.demo_metrology_1to1", c.getX(), c.getY(), c.getZ()), false);
            return 1;
        });
    }

    private int buildPetCtSuite() {
        var blocked = checkClearance(-4, 4, 0, 5, 2, 11);
        if (blocked != null) return fail(blocked);
        if (!place(ClassroomLayout.of(MonumentalKind.PET_CT_SUITE_1TO1))) return 0;
        return PlannedPlacement.finish(() -> {
            initPetCtAt(0, 6);
            var c = at(0, 1, 3);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.demo_pet_ct_1to1", c.getX(), c.getY(), c.getZ()), false);
            return 1;
        });
    }

    void initPetCtAt(int cx, int cz) {
        if (level.getBlockEntity(at(cx, 1, cz - 3)) instanceof PetCtScannerBlockEntity pet) {
            pet.configure(ImagingModality.TOF_PET_CT, PetCrystal.LYSO_CE_TOF, true, true, 4.5);
            pet.inventory().setStackInSlot(0, new ItemStack(AcceleratorContent.FDG_F18_VIAL.get()));
            pet.inventory().setStackInSlot(1, new ItemStack(MedicineContent.AC225_TAT_VIAL.get()));
        }
    }

    private int buildBubbleChamber() {
        var blocked = checkClearance(-4, 4, 0, 7, 2, 10);
        if (blocked != null) return fail(blocked);
        var layout = ClassroomLayout.exhibit(MonumentalKind.BUBBLE_CHAMBER_1TO1);
        if (!place(layout)) return 0;
        return PlannedPlacement.finish(() -> {
            int cz = layout.centerZ();
            loadExhibit(level.getBlockEntity(at(0, 1, cz - 3)), false);
            var c = at(0, 1, cz - 3);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.demo_bubble_1to1", c.getX(), c.getY(), c.getZ()), false);
            return 1;
        });
    }

    private int buildSuperKTank() {
        var blocked = checkClearance(-7, 7, 0, 14, 2, 17);
        if (blocked != null) return fail(blocked);
        var layout = ClassroomLayout.of(MonumentalKind.SUPER_K_TANK_1TO1);
        if (!place(layout)) return 0;
        return PlannedPlacement.finish(() -> {
            int cz = layout.centerZ();
            loadExhibit(level.getBlockEntity(at(0, 1, cz - 5)), false);
            var c = at(0, 1, cz - 5);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.demo_superk_1to1", c.getX(), c.getY(), c.getZ()), false);
            return 1;
        });
    }

    private int buildPoundRebkaTower() {
        var blocked = checkClearance(-3, 3, 0, 19, 2, 10);
        if (blocked != null) return fail(blocked);
        var layout = ClassroomLayout.of(MonumentalKind.POUND_REBKA_TOWER_1TO1);
        if (!place(layout)) return 0;
        return PlannedPlacement.finish(() -> {
            int cz = layout.centerZ();
            loadExhibit(level.getBlockEntity(at(0, 1, cz - 2)), false);
            var c = at(0, 1, cz - 2);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.demo_pound_rebka_1to1", c.getX(), c.getY(), c.getZ()), false);
            return 1;
        });
    }

    static int penningTrap(CommandSourceStack src) throws CommandSyntaxException {
        return new MonumentalDemoBuilder(src).buildPenningTrap();
    }

    static int wuCryostat(CommandSourceStack src) throws CommandSyntaxException {
        return new MonumentalDemoBuilder(src).buildWuCryostat();
    }

    private int buildPenningTrap() {
        var blocked = checkClearance(-4, 4, 0, 7, 2, 10);
        if (blocked != null) return fail(blocked);
        var layout = ClassroomLayout.exhibit(MonumentalKind.PENNING_TRAP_1TO1);
        if (!place(layout)) return 0;
        return PlannedPlacement.finish(() -> {
            int cz = layout.centerZ();
            loadExhibit(level.getBlockEntity(at(0, 1, cz - 3)), false);
            var c = at(0, 1, cz - 3);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.demo_penning_1to1", c.getX(), c.getY(), c.getZ()), false);
            return 1;
        });
    }

    private int buildWuCryostat() {
        var blocked = checkClearance(-4, 4, 0, 7, 2, 10);
        if (blocked != null) return fail(blocked);
        var layout = ClassroomLayout.exhibit(MonumentalKind.WU_CRYOSTAT_1TO1);
        if (!place(layout)) return 0;
        return PlannedPlacement.finish(() -> {
            int cz = layout.centerZ();
            loadExhibit(level.getBlockEntity(at(0, 1, cz - 3)), false);
            var c = at(0, 1, cz - 3);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.demo_wu_1to1", c.getX(), c.getY(), c.getZ()), false);
            return 1;
        });
    }

    static int gammaBunker(CommandSourceStack src) throws CommandSyntaxException {
        return new MonumentalDemoBuilder(src).buildGammaBunker();
    }

    static int mmrtgChamber(CommandSourceStack src) throws CommandSyntaxException {
        return new MonumentalDemoBuilder(src).buildMmrtgChamber();
    }

    private int buildGammaBunker() {
        var blocked = checkClearance(-6, 6, 0, 9, 2, 14);
        if (blocked != null) return fail(blocked);
        var layout = ClassroomLayout.of(MonumentalKind.GAMMA_BUNKER_1TO1);
        if (!place(layout)) return 0;
        return PlannedPlacement.finish(() -> {
            int cz = layout.centerZ();
            loadExhibit(level.getBlockEntity(at(0, 1, cz - 6)), false);
            var c = at(0, 1, cz - 6);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.demo_gamma_bunker_1to1", c.getX(), c.getY(), c.getZ()), false);
            return 1;
        });
    }

    private int buildMmrtgChamber() {
        var blocked = checkClearance(-5, 5, 0, 7, 2, 12);
        if (blocked != null) return fail(blocked);
        var layout = ClassroomLayout.of(MonumentalKind.MMRTG_CHAMBER_1TO1);
        if (!place(layout)) return 0;
        return PlannedPlacement.finish(() -> {
            int cz = layout.centerZ();
            loadExhibit(level.getBlockEntity(at(0, 1, cz - 4)), false);
            var c = at(0, 1, cz - 4);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.demo_mmrtg_1to1", c.getX(), c.getY(), c.getZ()), false);
            return 1;
        });
    }

    static int muographyTelescope(CommandSourceStack src) throws CommandSyntaxException {
        return new MonumentalDemoBuilder(src).buildMuographyTelescope();
    }

    static int tritiumPlant(CommandSourceStack src) throws CommandSyntaxException {
        return new MonumentalDemoBuilder(src).buildTritiumPlant();
    }

    private int buildMuographyTelescope() {
        var blocked = checkClearance(-5, 5, 0, 9, 2, 12);
        if (blocked != null) return fail(blocked);
        var layout = ClassroomLayout.of(MonumentalKind.MUOGRAPHY_TELESCOPE_1TO1);
        if (!place(layout)) return 0;
        return PlannedPlacement.finish(() -> {
            int cz = layout.centerZ();
            loadExhibit(level.getBlockEntity(at(0, 1, cz - 4)), false);
            var c = at(0, 1, cz - 4);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.demo_muography_1to1", c.getX(), c.getY(), c.getZ()), false);
            return 1;
        });
    }

    private int buildTritiumPlant() {
        var blocked = checkClearance(-5, 5, 0, 13, 2, 12);
        if (blocked != null) return fail(blocked);
        var layout = ClassroomLayout.of(MonumentalKind.TRITIUM_TOWER_1TO1);
        if (!place(layout)) return 0;
        return PlannedPlacement.finish(() -> {
            int cz = layout.centerZ();
            loadExhibit(level.getBlockEntity(at(0, 1, cz - 3)), false);
            var c = at(0, 1, cz - 3);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.demo_tritium_1to1", c.getX(), c.getY(), c.getZ()), false);
            return 1;
        });
    }

    static int okloReactor(CommandSourceStack src) throws CommandSyntaxException {
        return new MonumentalDemoBuilder(src).buildOkloReactor();
    }

    static int cp1Pile(CommandSourceStack src) throws CommandSyntaxException {
        return new MonumentalDemoBuilder(src).buildCp1Pile();
    }

    static int amsFacility(CommandSourceStack src) throws CommandSyntaxException {
        return new MonumentalDemoBuilder(src).buildAmsFacility();
    }

    private int buildOkloReactor() {
        var blocked = checkClearance(-6, 6, 0, 9, 2, 13);
        if (blocked != null) return fail(blocked);
        var layout = ClassroomLayout.exhibit(MonumentalKind.OKLO_REACTOR_1TO1);
        if (!place(layout)) return 0;
        return PlannedPlacement.finish(() -> {
            int cz = layout.centerZ();
            loadExhibit(level.getBlockEntity(at(0, 1, cz - 4)), false);
            var c = at(0, 1, cz - 4);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.demo_oklo_1to1", c.getX(), c.getY(), c.getZ()), false);
            return 1;
        });
    }

    private int buildCp1Pile() {
        var blocked = checkClearance(-6, 6, 0, 9, 2, 14);
        if (blocked != null) return fail(blocked);
        var layout = ClassroomLayout.of(MonumentalKind.CP1_PILE_1TO1);
        if (!place(layout)) return 0;
        return PlannedPlacement.finish(() -> {
            int cz = layout.centerZ();
            loadExhibit(level.getBlockEntity(at(0, 1, cz - 4)), false);
            var c = at(0, 1, cz - 4);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.demo_cp1_1to1", c.getX(), c.getY(), c.getZ()), false);
            return 1;
        });
    }

    private int buildAmsFacility() {
        var blocked = checkClearance(-6, 6, 0, 7, 2, 12);
        if (blocked != null) return fail(blocked);
        var layout = ClassroomLayout.of(MonumentalKind.AMS_FACILITY_1TO1);
        if (!place(layout)) return 0;
        return PlannedPlacement.finish(() -> {
            int cz = layout.centerZ();
            loadExhibit(level.getBlockEntity(at(0, 1, cz - 4)), false);
            var c = at(0, 1, cz - 4);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.demo_ams_1to1", c.getX(), c.getY(), c.getZ()), false);
            return 1;
        });
    }

    static int neutronSans(CommandSourceStack src) throws CommandSyntaxException {
        return new MonumentalDemoBuilder(src).buildNeutronSans();
    }

    static int ucnBottle(CommandSourceStack src) throws CommandSyntaxException {
        return new MonumentalDemoBuilder(src).buildUcnBottle();
    }

    static int muonG2Ring(CommandSourceStack src) throws CommandSyntaxException {
        return new MonumentalDemoBuilder(src).buildMuonG2Ring();
    }

    private int buildNeutronSans() {
        var blocked = checkClearance(-5, 5, 0, 7, 2, 13);
        if (blocked != null) return fail(blocked);
        var layout = ClassroomLayout.of(MonumentalKind.NEUTRON_SANS_1TO1);
        if (!place(layout)) return 0;
        return PlannedPlacement.finish(() -> {
            int cz = layout.centerZ();
            loadExhibit(level.getBlockEntity(at(0, 1, cz - 4)), false);
            var c = at(0, 1, cz - 4);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.demo_sans_1to1", c.getX(), c.getY(), c.getZ()), false);
            return 1;
        });
    }

    private int buildUcnBottle() {
        var blocked = checkClearance(-5, 5, 0, 9, 2, 12);
        if (blocked != null) return fail(blocked);
        var layout = ClassroomLayout.of(MonumentalKind.UCN_BOTTLE_1TO1);
        if (!place(layout)) return 0;
        return PlannedPlacement.finish(() -> {
            int cz = layout.centerZ();
            loadExhibit(level.getBlockEntity(at(0, 1, cz - 4)), false);
            var c = at(0, 1, cz - 4);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.demo_ucn_1to1", c.getX(), c.getY(), c.getZ()), false);
            return 1;
        });
    }

    private int buildMuonG2Ring() {
        var blocked = checkClearance(-6, 6, 0, 9, 2, 13);
        if (blocked != null) return fail(blocked);
        var layout = ClassroomLayout.of(MonumentalKind.MUON_G2_RING_1TO1);
        if (!place(layout)) return 0;
        return PlannedPlacement.finish(() -> {
            int cz = layout.centerZ();
            loadExhibit(level.getBlockEntity(at(0, 1, cz - 4)), false);
            var c = at(0, 1, cz - 4);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.demo_g2_1to1", c.getX(), c.getY(), c.getZ()), false);
            return 1;
        });
    }

    static int alphaGTower(CommandSourceStack src) throws CommandSyntaxException {
        return new MonumentalDemoBuilder(src).buildAlphaGTower();
    }

    static int ligoKilonova(CommandSourceStack src) throws CommandSyntaxException {
        return new MonumentalDemoBuilder(src).buildLigoKilonova();
    }

    static int solarCoreLab(CommandSourceStack src) throws CommandSyntaxException {
        return new MonumentalDemoBuilder(src).buildSolarCoreLab();
    }

    private int buildAlphaGTower() {
        var blocked = checkClearance(-5, 5, 0, 9, 2, 12);
        if (blocked != null) return fail(blocked);
        var layout = ClassroomLayout.exhibit(MonumentalKind.ALPHA_G_TOWER_1TO1);
        if (!place(layout)) return 0;
        return PlannedPlacement.finish(() -> {
            int cz = layout.centerZ();
            loadExhibit(level.getBlockEntity(at(0, 1, cz - 4)), false);
            var c = at(0, 1, cz - 4);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.demo_alpha_g_1to1", c.getX(), c.getY(), c.getZ()), false);
            return 1;
        });
    }

    private int buildLigoKilonova() {
        var blocked = checkClearance(-6, 6, 0, 7, 2, 13);
        if (blocked != null) return fail(blocked);
        var layout = ClassroomLayout.of(MonumentalKind.LIGO_KILONOVA_1TO1);
        if (!place(layout)) return 0;
        return PlannedPlacement.finish(() -> {
            int cz = layout.centerZ();
            loadExhibit(level.getBlockEntity(at(0, 1, cz - 4)), false);
            var c = at(0, 1, cz - 4);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.demo_ligo_1to1", c.getX(), c.getY(), c.getZ()), false);
            return 1;
        });
    }

    private int buildSolarCoreLab() {
        var blocked = checkClearance(-5, 5, 0, 9, 2, 12);
        if (blocked != null) return fail(blocked);
        var layout = ClassroomLayout.of(MonumentalKind.SOLAR_CORE_1TO1);
        if (!place(layout)) return 0;
        return PlannedPlacement.finish(() -> {
            int cz = layout.centerZ();
            loadExhibit(level.getBlockEntity(at(0, 1, cz - 4)), false);
            var c = at(0, 1, cz - 4);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.demo_solar_1to1", c.getX(), c.getY(), c.getZ()), false);
            return 1;
        });
    }

    static int medicalCyclotron(CommandSourceStack src) throws CommandSyntaxException {
        return new MonumentalDemoBuilder(src).buildMedicalCyclotron();
    }

    static int msrChemistryLoop(CommandSourceStack src) throws CommandSyntaxException {
        return new MonumentalDemoBuilder(src).buildMsrChemistryLoop();
    }

    static int divertorTestbed(CommandSourceStack src) throws CommandSyntaxException {
        return new MonumentalDemoBuilder(src).buildDivertorTestbed();
    }

    private int buildMedicalCyclotron() {
        var blocked = checkClearance(-5, 5, 0, 8, 2, 12);
        if (blocked != null) return fail(blocked);
        var layout = ClassroomLayout.of(MonumentalKind.MEDICAL_CYCLOTRON_1TO1);
        if (!place(layout)) return 0;
        return PlannedPlacement.finish(() -> {
            int cz = layout.centerZ();
            if (level.getBlockEntity(at(0, 1, cz - 4)) instanceof MedicalCyclotronBlockEntity cyc) {
                cyc.configure(IsotopeTarget.F18_FDG, true, true, true, 80);
                cyc.inventory().setStackInSlot(0, new ItemStack(EngFrontierContent.RAD_DOSIMETER_WATCH.get()));
            }
            var c = at(0, 1, cz - 4);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.demo_medical_cyclotron_1to1", c.getX(), c.getY(), c.getZ()), false);
            return 1;
        });
    }

    private int buildMsrChemistryLoop() {
        var blocked = checkClearance(-5, 5, 0, 8, 2, 12);
        if (blocked != null) return fail(blocked);
        var layout = ClassroomLayout.of(MonumentalKind.MSR_CHEMISTRY_LOOP_1TO1);
        if (!place(layout)) return 0;
        return PlannedPlacement.finish(() -> {
            int cz = layout.centerZ();
            loadExhibit(level.getBlockEntity(at(0, 1, cz - 4)), false);
            var c = at(0, 1, cz - 4);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.demo_msr_chemistry_1to1", c.getX(), c.getY(), c.getZ()), false);
            return 1;
        });
    }

    private int buildDivertorTestbed() {
        var blocked = checkClearance(-5, 5, 0, 8, 2, 12);
        if (blocked != null) return fail(blocked);
        var layout = ClassroomLayout.of(MonumentalKind.DIVERTOR_TESTBED_1TO1);
        if (!place(layout)) return 0;
        return PlannedPlacement.finish(() -> {
            int cz = layout.centerZ();
            loadExhibit(level.getBlockEntity(at(0, 1, cz - 4)), false);
            var c = at(0, 1, cz - 4);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.demo_divertor_1to1", c.getX(), c.getY(), c.getZ()), false);
            return 1;
        });
    }

    static int legendGe76(CommandSourceStack src) throws CommandSyntaxException {
        return new MonumentalDemoBuilder(src).buildLegendGe76();
    }

    static int nepThrusterBay(CommandSourceStack src) throws CommandSyntaxException {
        return new MonumentalDemoBuilder(src).buildNepThrusterBay();
    }

    static int spiMitigator(CommandSourceStack src) throws CommandSyntaxException {
        return new MonumentalDemoBuilder(src).buildSpiMitigator();
    }

    private int buildLegendGe76() {
        var blocked = checkClearance(-5, 5, 0, 8, 2, 12);
        if (blocked != null) return fail(blocked);
        var layout = ClassroomLayout.of(MonumentalKind.LEGEND_GE76_1TO1);
        if (!place(layout)) return 0;
        return PlannedPlacement.finish(() -> {
            int cz = layout.centerZ();
            loadExhibit(level.getBlockEntity(at(0, 1, cz - 4)), false);
            var c = at(0, 1, cz - 4);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.demo_legend_ge76_1to1", c.getX(), c.getY(), c.getZ()), false);
            return 1;
        });
    }

    private int buildNepThrusterBay() {
        var blocked = checkClearance(-5, 5, 0, 8, 2, 12);
        if (blocked != null) return fail(blocked);
        var layout = ClassroomLayout.of(MonumentalKind.NEP_THRUSTER_BAY_1TO1);
        if (!place(layout)) return 0;
        return PlannedPlacement.finish(() -> {
            int cz = layout.centerZ();
            loadExhibit(level.getBlockEntity(at(0, 1, cz - 4)), false);
            var c = at(0, 1, cz - 4);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.demo_nep_thruster_1to1", c.getX(), c.getY(), c.getZ()), false);
            return 1;
        });
    }

    private int buildSpiMitigator() {
        var blocked = checkClearance(-5, 5, 0, 8, 2, 12);
        if (blocked != null) return fail(blocked);
        var layout = ClassroomLayout.of(MonumentalKind.SPI_MITIGATOR_1TO1);
        if (!place(layout)) return 0;
        return PlannedPlacement.finish(() -> {
            int cz = layout.centerZ();
            loadExhibit(level.getBlockEntity(at(0, 1, cz - 4)), false);
            var c = at(0, 1, cz - 4);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.demo_spi_mitigator_1to1", c.getX(), c.getY(), c.getZ()), false);
            return 1;
        });
    }

    static int mri3TSuite(CommandSourceStack src) throws CommandSyntaxException {
        return new MonumentalDemoBuilder(src).buildMri3TSuite();
    }

    static int radiobiologyLab(CommandSourceStack src) throws CommandSyntaxException {
        return new MonumentalDemoBuilder(src).buildRadiobiologyLab();
    }

    static int th229NuclearClock(CommandSourceStack src) throws CommandSyntaxException {
        return new MonumentalDemoBuilder(src).buildTh229NuclearClock();
    }

    private int buildMri3TSuite() {
        var blocked = checkClearance(-5, 5, 0, 8, 2, 12);
        if (blocked != null) return fail(blocked);
        var layout = ClassroomLayout.of(MonumentalKind.MRI_3T_SUITE_1TO1);
        if (!place(layout)) return 0;
        return PlannedPlacement.finish(() -> {
            int cz = layout.centerZ();
            if (level.getBlockEntity(at(0, 1, cz - 4)) instanceof NuclearMriBlockEntity mriBe) {
                mriBe.configure(PulseSequence.T1_WEIGHTED, 3.0, true, true, true);
                mriBe.inventory().setStackInSlot(0, new ItemStack(QuantumBioContent.GAUSS_MAGNETOMETER_WAND.get()));
            }
            var c = at(0, 1, cz - 4);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.demo_mri_3t_1to1", c.getX(), c.getY(), c.getZ()), false);
            return 1;
        });
    }

    private int buildRadiobiologyLab() {
        var blocked = checkClearance(-5, 5, 0, 8, 2, 12);
        if (blocked != null) return fail(blocked);
        var layout = ClassroomLayout.exhibit(MonumentalKind.RADIOBIOLOGY_LAB_1TO1);
        if (!place(layout)) return 0;
        return PlannedPlacement.finish(() -> {
            int cz = layout.centerZ();
            loadExhibit(level.getBlockEntity(at(0, 1, cz - 4)), false);
            var c = at(0, 1, cz - 4);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.demo_radiobiology_1to1", c.getX(), c.getY(), c.getZ()), false);
            return 1;
        });
    }

    private int buildTh229NuclearClock() {
        var blocked = checkClearance(-5, 5, 0, 8, 2, 12);
        if (blocked != null) return fail(blocked);
        var layout = ClassroomLayout.exhibit(MonumentalKind.TH229_NUCLEAR_CLOCK_1TO1);
        if (!place(layout)) return 0;
        return PlannedPlacement.finish(() -> {
            int cz = layout.centerZ();
            loadExhibit(level.getBlockEntity(at(0, 1, cz - 4)), false);
            var c = at(0, 1, cz - 4);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.demo_th229_clock_1to1", c.getX(), c.getY(), c.getZ()), false);
            return 1;
        });
    }

    static int heavyWaterTower(CommandSourceStack src) throws CommandSyntaxException {
        return new MonumentalDemoBuilder(src).buildHeavyWaterTower();
    }

    static int aneutronicFrc(CommandSourceStack src) throws CommandSyntaxException {
        return new MonumentalDemoBuilder(src).buildAneutronicFrc();
    }

    static int nuclearDesalination(CommandSourceStack src) throws CommandSyntaxException {
        return new MonumentalDemoBuilder(src).buildNuclearDesalination();
    }

    private int buildHeavyWaterTower() {
        var blocked = checkClearance(-5, 5, 0, 9, 2, 12);
        if (blocked != null) return fail(blocked);
        var layout = ClassroomLayout.of(MonumentalKind.HEAVY_WATER_TOWER_1TO1);
        if (!place(layout)) return 0;
        return PlannedPlacement.finish(() -> {
            int cz = layout.centerZ();
            loadExhibit(level.getBlockEntity(at(0, 1, cz - 4)), false);
            var c = at(0, 1, cz - 4);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.demo_heavy_water_1to1", c.getX(), c.getY(), c.getZ()), false);
            return 1;
        });
    }

    private int buildAneutronicFrc() {
        var blocked = checkClearance(-5, 5, 0, 9, 2, 12);
        if (blocked != null) return fail(blocked);
        var layout = ClassroomLayout.of(MonumentalKind.ANEUTRONIC_FRC_1TO1);
        if (!place(layout)) return 0;
        return PlannedPlacement.finish(() -> {
            int cz = layout.centerZ();
            loadExhibit(level.getBlockEntity(at(0, 1, cz - 4)), false);
            var c = at(0, 1, cz - 4);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.demo_aneutronic_frc_1to1", c.getX(), c.getY(), c.getZ()), false);
            return 1;
        });
    }

    private int buildNuclearDesalination() {
        var blocked = checkClearance(-5, 5, 0, 9, 2, 12);
        if (blocked != null) return fail(blocked);
        var layout = ClassroomLayout.of(MonumentalKind.NUCLEAR_DESALINATION_1TO1);
        if (!place(layout)) return 0;
        return PlannedPlacement.finish(() -> {
            int cz = layout.centerZ();
            loadExhibit(level.getBlockEntity(at(0, 1, cz - 4)), false);
            var c = at(0, 1, cz - 4);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.demo_nuclear_desal_1to1", c.getX(), c.getY(), c.getZ()), false);
            return 1;
        });
    }

    void initNtrAt(int cx, int cz) {
        loadExhibit(level.getBlockEntity(at(cx, 1, cz - 4)), false);
    }

    void initAdsAt(int cx, int cz) {
        loadExhibit(level.getBlockEntity(at(cx, 1, cz - 4)), false);
    }

    private int fail(BlockPos blocked) {
        source.sendFailure(Component.translatable("command.nucleolab.blocked",
                blocked.getX(), blocked.getY(), blocked.getZ()));
        return 0;
    }

    private BlockPos checkClearance(int minX, int maxX, int minY, int maxY, int minZ, int maxZ) {
        // ScaleSites has already checked the actual physical envelopes together,
        // including the walkways, before starting any campus or individual hall.
        if (physical != null) return null;
        int x0 = Integer.MAX_VALUE, y0 = Integer.MAX_VALUE, z0 = Integer.MAX_VALUE;
        int x1 = Integer.MIN_VALUE, y1 = Integer.MIN_VALUE, z1 = Integer.MIN_VALUE;
        for (int rx = minX; rx <= maxX; rx++) {
            for (int dy = minY; dy <= maxY; dy++) {
                for (int rz = minZ; rz <= maxZ; rz++) {
                    var pos = at(rx, dy, rz);
                    if (!level.isInWorldBounds(pos) || !level.isLoaded(pos)) return pos;
                    if (!level.getBlockState(pos).isAir()) return pos;
                    x0 = Math.min(x0, pos.getX()); y0 = Math.min(y0, pos.getY()); z0 = Math.min(z0, pos.getZ());
                    x1 = Math.max(x1, pos.getX()); y1 = Math.max(y1, pos.getY()); z1 = Math.max(z1, pos.getZ());
                }
            }
        }
        var box = new AABB(x0, y0, z0, x1 + 1, y1 + 1, z1 + 1);
        for (var entity : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != player)) {
            return entity.blockPosition();
        }
        return null;
    }

    /** Configure actual wing instruments with the same working points as their compact demonstrations. */
    static void loadExhibit(net.minecraft.world.level.block.entity.BlockEntity instrument, boolean full) {
        if (instrument instanceof AdsTransmutationBlockEntity ads) {
            ads.configure(5.0, 0.97, false);
            ads.inventory().setStackInSlot(0, new ItemStack(MINOR_ACTINIDE_TARGET.get(), 4));
        }
        if (instrument instanceof BubbleChamberBlockEntity bc) {
            bc.configure(BubbleEventKind.PAIR_PRODUCTION_EE, 27, true, 2.5);
            bc.inventory().setStackInSlot(0, new ItemStack(LIQUID_HYDROGEN_TANK.get()));
        }
        if (instrument instanceof SolarNeutrinoBlockEntity sn) {
            sn.configure(ObservatoryMode.SUPER_KAMIOKANDE_H2O, RingChannel.MUON_SHARP_RING, true, 180);
            sn.inventory().setStackInSlot(0, new ItemStack(NobelContent.HEAVY_WATER_D2O_DRUM.get()));
            sn.inventory().setStackInSlot(1, new ItemStack(NobelContent.HEAVY_WATER_D2O_DRUM.get()));
        }
        if (instrument instanceof MossbauerTowerBlockEntity mt) {
            mt.configure(true, 19, 0.62, false);
            mt.inventory().setStackInSlot(0, new ItemStack(NobelContent.CO57_MOSSBAUER_FOIL.get()));
        }
        if (instrument instanceof PenningTrapBlockEntity pt) {
            pt.configure(TrappedIon.LI11_HALO, 7.0, true, true, 0);
            pt.inventory().setStackInSlot(0, SampleContent.sample("li11"));
        }
        if (instrument instanceof WuParityBlockEntity wu) {
            wu.configure(10, 1);
            wu.inventory().setStackInSlot(0, SampleContent.sample("co60"));
            wu.inventory().setStackInSlot(1, new ItemStack(QuantumContent.CMN_CRYO_CRYSTAL.get()));
        }
        if (instrument instanceof IndustrialIrradiatorBlockEntity ir) {
            ir.configure(ProductBatch.MEDICAL_SYRINGE_STERILE, true, true, 2.5);
            ir.inventory().setStackInSlot(0, full ? new ItemStack(net.minecraft.world.item.Items.GLASS_BOTTLE) : SampleContent.sample("co60"));
        }
        if (instrument instanceof SpaceRtgBayBlockEntity bay) {
            bay.configure(RtgIsotope.PU238_SPACE, ConverterType.THERMOELECTRIC_SEEBECK, true, 45);
            bay.inventory().setStackInSlot(0, new ItemStack(AppliedContent.GPHS_PU238_MODULE.get()));
        }
        if (instrument instanceof MuographyScannerBlockEntity mu) {
            mu.configure(ScanTarget.KHUFU_PYRAMID_VOID, true, 30);
            mu.inventory().setStackInSlot(0, new ItemStack(Blocks.SANDSTONE));
        }
        if (instrument instanceof TritiumFuelPlantBlockEntity tp) {
            tp.configure(80, true, 24, true);
            tp.inventory().setStackInSlot(0, new ItemStack(CentennialContent.LI6_BREEDER_PEBBLE.get(), 4));
        }
        if (instrument instanceof OkloNaturalReactorBlockEntity oklo) {
            oklo.configure(17, true, true);
            oklo.inventory().setStackInSlot(0, new ItemStack(HistoryContent.GABON_URANINITE_CORE.get()));
        }
        if (instrument instanceof ChicagoPileBlockEntity cp1) {
            cp1.configure(true, 300, false);
            cp1.inventory().setStackInSlot(0, new ItemStack(HistoryContent.CP1_GRAPHITE_BRICK.asItem()));
        }
        if (instrument instanceof AmsSpectrometerBlockEntity ams) {
            ams.configure(AmsIsotope.PU244_KILONOVA, true, 5, true, true);
            ams.inventory().setStackInSlot(0, new ItemStack(HistoryContent.GABON_URANINITE_CORE.get()));
        }
        if (instrument instanceof NeutronOpticsBlockEntity sans) {
            if(full) sans.inventory().setStackInSlot(1,new ItemStack(net.minecraft.world.item.Items.AMETHYST_SHARD));
            sans.configure(SampleTarget.SUPERCONDUCTOR_SPIN, 20, true, true);
            sans.inventory().setStackInSlot(0, new ItemStack(PrecisionContent.NI58_SUPERMIRROR_WAFER.get()));
        }
        if (instrument instanceof UltracoldNeutronBlockEntity ucn) {
            ucn.configure(MeasurementMethod.MAGNETIC_BOTTLE_UCNTAU, 150, true, true);
            ucn.inventory().setStackInSlot(0, new ItemStack(Blocks.BLUE_ICE));
        }
        if (instrument instanceof MuonG2RingBlockEntity g2) {
            g2.configure(3094, true, true);
            g2.inventory().setStackInSlot(0, new ItemStack(PrecisionContent.MUON_STORAGE_MAGNET.asItem()));
        }
        if (instrument instanceof AntimatterTrapBlockEntity anti) {
            anti.configure(ExperimentMode.ALPHA_G_GRAVITY_DROP, true, true, true);
            anti.inventory().setStackInSlot(0, new ItemStack(CosmosContent.ANTIMATTER_CONTAINMENT_FLASK.get()));
        }
        if (instrument instanceof GwKilonovaBlockEntity gw) {
            gw.configure(CosmicEvent.GW170817_KILONOVA, true, true, true);
            gw.inventory().setStackInSlot(0, new ItemStack(CosmosContent.RPROCESS_KILONOVA_INGOT.get()));
        }
        if (instrument instanceof SolarCoreBlockEntity sol) {
            sol.configure(16, true, true);
            sol.inventory().setStackInSlot(0, new ItemStack(Blocks.GLOWSTONE));
        }
        if (instrument instanceof MsrChemistryBlockEntity msr) {
            msr.configure(true, RedoxMode.BALANCED_BE, true, true);
            msr.inventory().setStackInSlot(0, new ItemStack(EngFrontierContent.FLIBE_ENRICHED_SALT.get(), full?1:4));
        }
        if (instrument instanceof DivertorPlasmaBlockEntity div) {
            div.configure(ImpurityGas.NEON_NE, true, true, true);
            div.inventory().setStackInSlot(0, new ItemStack(EngFrontierContent.TUNGSTEN_MONOBLOCK_TILE.asItem(), full?1:4));
        }
        if (instrument instanceof DoubleBetaBlockEntity bb) {
            bb.configure(true, true, true, true);
            bb.inventory().setStackInSlot(0, new ItemStack(Grand20Content.ENRICHED_GE76_BOULE.get(), full?1:2));
        }
        if (instrument instanceof NepThrusterBlockEntity nep) {
            nep.configure(ThrusterType.GRIDDED_ION_XE, 900, true, true);
            nep.inventory().setStackInSlot(0, new ItemStack(Blocks.BLUE_ICE, 4));
        }
        if (instrument instanceof DisruptionSpiBlockEntity spi) {
            spi.configure(InjectionMethod.SHATTERED_PELLET_SPI, true, true, true);
            spi.inventory().setStackInSlot(0, new ItemStack(Blocks.BLUE_ICE, 4));
        }
        if (instrument instanceof RadiobiologyLabBlockEntity bioBe) {
            if(full) bioBe.inventory().setStackInSlot(0,new ItemStack(net.minecraft.world.item.Items.GLASS_BOTTLE));
            bioBe.configure(RadiationBeam.CARBON12_ION, true, true, true);
        }
        if (instrument instanceof ThoriumClockBlockEntity clkBe) {
            clkBe.configure(ClockReference.THORIUM229_NUCLEAR, true, true, true, true);
            clkBe.inventory().setStackInSlot(0, new ItemStack(QuantumBioContent.TH229_CAF2_CRYSTAL.get(), full?1:2));
        }
        if (instrument instanceof HeavyWaterTowerBlockEntity d2oBe) {
            d2oBe.configure(IsotopeRoute.GIRDLER_SULFIDE, true, true, true, true);
            d2oBe.inventory().setStackInSlot(0, new ItemStack(Civ22Content.DEUTERATED_WATER_AMPOULE.get(), 2));
        }
        if (instrument instanceof AneutronicFrcBlockEntity frcBe) {
            frcBe.configure(AneutronicFuel.D_HE3_FRC, true, true, true);
        }
        if (instrument instanceof NuclearCogenerationBlockEntity chpBe) {
            chpBe.configure(CogenMode.DISTRICT_HEAT_AND_DESAL, true, true, true);
            chpBe.inventory().setStackInSlot(0, new ItemStack(Civ22Content.TRITIUM_WATER_TESTER.get()));
        }
        if (instrument instanceof NuclearRocketBlockEntity ntr) {
            ntr.configure(PropellantGas.LIQUID_HYDROGEN, 2700, true);
            ntr.inventory().setStackInSlot(0, new ItemStack(CARBIDE_NTR_FUEL_ROD.get(), 2));
            ntr.inventory().setStackInSlot(1, new ItemStack(LIQUID_HYDROGEN_TANK.get(), 4));
        }
    }
}
