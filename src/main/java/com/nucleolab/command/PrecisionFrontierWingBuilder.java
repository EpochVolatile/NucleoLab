package com.nucleolab.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.frontier.FrontierContent;
import com.nucleolab.frontier.NuclearTrophyBlockEntity;
import com.nucleolab.nobel.NobelContent;
import com.nucleolab.physics.precision.NeutronOpticsSimulator.SampleTarget;
import com.nucleolab.physics.precision.UltracoldNeutronSimulator.MeasurementMethod;
import com.nucleolab.precision.*;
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
import static com.nucleolab.precision.PrecisionContent.*;

/**
 * Walkable 31x11x17 Precision Quantum Frontier Wing (/nucleolab precision_frontier_wing):
 *  - Left Wing (-10, 10): 1:1 11x7x11 Cold-Neutron Scattering & Ni-58 Supermirror SANS Diffractometer
 *  - Center Wing (0, 10): 1:1 9x9x9 Ultracold Neutron (UCN) Halbach Magnetic Bottle + Mode-17 Trophy + Barrel
 *  - Right Wing (+10, 10): 1:1 11x9x11 Muon (g - 2) 3.094 GeV/c Magic-Momentum Superconducting Storage Ring
 * Grants ZERO free discoveries on build.
 */
public final class PrecisionFrontierWingBuilder {
    private final CommandSourceStack source;
    private final ServerPlayer player;
    private final ServerLevel level;
    private final Direction forward;
    private final Direction right;
    private final BlockPos origin;
    private final Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();

    private PrecisionFrontierWingBuilder(CommandSourceStack source) throws CommandSyntaxException {
        this.source = source;
        this.player = source.getPlayerOrException();
        this.level = player.serverLevel();
        this.forward = player.getDirection();
        this.right = forward.getClockWise();
        this.origin = player.blockPosition();
    }

    public static int build(CommandSourceStack source) throws CommandSyntaxException {
        return new PrecisionFrontierWingBuilder(source).execute();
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

        // LEFT WING (-10, 10): 1:1 11x7x11 Cold-Neutron SANS Supermirror Guide & Tank
        int lx = -10, lz = 10;
        var guide = NEUTRON_SUPERMIRROR_GUIDE.get().defaultBlockState();
        for (int dz = -2; dz <= 4; dz++) {
            for (int y = 1; y <= 3; y++) {
                put(lx - 1, y, lz + dz, guide);
                put(lx + 1, y, lz + dz, guide);
            }
            put(lx, 3, lz + dz, steel);
        }
        for (int dx = -2; dx <= 2; dx++) for (int y = 1; y <= 4; y++) put(lx + dx, y, lz + 4, steel);
        put(lx, 1, lz - 4, NEUTRON_DIFFRACTOMETER_CONSOLE.get().defaultBlockState());

        // CENTER WING (0, 11): 1:1 9x9x9 Ultracold Neutron (UCN) Halbach Magnetic Bottle + Trophy + Barrel
        int cx = 0, cz = 11;
        var ucnCoil = UCN_MAGNETIC_TRAP_COIL.get().defaultBlockState();
        for (int y = 1; y <= 6; y++) {
            for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
                if (Math.abs(dx) == 2 || Math.abs(dz) == 2) {
                    if (dz == -2 && dx == 0 && y <= 2) continue;
                    put(cx + dx, y, cz + dz, (y == 2 || y == 4) ? ucnCoil : cryo);
                }
            }
        }
        put(cx, 1, cz - 4, UCN_LIFETIME_BOTTLE_CONSOLE.get().defaultBlockState());
        put(cx - 2, 1, 5, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
        put(cx + 2, 1, 5, Blocks.GOLD_BLOCK.defaultBlockState());
        put(cx + 2, 2, 5, FrontierContent.NUCLEAR_TROPHY_PEDESTAL.get().defaultBlockState());

        // RIGHT WING (+10, 10): 1:1 11x9x11 Muon (g - 2) Magic-Momentum Storage Ring
        int rx0 = 10, rz0 = 10;
        var g2Mag = MUON_STORAGE_MAGNET.get().defaultBlockState();
        for (int y = 1; y <= 4; y++) {
            for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
                double r = Math.hypot(dx, dz);
                if (r >= 2.2 && r <= 3.3 && !(dz == -3 && Math.abs(dx) <= 1 && y <= 2)) {
                    put(rx0 + dx, y, rz0 + dz, (y == 2 || y == 3) ? g2Mag : cryo);
                }
            }
        }
        put(rx0, 1, rz0 - 4, MUON_G2_RING_CONSOLE.get().defaultBlockState());

        CampusDesign.decorate(CampusDesign.Site.PRECISION, blocks, origin, forward);
        if (!PlannedPlacement.place(source, level, blocks)) return 0;

        if (level.getBlockEntity(at(lx, 1, lz - 4)) instanceof NeutronOpticsBlockEntity sans) {
            sans.configure(SampleTarget.HYDROGEN_ENZYME, 20, true, true);
            sans.inventory().setStackInSlot(0, new ItemStack(NI58_SUPERMIRROR_WAFER.get()));
        }
        if (level.getBlockEntity(at(cx, 1, cz - 4)) instanceof UltracoldNeutronBlockEntity ucn) {
            ucn.configure(MeasurementMethod.MAGNETIC_BOTTLE_UCNTAU, 150, true, true);
            ucn.inventory().setStackInSlot(0, new ItemStack(Blocks.BLUE_ICE));
        }
        if (level.getBlockEntity(at(rx0, 1, rz0 - 4)) instanceof MuonG2RingBlockEntity g2) {
            g2.configure(3094, true, true);
            g2.inventory().setStackInSlot(0, new ItemStack(MUON_STORAGE_MAGNET.asItem()));
        }
        if (level.getBlockEntity(at(cx + 2, 2, 5)) instanceof NuclearTrophyBlockEntity trophy) {
            trophy.setHologramMode(17); // Muon g-2 Magic Ring Hologram!
        }
        if (level.getBlockEntity(at(cx - 2, 1, 5)) instanceof BarrelBlockEntity barrel) {
            barrel.setItem(0, new ItemStack(NEUTRON_SPIN_COMPASS.get()));
            barrel.setItem(1, new ItemStack(NobelContent.BLUEPRINT_SCALE_INSPECTOR.get()));
            barrel.setItem(2, new ItemStack(NI58_SUPERMIRROR_WAFER.get(), 4));
            barrel.setItem(3, new ItemStack(MUON_STORAGE_MAGNET.asItem(), 4));
        }

        var c = at(0, 1, 10);
        source.sendSuccess(() -> Component.translatable("command.nucleolab.precision_frontier_wing",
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
