package com.nucleolab.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.frontier.FrontierContent;
import com.nucleolab.frontier.NuclearTrophyBlockEntity;
import com.nucleolab.history.*;
import com.nucleolab.nobel.NobelContent;
import com.nucleolab.physics.history.AmsSpectrometerSimulator.AmsIsotope;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import static com.nucleolab.frontier.FrontierContent.*;
import static com.nucleolab.history.HistoryContent.*;

/**
 * Walkable 31x11x17 Nuclear History & Deep-Time Museum (/nucleolab nuclear_history_museum):
 *  - Left Wing (-10, 10): 1:1 11x9x11 Oklo (Gabon, 1.7 Ga) Natural Nuclear Fission Sandstone Geyser Reactor
 *  - Center Wing (0, 10): 1:1 13x9x13 Chicago Pile-1 (Dec 2, 1942) Stagg Field Oblate Graphite Pile + Mode-14 Trophy + Barrel
 *  - Right Wing (+10, 10): 1:1 11x7x9 5 MV Tandem Accelerator Mass Spectrometry (AMS) Facility (C-14 / Al-26 / Pu-244)
 * Grants ZERO free discoveries on build.
 */
public final class NuclearHistoryMuseumBuilder {
    private final CommandSourceStack source;
    private final ServerPlayer player;
    private final ServerLevel level;
    private final Direction forward;
    private final Direction right;
    private final BlockPos origin;
    private final Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();

    private NuclearHistoryMuseumBuilder(CommandSourceStack source) throws CommandSyntaxException {
        this.source = source;
        this.player = source.getPlayerOrException();
        this.level = player.serverLevel();
        this.forward = player.getDirection();
        this.right = forward.getClockWise();
        this.origin = player.blockPosition();
    }

    public static int build(CommandSourceStack source) throws CommandSyntaxException {
        return new NuclearHistoryMuseumBuilder(source).execute();
    }

    private BlockPos at(int rx, int dy, int rz) {
        return origin.relative(right, rx).above(dy).relative(forward, rz);
    }

    private void put(int rx, int dy, int rz, BlockState st) {
        blocks.put(at(rx, dy, rz), st);
    }

    private int execute() {
        var blocked = checkClearance(-15, 15, 0, 10, 2, 17);
        if (blocked != null) {
            source.sendFailure(Component.translatable("command.nucleolab.blocked",
                    blocked.getX(), blocked.getY(), blocked.getZ()));
            return 0;
        }
        var conc = RadiationContent.CONCRETE.get().defaultBlockState();
        var sand = Blocks.SMOOTH_SANDSTONE.defaultBlockState();
        for (int rx = -15; rx <= 15; rx++) {
            for (int rz = 2; rz <= 16; rz++) {
                boolean rim = Math.abs(rx) == 15 || rz == 2 || rz == 16;
                put(rx, 0, rz, rim ? conc : sand);
            }
        }
        for (int rx : new int[]{-13, -5, 5, 13}) {
            for (int rz : new int[]{3, 15}) put(rx, 1, rz, Blocks.SEA_LANTERN.defaultBlockState());
        }

        // LEFT WING (-10, 10): 1:1 11x9x11 Oklo Gabon Natural Sandstone Uranium Geyser Reactor
        int lx = -10, lz = 10;
        var okloMat = OKLO_SANDSTONE_MATRIX.get().defaultBlockState();
        var waterWall = WATER_SHIELD_VETO_WALL.get().defaultBlockState();
        for (int y = 1; y <= 6; y++) {
            for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
                double r = Math.hypot(dx, dz);
                if (r >= 2.2 && r <= 3.3 && !(dz == -3 && Math.abs(dx) <= 1 && y <= 2)) {
                    put(lx + dx, y, lz + dz, (y == 3 || y == 4) && Math.abs(dx) == 3 ? waterWall : okloMat);
                }
            }
        }
        // Keep the spring inside the outcrop, clear of the console and neighbouring paths.
        put(lx, 1, lz - 2, Blocks.SMOOTH_SANDSTONE_SLAB.defaultBlockState());
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) put(lx + dx, 1, lz + dz, Blocks.WATER.defaultBlockState());
        put(lx, 1, lz - 4, OKLO_REACTOR_CONSOLE.get().defaultBlockState());

        // CENTER WING (0, 11): 1:1 13x9x13 Chicago Pile-1 (1942) Flattened Graphite Ellipsoid + Trophy + Barrel
        int cx = 0, cz = 11;
        var grap = CP1_GRAPHITE_BRICK.get().defaultBlockState();
        var steel = STEEL_LINER_WALL.get().defaultBlockState();
        for (int y = 1; y <= 6; y++) {
            int rad = (y == 1 || y == 6) ? 2 : 3;
            for (int dx = -rad; dx <= rad; dx++) for (int dz = -rad; dz <= rad; dz++) {
                if (Math.abs(dx) == rad || Math.abs(dz) == rad) {
                    if (dz == -rad && Math.abs(dx) <= 1 && y <= 2) continue;
                    put(cx + dx, y, cz + dz, (y == 6 && Math.abs(dx) == 2 && Math.abs(dz) == 2) ? steel : grap);
                }
            }
        }
        put(cx, 1, cz - 4, CP1_PILE_CONSOLE.get().defaultBlockState());
        put(cx - 2, 1, 5, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
        put(cx + 2, 1, 5, Blocks.GOLD_BLOCK.defaultBlockState());
        put(cx + 2, 2, 5, FrontierContent.NUCLEAR_TROPHY_PEDESTAL.get().defaultBlockState());

        // RIGHT WING (+10, 10): 1:1 11x7x9 5 MV Tandem AMS Facility (Tank + 90-deg Magnet Yoke + Bragg Chamber)
        int rx0 = 10, rz0 = 10;
        var yoke = AMS_MAGNET_YOKE.get().defaultBlockState();
        var srf = SRF_CRYOMODULE_BLOCK.get().defaultBlockState();
        for (int dz = -2; dz <= 3; dz++) {
            put(rx0 - 2, 1, rz0 + dz, srf);
            put(rx0 - 2, 2, rz0 + dz, steel);
        }
        for (int dx = -1; dx <= 2; dx++) for (int y = 1; y <= 4; y++) {
            put(rx0 + dx, y, rz0 + 2, yoke);
            put(rx0 + dx, y, rz0 + 3, yoke);
        }
        for (int dz = -2; dz <= 1; dz++) {
            put(rx0 + 2, 1, rz0 + dz, steel);
            put(rx0 + 2, 2, rz0 + dz, yoke);
        }
        put(rx0, 1, rz0 - 4, AMS_SPECTROMETER_CONSOLE.get().defaultBlockState());

        CampusDesign.decorate(CampusDesign.Site.HISTORY, blocks, origin, forward);
        if (!PlannedPlacement.place(source, level, blocks)) return 0;

        if (level.getBlockEntity(at(lx, 1, lz - 4)) instanceof OkloNaturalReactorBlockEntity oklo) {
            oklo.configure(17, true, true);
            oklo.inventory().setStackInSlot(0, new ItemStack(GABON_URANINITE_CORE.get()));
        }
        if (level.getBlockEntity(at(cx, 1, cz - 4)) instanceof ChicagoPileBlockEntity cp1) {
            cp1.configure(true, 300, false);
            cp1.inventory().setStackInSlot(0, new ItemStack(CP1_GRAPHITE_BRICK.asItem()));
        }
        if (level.getBlockEntity(at(rx0, 1, rz0 - 4)) instanceof AmsSpectrometerBlockEntity ams) {
            ams.configure(AmsIsotope.AL26_SOLAR_CLOCK, true, 5, true, true);
            ams.inventory().setStackInSlot(0, new ItemStack(GABON_URANINITE_CORE.get()));
        }
        if (level.getBlockEntity(at(cx + 2, 2, 5)) instanceof NuclearTrophyBlockEntity trophy) {
            trophy.setHologramMode(14); // 5 MV Tandem AMS Magnet Hologram!
        }
        if (level.getBlockEntity(at(cx - 2, 1, 5)) instanceof BarrelBlockEntity barrel) {
            barrel.setItem(0, new ItemStack(OKLO_GEOCHRON_HAMMER.get()));
            barrel.setItem(1, new ItemStack(NobelContent.BLUEPRINT_SCALE_INSPECTOR.get()));
            barrel.setItem(2, new ItemStack(GABON_URANINITE_CORE.get(), 4));
            barrel.setItem(3, new ItemStack(CP1_GRAPHITE_BRICK.asItem(), 8));
        }

        var c = at(0, 1, 10);
        source.sendSuccess(() -> Component.translatable("command.nucleolab.nuclear_history_museum",
                c.getX(), c.getY(), c.getZ()), false);
        return 1;
    }

    private BlockPos checkClearance(int minX, int maxX, int minY, int maxY, int minZ, int maxZ) {
        BlockPos min = null, max = null;
        for (int rx = minX; rx <= maxX; rx++) {
            for (int dy = minY; dy <= maxY; dy++) {
                for (int rz = minZ; rz <= maxZ; rz++) {
                    var p = at(rx, dy, rz);
                    if (!level.isLoaded(p) || !level.getWorldBorder().isWithinBounds(p)
                            || !level.getBlockState(p).isAir()) return p;
                    min = min == null ? p : BlockPos.min(min, p);
                    max = max == null ? p : BlockPos.max(max, p);
                }
            }
        }
        if (min != null && max != null) {
            var box = new AABB(min.getX(), min.getY(), min.getZ(), max.getX() + 1, max.getY() + 1, max.getZ() + 1);
            var hit = level.getEntitiesOfClass(LivingEntity.class, box, e -> e != player);
            if (!hit.isEmpty()) return hit.getFirst().blockPosition();
        }
        return null;
    }
}
