package com.nucleolab.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.detector.CrystalFurnaceControllerBlock;
import com.nucleolab.detector.CrystalFurnaceControllerBlockEntity;
import com.nucleolab.detector.DetectorContent;
import com.nucleolab.detector.DetectorProbeComponent;
import com.nucleolab.detector.DetectorProbeItem;
import com.nucleolab.detector.GloveboxAssemblyBenchBlockEntity;
import com.nucleolab.detector.HandheldGammaSpectrometerItem;
import com.nucleolab.detector.LscVialItem;
import com.nucleolab.detector.McaSpectrometerBlock;
import com.nucleolab.detector.McaSpectrometerBlockEntity;
import com.nucleolab.detector.OpticalPolishingBenchBlockEntity;
import com.nucleolab.detector.PolymerizationBenchBlockEntity;
import com.nucleolab.detector.ScintillatorCrystalComponent;
import com.nucleolab.detector.ScintillatorIngotItem;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.physics.detector.DetectorArchetype;
import com.nucleolab.physics.detector.PhotodetectorType;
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
 * Places a walkable 1:1 Scintillation Detector Cleanroom & Low-Background MCA Spectroscopy Lab
 * (/nucleolab demo detector_lab) with full obstruction check and ZERO free notebook progress:
 *  - Left Bay: 3x5x3 Bridgman Furnace (NaI/CsI) + 3x5x3 Czochralski Furnace (LYSO/BGO with Puller Head)
 *  - Center Line: Polymerization/LSC Bench -> Optical Polishing Bench -> Inert Glovebox Assembly Bench
 *  - Right Bay: 3x3x3 Low-Background Lead Castle MCA + Comparison Supply Barrel (good + faulty probes & sources)
 */
public final class DetectorDemoBuilder {
    private final CommandSourceStack source;
    private final ServerPlayer player;
    private final ServerLevel level;
    private final Direction forward;
    private final Direction right;
    private final BlockPos origin;
    private final Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();

    private DetectorDemoBuilder(CommandSourceStack source) throws CommandSyntaxException {
        this.source = source;
        this.player = source.getPlayerOrException();
        this.level = player.serverLevel();
        this.forward = player.getDirection();
        this.right = forward.getClockWise();
        this.origin = player.blockPosition();
    }

    static int detectorLab(CommandSourceStack source) throws CommandSyntaxException {
        return new DetectorDemoBuilder(source).buildCleanroom();
    }

    private BlockPos at(int rx, int dy, int rz) {
        return origin.relative(right, rx).relative(forward, rz).above(dy);
    }

    private void put(int rx, int dy, int rz, BlockState state) {
        blocks.put(at(rx, dy, rz), state);
    }

    private int buildCleanroom() {
        // Illuminated cleanroom platform: rx in [-8..8], rz in [2..11], dy in [0..6]
        for (int rx = -8; rx <= 8; rx++) {
            for (int rz = 2; rz <= 11; rz++) {
                boolean rim = rx == -8 || rx == 8 || rz == 2 || rz == 11;
                boolean lightTile = (rx == -5 || rx == 0 || rx == 5) && (rz == 4 || rz == 9);
                Block floor = lightTile ? Blocks.SEA_LANTERN
                        : rim ? Blocks.POLISHED_ANDESITE : Blocks.SMOOTH_QUARTZ;
                put(rx, 0, rz, floor.defaultBlockState());
            }
        }

        // Station 1A: 3x5x3 Bridgman Furnace at center (-6, 1, 8), controller facing player (-6, 1, 7)
        planFurnace(-6, 8, false);
        put(-6, 0, 7, PowerContent.BUFFER.get().defaultBlockState());

        // Station 1B: 3x5x3 Czochralski Puller Furnace at center (-2, 1, 8), controller facing player (-2, 1, 7)
        planFurnace(-2, 8, true);
        put(-2, 0, 7, PowerContent.BUFFER.get().defaultBlockState());

        // Station 2: Cleanroom Bench Line (z = 8)
        put(1, 1, 8, POLYMERIZATION_BENCH.get().defaultBlockState());
        put(2, 1, 8, OPTICAL_POLISHING_BENCH.get().defaultBlockState());
        put(3, 1, 8, GLOVEBOX_ASSEMBLY_BENCH.get().defaultBlockState());

        // Station 3: 3x3x3 Low-Background Lead Castle MCA at center (6, 1, 8), controller at (6, 1, 7)
        planLeadCastle(6, 8);

        // Supply & Comparison Probe Barrel + Bilingual Glowing Signs
        put(4, 1, 6, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
        put(-6, 1, 4, signState());
        put(-2, 1, 4, signState());
        put(2, 1, 4, signState());
        put(6, 1, 4, signState());

        new DetectorFittings(blocks,origin,forward).course();
        // Strict obstruction check before placing a single block!
        BlockPos blocked = checkClearance(-8, 8, 0, 6, 2, 11);
        if (blocked != null) {
            source.sendFailure(Component.translatable("command.nucleolab.blocked",
                    blocked.getX(), blocked.getY(), blocked.getZ()));
            return 0;
        }

        if(!PlannedPlacement.place(source,level,blocks))return 0;
        return PlannedPlacement.finish(() -> {

            // Charge energy buffers and preload demonstration machines
            chargeBuffer(at(-6, 0, 7));
            chargeBuffer(at(-2, 0, 7));

            if (level.getBlockEntity(at(-6, 1, 7)) instanceof CrystalFurnaceControllerBlockEntity bf) {
                bf.inspect();
                for (int i = 0; i < 6; i++) bf.energy().receiveEnergy(4_000, false);
                bf.configure(DetectorArchetype.NAI_TL, 16, 20, 1000, 680, 0, true);
                bf.inventory().setStackInSlot(0, PURIFIED_HALIDE_SALT.toStack());
                bf.inventory().setStackInSlot(1, THALLIUM_DOPANT.toStack());
                bf.inventory().setStackInSlot(2, INERT_GAS_CYLINDER.toStack());
            }
            if (level.getBlockEntity(at(-2, 1, 7)) instanceof CrystalFurnaceControllerBlockEntity cz) {
                cz.inspect();
                for (int i = 0; i < 6; i++) cz.energy().receiveEnergy(4_000, false);
                cz.configure(DetectorArchetype.LYSO_CE, 30, 14, 1500, 2015, 18, true);
                cz.inventory().setStackInSlot(0, RARE_EARTH_OXIDE.toStack());
                cz.inventory().setStackInSlot(1, CERIUM_DOPANT.toStack());
                cz.inventory().setStackInSlot(2, INERT_GAS_CYLINDER.toStack());
            }
            if (level.getBlockEntity(at(1, 1, 8)) instanceof PolymerizationBenchBlockEntity poly) {
                poly.configure(false, 82, true);
                poly.inventory().setStackInSlot(0, PURIFIED_STYRENE.toStack());
                poly.inventory().setStackInSlot(1, ORGANIC_FLUOR_POWDER.toStack());
                poly.inventory().setStackInSlot(2, INERT_GAS_CYLINDER.toStack());
            }
            if (level.getBlockEntity(at(2, 1, 8)) instanceof OpticalPolishingBenchBlockEntity opt) {
                var rawNai = new ScintillatorCrystalComponent(DetectorArchetype.NAI_TL.id, 0.98, 1.0, 1000.0,
                        false, false, true, false, false, false, 0.0, level.getGameTime());
                opt.inventory().setStackInSlot(0, ScintillatorIngotItem.of(rawNai));
                opt.inventory().setStackInSlot(1, BARIUM_SULFATE_COATING.toStack());
            }
            if (level.getBlockEntity(at(3, 1, 8)) instanceof GloveboxAssemblyBenchBlockEntity glove) {
                var polNai = new ScintillatorCrystalComponent(DetectorArchetype.NAI_TL.id, 0.98, 1.0, 1000.0,
                        false, false, true, true, true, false, 0.0, level.getGameTime());
                glove.inventory().setStackInSlot(0, ScintillatorIngotItem.of(polNai));
                glove.inventory().setStackInSlot(1, PMT_TUBE.toStack());
                glove.inventory().setStackInSlot(2, OPTICAL_SILICONE_GREASE.toStack());
                glove.inventory().setStackInSlot(3, HERMETIC_WINDOW_SEAL.toStack());
                glove.inventory().setStackInSlot(4, LIGHT_TIGHT_HOUSING.toStack());
            }
            if (level.getBlockEntity(at(6, 1, 7)) instanceof McaSpectrometerBlockEntity mca) {
                mca.inspect();
                // Preload uncalibrated NaI(Tl)+PMT + Cs-137 so player walks up and immediately tries 2-point calibration!
                mca.inventory().setStackInSlot(0, DetectorProbeItem.of(DetectorProbeComponent.ideal(
                        DetectorArchetype.NAI_TL, PhotodetectorType.PMT_BIALKALI, false)));
                mca.inventory().setStackInSlot(1, SampleContent.sample("cs137"));
                mca.inventory().setStackInSlot(2, SPECTRUM_DATA_CARD.toStack());
            }

            // Fill comparison supply barrel with standard sources, probes, faulty diagnostic probes & Handheld RIID
            if (level.getBlockEntity(at(4, 1, 6)) instanceof BarrelBlockEntity barrel) {
                ItemStack[] items = {
                        GuideContent.NOTEBOOK.toStack(),
                        SampleContent.sample("cs137"),
                        SampleContent.sample("co60"),
                        SampleContent.sample("k40"),
                        SampleContent.sample("na22"),
                        SampleContent.sample("u235"),
                        SampleContent.sample("h3"),
                        SampleContent.sample("c14"),
                        SPECTRUM_DATA_CARD.toStack(),
                        SPECTRUM_DATA_CARD.toStack(),
                        DetectorProbeItem.of(DetectorProbeComponent.ideal(
                                DetectorArchetype.PLASTIC_SCINTILLATOR, PhotodetectorType.PMT_BIALKALI, true)),
                        LscVialItem.of(ScintillatorCrystalComponent.ideal(DetectorArchetype.LIQUID_SCINTILLATOR)),
                        DetectorProbeItem.of(DetectorProbeComponent.ideal(
                                DetectorArchetype.CSI_TL, PhotodetectorType.SIPM_ARRAY, true)),
                        DetectorProbeItem.of(DetectorProbeComponent.ideal(
                                DetectorArchetype.BGO, PhotodetectorType.PMT_BIALKALI, true)),
                        DetectorProbeItem.of(DetectorProbeComponent.ideal(
                                DetectorArchetype.LYSO_CE, PhotodetectorType.SIPM_ARRAY, true)),
                        // Diagnostic faulty probe #1: NaI(Tl) missing optical silicone grease (air-gap TIR!)
                        DetectorProbeItem.of(DetectorProbeComponent.assemble(
                                ScintillatorCrystalComponent.ideal(DetectorArchetype.NAI_TL),
                                PhotodetectorType.PMT_BIALKALI, false, true, true)),
                        // Diagnostic faulty probe #2: NaI(Tl) missing light-tight housing!
                        DetectorProbeItem.of(DetectorProbeComponent.assemble(
                                ScintillatorCrystalComponent.ideal(DetectorArchetype.NAI_TL),
                                PhotodetectorType.PMT_BIALKALI, true, true, false)),
                        HandheldGammaSpectrometerItem.withProbe(DetectorProbeComponent.ideal(
                                DetectorArchetype.CSI_TL, PhotodetectorType.SIPM_ARRAY, true))
                };
                for (int i = 0; i < items.length; i++) barrel.setItem(i, items[i]);
            }

            writeSign(at(-6, 1, 4), "01 Bridgman", "NaI(Tl) / CsI(Tl)", "16 K/cm · 1000ppm", "Ar/N2 Protected");
            writeSign(at(-2, 1, 4), "02 Czochralski", "LYSO(Ce) / BGO", "2015 C · Puller", "Lu-176 Self-BG");
            writeSign(at(2, 1, 4), "03 Cleanroom", "Poly -> Polish", "-> Glovebox Seal", "Grease + Dark Box");
            writeSign(at(6, 1, 4), "04 Lead MCA", "3x3x3 Low-BG", "Cal: Cs137 + Co60", "Check Barrel!");

            var mcaPos = at(6, 1, 7);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.detector_lab",
                    mcaPos.getX(), mcaPos.getY(), mcaPos.getZ()), true);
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
                        if (dx == 0 && dz == 0) {
                            put(cx + dx, dy, cz + dz, Blocks.AIR.defaultBlockState());
                        } else if (dx == 0 && dz == -1) {
                            put(cx + dx, dy, cz + dz, Blocks.GLASS.defaultBlockState());
                        } else {
                            put(cx + dx, dy, cz + dz, CRYSTAL_FURNACE_CASING.get().defaultBlockState());
                        }
                    } else {
                        if (dx == 0 && dz == 0 && puller) {
                            put(cx + dx, dy, cz + dz, CRYSTAL_PULLER_HEAD.get().defaultBlockState());
                        } else {
                            put(cx + dx, dy, cz + dz, CRYSTAL_FURNACE_CASING.get().defaultBlockState());
                        }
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
}
