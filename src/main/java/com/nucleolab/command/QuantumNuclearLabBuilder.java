package com.nucleolab.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.nobel.NobelContent;
import com.nucleolab.physics.quantum.BindingEnergySimulator.ReactionChannel;
import com.nucleolab.physics.quantum.PenningTrapSimulator.TrappedIon;
import com.nucleolab.quantum.*;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import static com.nucleolab.frontier.FrontierContent.*;
import static com.nucleolab.quantum.QuantumContent.*;

/**
 * Walkable 27x10x13 Quantum & Precision Nuclear Physics Institute (/nucleolab quantum_nuclear_lab):
 *  - Left Bay: Bethe–Weizsäcker SEMF Nuclear Binding Energy & Iron-Wall Simulator Bench
 *  - Center Bay: 1:1 7x7x7 Superconducting 7-Tesla Cryogenic Penning Trap Spectrometer
 *  - Right Bay: 1:1 7x7x7 Chien-Shiung Wu 10 mK Co-60 Parity Violation Adiabatic Cryostat + Emergency ALARA Kit Barrel!
 * Grants ZERO free discoveries on build.
 */
public final class QuantumNuclearLabBuilder {
    private final CommandSourceStack source;
    private final ServerPlayer player;
    private final ServerLevel level;
    private final Direction forward;
    private final Direction right;
    private final BlockPos origin;
    private final Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();

    private QuantumNuclearLabBuilder(CommandSourceStack source) throws CommandSyntaxException {
        this.source = source;
        this.player = source.getPlayerOrException();
        this.level = player.serverLevel();
        this.forward = player.getDirection();
        this.right = forward.getClockWise();
        this.origin = player.blockPosition();
    }

    public static int build(CommandSourceStack source) throws CommandSyntaxException {
        return new QuantumNuclearLabBuilder(source).execute();
    }

    private BlockPos at(int rx, int dy, int rz) {
        return origin.relative(right, rx).above(dy).relative(forward, rz);
    }

    private void put(int rx, int dy, int rz, BlockState st) {
        blocks.put(at(rx, dy, rz), st);
    }

    private int execute() {
        var blocked = checkClearance(-13, 13, 0, 9, 2, 14);
        if (blocked != null) {
            source.sendFailure(Component.translatable("command.nucleolab.blocked",
                    blocked.getX(), blocked.getY(), blocked.getZ()));
            return 0;
        }
        var conc = RadiationContent.CONCRETE.get().defaultBlockState();
        var quartz = Blocks.SMOOTH_QUARTZ.defaultBlockState();
        for (int rx = -13; rx <= 13; rx++) {
            for (int rz = 2; rz <= 13; rz++) {
                boolean rim = Math.abs(rx) == 13 || rz == 2 || rz == 13;
                put(rx, 0, rz, rim ? conc : quartz);
            }
        }
        for (int rx : new int[]{-11, -4, 4, 11}) {
            for (int rz : new int[]{3, 12}) put(rx, 1, rz, Blocks.SEA_LANTERN.defaultBlockState());
        }

        // LEFT BAY (-9, 8): Bethe–Weizsäcker SEMF Nuclear Binding Energy Curve Lab
        for (int dx = -1; dx <= 1; dx++) put(-9 + dx, 1, 9, Blocks.QUARTZ_BLOCK.defaultBlockState());
        put(-9, 1, 7, BINDING_ENERGY_BENCH.get().defaultBlockState());

        // CENTER BAY (0, 9): 1:1 7x7x7 Superconducting 7 T Penning Trap Mass Spectrometer
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (Math.abs(dx) != 2 && Math.abs(dz) != 2) continue;
                for (int y = 1; y <= 6; y++) {
                    if (dz == -2 && Math.abs(dx) <= 1 && y <= 3) continue;
                    put(dx, y, 9 + dz, (y == 3 || y == 4) ? PENNING_ELECTRODE_RING.get().defaultBlockState()
                            : (y == 1 || y == 6 ? SOLENOID_CRYOSTAT_RING.get().defaultBlockState()
                            : STEEL_LINER_WALL.get().defaultBlockState()));
                }
            }
        }
        put(0, 1, 6, PENNING_TRAP_SPECTROMETER.get().defaultBlockState());

        // RIGHT BAY (+9, 9): 1:1 7x7x7 Chien-Shiung Wu 10 mK Co-60 Parity Cryostat
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (Math.abs(dx) != 2 && Math.abs(dz) != 2) continue;
                for (int y = 1; y <= 6; y++) {
                    if (dz == -2 && Math.abs(dx) <= 1 && y <= 3) continue;
                    put(9 + dx, y, 9 + dz, (y == 1 || y == 6)
                            ? SOLENOID_CRYOSTAT_RING.get().defaultBlockState()
                            : ADIABATIC_CRYOSTAT_WALL.get().defaultBlockState());
                }
            }
        }
        put(9, 1, 6, WU_PARITY_CRYOSTAT.get().defaultBlockState());

        // Supply Barrel (ALARA Emergency Kit, CMN Cryo Crystal, Scale Inspector & Core Samples)
        put(-5, 1, 5, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));

        CampusDesign.decorate(CampusDesign.Site.QUANTUM, blocks, origin, forward);
        if (!PlannedPlacement.place(source, level, blocks)) return 0;

        if (level.getBlockEntity(at(-9, 1, 7)) instanceof BindingEnergyBlockEntity be) {
            be.configure(ReactionChannel.DT_FUSION);
            be.inventory().setStackInSlot(0, SampleContent.sample("fe56"));
        }
        if (level.getBlockEntity(at(0, 1, 6)) instanceof PenningTrapBlockEntity pt) {
            pt.configure(TrappedIon.LI11_HALO, 7.0, true, true, 0);
            pt.inventory().setStackInSlot(0, SampleContent.sample("li11"));
        }
        if (level.getBlockEntity(at(9, 1, 6)) instanceof WuParityBlockEntity wu) {
            wu.configure(10, 1);
            wu.inventory().setStackInSlot(0, SampleContent.sample("co60"));
            wu.inventory().setStackInSlot(1, new ItemStack(CMN_CRYO_CRYSTAL.get()));
        }
        if (level.getBlockEntity(at(-5, 1, 5)) instanceof BarrelBlockEntity barrel) {
            barrel.setItem(0, new ItemStack(NUCLEAR_EMERGENCY_KIT.get(), 4));
            barrel.setItem(1, new ItemStack(CMN_CRYO_CRYSTAL.get(), 4));
            barrel.setItem(2, new ItemStack(NobelContent.BLUEPRINT_SCALE_INSPECTOR.get()));
            barrel.setItem(3, SampleContent.sample("co60"));
            barrel.setItem(4, SampleContent.sample("li11"));
            barrel.setItem(5, SampleContent.sample("fe56"));
        }

        var c = at(0, 1, 6);
        source.sendSuccess(() -> Component.translatable("command.nucleolab.quantum_nuclear_lab", c.getX(), c.getY(), c.getZ()), false);
        return 1;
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
}
