package com.nucleolab.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.detector.CrystalFurnaceControllerBlock;
import com.nucleolab.detector.CrystalFurnaceControllerBlockEntity;
import com.nucleolab.detector.CvdReactorBlockEntity;
import com.nucleolab.detector.CvdReactorControllerBlock;
import com.nucleolab.detector.DetectorContent;
import com.nucleolab.detector.DetectorProbeComponent;
import com.nucleolab.detector.DetectorProbeItem;
import com.nucleolab.detector.GasDetectorComponent;
import com.nucleolab.detector.GasDetectorItem;
import com.nucleolab.detector.GasDetectorTestBenchBlockEntity;
import com.nucleolab.detector.GasTubeFabricatorBlockEntity;
import com.nucleolab.detector.GloveboxAssemblyBenchBlockEntity;
import com.nucleolab.detector.HandheldGammaSpectrometerItem;
import com.nucleolab.detector.HpgeCryostatBlock;
import com.nucleolab.detector.HpgeCryostatBlockEntity;
import com.nucleolab.detector.LscVialItem;
import com.nucleolab.detector.McaSpectrometerBlock;
import com.nucleolab.detector.McaSpectrometerBlockEntity;
import com.nucleolab.detector.OpticalPolishingBenchBlockEntity;
import com.nucleolab.detector.PolymerizationBenchBlockEntity;
import com.nucleolab.detector.ScintillatorCrystalComponent;
import com.nucleolab.detector.ScintillatorIngotItem;
import com.nucleolab.detector.SemiconductorDetectorComponent;
import com.nucleolab.detector.SemiconductorDetectorItem;
import com.nucleolab.detector.SemiconductorFabBenchBlockEntity;
import com.nucleolab.detector.SemiconductorTestBenchBlockEntity;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.physics.detector.DetectorArchetype;
import com.nucleolab.physics.detector.GasDetectorSimulator.GasFillType;
import com.nucleolab.physics.detector.GasDetectorSimulator.WiringScheme;
import com.nucleolab.physics.detector.PhotodetectorType;
import com.nucleolab.physics.detector.SemiconductorDetectorSimulator.EnvironmentMode;
import com.nucleolab.physics.detector.SemiconductorDetectorSimulator.ReadoutFrontend;
import com.nucleolab.power.EnergyBufferBlock;
import com.nucleolab.power.PowerContent;
import com.nucleolab.radiation.RadiationContent;
import com.nucleolab.sample.SampleContent;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.phys.AABB;

import static com.nucleolab.detector.DetectorContent.*;

/**
 * Walkable 25x20x7 Three-Generation Radiation Detector Science Exhibition Hall (/nucleolab detector_park):
 *  - Wing 1 (Left · Gas-Filled Hall): Gas Tube Fabricator + 3 live HV Plateau Benches (Ionization Chamber, P-10 Proportional, Halogen G-M)
 *  - Wing 2 (Back · Scintillation Hall): 3x5x3 Bridgman & Czochralski Furnaces, Cleanroom Line, 3x3x3 Lead Castle MCA (NaI on U-235!)
 *  - Wing 3 (Right · 77 K Semiconductor Vault): 3x3x4 LN2-Cooled HPGe Cryostat splitting U-235 (185.7) vs Ra-226 (186.2 keV) side-by-side!
 */
public final class DetectorParkBuilder {
    private final CommandSourceStack source;
    private final ServerPlayer player;
    private final ServerLevel level;
    private final Direction forward;
    private final Direction right;
    private final BlockPos origin;
    private final Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();

    private DetectorParkBuilder(CommandSourceStack source) throws CommandSyntaxException {
        this.source = source;
        this.player = source.getPlayerOrException();
        this.level = player.serverLevel();
        this.forward = player.getDirection();
        this.right = forward.getClockWise();
        this.origin = player.blockPosition();
    }

    static int build(CommandSourceStack source) throws CommandSyntaxException {
        return new DetectorParkBuilder(source).buildPark();
    }

    private BlockPos at(int rx, int dy, int rz) {
        return origin.relative(right, rx).relative(forward, rz).above(dy);
    }

    private void put(int rx, int dy, int rz, BlockState state) {
        blocks.put(at(rx, dy, rz), state);
    }

    private int buildPark() {
        // Illuminated 25x20 boulevard floor (rx in [-12..12], rz in [2..21], dy in [0..6])
        for (int rx = -12; rx <= 12; rx++) {
            for (int rz = 2; rz <= 21; rz++) {
                boolean border = rx == -12 || rx == 12 || rz == 2 || rz == 21;
                boolean walk = Math.abs(rx) <= 2 && rz >= 2 && rz <= 16;
                boolean lantern = (rx == -8 || rx == -2 || rx == 2 || rx == 8) && (rz == 4 || rz == 11 || rz == 18);
                Block floor = lantern ? Blocks.SEA_LANTERN
                        : border ? Blocks.POLISHED_DEEPSLATE
                        : walk ? Blocks.SMOOTH_QUARTZ : Blocks.POLISHED_ANDESITE;
                put(rx, 0, rz, floor.defaultBlockState());
            }
        }

        // WING 1 (Front-Left, rx = -10..-5, rz = 6..9): Gas-Filled Detector Hall
        put(-10, 1, 8, GAS_TUBE_FABRICATOR.get().defaultBlockState());
        put(-8, 1, 8, GAS_DETECTOR_TEST_BENCH.get().defaultBlockState()); // Ion Chamber
        put(-6, 1, 8, GAS_DETECTOR_TEST_BENCH.get().defaultBlockState()); // Proportional
        put(-4, 1, 8, GAS_DETECTOR_TEST_BENCH.get().defaultBlockState()); // Halogen G-M
        put(-7, 1, 6, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
        put(-8, 1, 5, signState());
        put(-4, 1, 5, signState());

        // WING 3 (Front-Right, rx = 5..10, rz = 6..9): 3x3x4 77 K LN2 HPGe Cryostat + Lead Castle NaI Comparison!
        planLeadCastle(5, 8);    // ctrl at (5, 1, 7) — NaI(Tl) on U-235 (ambiguous!)
        planHpgeCryostat(9, 8);  // ctrl at (9, 1, 7) — 77 K HPGe splitting U-235 185.7 vs Ra-226 186.2 keV!
        put(7, 1, 6, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
        put(5, 1, 5, signState());
        put(9, 1, 5, signState());

        // WING 2 (Back Gallery, rz = 16..19): Scintillation Crystal Furnaces & Cleanroom Line
        planFurnace(-8, 18, false); // Bridgman ctrl (-8, 1, 17)
        // Feed each furnace through the floor, leaving the recessed front panel accessible.
        put(-8, 0, 17, PowerContent.BUFFER.get().defaultBlockState());
        planFurnace(-4, 18, true);  // Czochralski ctrl (-4, 1, 17)
        put(-4, 0, 17, PowerContent.BUFFER.get().defaultBlockState());
        put(0, 1, 18, POLYMERIZATION_BENCH.get().defaultBlockState());
        put(2, 1, 18, OPTICAL_POLISHING_BENCH.get().defaultBlockState());
        put(4, 1, 18, GLOVEBOX_ASSEMBLY_BENCH.get().defaultBlockState());
        put(0, 1, 15, signState());

        // WING 4 (Back-Right · Semiconductor Cleanroom, CVD Reactor & SBD / Si PIN / CVD Diamond Benches)
        planCvdReactor(9, 18);
        put(9, 0, 17, PowerContent.BUFFER.get().defaultBlockState());
        put(6, 1, 18, SEMICONDUCTOR_FAB_BENCH.get().defaultBlockState());
        put(6, 1, 13, SEMICONDUCTOR_TEST_BENCH.get().defaultBlockState());  // SBD @ -60V Am-241
        put(8, 1, 13, SEMICONDUCTOR_TEST_BENCH.get().defaultBlockState());  // Si PIN @ -160V Fe-55
        put(10, 1, 13, SEMICONDUCTOR_TEST_BENCH.get().defaultBlockState()); // CVD Diamond @ -250V 450K!
        put(8, 1, 15, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
        put(6, 1, 15, signState());

        new DetectorFittings(blocks,origin,forward).foundry(false);
        BlockPos blocked = checkClearance(-12, 12, 0, 6, 2, 21);
        if (blocked != null) {
            source.sendFailure(Component.translatable("command.nucleolab.blocked",
                    blocked.getX(), blocked.getY(), blocked.getZ()));
            return 0;
        }

        CampusDesign.decorate(CampusDesign.Site.DETECTOR, blocks, origin, forward);
        if(!PlannedPlacement.place(source,level,blocks))return 0;
        return PlannedPlacement.finish(() -> {

            // Populate Wing 1 (Gas Hall)
            prepareFab8(at(-10, 1, 8));
            prepareBion8(at(-8, 1, 8));
            prepareBprop8(at(-6, 1, 8));
            prepareBgm8(at(-4, 1, 8));
            if (level.getBlockEntity(at(-7, 1, 6)) instanceof BarrelBlockEntity gasBarrel) {
                ItemStack[] gasItems = {
                        GuideContent.NOTEBOOK.toStack(),
                        RadiationContent.GEIGER.toStack(),
                        SampleContent.sample("cs137"),
                        SampleContent.sample("u238"),
                        SampleContent.sample("sr90"),
                        SPECTRUM_DATA_CARD.toStack(),
                        // Faulty comparison tubes: unguarded ion chamber, eccentric proportional, unquenched G-M!
                        GasDetectorItem.of(new GasDetectorComponent(DetectorArchetype.IONIZATION_CHAMBER.id,
                                true, 1.0, false, true, true, true, GasFillType.DRY_AIR_ARGON.id, 0, 1.0,
                                false, 0, WiringScheme.ELECTROMETER_DC.id, 0, 0)),
                        GasDetectorItem.of(new GasDetectorComponent(DetectorArchetype.PROPORTIONAL_COUNTER.id,
                                true, 0.55, false, true, true, true, GasFillType.P10_AR_CH4.id, 10.0, 1.0,
                                false, 0, WiringScheme.SCHEME_A_ANODE_POS_HV.id, 0, 0)),
                        GasDetectorItem.of(new GasDetectorComponent(DetectorArchetype.GEIGER_MULLER.id,
                                true, 0.95, false, true, true, true, GasFillType.DRY_AIR_ARGON.id, 0, 1.0,
                                false, 0, WiringScheme.SCHEME_A_ANODE_POS_HV.id, 0, 0))
                };
                for (int i = 0; i < gasItems.length; i++) gasBarrel.setItem(i, gasItems[i]);
            }

            // Populate Wing 3 (NaI MCA vs 77 K HPGe side-by-side resolution showdown!)
            prepareMca7(at(5, 1, 7));
            prepareHpge7(at(9, 1, 7));
            if (level.getBlockEntity(at(7, 1, 6)) instanceof BarrelBlockEntity specBarrel) {
                ItemStack[] specItems = {
                        SampleContent.sample("u235"),
                        SampleContent.sample("ra226"),
                        SampleContent.sample("cs137"),
                        SampleContent.sample("co60"),
                        SampleContent.sample("k40"),
                        SampleContent.sample("h3"),
                        LIQUID_NITROGEN_CANISTER.toStack(),
                        LIQUID_NITROGEN_CANISTER.toStack(),
                        SPECTRUM_DATA_CARD.toStack(),
                        DetectorProbeItem.of(DetectorProbeComponent.ideal(DetectorArchetype.PLASTIC_SCINTILLATOR, PhotodetectorType.PMT_BIALKALI, true)),
                        LscVialItem.of(ScintillatorCrystalComponent.ideal(DetectorArchetype.LIQUID_SCINTILLATOR)),
                        DetectorProbeItem.of(DetectorProbeComponent.ideal(DetectorArchetype.CSI_TL, PhotodetectorType.SIPM_ARRAY, true)),
                        DetectorProbeItem.of(DetectorProbeComponent.ideal(DetectorArchetype.BGO, PhotodetectorType.PMT_BIALKALI, true)),
                        DetectorProbeItem.of(DetectorProbeComponent.ideal(DetectorArchetype.LYSO_CE, PhotodetectorType.SIPM_ARRAY, true)),
                        HandheldGammaSpectrometerItem.withProbe(DetectorProbeComponent.ideal(DetectorArchetype.CSI_TL, PhotodetectorType.SIPM_ARRAY, true))
                };
                for (int i = 0; i < specItems.length; i++) specBarrel.setItem(i, specItems[i]);
            }

            // Populate Wing 2 (Back Scintillation Cleanroom)
            chargeBuffer(at(-8, 0, 17));
            chargeBuffer(at(-4, 0, 17));
            prepareBf17(at(-8, 1, 17));
            prepareCz17(at(-4, 1, 17));
            preparePoly18(at(0, 1, 18));
            prepareOpt18(at(2, 1, 18));
            prepareGlove18(at(4, 1, 18));

            writeSign(at(-8, 1, 5), "Gen 1: GAS", "Ion Chamber 180V", "Guard Ring 4.5fA", "Zero Dead-Time");
            writeSign(at(-4, 1, 5), "Prop & G-M", "P-10 620V (Sch B)", "Halogen GM 1050V", "See Fault Barrel!");
            writeSign(at(5, 1, 5), "Gen 2: NaI MCA", "FWHM ~ 6.7%", "U235 vs Ra226?", "UNRESOLVED!");
            writeSign(at(9, 1, 5), "Gen 3: 77K HPGe", "FWHM ~ 0.19%!", "U235: 185.7 keV", "Ra226: 186.2 keV");
            writeSign(at(0, 1, 15), "Crystal Foundry", "Bridgman / Czoch", "Poly -> Polish", "-> Glovebox Seal");

            // Populate Wing 4 (Semiconductor Cleanroom: MPCVD Reactor + Fab + SBD / PIN / CVD Diamond Benches!)
            chargeBuffer(at(9, 0, 17));
            prepareCvd17(at(9, 1, 17));
            prepareFab18(at(6, 1, 18));
            prepareBsbd13(at(6, 1, 13));
            prepareBpin13(at(8, 1, 13));
            prepareBdia13(at(10, 1, 13));
            if (level.getBlockEntity(at(8, 1, 15)) instanceof BarrelBlockEntity semiBarrel) {
                ItemStack[] semiItems = {
                        SampleContent.sample("am241"),
                        SampleContent.sample("fe55"),
                        SampleContent.sample("sr90"),
                        SPECTRUM_DATA_CARD.toStack(),
                        METHANE_HYDROGEN_GAS.toStack(4),
                        DIAMOND_SEED_SUBSTRATE.toStack(2),
                        // Faulty comparison semiconductors: contaminated SBD, 95nm thick-Au SBD, unpassivated PIN, pCVD Diamond!
                        SemiconductorDetectorItem.of(new SemiconductorDetectorComponent(
                                DetectorArchetype.SBD_SILICON.id, false, 30, 2, true, false, 0, true, true, true, false, 0, 0, 0, 0)),
                        SemiconductorDetectorItem.of(new SemiconductorDetectorComponent(
                                DetectorArchetype.SBD_SILICON.id, true, 95, 2, true, false, 0, true, true, true, false, 0, 0, 0, 0)),
                        SemiconductorDetectorItem.of(new SemiconductorDetectorComponent(
                                DetectorArchetype.SI_PIN.id, true, 0, 12, false, false, 0, true, true, true, false, 0, 0, 0, 0)),
                        SemiconductorDetectorItem.of(new SemiconductorDetectorComponent(
                                DetectorArchetype.CVD_DIAMOND.id, true, 40, 1e9, true, false, 0.45, true, true, true, false, 0, 0, 0, 0))
                };
                for (int i = 0; i < semiItems.length; i++) semiBarrel.setItem(i, semiItems[i]);
            }
            writeSign(at(6, 1, 15), "Gen 3: SEMICOND", "SBD -60V Am-241", "PIN -160V Fe-55", "CVD Dia 450K OK!");

            var hpgePos = at(9, 1, 7);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.detector_park",
                    hpgePos.getX(), hpgePos.getY(), hpgePos.getZ()), true);
            return 1;
        });
    }

    private void planFurnace(int cx, int cz, boolean puller) {
        Direction front = forward.getOpposite();
        for (int dy = 1; dy <= 5; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dy == 1 && dx == 0 && dz == -1) {
                        put(cx + dx, dy, cz + dz, CRYSTAL_FURNACE_CONTROLLER.get().defaultBlockState()
                                .setValue(CrystalFurnaceControllerBlock.FACING, front));
                    } else if (dy == 1) {
                        put(cx + dx, dy, cz + dz, CRYSTAL_FURNACE_CASING.get().defaultBlockState());
                    } else if (dy <= 4) {
                        if (dx == 0 && dz == 0) put(cx + dx, dy, cz + dz, Blocks.AIR.defaultBlockState());
                        else if (dx == 0 && dz == -1) put(cx + dx, dy, cz + dz, Blocks.GLASS.defaultBlockState());
                        else put(cx + dx, dy, cz + dz, CRYSTAL_FURNACE_CASING.get().defaultBlockState());
                    } else {
                        put(cx + dx, dy, cz + dz, (dx == 0 && dz == 0 && puller
                                ? CRYSTAL_PULLER_HEAD : CRYSTAL_FURNACE_CASING).get().defaultBlockState());
                    }
                }
            }
        }
    }

    private void planLeadCastle(int cx, int cz) {
        Direction front = forward.getOpposite();
        for (int dy = 1; dy <= 3; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dy == 1 && dx == 0 && dz == -1) {
                        put(cx + dx, dy, cz + dz, MCA_SPECTROMETER.get().defaultBlockState()
                                .setValue(McaSpectrometerBlock.FACING, front));
                    } else if (dy == 2 && dx == 0 && dz == 0) {
                        put(cx + dx, dy, cz + dz, Blocks.AIR.defaultBlockState());
                    } else if (dy == 2 && dx == 0 && dz == -1) {
                        put(cx + dx, dy, cz + dz, RadiationContent.LEAD_GLASS.get().defaultBlockState());
                    } else {
                        put(cx + dx, dy, cz + dz, DetectorContent.MCA_LEAD_CASTLE.get().defaultBlockState());
                    }
                }
            }
        }
    }

    private void planHpgeCryostat(int cx, int cz) {
        Direction front = forward.getOpposite();
        for (int dy = 1; dy <= 4; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dy == 1 && dx == 0 && dz == -1) {
                        put(cx + dx, dy, cz + dz, HPGE_CRYOSTAT.get().defaultBlockState()
                                .setValue(HpgeCryostatBlock.FACING, front));
                    } else if (dx == 0 && dz == 0 && dy == 1) {
                        put(cx + dx, dy, cz + dz, LN2_DEWAR_TANK.get().defaultBlockState());
                    } else if (dx == 0 && dz == 0 && dy == 2) {
                        put(cx + dx, dy, cz + dz, HPGE_DETECTOR_HEAD.get().defaultBlockState());
                    } else if (dx == 0 && dz == 0 && dy == 3) {
                        put(cx + dx, dy, cz + dz, Blocks.AIR.defaultBlockState());
                    } else if ((dy == 2 || dy == 3) && dx == 0 && dz == -1) {
                        put(cx + dx, dy, cz + dz, RadiationContent.LEAD_GLASS.get().defaultBlockState());
                    } else {
                        put(cx + dx, dy, cz + dz, MCA_LEAD_CASTLE.get().defaultBlockState());
                    }
                }
            }
        }
    }

    private void planCvdReactor(int cx, int cz) {
        Direction front = forward.getOpposite();
        for (int dy = 1; dy <= 3; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dy == 1 && dx == 0 && dz == -1) {
                        put(cx + dx, dy, cz + dz, CVD_REACTOR_CONTROLLER.get().defaultBlockState()
                                .setValue(CvdReactorControllerBlock.FACING, front));
                    } else if (dy == 2 && dx == 0 && dz == 0) {
                        put(cx + dx, dy, cz + dz, Blocks.AIR.defaultBlockState());
                    } else if (dy == 2 && dx == 0 && dz == -1) {
                        put(cx + dx, dy, cz + dz, Blocks.GLASS.defaultBlockState());
                    } else {
                        put(cx + dx, dy, cz + dz, CVD_CHAMBER_CASING.get().defaultBlockState());
                    }
                }
            }
        }
    }

    private BlockPos checkClearance(int minX, int maxX, int minY, int maxY, int minZ, int maxZ) {
        int bx0 = Integer.MAX_VALUE, by0 = Integer.MAX_VALUE, bz0 = Integer.MAX_VALUE;
        int bx1 = Integer.MIN_VALUE, by1 = Integer.MIN_VALUE, bz1 = Integer.MIN_VALUE;
        for (int rx = minX; rx <= maxX; rx++) {
            for (int dy = minY; dy <= maxY; dy++) {
                for (int rz = minZ; rz <= maxZ; rz++) {
                    BlockPos p = at(rx, dy, rz);
                    bx0 = Math.min(bx0, p.getX()); by0 = Math.min(by0, p.getY()); bz0 = Math.min(bz0, p.getZ());
                    bx1 = Math.max(bx1, p.getX()); by1 = Math.max(by1, p.getY()); bz1 = Math.max(bz1, p.getZ());
                    if (!level.isLoaded(p) || !level.isInWorldBounds(p) || !level.getBlockState(p).isAir()) {
                        return p;
                    }
                }
            }
        }
        var box = new AABB(bx0, by0, bz0, bx1 + 1, by1 + 1, bz1 + 1);
        var blocker = level.getEntitiesOfClass(LivingEntity.class, box, e -> e != player);
        return blocker.isEmpty() ? null : blocker.get(0).blockPosition();
    }

    private void chargeBuffer(BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof EnergyBufferBlock.Entity eb) {
            for (int i = 0; i < 60; i++) eb.storage().receiveEnergy(512, false);
        }
    }

    private BlockState signState() {
        int rot = RotationSegment.convertToSegment(forward.getOpposite());
        return Blocks.OAK_SIGN.defaultBlockState().setValue(StandingSignBlock.ROTATION, rot);
    }

    private void writeSign(BlockPos pos, String l0, String l1, String l2, String l3) {
        if (level.getBlockEntity(pos) instanceof SignBlockEntity sign) {
            SignText text = new SignText()
                    .setColor(DyeColor.WHITE).setHasGlowingText(true)
                    .setMessage(0, Component.literal(l0))
                    .setMessage(1, Component.literal(l1))
                    .setMessage(2, Component.literal(l2))
                    .setMessage(3, Component.literal(l3));
            sign.setText(text, true);
            sign.setChanged();
        }
    }

    static void exhibit(CommandSourceStack source,Map<BlockPos,BlockState> plan,
                        java.util.List<Runnable> actions) throws CommandSyntaxException {
        var builder=new DetectorParkBuilder(source);
        builder.layout();
        plan.putAll(builder.blocks);
        actions.add(builder::populate);
    }

    private void layout() {
        put(-22, 1, 32, GAS_TUBE_FABRICATOR.get().defaultBlockState());
        put(-27, 1, 25, GAS_DETECTOR_TEST_BENCH.get().defaultBlockState());
        put(-22, 1, 23, GAS_DETECTOR_TEST_BENCH.get().defaultBlockState());
        put(-17, 1, 25, GAS_DETECTOR_TEST_BENCH.get().defaultBlockState());
        planLeadCastle(0,31);
        planHpgeCryostat(26,31);
        planFurnace(-5,31,false);
        put(-5,0,30,PowerContent.BUFFER.get().defaultBlockState());
        planFurnace(5,31,true);
        put(5,0,30,PowerContent.BUFFER.get().defaultBlockState());
        put(-6, 1, 25, POLYMERIZATION_BENCH.get().defaultBlockState());
        put(-3, 1, 23, OPTICAL_POLISHING_BENCH.get().defaultBlockState());
        put(3, 1, 23, GLOVEBOX_ASSEMBLY_BENCH.get().defaultBlockState());
        planCvdReactor(17,31);
        put(17,0,30,PowerContent.BUFFER.get().defaultBlockState());
        put(22, 1, 32, SEMICONDUCTOR_FAB_BENCH.get().defaultBlockState());
        put(17, 1, 25, SEMICONDUCTOR_TEST_BENCH.get().defaultBlockState());
        put(22, 1, 23, SEMICONDUCTOR_TEST_BENCH.get().defaultBlockState());
        put(27, 1, 25, SEMICONDUCTOR_TEST_BENCH.get().defaultBlockState());
        for(int x:new int[]{-27,-22,-17,17,22,27}){
            var pos=at(x,1,Math.abs(x)==22?23:25);
            blocks.put(pos,blocks.get(pos).setValue(com.nucleolab.machine.LabFixtures.FRONT,forward.getOpposite()));
        }
        planLeadCastle(-26,32);
        planLeadCastle(5,25);
        planLeadCastle(22,29);
        int assay=0;
        for(var pos:java.util.List.of(at(0,1,30),at(-26,1,31),at(5,1,24),at(22,1,28)))
            blocks.put(pos,blocks.get(pos).setValue(com.nucleolab.machine.LabFixtures.ASSAY,++assay));
    }

    private void populate() {
        prepareFab8(at(-22, 1, 32));
        if(level.getBlockEntity(at(-22,1,32)) instanceof GasTubeFabricatorBlockEntity tube){
            tube.inventory().setStackInSlot(4,P10_GAS_CYLINDER.toStack());
            tube.configure(DetectorArchetype.PROPORTIONAL_COUNTER,true,100,true,true,10);
        }
        prepareBion8(at(-27, 1, 25));
        prepareBprop8(at(-22, 1, 23));
        prepareBgm8(at(-17, 1, 25));
        prepareMca7(at(0, 1, 30));
        prepareHpge7(at(26, 1, 30));
        prepareBf17(at(-5, 1, 30));
        chargeBuffer(at(-5,0,30));
        prepareCz17(at(5, 1, 30));
        chargeBuffer(at(5,0,30));
        preparePoly18(at(-6, 1, 25));
        prepareOpt18(at(-3, 1, 23));
        prepareGlove18(at(3, 1, 23));
        prepareCvd17(at(17, 1, 30));
        chargeBuffer(at(17,0,30));
        prepareFab18(at(22, 1, 32));
        prepareBsbd13(at(17, 1, 25));
        prepareBpin13(at(22, 1, 23));
        prepareBdia13(at(27, 1, 25));
        // Independent MCA heads. Sealed vials need no PMT calibration.
        for(int x:new int[]{-26,5,22}){
            int z=x<0?31:x==5?24:28;
            if(level.getBlockEntity(at(x,1,z)) instanceof McaSpectrometerBlockEntity mca){
                mca.inspect();
                if(x==5)mca.inventory().setStackInSlot(0,LSC_VIAL.toStack());
                mca.inventory().setStackInSlot(1,SampleContent.sample(x<0?"u238":x==5?"h3":"am241"));
                mca.inventory().setStackInSlot(2,SPECTRUM_DATA_CARD.toStack());
            }
        }
    }

    private void prepareFab8(BlockPos p) {
        if(level.getBlockEntity(p) instanceof GasTubeFabricatorBlockEntity fab) {
            fab.configure(DetectorArchetype.IONIZATION_CHAMBER, true, 100, true, true, 10);
            fab.inventory().setStackInSlot(0, GRAPHITE_CATHODE_SHELL.toStack());
            fab.inventory().setStackInSlot(1, MICA_ENTRANCE_WINDOW.toStack());
            fab.inventory().setStackInSlot(2, CERAMIC_FEEDTHROUGH.toStack());
            fab.inventory().setStackInSlot(3, GUARD_RING_ASSEMBLY.toStack());
            fab.inventory().setStackInSlot(4, INERT_GAS_CYLINDER.toStack());
        }
    }

    private void prepareBion8(BlockPos p) {
        if(level.getBlockEntity(p) instanceof GasDetectorTestBenchBlockEntity bIon) {
            bIon.inventory().setStackInSlot(0, GasDetectorItem.of(GasDetectorComponent.ideal(DetectorArchetype.IONIZATION_CHAMBER, true)));
            bIon.inventory().setStackInSlot(1, SampleContent.sample("cs137"));
            bIon.configureWiring(WiringScheme.ELECTROMETER_DC, false, true, 180, true);
        }
    }

    private void prepareBprop8(BlockPos p) {
        if(level.getBlockEntity(p) instanceof GasDetectorTestBenchBlockEntity bProp) {
            bProp.inventory().setStackInSlot(0, GasDetectorItem.of(GasDetectorComponent.ideal(DetectorArchetype.PROPORTIONAL_COUNTER, true)));
            bProp.inventory().setStackInSlot(1, SampleContent.sample("u238"));
            bProp.configureWiring(WiringScheme.SCHEME_B_CATHODE_NEG_HV, false, true, 620, false);
        }
    }

    private void prepareBgm8(BlockPos p) {
        if(level.getBlockEntity(p) instanceof GasDetectorTestBenchBlockEntity bGm) {
            bGm.inventory().setStackInSlot(0, GasDetectorItem.of(GasDetectorComponent.ideal(DetectorArchetype.GEIGER_MULLER, true)));
            bGm.inventory().setStackInSlot(1, SampleContent.sample("cs137"));
            bGm.configureWiring(WiringScheme.SCHEME_A_ANODE_POS_HV, true, true, 1050, true);
        }
    }

    private void prepareMca7(BlockPos p) {
        if(level.getBlockEntity(p) instanceof McaSpectrometerBlockEntity mca) {
            mca.inspect();
            mca.inventory().setStackInSlot(0, DetectorProbeItem.of(DetectorProbeComponent.ideal(
                    DetectorArchetype.NAI_TL, PhotodetectorType.PMT_BIALKALI, true)));
            mca.inventory().setStackInSlot(1, SampleContent.sample("u235"));
            mca.inventory().setStackInSlot(2, SPECTRUM_DATA_CARD.toStack());
        }
    }

    private void prepareHpge7(BlockPos p) {
        if(level.getBlockEntity(p) instanceof HpgeCryostatBlockEntity hpge) {
            hpge.primeCryo77K(3000, true);
            hpge.inventory().setStackInSlot(1, SampleContent.sample("u235"));
            hpge.inventory().setStackInSlot(2, SPECTRUM_DATA_CARD.toStack());
        }
    }

    private void prepareBf17(BlockPos p) {
        if(level.getBlockEntity(p) instanceof CrystalFurnaceControllerBlockEntity bf) {
            bf.inspect();
            for (int i = 0; i < 6; i++) bf.energy().receiveEnergy(4_000, false);
            bf.configure(DetectorArchetype.NAI_TL, 16, 20, 1000, 680, 0, true);
            bf.inventory().setStackInSlot(0, PURIFIED_HALIDE_SALT.toStack());
            bf.inventory().setStackInSlot(1, THALLIUM_DOPANT.toStack());
            bf.inventory().setStackInSlot(2, INERT_GAS_CYLINDER.toStack());
        }
    }

    private void prepareCz17(BlockPos p) {
        if(level.getBlockEntity(p) instanceof CrystalFurnaceControllerBlockEntity cz) {
            cz.inspect();
            for (int i = 0; i < 6; i++) cz.energy().receiveEnergy(4_000, false);
            cz.configure(DetectorArchetype.LYSO_CE, 30, 14, 1500, 2015, 18, true);
            cz.inventory().setStackInSlot(0, RARE_EARTH_OXIDE.toStack());
            cz.inventory().setStackInSlot(1, CERIUM_DOPANT.toStack());
            cz.inventory().setStackInSlot(2, INERT_GAS_CYLINDER.toStack());
        }
    }

    private void preparePoly18(BlockPos p) {
        if(level.getBlockEntity(p) instanceof PolymerizationBenchBlockEntity poly) {
            poly.configure(false, 82, true);
            poly.inventory().setStackInSlot(0, PURIFIED_STYRENE.toStack());
            poly.inventory().setStackInSlot(1, ORGANIC_FLUOR_POWDER.toStack());
            poly.inventory().setStackInSlot(2, INERT_GAS_CYLINDER.toStack());
        }
    }

    private void prepareOpt18(BlockPos p) {
        if(level.getBlockEntity(p) instanceof OpticalPolishingBenchBlockEntity opt) {
            opt.inventory().setStackInSlot(0, ScintillatorIngotItem.of(ScintillatorCrystalComponent.ideal(DetectorArchetype.NAI_TL)));
            opt.inventory().setStackInSlot(1, BARIUM_SULFATE_COATING.toStack());
        }
    }

    private void prepareGlove18(BlockPos p) {
        if(level.getBlockEntity(p) instanceof GloveboxAssemblyBenchBlockEntity glove) {
            glove.inventory().setStackInSlot(0, ScintillatorIngotItem.of(ScintillatorCrystalComponent.ideal(DetectorArchetype.NAI_TL)));
            glove.inventory().setStackInSlot(1, PMT_TUBE.toStack());
            glove.inventory().setStackInSlot(2, OPTICAL_SILICONE_GREASE.toStack());
            glove.inventory().setStackInSlot(3, HERMETIC_WINDOW_SEAL.toStack());
            glove.inventory().setStackInSlot(4, LIGHT_TIGHT_HOUSING.toStack());
        }
    }

    private void prepareCvd17(BlockPos p) {
        if(level.getBlockEntity(p) instanceof CvdReactorBlockEntity cvd) {
            cvd.inspect();
            for (int i = 0; i < 6; i++) cvd.energy().receiveEnergy(4_000, false);
            cvd.configure(2, 860);
            cvd.inventory().setStackInSlot(0, METHANE_HYDROGEN_GAS.toStack(4));
            cvd.inventory().setStackInSlot(1, DIAMOND_SEED_SUBSTRATE.toStack(2));
        }
    }

    private void prepareFab18(BlockPos p) {
        if(level.getBlockEntity(p) instanceof SemiconductorFabBenchBlockEntity fab) {
            fab.configure(true, 30, true, true);
            fab.inventory().setStackInSlot(0, N_TYPE_SILICON_WAFER.toStack());
            fab.inventory().setStackInSlot(1, GOLD_EVAPORATION_TARGET.toStack());
            fab.inventory().setStackInSlot(2, SIO2_PASSIVATION_FILM.toStack());
            fab.inventory().setStackInSlot(3, GUARD_RING_ASSEMBLY.toStack());
            fab.inventory().setStackInSlot(4, CERAMIC_FEEDTHROUGH.toStack());
        }
    }

    private void prepareBsbd13(BlockPos p) {
        if(level.getBlockEntity(p) instanceof SemiconductorTestBenchBlockEntity bSbd) {
            bSbd.inventory().setStackInSlot(0, SemiconductorDetectorItem.of(
                    SemiconductorDetectorComponent.ideal(DetectorArchetype.SBD_SILICON, false)));
            bSbd.inventory().setStackInSlot(1, SampleContent.sample("am241"));
            bSbd.inventory().setStackInSlot(2, SPECTRUM_DATA_CARD.toStack());
            bSbd.configure(60, ReadoutFrontend.CHARGE_SENSITIVE_PREAMP, true, true, EnvironmentMode.ROOM_295K);
        }
    }

    private void prepareBpin13(BlockPos p) {
        if(level.getBlockEntity(p) instanceof SemiconductorTestBenchBlockEntity bPin) {
            bPin.inventory().setStackInSlot(0, SemiconductorDetectorItem.of(
                    SemiconductorDetectorComponent.ideal(DetectorArchetype.SI_PIN, false)));
            bPin.inventory().setStackInSlot(1, SampleContent.sample("fe55"));
            bPin.inventory().setStackInSlot(2, SPECTRUM_DATA_CARD.toStack());
            bPin.configure(160, ReadoutFrontend.CHARGE_SENSITIVE_PREAMP, true, true, EnvironmentMode.ROOM_295K);
        }
    }

    private void prepareBdia13(BlockPos p) {
        if(level.getBlockEntity(p) instanceof SemiconductorTestBenchBlockEntity bDia) {
            bDia.inventory().setStackInSlot(0, SemiconductorDetectorItem.of(
                    SemiconductorDetectorComponent.ideal(DetectorArchetype.CVD_DIAMOND, false)));
            bDia.inventory().setStackInSlot(1, SampleContent.sample("am241"));
            bDia.inventory().setStackInSlot(2, SPECTRUM_DATA_CARD.toStack());
            bDia.configure(250, ReadoutFrontend.CHARGE_SENSITIVE_PREAMP, true, true, EnvironmentMode.HIGH_TEMP_450K);
        }
    }
}
