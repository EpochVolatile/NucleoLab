package com.nucleolab.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.accelerator.*;
import com.nucleolab.detector.DetectorContent;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.metrology.CalibrationCertificateComponent;
import com.nucleolab.metrology.CalibrationCertificateItem;
import com.nucleolab.metrology.MetrologyContent;
import com.nucleolab.physics.accelerator.IsotopeProductionSimulator.TargetRecipe;
import com.nucleolab.physics.accelerator.RadiotherapySimulator.BeamModality;
import com.nucleolab.radiation.RadiationContent;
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

import static com.nucleolab.accelerator.AcceleratorContent.*;

/**
 * Walkable 27x18x7 Realistic Accelerator, Isotope Production & Nuclear Medicine Center (/nucleolab accelerator_isotope_center):
 *  - Left Wing: Tandem + 2 K Nb SRF LINAC Injector + Isochronous Cyclotron & FODO Synchrotron Ring + Heavy Beam Dump.
 *  - Center Wing: Dual-Route Reactor Rabbit & High-Flux Target Station + Lead-Glass HEPA Hot Cell + 6.0.0 Well Calibrator QC.
 *  - Right Wing: Rotating Proton/Carbon-12 Bragg-Peak Gantry + BNCT Epithermal Therapy Clinic!
 * Grants ZERO free discoveries on placement.
 */
public final class AcceleratorCenterBuilder {
    private final CommandSourceStack source;
    private final ServerPlayer player;
    private final ServerLevel level;
    private final Direction forward;
    private final Direction right;
    private final BlockPos origin;
    private final Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();

    private AcceleratorCenterBuilder(CommandSourceStack source) throws CommandSyntaxException {
        this.source = source;
        this.player = source.getPlayerOrException();
        this.level = player.serverLevel();
        this.forward = player.getDirection();
        this.right = forward.getClockWise();
        this.origin = player.blockPosition();
    }

    static int build(CommandSourceStack source) throws CommandSyntaxException {
        return new AcceleratorCenterBuilder(source).buildCenter();
    }

    private BlockPos at(int rx, int dy, int rz) {
        return origin.relative(right, rx).above(dy).relative(forward, rz);
    }

    private void put(int rx, int dy, int rz, BlockState state) {
        blocks.put(at(rx, dy, rz), state);
    }

    private int buildCenter() {
        var blocked = checkClearance(-13, 13, 0, 6, 1, 18);
        if (blocked != null) {
            source.sendFailure(Component.translatable("command.nucleolab.blocked",
                    blocked.getX(), blocked.getY(), blocked.getZ()));
            return 0;
        }

        var concrete = RadiationContent.CONCRETE.get().defaultBlockState();
        var trim = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
        var lamp = Blocks.SEA_LANTERN.defaultBlockState();

        for (int rx = -13; rx <= 13; rx++) {
            for (int rz = 1; rz <= 18; rz++) {
                boolean border = Math.abs(rx) == 13 || rz == 1 || rz == 18;
                boolean light = !border && (rx == -8 || rx == 0 || rx == 8) && (rz == 4 || rz == 10 || rz == 15);
                put(rx, 0, rz, border ? trim : light ? lamp : concrete);
            }
        }

        // Wing 1: Accelerator Engineering Hall
        put(-9, 1, 7, TANDEM_LINAC_INJECTOR.get().defaultBlockState());
        put(-9, 1, 12, RING_ACCELERATOR_CONSOLE.get().defaultBlockState());
        put(-11, 1, 12, BEAM_DUMP_SHIELD.get().defaultBlockState());
        put(-6, 1, 9, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
        put(-9, 1, 4, signState());

        // Wing 2: Dual-Route Isotope Production & Lead-Glass HEPA Hot Cell
        put(-2, 1, 9, ISOTOPE_TARGET_STATION.get().defaultBlockState());
        put(2, 1, 9, HOT_CELL_WORKSTATION.get().defaultBlockState());
        put(0, 1, 13, MetrologyContent.CLINICAL_CALIBRATOR_BENCH.get().defaultBlockState());
        put(0, 1, 6, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
        put(0, 1, 4, signState());

        // Wing 3: Hadron Therapy Bragg-Peak Gantry & BNCT Clinic
        put(9, 1, 9, RADIOTHERAPY_GANTRY.get().defaultBlockState());
        put(6, 1, 9, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
        put(9, 1, 4, signState());

        CampusDesign.decorate(CampusDesign.Site.ACCELERATOR, blocks, origin, forward);
        if(!PlannedPlacement.place(source,level,blocks))return 0;
        return PlannedPlacement.finish(() -> {

            if (level.getBlockEntity(at(-9, 1, 7)) instanceof TandemLinacBlockEntity lin) {
                lin.configureTandem(10, 4, true);
                lin.inventory().setStackInSlot(0, new ItemStack(CARBON_STRIPPER_FOIL.get()));
                lin.inventory().setStackInSlot(1, new ItemStack(DetectorContent.INERT_GAS_CYLINDER.get()));
            }
            if (level.getBlockEntity(at(-9, 1, 12)) instanceof RingAcceleratorBlockEntity ring) {
                ring.configureIsochronous(120, true, true);
                ring.inventory().setStackInSlot(0, new ItemStack(FODO_QUADRUPOLE_MAGNET.get(), 4));
            }
            fillBarrel(at(-6, 1, 9),
                    new ItemStack(GuideContent.NOTEBOOK.get()),
                    new ItemStack(CARBON_STRIPPER_FOIL.get(), 4),
                    new ItemStack(NIOBIUM_SRF_CAVITY.get(), 4),
                    new ItemStack(FODO_QUADRUPOLE_MAGNET.get(), 4),
                    new ItemStack(BEAM_DUMP_SHIELD.asItem(), 2));

            if (level.getBlockEntity(at(-2, 1, 9)) instanceof IsotopeTargetBlockEntity tgt) {
                tgt.configure(TargetRecipe.F18_O18, 18, 50, true);
                tgt.inventory().setStackInSlot(0, new ItemStack(IRRADIATED_TARGET_CAPSULE.get(), 8));
                tgt.inventory().setStackInSlot(1, new ItemStack(Items.WATER_BUCKET));
            }
            if (level.getBlockEntity(at(2, 1, 9)) instanceof HotCellBlockEntity hc) {
                hc.configure(true, true, true);
                hc.inventory().setStackInSlot(1, new ItemStack(HEPA_FILTER_CARTRIDGE.get()));
                hc.inventory().setStackInSlot(2, CalibrationCertificateItem.of(new CalibrationCertificateComponent(
                        "activity", "well_4pi_gamma", "radiopharm_qc", 1.0, 2.0, level.getGameTime())));
            }
            fillBarrel(at(0, 1, 6),
                    new ItemStack(IRRADIATED_TARGET_CAPSULE.get(), 16),
                    new ItemStack(HEPA_FILTER_CARTRIDGE.get(), 4),
                    new ItemStack(Items.WATER_BUCKET));

            if (level.getBlockEntity(at(9, 1, 9)) instanceof RadiotherapyBlockEntity rad) {
                rad.configureBragg(BeamModality.PROTON_BRAGG, 15, 147, false);
                rad.inventory().setStackInSlot(0, new ItemStack(RadiationContent.BORAX.asItem(), 8));
            }
            fillBarrel(at(6, 1, 9), new ItemStack(RadiationContent.BORAX.asItem(), 16));

            writeSign(at(-9, 1, 4), "ACCELERATOR HALL", "Tandem·SRF·Ring", "大型加速器工程厅", "串列·超导直线·同步环");
            writeSign(at(0, 1, 4), "ISOTOPE & HOTCELL", "Rabbit·Target·QC", "同位素与铅屏蔽热室", "双路线打靶·HEPA分离");
            writeSign(at(9, 1, 4), "HADRON CLINIC", "Bragg Peak·BNCT", "质子重离子与BNCT厅", "布拉格峰零出射剂量");

            var center = at(0, 1, 9);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.accelerator_isotope_center",
                    center.getX(), center.getY(), center.getZ()), false);
            return 1;
        });
    }

    private BlockPos checkClearance(int minX, int maxX, int minY, int maxY, int minZ, int maxZ) {
        for (int rx = minX; rx <= maxX; rx++) {
            for (int dy = minY; dy <= maxY; dy++) {
                for (int rz = minZ; rz <= maxZ; rz++) {
                    var pos = at(rx, dy, rz);
                    if (!level.isLoaded(pos) || !level.getBlockState(pos).isAir()) return pos;
                    if (!level.getEntitiesOfClass(LivingEntity.class, new AABB(pos)).isEmpty()) return pos;
                }
            }
        }
        return null;
    }

    private BlockState signState() {
        return Blocks.OAK_SIGN.defaultBlockState().setValue(StandingSignBlock.ROTATION,
                RotationSegment.convertToSegment(forward.getOpposite()));
    }

    private void writeSign(BlockPos pos, String l0, String l1, String l2, String l3) {
        if (level.getBlockEntity(pos) instanceof SignBlockEntity sign) {
            sign.setText(new SignText().setColor(DyeColor.WHITE).setHasGlowingText(true)
                    .setMessage(0, Component.literal(l0)).setMessage(1, Component.literal(l1))
                    .setMessage(2, Component.literal(l2)).setMessage(3, Component.literal(l3)), true);
            sign.setChanged();
        }
    }

    private void fillBarrel(BlockPos pos, ItemStack... stacks) {
        if (level.getBlockEntity(pos) instanceof BarrelBlockEntity barrel) {
            for (int i = 0; i < stacks.length && i < barrel.getContainerSize(); i++) barrel.setItem(i, stacks[i]);
            barrel.setChanged();
        }
    }
}
