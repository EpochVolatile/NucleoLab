package com.nucleolab.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.frontier.FrontierContent;
import com.nucleolab.frontier.NuclearTrophyBlockEntity;
import com.nucleolab.grand20.*;
import com.nucleolab.nobel.NobelContent;
import com.nucleolab.physics.grand20.DisruptionMitigationSimulator.InjectionMethod;
import com.nucleolab.physics.grand20.NuclearElectricPropulsionSimulator.ThrusterType;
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
import static com.nucleolab.grand20.Grand20Content.*;

/**
 * Walkable 31x11x17 Grand 20.0 Nuclear Science Sanctuary (/nucleolab grand_20_sanctuary):
 *  - Left Wing (-10, 10): 1:1 11x9x11 LEGEND-1000 / CDEX-1T 0vbb Ge-76 LAr Cryostat
 *  - Center Wing (0, 11): 1:1 13x9x13 Deep-Space 1 MWe NEP Xenon Hall/Ion Thruster Bay + Mode-26 Trophy + Survey Tablet Barrel
 *  - Right Wing (+10, 10): 1:1 11x9x11 ITER 20 K Shattered-Pellet Disruption & Runaway-Electron Mitigation Bay (SPI)
 * Grants ZERO free discoveries on build.
 */
public final class Grand20SanctuaryBuilder {
    private final CommandSourceStack source;
    private final ServerPlayer player;
    private final ServerLevel level;
    private final Direction forward;
    private final Direction right;
    private final BlockPos origin;
    private final Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();

    private Grand20SanctuaryBuilder(CommandSourceStack source) throws CommandSyntaxException {
        this.source = source;
        this.player = source.getPlayerOrException();
        this.level = player.serverLevel();
        this.forward = player.getDirection();
        this.right = forward.getClockWise();
        this.origin = player.blockPosition();
    }

    public static int build(CommandSourceStack source) throws CommandSyntaxException {
        return new Grand20SanctuaryBuilder(source).execute();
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
        var quartz = Blocks.SMOOTH_QUARTZ.defaultBlockState();
        for (int rx = -15; rx <= 15; rx++) {
            for (int rz = 2; rz <= 16; rz++) {
                boolean rim = Math.abs(rx) == 15 || rz == 2 || rz == 16;
                put(rx, 0, rz, rim ? conc : quartz);
            }
        }
        for (int rx : new int[]{-13, -5, 5, 13}) {
            for (int rz : new int[]{3, 15}) put(rx, 1, rz, Blocks.SEA_LANTERN.defaultBlockState());
        }

        var steel = STEEL_LINER_WALL.get().defaultBlockState();
        var cryo = SOLENOID_CRYOSTAT_RING.get().defaultBlockState();
        var rad = SPACE_RADIATOR_PANEL.get().defaultBlockState();

        // LEFT WING (-10, 10): 1:1 11x9x11 LEGEND-1000 Ge-76 LAr Cryostat
        int lx = -10, lz = 10;
        var geWall = ENRICHED_GE76_CRYOSTAT.get().defaultBlockState();
        for (int y = 1; y <= 6; y++) {
            for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
                double r = Math.hypot(dx, dz);
                if (r >= 2.2 && r <= 3.3 && !(dz == -3 && Math.abs(dx) <= 1 && y <= 2)) {
                    put(lx + dx, y, lz + dz, (y % 2 == 0) ? geWall : cryo);
                }
            }
        }
        put(lx, 1, lz - 4, DOUBLE_BETA_CONSOLE.get().defaultBlockState());

        // CENTER WING (0, 11): 1:1 13x9x13 Deep-Space 1 MWe NEP Xenon Hall/Ion Thruster Bay + Trophy + Barrel
        int cx = 0, cz = 11;
        var hall = XENON_HALL_THRUSTER_RING.get().defaultBlockState();
        for (int y = 1; y <= 6; y++) {
            for (int sx : new int[]{-3, 3}) for (int sz : new int[]{-2, 2}) {
                put(cx + sx, y, cz + sz, y <= 3 ? rad : steel);
            }
            for (int dx = -2; dx <= 2; dx++) {
                put(cx + dx, y, cz + 2, (y == 3 || y == 4) ? hall : steel);
            }
        }
        put(cx, 1, cz - 4, NEP_THRUSTER_CONSOLE.get().defaultBlockState());
        put(cx - 2, 1, 5, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
        put(cx + 2, 1, 5, Blocks.GOLD_BLOCK.defaultBlockState());
        put(cx + 2, 2, 5, FrontierContent.NUCLEAR_TROPHY_PEDESTAL.get().defaultBlockState());

        // RIGHT WING (+10, 10): 1:1 11x9x11 ITER 20 K Shattered-Pellet Disruption Mitigator (SPI)
        int rx0 = 10, rz0 = 10;
        var spiWall = SHATTERED_PELLET_GUN_WALL.get().defaultBlockState();
        for (int y = 1; y <= 6; y++) {
            for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
                boolean wall = Math.abs(dx) == 3 || Math.abs(dz) == 3;
                if (wall && !(dz == -3 && Math.abs(dx) <= 1 && y <= 2)) {
                    put(rx0 + dx, y, rz0 + dz, (y <= 4) ? spiWall : cryo);
                }
            }
        }
        put(rx0, 1, rz0 - 4, DISRUPTION_SPI_CONSOLE.get().defaultBlockState());

        CampusDesign.decorate(CampusDesign.Site.SANCTUARY, blocks, origin, forward);
        if (!PlannedPlacement.place(source, level, blocks)) return 0;

        if (level.getBlockEntity(at(lx, 1, lz - 4)) instanceof DoubleBetaBlockEntity bb) {
            bb.configure(true, true, true, true);
            bb.inventory().setStackInSlot(0, new ItemStack(ENRICHED_GE76_BOULE.get(), 2));
        }
        if (level.getBlockEntity(at(cx, 1, cz - 4)) instanceof NepThrusterBlockEntity nep) {
            nep.configure(ThrusterType.GRIDDED_ION_XE, 900, true, true);
            nep.inventory().setStackInSlot(0, new ItemStack(Blocks.BLUE_ICE, 4));
        }
        if (level.getBlockEntity(at(rx0, 1, rz0 - 4)) instanceof DisruptionSpiBlockEntity spi) {
            spi.configure(InjectionMethod.SHATTERED_PELLET_SPI, true, true, true);
            spi.inventory().setStackInSlot(0, new ItemStack(Blocks.BLUE_ICE, 4));
        }
        if (level.getBlockEntity(at(cx + 2, 2, 5)) instanceof NuclearTrophyBlockEntity trophy) {
            trophy.setHologramMode(26); // Mode #27: ITER Shattered-Pellet Disruption Shield Hologram!
        }
        if (level.getBlockEntity(at(cx - 2, 1, 5)) instanceof BarrelBlockEntity barrel) {
            barrel.setItem(0, new ItemStack(RADIATION_SURVEY_TABLET.get()));
            barrel.setItem(1, new ItemStack(NobelContent.BLUEPRINT_SCALE_INSPECTOR.get()));
            barrel.setItem(2, new ItemStack(ENRICHED_GE76_BOULE.get(), 4));
        }

        var c = at(0, 1, 10);
        source.sendSuccess(() -> Component.translatable("command.nucleolab.grand_20_sanctuary",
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
