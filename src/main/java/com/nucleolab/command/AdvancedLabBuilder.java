package com.nucleolab.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.advanced.BeamProfiler2DBlockEntity;
import com.nucleolab.advanced.DosimetryReaderBlockEntity;
import com.nucleolab.advanced.MetrologyBenchBlockEntity;
import com.nucleolab.advanced.ModernSpectrometerBlockEntity;
import com.nucleolab.advanced.OptoelectronicsFabBlockEntity;
import com.nucleolab.advanced.PassiveDosimeterBadgeItem;
import com.nucleolab.advanced.ZoneRefiningBlockEntity;
import com.nucleolab.detector.DetectorContent;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.ic.IcContent;
import com.nucleolab.particle.ParticleContent;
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
import net.minecraft.world.item.Items;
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

import static com.nucleolab.advanced.AdvancedContent.*;

/**
 * Walkable 23x18x6 Modern Spectroscopy, Passive Dosimetry & Semiconductor Metrology Pavilion (/nucleolab advanced_lab):
 *  - Left Wing: 12N Ge Zone Refining Furnace, Crucible-Free FZ Silicon Furnace, Vacuum PMT/SiPM Opto Fab, C-V/4-Pt/He-Leak QA.
 *  - Center Wing: Three live Modern Spectrometers side-by-side (Room-Temp Frisch CZT 1.45%, LaBr3(Ce) La-138, -30 C SDD XRF).
 *  - Right Wing: Wearable TLD/OSL Glow-Curve Reader & Annealing Oven + Lead-Shielded Exposure Patrol Source +
 *    2D Triple-GEM/MWPC Beam Profiler linked directly to a live Cyclotron!
 * Grants ZERO free discoveries on build.
 */
public final class AdvancedLabBuilder {
    private final CommandSourceStack source;
    private final ServerPlayer player;
    private final ServerLevel level;
    private final Direction forward;
    private final Direction right;
    private final BlockPos origin;
    private final Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();

    private AdvancedLabBuilder(CommandSourceStack source) throws CommandSyntaxException {
        this.source = source;
        this.player = source.getPlayerOrException();
        this.level = player.serverLevel();
        this.forward = player.getDirection();
        this.right = forward.getClockWise();
        this.origin = player.blockPosition();
    }

    static int build(CommandSourceStack source) throws CommandSyntaxException {
        return new AdvancedLabBuilder(source).buildLab();
    }

    private BlockPos at(int rx, int dy, int rz) {
        return origin.relative(right, rx).above(dy).relative(forward, rz);
    }

    private void put(int rx, int dy, int rz, BlockState state) {
        blocks.put(at(rx, dy, rz), state);
    }

    private int buildLab() {
        var blocked = checkClearance(-11, 11, 0, 5, 1, 18);
        if (blocked != null) {
            source.sendFailure(Component.translatable("command.nucleolab.blocked",
                    blocked.getX(), blocked.getY(), blocked.getZ()));
            return 0;
        }

        var concrete = RadiationContent.CONCRETE.get().defaultBlockState();
        var trim = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
        var lamp = Blocks.SEA_LANTERN.defaultBlockState();

        for (int rx = -11; rx <= 11; rx++) {
            for (int rz = 1; rz <= 18; rz++) {
                boolean border = Math.abs(rx) == 11 || rz == 1 || rz == 18;
                boolean light = !border && (rx == -6 || rx == 0 || rx == 6) && (rz == 4 || rz == 10 || rz == 15);
                put(rx, 0, rz, border ? trim : light ? lamp : concrete);
            }
        }

        // Left Wing: Upstream Purification, Optoelectronics & Precision QA Metrology
        put(-8, 1, 6, ZONE_REFINING_FURNACE.get().defaultBlockState());
        put(-8, 1, 9, ZONE_REFINING_FURNACE.get().defaultBlockState());
        put(-8, 1, 12, OPTOELECTRONICS_FAB_BENCH.get().defaultBlockState());
        put(-8, 1, 15, METROLOGY_BENCH.get().defaultBlockState());
        put(-5, 1, 10, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
        put(-8, 1, 4, signState());

        // Center Wing: Modern Spectrometers Side-by-Side (CZT, LaBr3(Ce), SDD XRF)
        put(-2, 1, 9, MODERN_SPECTROMETER_BENCH.get().defaultBlockState());
        put(0, 1, 9, MODERN_SPECTROMETER_BENCH.get().defaultBlockState());
        put(2, 1, 9, MODERN_SPECTROMETER_BENCH.get().defaultBlockState());
        put(0, 1, 6, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
        put(0, 1, 4, signState());

        // Right Wing: Wearable TLD/OSL Dosimetry Reader + Exposure Zone + 2D Triple-GEM/MWPC Cyclotron Beamline
        put(7, 1, 7, DOSIMETRY_READER_OVEN.get().defaultBlockState());
        put(9, 1, 7, RadiationContent.LEAD_GLASS.get().defaultBlockState());
        put(10, 1, 7, RadiationContent.GAMMA.get().defaultBlockState());
        put(7, 1, 12, BEAM_PROFILER_2D.get().defaultBlockState());
        put(9, 1, 12, ParticleContent.CYCLOTRON.get().defaultBlockState());
        put(7, 1, 15, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
        put(7, 1, 4, signState());

        new DetectorFittings(blocks,origin,forward).cleanroom();
        CampusDesign.decorate(CampusDesign.Site.CLEANROOM, blocks, origin, forward);
        if(!PlannedPlacement.place(source,level,blocks))return 0;
        return PlannedPlacement.finish(() -> {

            // Populate Left Wing (zero free discoveries!)
            prepareZge6(at(-8, 1, 6));
            prepareZfz9(at(-8, 1, 9));
            prepareOpto12(at(-8, 1, 12));
            prepareQa15(at(-8, 1, 15));

            // Populate Center Wing (CZT, LaBr3(Ce), SDD XRF)
            prepareMczt9(at(-2, 1, 9));
            prepareMlabr9(at(0, 1, 9), false);
            prepareMsdd9(at(2, 1, 9), false);

            // Populate Right Wing (TLD/OSL Reader + 2D Triple-GEM Linked to Cyclotron)
            if (level.getBlockEntity(at(7, 1, 7)) instanceof DosimetryReaderBlockEntity dos) {
                var wornTld = TLD_BADGE.toStack();
                PassiveDosimeterBadgeItem.expose(wornTld, 85.0);
                dos.inventory().setStackInSlot(0, wornTld);
                dos.inventory().setStackInSlot(1, DetectorContent.SPECTRUM_DATA_CARD.toStack(4));
                dos.setAnnealTempC(350);
            }
            prepareBeam12(at(7, 1, 12), false);

            // Supply Barrels & Glowing Signs
            fillBarrel(at(-5, 1, 10), RAW_GE_6N_INGOT.toStack(4), POLYSILICON_ROD.toStack(4),
                    DYNODE_CHAIN_ASSEMBLY.toStack(4), SPAD_MICROCELL_WAFER.toStack(4),
                    DetectorContent.N_TYPE_SILICON_WAFER.toStack(4), DetectorContent.HPGE_DETECTOR_HEAD.toStack());
            fillBarrel(at(0, 1, 6), CZT_DETECTOR_PROBE.toStack(), LABR3_DETECTOR_PROBE.toStack(), SDD_XRF_PROBE.toStack(),
                    Items.IRON_INGOT.getDefaultInstance(), Items.COPPER_INGOT.getDefaultInstance(),
                    Items.GOLD_INGOT.getDefaultInstance(), RadiationContent.LEAD.toStack(),
                    SampleContent.sample("cs137"), SampleContent.sample("fe55"), GuideContent.NOTEBOOK.toStack());
            fillBarrel(at(7, 1, 15), TLD_BADGE.toStack(), OSL_BADGE.toStack(), MWPC_WIRE_PLANE.toStack(),
                    GEM_TRIPLE_FOIL.toStack(), IcContent.IC_SIGNAL_CABLE.toStack());

            writeSign(at(-8, 1, 4), "UPSTREAM & QA", "12N Ge · FZ · C-V", "上游提纯与精密表征", "区熔·浮区·PMT·检漏");
            writeSign(at(0, 1, 4), "MODERN SPECS", "CZT · LaBr3 · SDD", "现代常温高分辨谱仪", "Frisch·La138·XRF");
            writeSign(at(7, 1, 4), "TLD/OSL & 2D GEM", "Glow · 70um Beam", "个人剂量与二维束斑", "辉光曲线·退火·GEM");

            BlockPos center = at(0, 1, 9);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.advanced_lab",
                    center.getX(), center.getY(), center.getZ()), false);
            return 1;
        });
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

    private void fillBarrel(BlockPos pos, ItemStack... items) {
        if (level.getBlockEntity(pos) instanceof BarrelBlockEntity barrel) {
            for (int i = 0; i < items.length && i < barrel.getContainerSize(); i++) {
                barrel.setItem(i, items[i]);
            }
            barrel.setChanged();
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
        var builder=new AdvancedLabBuilder(source);
        builder.layout();
        plan.putAll(builder.blocks);
        actions.add(builder::populate);
    }

    private void installHead(int x,int z) {
        var direction=forward.getOpposite();
        var bench=(com.nucleolab.machine.FloorInstrumentBlock)MODERN_SPECTROMETER_BENCH.get();
        put(x,1,z,bench.defaultBlockState().setValue(com.nucleolab.machine.FloorInstrumentBlock.MODE,
                com.nucleolab.machine.FloorInstrumentBlock.Mode.facing(direction)));
        for(var cell:com.nucleolab.machine.InstrumentLayout.of(bench.equipmentId()).values())
            if(!cell.offset.equals(BlockPos.ZERO))blocks.put(at(x,1,z).offset(cell.delta(direction)),
                    com.nucleolab.machine.InstrumentSection.state(cell,direction));
    }

    private void layout() {
        put(-26, 1, 25, ZONE_REFINING_FURNACE.get().defaultBlockState());
        put(-18, 1, 25, ZONE_REFINING_FURNACE.get().defaultBlockState());
        put(18, 1, 31, OPTOELECTRONICS_FAB_BENCH.get().defaultBlockState());
        put(26, 1, 31, METROLOGY_BENCH.get().defaultBlockState());
        installHead(-6,25);
        installHead(0,22);
        installHead(6,25);
        put(24,1,24,ParticleContent.CYCLOTRON.get().defaultBlockState());
        put(20, 1, 24, BEAM_PROFILER_2D.get().defaultBlockState());
    }

    private void populate() {
        prepareZge6(at(-26, 1, 25));
        prepareZfz9(at(-18, 1, 25));
        prepareOpto12(at(18, 1, 31));
        prepareQa15(at(26, 1, 31));
        prepareMczt9(at(-6, 1, 25));
        prepareMlabr9(at(0, 1, 22), true);
        prepareMsdd9(at(6, 1, 25), true);
        prepareBeam12(at(20, 1, 24), true);
    }

    private void prepareZge6(BlockPos p) {
        if(level.getBlockEntity(p) instanceof ZoneRefiningBlockEntity zGe) {
            zGe.inventory().setStackInSlot(0, RAW_GE_6N_INGOT.toStack(4));
            zGe.configure(0, 9, true);
        }
    }

    private void prepareZfz9(BlockPos p) {
        if(level.getBlockEntity(p) instanceof ZoneRefiningBlockEntity zFz) {
            zFz.inventory().setStackInSlot(0, POLYSILICON_ROD.toStack(4));
            zFz.configure(2, 9, true);
        }
    }

    private void prepareOpto12(BlockPos p) {
        if(level.getBlockEntity(p) instanceof OptoelectronicsFabBlockEntity opto) {
            opto.inventory().setStackInSlot(0, DYNODE_CHAIN_ASSEMBLY.toStack(4));
            opto.inventory().setStackInSlot(1, new ItemStack(Items.GLASS_BOTTLE, 4));
            opto.configurePmt(10, true, false);
        }
    }

    private void prepareQa15(BlockPos p) {
        if(level.getBlockEntity(p) instanceof MetrologyBenchBlockEntity qa) {
            qa.inventory().setStackInSlot(0, DetectorContent.HIGH_RESISTIVITY_SILICON_WAFER.toStack());
            qa.inventory().setStackInSlot(1, DetectorContent.SPECTRUM_DATA_CARD.toStack(4));
            qa.configure(0, 200, false, true);
        }
    }

    private void prepareMczt9(BlockPos p) {
        if(level.getBlockEntity(p) instanceof ModernSpectrometerBlockEntity mCzt) {
            mCzt.inventory().setStackInSlot(0, CZT_DETECTOR_PROBE.toStack());
            mCzt.inventory().setStackInSlot(1, SampleContent.sample("cs137"));
            mCzt.inventory().setStackInSlot(2, DetectorContent.SPECTRUM_DATA_CARD.toStack(4));
            mCzt.configureCzt(true, true, 800);
        }
    }

    private void prepareMlabr9(BlockPos p, boolean display) {
        if(level.getBlockEntity(p) instanceof ModernSpectrometerBlockEntity mLabr) {
            mLabr.inventory().setStackInSlot(0, LABR3_DETECTOR_PROBE.toStack());
            mLabr.inventory().setStackInSlot(2, DetectorContent.SPECTRUM_DATA_CARD.toStack(4));
            if(display)mLabr.inventory().setStackInSlot(1,SampleContent.sample("cs137"));
            mLabr.configureLaBr3(true, 0, !display);
        }
    }

    private void prepareMsdd9(BlockPos p, boolean display) {
        if(level.getBlockEntity(p) instanceof ModernSpectrometerBlockEntity mSdd) {
            mSdd.inventory().setStackInSlot(0, SDD_XRF_PROBE.toStack());
            mSdd.inventory().setStackInSlot(1, display?SampleContent.sample("cs137"):Items.COPPER_INGOT.getDefaultInstance());
            mSdd.inventory().setStackInSlot(2, DetectorContent.SPECTRUM_DATA_CARD.toStack(4));
            mSdd.configureSdd(true, true);
        }
    }

    private void prepareBeam12(BlockPos p, boolean display) {
        if(level.getBlockEntity(p) instanceof BeamProfiler2DBlockEntity beam) {
            beam.inventory().setStackInSlot(0, GEM_TRIPLE_FOIL.toStack());
            beam.inventory().setStackInSlot(1, DetectorContent.SPECTRUM_DATA_CARD.toStack(4));
            beam.bindIcSource(display?at(24,1,24):at(9, 1, 12), "cyclotron");
            beam.configure(390, true, 0.0, 0.0, true);
        }
    }
}
