package com.nucleolab.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.frontier.FrontierContent;
import com.nucleolab.frontier.NuclearTrophyBlockEntity;
import com.nucleolab.nobel.NobelContent;
import com.nucleolab.physics.quantumbio.NuclearMriSimulator.PulseSequence;
import com.nucleolab.physics.quantumbio.RadiobiologyLetSimulator.RadiationBeam;
import com.nucleolab.physics.quantumbio.ThoriumNuclearClockSimulator.ClockReference;
import com.nucleolab.quantumbio.*;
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
import static com.nucleolab.quantumbio.QuantumBioContent.*;

/**
 * Walkable 31x11x17 Quantum & Bio-Nuclear Frontiers Wing (/nucleolab quantum_bio_wing):
 *  - Left Wing (-10, 10): 1:1 11x9x11 Clinical 3.0 Tesla Superconducting MRI / NMR Scanner Suite
 *  - Center Wing (0, 11): 1:1 11x9x11 Heavy-Ion Radiobiology & DNA LET/RBE/OER Microbeam Lab + Mode-29 Trophy + Barrel
 *  - Right Wing (+10, 10): 1:1 11x9x11 Thorium-229 (8.3557 eV, 148.38 nm) VUV Nuclear Optical Clock Chamber
 * Grants ZERO free discoveries on build.
 */
public final class QuantumBioWingBuilder {
    private final CommandSourceStack source;
    private final ServerPlayer player;
    private final ServerLevel level;
    private final Direction forward;
    private final Direction right;
    private final BlockPos origin;
    private final Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();

    private QuantumBioWingBuilder(CommandSourceStack source) throws CommandSyntaxException {
        this.source = source;
        this.player = source.getPlayerOrException();
        this.level = player.serverLevel();
        this.forward = player.getDirection();
        this.right = forward.getClockWise();
        this.origin = player.blockPosition();
    }

    public static int build(CommandSourceStack source) throws CommandSyntaxException {
        return new QuantumBioWingBuilder(source).execute();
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
        var white = Blocks.WHITE_CONCRETE.defaultBlockState();
        for (int rx = -15; rx <= 15; rx++) {
            for (int rz = 2; rz <= 16; rz++) {
                boolean rim = Math.abs(rx) == 15 || rz == 2 || rz == 16;
                put(rx, 0, rz, rim ? conc : white);
            }
        }
        for (int rx : new int[]{-13, -5, 5, 13}) {
            for (int rz : new int[]{3, 15}) put(rx, 1, rz, Blocks.SEA_LANTERN.defaultBlockState());
        }

        var steel = STEEL_LINER_WALL.get().defaultBlockState();
        var cryo = SOLENOID_CRYOSTAT_RING.get().defaultBlockState();

        // LEFT WING (-10, 10): 1:1 11x9x11 Clinical 3.0 T Superconducting MRI / NMR Scanner Suite
        int lx = -10, lz = 10;
        var mri = SUPERCONDUCTING_MRI_BORE.get().defaultBlockState();
        for (int y = 1; y <= 6; y++) {
            for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
                double r = Math.hypot(dx, dz);
                if (r >= 2.2 && r <= 3.3 && !(dz == -3 && Math.abs(dx) <= 1 && y <= 2)) {
                    put(lx + dx, y, lz + dz, (y <= 4) ? mri : cryo);
                }
            }
        }
        put(lx, 1, lz - 4, MRI_NMR_CONSOLE.get().defaultBlockState());

        // CENTER WING (0, 11): 1:1 11x9x11 Heavy-Ion Radiobiology LET/RBE Microbeam Lab + Mode-29 Trophy + Barrel
        int cx = 0, cz = 11;
        var bioWall = MICROBEAM_CELL_CHAMBER.get().defaultBlockState();
        for (int y = 1; y <= 6; y++) {
            for (int dx = -3; dx <= 3; dx++) for (int dz = -2; dz <= 2; dz++) {
                boolean rim = Math.abs(dx) == 3 || Math.abs(dz) == 2;
                if (rim && !(dz == -2 && Math.abs(dx) <= 1 && y <= 2)) {
                    put(cx + dx, y, cz + dz, (y == 3 || y == 4) ? bioWall : steel);
                }
            }
        }
        put(cx, 1, cz - 4, RADIOBIOLOGY_LAB_CONSOLE.get().defaultBlockState());
        put(cx - 2, 1, 5, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
        put(cx + 2, 1, 5, Blocks.GOLD_BLOCK.defaultBlockState());
        put(cx + 2, 2, 5, FrontierContent.NUCLEAR_TROPHY_PEDESTAL.get().defaultBlockState());

        // RIGHT WING (+10, 10): 1:1 11x9x11 Thorium-229 (8.3557 eV, 148.38 nm) VUV Nuclear Optical Clock
        int rx0 = 10, rz0 = 10;
        var clkWall = TH229_VUV_CAVITY_WALL.get().defaultBlockState();
        for (int y = 1; y <= 6; y++) {
            for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
                boolean wall = Math.abs(dx) == 3 || Math.abs(dz) == 3;
                if (wall && !(dz == -3 && Math.abs(dx) <= 1 && y <= 2)) {
                    put(rx0 + dx, y, rz0 + dz, (y <= 4) ? clkWall : cryo);
                }
            }
        }
        put(rx0, 1, rz0 - 4, NUCLEAR_CLOCK_CONSOLE.get().defaultBlockState());

        CampusDesign.decorate(CampusDesign.Site.BIO, blocks, origin, forward);
        if (!PlannedPlacement.place(source, level, blocks)) return 0;

        if (level.getBlockEntity(at(lx, 1, lz - 4)) instanceof NuclearMriBlockEntity mriBe) {
            mriBe.configure(PulseSequence.T1_WEIGHTED, 3.0, true, true, true);
            mriBe.inventory().setStackInSlot(0, new ItemStack(GAUSS_MAGNETOMETER_WAND.get()));
        }
        if (level.getBlockEntity(at(cx, 1, cz - 4)) instanceof RadiobiologyLabBlockEntity bioBe) {
            bioBe.configure(RadiationBeam.CARBON12_ION, true, true, true);
        }
        if (level.getBlockEntity(at(rx0, 1, rz0 - 4)) instanceof ThoriumClockBlockEntity clkBe) {
            clkBe.configure(ClockReference.THORIUM229_NUCLEAR, true, true, true, true);
            clkBe.inventory().setStackInSlot(0, new ItemStack(TH229_CAF2_CRYSTAL.get(), 2));
        }
        if (level.getBlockEntity(at(cx + 2, 2, 5)) instanceof NuclearTrophyBlockEntity trophy) {
            trophy.setHologramMode(29); // Mode #30: Thorium-229 148.38 nm VUV Nuclear Clock Hologram!
        }
        if (level.getBlockEntity(at(cx - 2, 1, 5)) instanceof BarrelBlockEntity barrel) {
            barrel.setItem(0, new ItemStack(GAUSS_MAGNETOMETER_WAND.get()));
            barrel.setItem(1, new ItemStack(NobelContent.BLUEPRINT_SCALE_INSPECTOR.get()));
            barrel.setItem(2, new ItemStack(TH229_CAF2_CRYSTAL.get(), 4));
        }

        var c = at(0, 1, 10);
        source.sendSuccess(() -> Component.translatable("command.nucleolab.quantum_bio_wing",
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
