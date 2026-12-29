package com.nucleolab.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.frontier.*;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.physics.frontier.SpaceNuclearSimulator.PropellantGas;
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

import static com.nucleolab.frontier.FrontierContent.*;

/**
 * Walkable 31x20x14 1:1 Monumental Frontier Spaceport, ADS Vault & Academician Quiz/Trophy Plaza (/nucleolab frontier_spaceport):
 *  - Left Wing: 1:1 9x13x9 NERVA Nuclear Thermal Rocket Static Test Stand + Cryogenic LH2 Supply!
 *  - Center Wing: 1:1 9x11x9 CiADS/MYRRHA Subcritical Minor-Actinide Transmuter + Lunar Kilopower T^4 Umbrella Reactor!
 *  - Right Wing: Interactive Physics Quiz Terminal + 6-Monument 3D Hologram Trophy Pavilion + Exosuit & Scanner Barrel!
 * Grants ZERO free discoveries on placement.
 */
public final class FrontierSpaceportBuilder {
    private final CommandSourceStack source;
    private final ServerPlayer player;
    private final ServerLevel level;
    private final Direction forward;
    private final Direction right;
    private final BlockPos origin;
    private final Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();

    private FrontierSpaceportBuilder(CommandSourceStack source) throws CommandSyntaxException {
        this.source = source;
        this.player = source.getPlayerOrException();
        this.level = player.serverLevel();
        this.forward = player.getDirection();
        this.right = forward.getClockWise();
        this.origin = player.blockPosition();
    }

    static int build(CommandSourceStack source) throws CommandSyntaxException {
        return new FrontierSpaceportBuilder(source).buildSpaceport();
    }

    private BlockPos at(int rx, int dy, int rz) {
        return origin.relative(right, rx).above(dy).relative(forward, rz);
    }

    private void put(int rx, int dy, int rz, BlockState st) {
        blocks.put(at(rx, dy, rz), st);
    }

    private int buildSpaceport() {
        var blocked = checkClearance(-15, 15, 0, 13, 1, 20);
        if (blocked != null) {
            source.sendFailure(Component.translatable("command.nucleolab.blocked",
                    blocked.getX(), blocked.getY(), blocked.getZ()));
            return 0;
        }

        var concrete = RadiationContent.CONCRETE.get().defaultBlockState();
        var trim = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
        var lamp = Blocks.SEA_LANTERN.defaultBlockState();
        var steel = STEEL_LINER_WALL.get().defaultBlockState();
        var iron = HADRON_HCAL_IRON.get().defaultBlockState();
        var srf = SRF_CRYOMODULE_BLOCK.get().defaultBlockState();

        for (int rx = -15; rx <= 15; rx++) {
            for (int rz = 1; rz <= 20; rz++) {
                boolean border = Math.abs(rx) == 15 || rz == 1 || rz == 20;
                boolean light = !border && (rx == -10 || rx == 0 || rx == 10) && (rz == 4 || rz == 12 || rz == 17);
                put(rx, 0, rz, border ? trim : light ? lamp : concrete);
            }
        }

        // Left Wing (-10, 13): Full 1:1 9x13x9 NERVA Nuclear Thermal Rocket Test Stand!
        com.nucleolab.frontier.MonumentalLayout.campus(
                com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind.NTR_ROCKET_STAND_1TO1)
                .blocks().forEach((p, state) -> put(p.getX(), p.getY(), p.getZ(), state));
        put(-6, 1, 8, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
        put(-10, 1, 4, signState());

        // Center Wing (0, 13): 1:1 9x11x9 CiADS Subcritical Transmuter + Kilopower Lunar Micro-Reactor at (0, 1, 7)
        int ax = 0, az = 14;
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
            for (int y = 1; y <= 5; y++) {
                if (Math.abs(dx) == 2 || Math.abs(dz) == 2 || y == 5) {
                    put(ax + dx, y, az + dz, y % 2 == 0 ? iron : steel);
                }
            }
        }
        for (int y = 6; y <= 10; y++) {
            put(ax, y, az, srf);
            put(ax - 1, y, az, srf);
            put(ax + 1, y, az, srf);
        }
        put(0, 1, 10, ADS_TRANSMUTATION_CONSOLE.get().defaultBlockState());
        put(0, 1, 6, KILOPOWER_SPACE_REACTOR.get().defaultBlockState());
        put(0, 1, 4, signState());

        // Right Wing (+10): Interactive Nuclear Quiz Hall + 6-Monument 3D Hologram Trophy Pavilion!
        put(10, 1, 8, NUCLEAR_QUIZ_TERMINAL.get().defaultBlockState());
        put(6, 1, 8, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
        for (int i = 0; i < 6; i++) {
            put(7 + (i % 3) * 3, 1, 13 + (i / 3) * 3, NUCLEAR_TROPHY_PEDESTAL.get().defaultBlockState());
        }
        put(10, 1, 4, signState());

        CampusDesign.decorate(CampusDesign.Site.SPACEPORT, blocks, origin, forward);
        CampusStations.lunar(blocks,at(0,1,6),forward);
        for(int z=3;z<=17;z++)put(5,0,z,(z%2==0?Blocks.YELLOW_CONCRETE:Blocks.BLACK_CONCRETE).defaultBlockState());
        if (!PlannedPlacement.place(source, level, blocks)) return 0;
        return PlannedPlacement.finish(() -> {

            if (level.getBlockEntity(at(-10, 1, 8)) instanceof NuclearRocketBlockEntity ntr) {
                ntr.configure(PropellantGas.LIQUID_HYDROGEN, 2700, true);
                ntr.inventory().setStackInSlot(0, new ItemStack(CARBIDE_NTR_FUEL_ROD.get(), 2));
                ntr.inventory().setStackInSlot(1, new ItemStack(LIQUID_HYDROGEN_TANK.get(), 4));
            }
            fillBarrel(at(-6, 1, 8),
                    new ItemStack(GuideContent.NOTEBOOK.get()),
                    new ItemStack(CARBIDE_NTR_FUEL_ROD.get(), 4),
                    new ItemStack(LIQUID_HYDROGEN_TANK.get(), 6),
                    new ItemStack(MINOR_ACTINIDE_TARGET.get(), 4));

            if (level.getBlockEntity(at(0, 1, 10)) instanceof AdsTransmutationBlockEntity ads) {
                ads.configure(5.0, 0.97, false);
                ads.inventory().setStackInSlot(0, new ItemStack(MINOR_ACTINIDE_TARGET.get(), 4));
            }
            if (level.getBlockEntity(at(0, 1, 6)) instanceof KilopowerBlockEntity kp) {
                kp.install(forward);
            }
            for (int i = 0; i < 6; i++) {
                if (level.getBlockEntity(at(7 + (i % 3) * 3, 1, 13 + (i / 3) * 3)) instanceof NuclearTrophyBlockEntity tr) {
                    tr.setHologramMode(i);
                }
            }
            fillBarrel(at(6, 1, 8),
                    new ItemStack(ISOTOPIC_SURVEY_SCANNER.get()),
                    new ItemStack(EXOSUIT_HELMET.get()),
                    new ItemStack(EXOSUIT_CHESTPLATE.get()),
                    new ItemStack(EXOSUIT_LEGGINGS.get()),
                    new ItemStack(EXOSUIT_BOOTS.get()),
                    new ItemStack(ACADEMICIAN_MEDALLION.get(), 2));

            writeSign(at(-10, 1, 4), "NERVA 1:1 STAND", "LH2 Isp ~910 s", "1:1 核热推进火箭试车台", "液氢比冲翻倍·直赴火星");
            writeSign(at(0, 1, 4), "ADS & KILOPOWER", "k<1 · T^4 Lunar", "次临界嬗变与月球核电", "30万年→300年·零失控");
            writeSign(at(10, 1, 4), "QUIZ & TROPHIES", "130 Qs · Exosuit", "核物理竞答与成就殿堂", "答题赢经验·外骨骼防护");

            var center = at(0, 1, 10);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.frontier_spaceport",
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
