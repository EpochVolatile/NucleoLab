package com.nucleolab.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.cosmos.*;
import com.nucleolab.frontier.FrontierContent;
import com.nucleolab.frontier.NuclearTrophyBlockEntity;
import com.nucleolab.nobel.NobelContent;
import com.nucleolab.physics.cosmos.AntimatterFactorySimulator.ExperimentMode;
import com.nucleolab.physics.cosmos.KilonovaMultimessengerSimulator.CosmicEvent;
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

import static com.nucleolab.cosmos.CosmosContent.*;
import static com.nucleolab.frontier.FrontierContent.*;

/**
 * Walkable 31x11x17 Cosmos, Antimatter & Multimessenger Dome (/nucleolab cosmos_antimatter_dome):
 *  - Left Wing (-10, 10): 1:1 11x9x11 CERN AD/ELENA & ALPHA-g Antihydrogen Gravity Drop Tower
 *  - Center Wing (0, 11): 1:1 13x7x13 LIGO Laser Interferometer & GW170817 Kilonova Lab + Mode-20 Trophy + Barrel
 *  - Right Wing (+10, 10): 1:1 11x9x11 Borexino Solar Core pp-Chain & CNO Fusion Observatory
 * Grants ZERO free discoveries on build.
 */
public final class CosmosAntimatterDomeBuilder {
    private final CommandSourceStack source;
    private final ServerPlayer player;
    private final ServerLevel level;
    private final Direction forward;
    private final Direction right;
    private final BlockPos origin;
    private final Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();

    private CosmosAntimatterDomeBuilder(CommandSourceStack source) throws CommandSyntaxException {
        this.source = source;
        this.player = source.getPlayerOrException();
        this.level = player.serverLevel();
        this.forward = player.getDirection();
        this.right = forward.getClockWise();
        this.origin = player.blockPosition();
    }

    public static int build(CommandSourceStack source) throws CommandSyntaxException {
        return new CosmosAntimatterDomeBuilder(source).execute();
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
        var obs = Blocks.POLISHED_BLACKSTONE.defaultBlockState();
        for (int rx = -15; rx <= 15; rx++) {
            for (int rz = 2; rz <= 16; rz++) {
                boolean rim = Math.abs(rx) == 15 || rz == 2 || rz == 16;
                put(rx, 0, rz, rim ? conc : obs);
            }
        }
        for (int rx : new int[]{-13, -5, 5, 13}) {
            for (int rz : new int[]{3, 15}) put(rx, 1, rz, Blocks.SEA_LANTERN.defaultBlockState());
        }

        var steel = STEEL_LINER_WALL.get().defaultBlockState();
        var cryo = SOLENOID_CRYOSTAT_RING.get().defaultBlockState();

        // LEFT WING (-10, 10): 1:1 11x9x11 CERN ALPHA-g Antihydrogen Vertical Drop Tower
        int lx = -10, lz = 10;
        var adRing = ANTIPROTON_DECELERATOR_RING.get().defaultBlockState();
        for (int y = 1; y <= 8; y++) {
            for (int sx : new int[]{-2, 2}) for (int sz : new int[]{-2, 2}) {
                put(lx + sx, y, lz + sz, (y % 2 == 0) ? adRing : cryo);
            }
            if (y == 4 || y == 8) {
                for (int d = -1; d <= 1; d++) {
                    put(lx + d, y, lz + 2, adRing);
                    put(lx + d, y, lz - 2, adRing);
                }
            }
        }
        put(lx, 1, lz - 4, ANTIMATTER_TRAP_CONSOLE.get().defaultBlockState());

        // CENTER WING (0, 11): 1:1 13x7x13 LIGO L-Shaped Vacuum Interferometer Arms + Trophy + Barrel
        int cx = 0, cz = 11;
        var tube = LIGO_VACUUM_BEAM_TUBE.get().defaultBlockState();
        for (int dx = -4; dx <= 4; dx++) {
            put(cx + dx, 1, cz + 3, tube);
            put(cx + dx, 2, cz + 3, tube);
            if (Math.abs(dx) == 4) { put(cx + dx, 3, cz + 3, steel); put(cx + dx, 4, cz + 3, steel); }
        }
        for (int dz = -2; dz <= 3; dz++) {
            put(cx - 4, 1, cz + dz, tube);
            put(cx - 4, 2, cz + dz, tube);
            put(cx + 4, 1, cz + dz, steel);
            put(cx + 4, 2, cz + dz, tube);
        }
        put(cx, 1, cz - 4, GW_KILONOVA_CONSOLE.get().defaultBlockState());
        put(cx - 2, 1, 5, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
        put(cx + 2, 1, 5, Blocks.GOLD_BLOCK.defaultBlockState());
        put(cx + 2, 2, 5, FrontierContent.NUCLEAR_TROPHY_PEDESTAL.get().defaultBlockState());

        // RIGHT WING (+10, 10): 1:1 11x9x11 Borexino Solar Core Scintillator Sphere & PMT Dome
        int rx0 = 10, rz0 = 10;
        var dome = BOREXINO_SCINTILLATOR_DOME.get().defaultBlockState();
        var pmt = PMT_ARRAY_WALL.get().defaultBlockState();
        for (int y = 1; y <= 6; y++) {
            for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
                double r = Math.hypot(dx, dz);
                if (r >= 2.2 && r <= 3.3 && !(dz == -3 && Math.abs(dx) <= 1 && y <= 2)) {
                    put(rx0 + dx, y, rz0 + dz, (y == 3 || y == 4) ? dome : pmt);
                }
            }
        }
        put(rx0, 1, rz0 - 4, SOLAR_CORE_CONSOLE.get().defaultBlockState());

        CampusDesign.decorate(CampusDesign.Site.COSMOS, blocks, origin, forward);
        if (!PlannedPlacement.place(source, level, blocks)) return 0;

        if (level.getBlockEntity(at(lx, 1, lz - 4)) instanceof AntimatterTrapBlockEntity anti) {
            anti.configure(ExperimentMode.ALPHA_G_GRAVITY_DROP, true, true, true);
            anti.inventory().setStackInSlot(0, new ItemStack(ANTIMATTER_CONTAINMENT_FLASK.get()));
        }
        if (level.getBlockEntity(at(cx, 1, cz - 4)) instanceof GwKilonovaBlockEntity gw) {
            gw.configure(CosmicEvent.GW170817_KILONOVA, true, true, true);
            gw.inventory().setStackInSlot(0, new ItemStack(RPROCESS_KILONOVA_INGOT.get()));
        }
        if (level.getBlockEntity(at(rx0, 1, rz0 - 4)) instanceof SolarCoreBlockEntity sol) {
            sol.configure(16, true, true);
            sol.inventory().setStackInSlot(0, new ItemStack(Blocks.GLOWSTONE));
        }
        if (level.getBlockEntity(at(cx + 2, 2, 5)) instanceof NuclearTrophyBlockEntity trophy) {
            trophy.setHologramMode(20); // Borexino Solar Core Golden Sphere Hologram!
        }
        if (level.getBlockEntity(at(cx - 2, 1, 5)) instanceof BarrelBlockEntity barrel) {
            barrel.setItem(0, new ItemStack(ANTIMATTER_CONTAINMENT_FLASK.get()));
            barrel.setItem(1, new ItemStack(NobelContent.BLUEPRINT_SCALE_INSPECTOR.get()));
            barrel.setItem(2, new ItemStack(RPROCESS_KILONOVA_INGOT.get(), 4));
        }

        var c = at(0, 1, 10);
        source.sendSuccess(() -> Component.translatable("command.nucleolab.cosmos_antimatter_dome",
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
