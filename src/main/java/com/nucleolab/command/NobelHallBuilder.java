package com.nucleolab.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.frontier.FrontierContent;
import com.nucleolab.nobel.*;
import com.nucleolab.physics.nobel.BubbleChamberSimulator.BubbleEventKind;
import com.nucleolab.physics.nobel.SolarNeutrinoSimulator.ObservatoryMode;
import com.nucleolab.physics.nobel.SolarNeutrinoSimulator.RingChannel;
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
import static com.nucleolab.nobel.NobelContent.*;

/**
 * Walkable 29x19x16 Nobel Hall of Nuclear & Particle Physics (/nucleolab nobel_hall):
 *  - Left Wing: 1:1 7x7x7 Superconducting Liquid-H2 Bubble Chamber (Pair Production, Λ0 Vee & Gargamelle NC)
 *  - Center Vault: 1:1 13x13x13 Super-Kamiokande / SNO Heavy-Water Golden PMT Cherenkov Tank
 *  - Right Wing: 1:1 7x19x7 Pound–Rebka Harvard Mössbauer Gravitational Redshift Tower + Blueprint Scale Inspector Barrel!
 * Grants ZERO free discoveries on build.
 */
public final class NobelHallBuilder {
    private final CommandSourceStack source;
    private final ServerPlayer player;
    private final ServerLevel level;
    private final Direction forward;
    private final Direction right;
    private final BlockPos origin;
    private final Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();

    private NobelHallBuilder(CommandSourceStack source) throws CommandSyntaxException {
        this.source = source;
        this.player = source.getPlayerOrException();
        this.level = player.serverLevel();
        this.forward = player.getDirection();
        this.right = forward.getClockWise();
        this.origin = player.blockPosition();
    }

    public static int build(CommandSourceStack source) throws CommandSyntaxException {
        return new NobelHallBuilder(source).execute();
    }

    private BlockPos at(int rx, int dy, int rz) {
        return origin.relative(right, rx).above(dy).relative(forward, rz);
    }

    private void put(int rx, int dy, int rz, BlockState st) {
        blocks.put(at(rx, dy, rz), st);
    }

    private int execute() {
        var blocked = checkClearance(-14, 14, 0, 19, 2, 18);
        if (blocked != null) {
            source.sendFailure(Component.translatable("command.nucleolab.blocked",
                    blocked.getX(), blocked.getY(), blocked.getZ()));
            return 0;
        }
        var floor = RadiationContent.CONCRETE.get().defaultBlockState();
        var quartz = Blocks.SMOOTH_QUARTZ.defaultBlockState();
        for (int rx = -14; rx <= 14; rx++) {
            for (int rz = 2; rz <= 17; rz++) {
                boolean rim = Math.abs(rx) == 14 || rz == 2 || rz == 17;
                put(rx, 0, rz, rim ? floor : quartz);
            }
        }
        for (int rx : new int[]{-12, -5, 5, 12}) {
            for (int rz : new int[]{3, 16}) put(rx, 1, rz, Blocks.SEA_LANTERN.defaultBlockState());
        }

        // LEFT WING (-10, 10): 1:1 7x7x7 Superconducting Liquid-H2 Bubble Chamber
        int lx = -10, lz = 10;
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (Math.abs(dx) != 2 && Math.abs(dz) != 2) continue;
                for (int y = 1; y <= 6; y++) {
                    if (y == 1 || y == 6) put(lx + dx, y, lz + dz, SOLENOID_CRYOSTAT_RING.get().defaultBlockState());
                    else put(lx + dx, y, lz + dz, dz <= 0 ? BUBBLE_CHAMBER_WINDOW.get().defaultBlockState() : STEEL_LINER_WALL.get().defaultBlockState());
                }
            }
        }
        put(lx, 1, lz - 3, BUBBLE_CHAMBER_CONSOLE.get().defaultBlockState());

        // CENTER VAULT (0, 11): 1:1 Super-K / SNO Golden PMT Cherenkov Cylinder
        int cz = 11;
        com.nucleolab.frontier.MonumentalLayout.campus(
                com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind.SUPER_K_TANK_1TO1)
                .blocks().forEach((p, state) -> put(p.getX(), p.getY(), p.getZ(), state));

        // RIGHT WING (+10, 10): 1:1 19-Meter Pound–Rebka Gravitational Redshift Mössbauer Tower
        int rx0 = 10, rz0 = 10;
        for (int y = 1; y <= 18; y++) {
            for (int sx : new int[]{-2, 2}) for (int sz : new int[]{-2, 2}) put(rx0 + sx, y, rz0 + sz, STEEL_LINER_WALL.get().defaultBlockState());
            if (y % 2 == 1) {
                put(rx0 - 1, y, rz0 + 1, MOSSBAUER_TOWER_COLUMN.get().defaultBlockState());
                put(rx0 + 1, y, rz0 + 1, MOSSBAUER_TOWER_COLUMN.get().defaultBlockState());
                put(rx0, y, rz0 + 2, MOSSBAUER_TOWER_COLUMN.get().defaultBlockState());
            }
        }
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) put(rx0 + dx, 19, rz0 + dz, MOSSBAUER_TOWER_COLUMN.get().defaultBlockState());
        put(rx0, 1, rz0 - 2, MOSSBAUER_GRAVITY_TOWER.get().defaultBlockState());

        // Supply barrel with 1:1 Scale Inspector & Nobel Sources
        put(5, 1, 5, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));

        CampusDesign.decorate(CampusDesign.Site.NOBEL, blocks, origin, forward);
        if (!PlannedPlacement.place(source, level, blocks)) return 0;

        if (level.getBlockEntity(at(lx, 1, lz - 3)) instanceof BubbleChamberBlockEntity bc) {
            bc.configure(BubbleEventKind.PAIR_PRODUCTION_EE, 27, true, 2.5);
            bc.inventory().setStackInSlot(0, new ItemStack(FrontierContent.LIQUID_HYDROGEN_TANK.get()));
        }
        if (level.getBlockEntity(at(0, 1, cz - 5)) instanceof SolarNeutrinoBlockEntity sn) {
            sn.configure(ObservatoryMode.SUPER_KAMIOKANDE_H2O, RingChannel.MUON_SHARP_RING, true, 180);
            sn.inventory().setStackInSlot(0, new ItemStack(HEAVY_WATER_D2O_DRUM.get()));
            sn.inventory().setStackInSlot(1, new ItemStack(HEAVY_WATER_D2O_DRUM.get()));
        }
        if (level.getBlockEntity(at(rx0, 1, rz0 - 2)) instanceof MossbauerTowerBlockEntity mt) {
            mt.configure(true, 19, 0.62, false);
            mt.inventory().setStackInSlot(0, new ItemStack(CO57_MOSSBAUER_FOIL.get()));
        }
        if (level.getBlockEntity(at(5, 1, 5)) instanceof BarrelBlockEntity barrel) {
            barrel.setItem(0, new ItemStack(BLUEPRINT_SCALE_INSPECTOR.get()));
            barrel.setItem(1, new ItemStack(FrontierContent.LIQUID_HYDROGEN_TANK.get(), 4));
            barrel.setItem(2, new ItemStack(HEAVY_WATER_D2O_DRUM.get(), 4));
            barrel.setItem(3, new ItemStack(CO57_MOSSBAUER_FOIL.get(), 4));
            barrel.setItem(4, SampleContent.sample("co57"));
            barrel.setItem(5, SampleContent.sample("bi209"));
            barrel.setItem(6, SampleContent.sample("ar39"));
        }

        var c = at(0, 1, 6);
        source.sendSuccess(() -> Component.translatable("command.nucleolab.nobel_hall", c.getX(), c.getY(), c.getZ()), false);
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
