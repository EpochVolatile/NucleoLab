package com.nucleolab.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.applied.*;
import com.nucleolab.nobel.NobelContent;
import com.nucleolab.physics.applied.GammaSterilizationSimulator.ProductBatch;
import com.nucleolab.physics.applied.RadonSafetySimulator.BedrockType;
import com.nucleolab.physics.applied.RtgThermoelectricSimulator.ConverterType;
import com.nucleolab.physics.applied.RtgThermoelectricSimulator.RtgIsotope;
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

import static com.nucleolab.applied.AppliedContent.*;
import static com.nucleolab.frontier.FrontierContent.*;

/**
 * Walkable 29x10x16 Applied Nuclear Industry & Home Safety Park (/nucleolab applied_nuclear_park):
 *  - Left Wing: 1:1 11x9x11 Industrial Co-60 Panoramic Gamma Sterilization Maze Bunker (25 kGy Medical & 3 kGy Food = 0 Bq!)
 *  - Center Bay: Indoor Radon-222 Granite Basement Mitigation & Lung-Dose ALARA Lab
 *  - Right Wing: 1:1 9x7x9 Interplanetary MMRTG & Free-Piston Stirling Thermal-Vacuum Test Chamber + Ir-192 Camera Barrel!
 * Grants ZERO free discoveries on build.
 */
public final class AppliedNuclearParkBuilder {
    private final CommandSourceStack source;
    private final ServerPlayer player;
    private final ServerLevel level;
    private final Direction forward;
    private final Direction right;
    private final BlockPos origin;
    private final Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();

    private AppliedNuclearParkBuilder(CommandSourceStack source) throws CommandSyntaxException {
        this.source = source;
        this.player = source.getPlayerOrException();
        this.level = player.serverLevel();
        this.forward = player.getDirection();
        this.right = forward.getClockWise();
        this.origin = player.blockPosition();
    }

    public static int build(CommandSourceStack source) throws CommandSyntaxException {
        return new AppliedNuclearParkBuilder(source).execute();
    }

    private BlockPos at(int rx, int dy, int rz) {
        return origin.relative(right, rx).above(dy).relative(forward, rz);
    }

    private void put(int rx, int dy, int rz, BlockState st) {
        blocks.put(at(rx, dy, rz), st);
    }

    private int execute() {
        var blocked = checkClearance(-14, 14, 0, 9, 2, 16);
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

        // LEFT WING (-9, 10): 1:1 Industrial Co-60 Panoramic Gamma Sterilization Maze Bunker
        int lx = -9, lz = 10;
        com.nucleolab.frontier.MonumentalLayout.campus(
                com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind.GAMMA_BUNKER_1TO1)
                .blocks().forEach((p, state) -> put(p.getX(), p.getY(), p.getZ(), state));

        // CENTER BAY (0, 9): Indoor Radon-222 Granite Basement Mitigation Bench + Test Inspection Wall
        for (int dx = -1; dx <= 1; dx++) put(dx, 1, 10, Blocks.GRANITE.defaultBlockState());
        put(0, 1, 8, RADON_MITIGATION_BENCH.get().defaultBlockState());
        // Hollow pipe wall behind Radon bench so players can test the Ir-192 Gamma Radiography Camera!
        for (int dx = -1; dx <= 1; dx++) {
            put(dx, 1, 12, Blocks.IRON_BLOCK.defaultBlockState());
            put(dx, 2, 12, Blocks.IRON_BLOCK.defaultBlockState());
        }

        // RIGHT WING (+9, 10): 1:1 9x7x9 Interplanetary MMRTG Thermal-Vacuum Test Chamber
        int rx0 = 9, rz0 = 10;
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                if (Math.abs(dx) != 3 && Math.abs(dz) != 3) continue;
                for (int y = 1; y <= 6; y++) {
                    if (dz == -3 && Math.abs(dx) <= 1 && y <= 3) continue;
                    put(rx0 + dx, y, rz0 + dz, (y == 3 || y == 4) && Math.abs(dx) == 3
                            ? SPACE_RADIATOR_PANEL.get().defaultBlockState()
                            : THERMAL_VAC_CHAMBER_WALL.get().defaultBlockState());
                }
            }
        }
        put(rx0, 1, rz0 - 4, SPACE_RTG_BAY_CONSOLE.get().defaultBlockState());

        // Supply Barrel (Ir-192 Radiography Camera, GPHS Pu-238, Scale Inspector & Samples)
        put(4, 1, 5, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));

        CampusDesign.decorate(CampusDesign.Site.INDUSTRY, blocks, origin, forward);
        if (!PlannedPlacement.place(source, level, blocks)) return 0;

        if (level.getBlockEntity(at(lx, 1, lz - 5)) instanceof IndustrialIrradiatorBlockEntity ir) {
            ir.configure(ProductBatch.MEDICAL_SYRINGE_STERILE, true, true, 2.5);
            ir.inventory().setStackInSlot(0, SampleContent.sample("co60"));
        }
        if (level.getBlockEntity(at(0, 1, 8)) instanceof RadonMitigationBlockEntity rn) {
            rn.configure(BedrockType.URANIFEROUS_GRANITE, false, false, false);
            rn.inventory().setStackInSlot(0, SampleContent.sample("rn222"));
        }
        if (level.getBlockEntity(at(rx0, 1, rz0 - 4)) instanceof SpaceRtgBayBlockEntity bay) {
            bay.configure(RtgIsotope.PU238_SPACE, ConverterType.THERMOELECTRIC_SEEBECK, true, 45);
            bay.inventory().setStackInSlot(0, new ItemStack(GPHS_PU238_MODULE.get()));
        }
        if (level.getBlockEntity(at(4, 1, 5)) instanceof BarrelBlockEntity barrel) {
            barrel.setItem(0, new ItemStack(GAMMA_RADIOGRAPHY_CAMERA.get()));
            barrel.setItem(1, new ItemStack(GPHS_PU238_MODULE.get(), 4));
            barrel.setItem(2, new ItemStack(NobelContent.BLUEPRINT_SCALE_INSPECTOR.get()));
            barrel.setItem(3, SampleContent.sample("co60"));
            barrel.setItem(4, SampleContent.sample("po210"));
            barrel.setItem(5, SampleContent.sample("ir192"));
        }

        var c = at(0, 1, 7);
        source.sendSuccess(() -> Component.translatable("command.nucleolab.applied_nuclear_park", c.getX(), c.getY(), c.getZ()), false);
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
