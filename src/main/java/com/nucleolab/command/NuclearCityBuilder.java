package com.nucleolab.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.advancedeng.*;
import com.nucleolab.fuel.FuelContent;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.physics.advancedeng.ContainmentSafetySimulator.CoreLoadingPattern;
import com.nucleolab.physics.advancedeng.ForensicsAndInterdisciplinarySimulator.*;
import com.nucleolab.physics.advancedeng.MaterialsPieSimulator.NuclearAlloy;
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

import static com.nucleolab.advancedeng.AdvancedEngContent.*;

/**
 * Walkable 31x20x8 NucleoLab Ultimate Edition Nuclear Science City (/nucleolab nuclear_city):
 *  - Left Wing: Closed Nuclear Fuel Cycle (UF6 SWU Cascade + PUREX MOX + 100-kyr Repository) & Defense-in-Depth Containment / Core Loading.
 *  - Center Wing: Nuclear Materials dpa PIE Hot Cell & IAEA Nuclear Forensics / Safeguards Workstation.
 *  - Right Wing: Radiometric Dating (C-14/K-Ar/U-Pb) & Stellar Astrophysics Lab + Aerospace TMR SEE & Dual-Beam X/n NDT Scanner!
 * Grants ZERO free discoveries on placement.
 */
public final class NuclearCityBuilder {
    private final CommandSourceStack source;
    private final ServerPlayer player;
    private final ServerLevel level;
    private final Direction forward;
    private final Direction right;
    private final BlockPos origin;
    private final Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();

    private NuclearCityBuilder(CommandSourceStack source) throws CommandSyntaxException {
        this.source = source;
        this.player = source.getPlayerOrException();
        this.level = player.serverLevel();
        this.forward = player.getDirection();
        this.right = forward.getClockWise();
        this.origin = player.blockPosition();
    }

    static int build(CommandSourceStack source) throws CommandSyntaxException {
        return new NuclearCityBuilder(source).buildCity();
    }

    private BlockPos at(int rx, int dy, int rz) {
        return origin.relative(right, rx).above(dy).relative(forward, rz);
    }

    private void put(int rx, int dy, int rz, BlockState state) {
        blocks.put(at(rx, dy, rz), state);
    }

    private int buildCity() {
        var blocked = checkClearance(-15, 15, 0, 7, 1, 20);
        if (blocked != null) {
            source.sendFailure(Component.translatable("command.nucleolab.blocked",
                    blocked.getX(), blocked.getY(), blocked.getZ()));
            return 0;
        }

        var concrete = RadiationContent.CONCRETE.get().defaultBlockState();
        var trim = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
        var lamp = Blocks.SEA_LANTERN.defaultBlockState();

        for (int rx = -15; rx <= 15; rx++) {
            for (int rz = 1; rz <= 20; rz++) {
                boolean border = Math.abs(rx) == 15 || rz == 1 || rz == 20;
                boolean light = !border && (rx == -10 || rx == 0 || rx == 10) && (rz == 4 || rz == 11 || rz == 17);
                put(rx, 0, rz, border ? trim : light ? lamp : concrete);
            }
        }

        // Left Wing: Closed Fuel Cycle & Defense-in-Depth Containment
        put(-10, 1, 8, FUEL_CASCADE_PUREX_BENCH.get().defaultBlockState());
        put(-10, 1, 14, CONTAINMENT_SAFETY_CONSOLE.get().defaultBlockState());
        put(-6, 1, 11, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
        put(-10, 1, 4, signState());

        // Center Wing: PIE Materials Hot Cell & IAEA Nuclear Forensics
        put(0, 1, 8, MATERIALS_PIE_HOTCELL.get().defaultBlockState());
        put(0, 1, 14, NUCLEAR_FORENSICS_BENCH.get().defaultBlockState());
        put(0, 1, 11, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
        put(0, 1, 4, signState());

        // Right Wing: Radiometric Dating / Astrophysics & Aerospace SEE / Dual-Beam NDT
        put(10, 1, 8, DATING_ASTROPHYSICS_LAB.get().defaultBlockState());
        put(10, 1, 14, AEROSPACE_NDT_BENCH.get().defaultBlockState());
        put(6, 1, 11, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
        put(10, 1, 4, signState());

        CampusDesign.decorate(CampusDesign.Site.CITY, blocks, origin, forward);
        var rooms=new SurveyGallery(blocks,origin,forward);
        for(int mode=0;mode<4;mode++)rooms.department(mode<2?0:10,mode%2==0?8:14,mode,true);
        if (!PlannedPlacement.place(source, level, blocks)) return 0;
        return PlannedPlacement.finish(() -> {

            if (level.getBlockEntity(at(-10, 1, 8)) instanceof FuelCascadePurexBlockEntity fc) {
                fc.configureCascade(4.5);
                fc.inventory().setStackInSlot(0, new ItemStack(UF6_CYLINDER.get(), 4));
                fc.inventory().setStackInSlot(1, new ItemStack(TBP_SOLVENT_REAGENT.get(), 4));
            }
            if (level.getBlockEntity(at(-10, 1, 14)) instanceof ContainmentSafetyBlockEntity cs) {
                cs.configureContainment(true, true, true);
                cs.inventory().setStackInSlot(0, new ItemStack(KI_IODIDE_TABLET.get(), 4));
                cs.inventory().setStackInSlot(1, SampleContent.sample("gd157"));
            }
            fillBarrel(at(-6, 1, 11),
                    new ItemStack(GuideContent.NOTEBOOK.get()),
                    new ItemStack(UF6_CYLINDER.get(), 4),
                    new ItemStack(FuelContent.SPENT.get(), 2),
                    new ItemStack(TBP_SOLVENT_REAGENT.get(), 4),
                    new ItemStack(KI_IODIDE_TABLET.get(), 4),
                    SampleContent.sample("gd157"));

            if (level.getBlockEntity(at(0, 1, 8)) instanceof MaterialsPieBlockEntity pie) {
                pie.configure(NuclearAlloy.ODS_STEEL, 95, 750);
                pie.inventory().setStackInSlot(0, new ItemStack(IRRADIATED_ALLOY_COUPON.get(), 4));
            }
            if (level.getBlockEntity(at(0, 1, 14)) instanceof NuclearForensicsBlockEntity nf) {
                nf.configure(ForensicCase.REACTOR_GRADE_PU, ForensicCase.REACTOR_GRADE_PU, true, true, true);
                nf.inventory().setStackInSlot(0, new ItemStack(FORENSIC_SEIZED_SAMPLE.get(), 4));
            }
            fillBarrel(at(0, 1, 11),
                    new ItemStack(IRRADIATED_ALLOY_COUPON.get(), 4),
                    new ItemStack(FORENSIC_SEIZED_SAMPLE.get(), 4),
                    new ItemStack(RECYCLED_MOX_PELLET.get(), 4));

            if (level.getBlockEntity(at(10, 1, 8)) instanceof DatingAstrophysicsBlockEntity da) {
                da.configureDating(DatingClock.U238_PB206_ZIRCON);
                da.inventory().setStackInSlot(0, new ItemStack(ANCIENT_FOSSIL_SPECIMEN.get(), 4));
            }
            if (level.getBlockEntity(at(10, 1, 14)) instanceof AerospaceNdtBlockEntity an) {
                an.configureSee(45);
                an.inventory().setStackInSlot(0, new ItemStack(TMR_RADHARD_CHIP.get(), 2));
            }
            fillBarrel(at(6, 1, 11),
                    new ItemStack(ANCIENT_FOSSIL_SPECIMEN.get(), 4),
                    new ItemStack(TMR_RADHARD_CHIP.get(), 4));

            writeSign(at(-10, 1, 4), "FUEL & SAFETY", "PUREX·PAR·Fq", "闭合循环与纵深防御", "UF6级联·MOX·消氢");
            writeSign(at(0, 1, 4), "PIE & IAEA LAB", "dpa·Forensics", "抗辐照材料与核取证", "ODS百dpa·核保障");
            writeSign(at(10, 1, 4), "INTERDISCIPLINARY", "Age·Astro·NDT", "测年天体航天无损检测", "U-Pb·Ni56·TMR·中子照相");

            var center = at(0, 1, 11);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.nuclear_city",
                    center.getX(), center.getY(), center.getZ()), false);
            return 1;
        });
    }

    private BlockPos checkClearance(int minX, int maxX, int minY, int maxY, int minZ, int maxZ) {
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

    private BlockState signState() {
        return Blocks.OAK_SIGN.defaultBlockState().setValue(StandingSignBlock.ROTATION,
                RotationSegment.convertToSegment(forward.getOpposite().toYRot()));
    }

    private void writeSign(BlockPos pos, String l1, String l2, String l3, String l4) {
        if (level.getBlockEntity(pos) instanceof SignBlockEntity sign) {
            var text = new SignText().setColor(DyeColor.WHITE).setHasGlowingText(true)
                    .setMessage(0, Component.literal(l1))
                    .setMessage(1, Component.literal(l2))
                    .setMessage(2, Component.literal(l3))
                    .setMessage(3, Component.literal(l4));
            sign.setText(text, true);
            sign.setText(text, false);
            sign.setChanged();
        }
    }

    private void fillBarrel(BlockPos pos, ItemStack... items) {
        if (level.getBlockEntity(pos) instanceof BarrelBlockEntity barrel) {
            for (int i = 0; i < items.length; i++) barrel.setItem(i, items[i]);
            barrel.setChanged();
        }
    }
}
