package com.nucleolab.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.advanced.AdvancedContent;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.ic.IcContent;
import com.nucleolab.metrology.*;
import com.nucleolab.physics.metrology.ActivityStandardsSimulator.ClinicalNuclide;
import com.nucleolab.physics.metrology.DosimetryStandardsSimulator.IsoReferenceField;
import com.nucleolab.physics.metrology.DosimetryStandardsSimulator.PrimaryDosimetryMode;
import com.nucleolab.physics.metrology.NeutronStandardsSimulator.NeutronStandardSource;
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

import static com.nucleolab.metrology.MetrologyContent.*;

/**
 * Walkable 25x18x7 National Ionizing Radiation Metrology Institute (/nucleolab metrology_institute):
 *  - Left Wing (Dosimetry Hall): Primary FAIC/Graphite Cavity/Water Calorimeter + ISO 4037 Laser Rail + Water Slab Phantom.
 *  - Center Wing (Activity Hall): Primary 4pi-beta-gamma & TDCR Counter + Clinical 4pi-gamma Well & HPGe Eu-152/TCS Bench.
 *  - Right Wing (Neutron Hall): 1 m Manganese Sulphate Bath (Cf-252 -> Mn-56) + ISO 8529 Shadow Cone & Thermal Pile Bench.
 * Grants ZERO free discoveries on placement.
 */
public final class MetrologyInstituteBuilder {
    private final CommandSourceStack source;
    private final ServerPlayer player;
    private final ServerLevel level;
    private final Direction forward;
    private final Direction right;
    private final BlockPos origin;
    private final Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();

    private MetrologyInstituteBuilder(CommandSourceStack source) throws CommandSyntaxException {
        this.source = source;
        this.player = source.getPlayerOrException();
        this.level = player.serverLevel();
        this.forward = player.getDirection();
        this.right = forward.getClockWise();
        this.origin = player.blockPosition();
    }

    static int build(CommandSourceStack source) throws CommandSyntaxException {
        return new MetrologyInstituteBuilder(source).buildInstitute();
    }

    private BlockPos at(int rx, int dy, int rz) {
        return origin.relative(right, rx).above(dy).relative(forward, rz);
    }

    private void put(int rx, int dy, int rz, BlockState state) {
        blocks.put(at(rx, dy, rz), state);
    }

    private int buildInstitute() {
        var blocked = checkClearance(-12, 12, 0, 6, 1, 18);
        if (blocked != null) {
            source.sendFailure(Component.translatable("command.nucleolab.blocked",
                    blocked.getX(), blocked.getY(), blocked.getZ()));
            return 0;
        }

        var concrete = RadiationContent.CONCRETE.get().defaultBlockState();
        var trim = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
        var lamp = Blocks.SEA_LANTERN.defaultBlockState();
        var ironBars = Blocks.IRON_BARS.defaultBlockState();

        for (int rx = -12; rx <= 12; rx++) {
            for (int rz = 1; rz <= 18; rz++) {
                boolean border = Math.abs(rx) == 12 || rz == 1 || rz == 18;
                boolean light = !border && (rx == -7 || rx == 0 || rx == 7) && (rz == 4 || rz == 10 || rz == 15);
                put(rx, 0, rz, border ? trim : light ? lamp : concrete);
            }
        }

        // Left Wing: Dosimetry Primary Standards & ISO 4037 Water Slab Phantom Rail
        put(-8, 1, 7, DOSIMETRY_PRIMARY_STANDARD.get().defaultBlockState());
        put(-8, 1, 12, ISO_DOSIMETRY_RAIL.get().defaultBlockState());
        put(-5, 1, 9, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
        put(-8, 1, 4, signState());

        // Center Wing: Activity Primary Absolute & Clinical/HPGe TCS Hall
        put(-2, 1, 9, ABSOLUTE_ACTIVITY_BENCH.get().defaultBlockState());
        put(2, 1, 9, CLINICAL_CALIBRATOR_BENCH.get().defaultBlockState());
        put(0, 1, 6, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
        put(0, 1, 4, signState());

        // Right Wing: Neutron Primary Manganese Bath & ISO 8529 Shadow Cone / Thermal Pile Hall
        put(8, 1, 7, MANGANESE_BATH_TANK.get().defaultBlockState());
        put(8, 1, 12, NEUTRON_CALIBRATION_HALL.get().defaultBlockState());
        put(7, 1, 12, ironBars);
        put(9, 1, 12, ironBars);
        put(5, 1, 9, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
        put(8, 1, 4, signState());

        CampusDesign.decorate(CampusDesign.Site.METROLOGY, blocks, origin, forward);
        new SurveyGallery(blocks,origin,forward).compactInstitute();
        if(!PlannedPlacement.place(source, level, blocks)) return 0;
        return PlannedPlacement.finish(() -> {

            // Preload Wing 1: Dosimetry
            if (level.getBlockEntity(at(-8, 1, 7)) instanceof DosimetryStandardBlockEntity dos) {
                dos.configure(PrimaryDosimetryMode.FREE_AIR_CHAMBER, 25, 98, true, true, true, true);
                dos.inventory().setStackInSlot(0, new ItemStack(CALIBRATION_CERTIFICATE.get(), 4));
            }
            if (level.getBlockEntity(at(-8, 1, 12)) instanceof IsoDosimetryRailBlockEntity rail) {
                rail.configure(IsoReferenceField.N120_XRAY, 200, true, true);
                rail.inventory().setStackInSlot(0, new ItemStack(AdvancedContent.TLD_BADGE.get()));
                rail.inventory().setStackInSlot(1, new ItemStack(ISO_WATER_PHANTOM.get()));
                rail.inventory().setStackInSlot(2, new ItemStack(CALIBRATION_CERTIFICATE.get(), 4));
            }
            fillBarrel(at(-5, 1, 9),
                    new ItemStack(GuideContent.NOTEBOOK.get()),
                    new ItemStack(CALIBRATION_CERTIFICATE.get(), 16),
                    new ItemStack(ISO_WATER_PHANTOM.get()),
                    new ItemStack(AdvancedContent.TLD_BADGE.get()),
                    new ItemStack(AdvancedContent.OSL_BADGE.get()),
                    new ItemStack(RadiationContent.GEIGER.get()));

            // Preload Wing 2: Activity
            if (level.getBlockEntity(at(-2, 1, 9)) instanceof AbsoluteActivityBlockEntity act) {
                act.configure4Pi(82, 18, true);
                act.inventory().setStackInSlot(0, SampleContent.sample("co60"));
                act.inventory().setStackInSlot(1, new ItemStack(CALIBRATION_CERTIFICATE.get(), 4));
            }
            if (level.getBlockEntity(at(2, 1, 9)) instanceof ClinicalCalibratorBlockEntity clin) {
                clin.configureWell(ClinicalNuclide.TC99M, true, true);
                clin.inventory().setStackInSlot(0, SampleContent.sample("tc99m"));
                clin.inventory().setStackInSlot(1, new ItemStack(CALIBRATION_CERTIFICATE.get(), 4));
            }
            fillBarrel(at(0, 1, 6),
                    new ItemStack(CALIBRATION_CERTIFICATE.get(), 16),
                    SampleContent.sample("eu152"),
                    SampleContent.sample("co60"),
                    SampleContent.sample("h3"),
                    SampleContent.sample("tc99m"),
                    SampleContent.sample("f18"));

            // Preload Wing 3: Neutron
            if (level.getBlockEntity(at(8, 1, 7)) instanceof ManganeseBathBlockEntity bath) {
                bath.configure(true, true, 50);
                bath.inventory().setStackInSlot(0, SampleContent.sample("cf252"));
                bath.inventory().setStackInSlot(1, new ItemStack(MNSO4_BATH_SOLUTION.get()));
                bath.inventory().setStackInSlot(2, new ItemStack(CALIBRATION_CERTIFICATE.get(), 4));
            }
            if (level.getBlockEntity(at(8, 1, 12)) instanceof NeutronCalibrationBlockEntity ncal) {
                ncal.configureShadowCone(NeutronStandardSource.CF252, 150, true, false);
                ncal.inventory().setStackInSlot(0, new ItemStack(IcContent.HE3_NEUTRON_TUBE.get()));
                ncal.inventory().setStackInSlot(1, new ItemStack(SHADOW_CONE_ASSEMBLY.get()));
                ncal.inventory().setStackInSlot(2, new ItemStack(CALIBRATION_CERTIFICATE.get(), 4));
            }
            fillBarrel(at(5, 1, 9),
                    new ItemStack(CALIBRATION_CERTIFICATE.get(), 16),
                    new ItemStack(MNSO4_BATH_SOLUTION.get()),
                    new ItemStack(AMBE_NEUTRON_SOURCE.get()),
                    SampleContent.sample("cf252"),
                    new ItemStack(SHADOW_CONE_ASSEMBLY.get()),
                    new ItemStack(CADMIUM_FOIL_COVER.get()),
                    new ItemStack(IcContent.GOLD_ACTIVATION_FOIL.get()));

            writeSign(at(-8, 1, 4), "DOSIMETRY HALL", "FAIC·Cavity·Cal", "剂量原级基准厅", "ISO 4037水体模");
            writeSign(at(0, 1, 4), "ACTIVITY HALL", "4pi·TDCR·TCS", "活度绝对测量厅", "井型活度计·Eu152");
            writeSign(at(8, 1, 4), "NEUTRON HALL", "MnSO4·Cone·Cd", "中子计量基准厅", "锰浴池·影锥·镉比");

            var center = at(0, 1, 9);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.metrology_institute",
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
            var text = new SignText()
                    .setColor(DyeColor.WHITE)
                    .setHasGlowingText(true)
                    .setMessage(0, Component.literal(l0))
                    .setMessage(1, Component.literal(l1))
                    .setMessage(2, Component.literal(l2))
                    .setMessage(3, Component.literal(l3));
            sign.setText(text, true);
            sign.setChanged();
        }
    }

    private void fillBarrel(BlockPos pos, ItemStack... stacks) {
        if (level.getBlockEntity(pos) instanceof BarrelBlockEntity barrel) {
            for (int i = 0; i < stacks.length && i < barrel.getContainerSize(); i++) {
                barrel.setItem(i, stacks[i]);
            }
            barrel.setChanged();
        }
    }
}
