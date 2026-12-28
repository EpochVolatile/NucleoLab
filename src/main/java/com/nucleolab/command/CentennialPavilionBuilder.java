package com.nucleolab.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.centennial.*;
import com.nucleolab.frontier.FrontierContent;
import com.nucleolab.frontier.NuclearTrophyBlockEntity;
import com.nucleolab.nobel.NobelContent;
import com.nucleolab.physics.centennial.MuographyTomographySimulator.ScanTarget;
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

import static com.nucleolab.centennial.CentennialContent.*;
import static com.nucleolab.frontier.FrontierContent.*;

/**
 * Walkable 29x14x16 Centennial Pavilion of 100 Guided Experiments (/nucleolab centennial_pavilion):
 *  - Left Wing: 1:1 9x9x9 Cosmic-Ray Muography 3-Plane Hodoscope Telescope (ScanPyramids / Volcano / Corium)
 *  - Center Plinth: Commemorative 12-Mode Centennial Golden Crown Atom Trophy + Survival Field Tool Barrel!
 *  - Right Wing: 1:1 9x13x9 Fusion Tritium Breeding (6Li(n,α)T) & 24 K Cryogenic Isotope Distillation Tower
 * Grants ZERO free discoveries on build.
 */
public final class CentennialPavilionBuilder {
    private final CommandSourceStack source;
    private final ServerPlayer player;
    private final ServerLevel level;
    private final Direction forward;
    private final Direction right;
    private final BlockPos origin;
    private final Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();

    private CentennialPavilionBuilder(CommandSourceStack source) throws CommandSyntaxException {
        this.source = source;
        this.player = source.getPlayerOrException();
        this.level = player.serverLevel();
        this.forward = player.getDirection();
        this.right = forward.getClockWise();
        this.origin = player.blockPosition();
    }

    public static int build(CommandSourceStack source) throws CommandSyntaxException {
        return new CentennialPavilionBuilder(source).execute();
    }

    private BlockPos at(int rx, int dy, int rz) {
        return origin.relative(right, rx).above(dy).relative(forward, rz);
    }

    private void put(int rx, int dy, int rz, BlockState st) {
        blocks.put(at(rx, dy, rz), st);
    }

    private int execute() {
        var blocked = checkClearance(-14, 14, 0, 14, 2, 16);
        if (blocked != null) {
            source.sendFailure(Component.translatable("command.nucleolab.blocked",
                    blocked.getX(), blocked.getY(), blocked.getZ()));
            return 0;
        }
        var conc = RadiationContent.CONCRETE.get().defaultBlockState();
        var quartz = Blocks.SMOOTH_QUARTZ.defaultBlockState();
        for (int rx = -14; rx <= 14; rx++) {
            for (int rz = 2; rz <= 15; rz++) {
                boolean rim = Math.abs(rx) == 14 || rz == 2 || rz == 15;
                put(rx, 0, rz, rim ? conc : quartz);
            }
        }
        for (int rx : new int[]{-12, -3, 3, 12}) {
            for (int rz : new int[]{3, 14}) put(rx, 1, rz, Blocks.SEA_LANTERN.defaultBlockState());
        }

        // LEFT WING (-9, 10): 1:1 9x9x9 Cosmic-Ray Muography 3-Plane Hodoscope Telescope
        int lx = -9, lz = 10;
        for (int sx : new int[]{-3, 3}) for (int sz : new int[]{-3, 3}) {
            for (int y = 1; y <= 8; y++) put(lx + sx, y, lz + sz, STEEL_LINER_WALL.get().defaultBlockState());
        }
        for (int y : new int[]{2, 5, 8}) {
            for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
                if (Math.abs(dx) == 2 || Math.abs(dz) == 2) put(lx + dx, y, lz + dz, MUON_HODOSCOPE_PLANE.get().defaultBlockState());
            }
        }
        put(lx, 1, lz - 4, MUOGRAPHY_SCANNER_CONSOLE.get().defaultBlockState());

        // CENTER PLINTH (0, 9): Centennial 100-Experiment Golden Crown Trophy Pedestal + Field Tool Barrel!
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) put(dx, 1, 9 + dz, Blocks.GOLD_BLOCK.defaultBlockState());
        put(0, 2, 9, FrontierContent.NUCLEAR_TROPHY_PEDESTAL.get().defaultBlockState());
        put(0, 1, 6, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));

        // RIGHT WING (+9, 10): 1:1 9x13x9 Cryogenic 24 K Tritium Distillation Tower
        int rx0 = 9, rz0 = 10;
        for (int y = 1; y <= 12; y++) {
            for (int sx : new int[]{-2, 2}) for (int sz : new int[]{-2, 2}) put(rx0 + sx, y, rz0 + sz, STEEL_LINER_WALL.get().defaultBlockState());
            if (y % 2 == 1) {
                put(rx0 - 1, y, rz0 + 1, CRYO_DISTILLATION_COLUMN.get().defaultBlockState());
                put(rx0 + 1, y, rz0 + 1, CRYO_DISTILLATION_COLUMN.get().defaultBlockState());
                put(rx0, y, rz0 + 2, CRYO_DISTILLATION_COLUMN.get().defaultBlockState());
            } else {
                put(rx0, y, rz0 - 1, SOLENOID_CRYOSTAT_RING.get().defaultBlockState());
            }
        }
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) put(rx0 + dx, 13, rz0 + dz, CRYO_DISTILLATION_COLUMN.get().defaultBlockState());
        put(rx0, 1, rz0 - 3, TRITIUM_FUEL_PLANT_CONSOLE.get().defaultBlockState());

        CampusDesign.decorate(CampusDesign.Site.CENTENNIAL, blocks, origin, forward);
        if (!PlannedPlacement.place(source, level, blocks)) return 0;

        if (level.getBlockEntity(at(lx, 1, lz - 4)) instanceof MuographyScannerBlockEntity mu) {
            mu.configure(ScanTarget.KHUFU_PYRAMID_VOID, true, 30);
            mu.inventory().setStackInSlot(0, new ItemStack(Blocks.SANDSTONE));
        }
        if (level.getBlockEntity(at(0, 2, 9)) instanceof NuclearTrophyBlockEntity trophy) {
            trophy.setHologramMode(11); // Centennial 100-Experiment Golden Crown Atom!
        }
        if (level.getBlockEntity(at(rx0, 1, rz0 - 3)) instanceof TritiumFuelPlantBlockEntity tp) {
            tp.configure(80, true, 24, true);
            tp.inventory().setStackInSlot(0, new ItemStack(LI6_BREEDER_PEBBLE.get(), 4));
        }
        if (level.getBlockEntity(at(0, 1, 6)) instanceof BarrelBlockEntity barrel) {
            barrel.setItem(0, new ItemStack(MUON_POCKET_SCANNER.get()));
            barrel.setItem(1, new ItemStack(NobelContent.BLUEPRINT_SCALE_INSPECTOR.get()));
            barrel.setItem(2, new ItemStack(LI6_BREEDER_PEBBLE.get(), 8));
            barrel.setItem(3, SampleContent.sample("li6"));
            barrel.setItem(4, SampleContent.sample("he4"));
            barrel.setItem(5, SampleContent.sample("h3"));
        }

        var c = at(0, 1, 7);
        source.sendSuccess(() -> Component.translatable("command.nucleolab.centennial_pavilion", c.getX(), c.getY(), c.getZ()), false);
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
