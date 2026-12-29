package com.nucleolab.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.accelerator.AcceleratorContent;
import com.nucleolab.apps.AppsContent;
import com.nucleolab.frontier.FrontierContent;
import com.nucleolab.frontier.NuclearTrophyBlockEntity;
import com.nucleolab.medicine.*;
import com.nucleolab.physics.medicine.NeutronCrossSectionSimulator.TargetIsotope;
import com.nucleolab.physics.medicine.PetSpectTomographSimulator.ImagingModality;
import com.nucleolab.physics.medicine.PetSpectTomographSimulator.PetCrystal;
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

import static com.nucleolab.medicine.MedicineContent.*;

/**
 * Walkable 27x32x8 Nuclear Medicine, Cross-Section Physics & Senior Operator Training Center (/nucleolab nuclear_medicine_center):
 *  - Left Wing: True 1:1 7x5x9 Clinical TOF PET/CT Suite + SPECT Gamma Camera Comparison Station
 *  - Center Hall: Neutron Cross-Section & Breit-Wigner Doppler Broadening Lab (U-238 / Xe-135 / Gd-157 / C-12)
 *  - Right Wing: Nuclear Control Room Emergency Operating Procedure (EOP) Drill Simulator + SRO License Hall
 * Checks unobstructed clearance before placing blocks and grants ZERO free discoveries!
 */
public final class NuclearMedicineCenterBuilder {
    private final CommandSourceStack source;
    private final ServerPlayer player;
    private final ServerLevel level;
    private final Direction forward;
    private final Direction right;
    private final BlockPos origin;
    private final Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();

    private NuclearMedicineCenterBuilder(CommandSourceStack source) throws CommandSyntaxException {
        this.source = source;
        this.player = source.getPlayerOrException();
        this.level = player.serverLevel();
        this.forward = player.getDirection();
        this.right = forward.getClockWise();
        this.origin = player.blockPosition();
    }

    public static int build(CommandSourceStack source) throws CommandSyntaxException {
        return new NuclearMedicineCenterBuilder(source).execute();
    }

    private BlockPos at(int rx, int dy, int rz) {
        return origin.relative(right, rx).above(dy).relative(forward, rz);
    }

    private void put(int rx, int dy, int rz, BlockState st) {
        blocks.put(at(rx, dy, rz), st);
    }

    private int execute() throws CommandSyntaxException {
        var blocked = checkClearance(-13, 13, 0, 7, 2, 33);
        if (blocked != null) {
            source.sendFailure(Component.translatable("command.nucleolab.blocked",
                    blocked.getX(), blocked.getY(), blocked.getZ()));
            return 0;
        }
        var floor = Blocks.SMOOTH_QUARTZ.defaultBlockState();
        var trim = RadiationContent.CONCRETE.get().defaultBlockState();
        for (int rx = -13; rx <= 13; rx++) {
            for (int rz = 2; rz <= 17; rz++) {
                boolean rim = Math.abs(rx) == 13 || rz == 2 || rz == 17;
                put(rx, 0, rz, rim ? trim : floor);
            }
        }
        for (int rx : new int[]{-11, -4, 4, 11}) {
            for (int rz : new int[]{4, 15}) put(rx, 1, rz, Blocks.SEA_LANTERN.defaultBlockState());
        }

        // LEFT WING (-8, 10): True 1:1 7x5x9 Clinical TOF PET/CT Imaging Suite + SPECT Comparison Console!
        int cx = -8, cz = 10;
        var petPlan=com.nucleolab.frontier.ClassroomLayout.of(
                com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind.PET_CT_SUITE_1TO1);
        petPlan.blocks().forEach((p,state)->{
            var oriented=state.getBlock() instanceof com.nucleolab.machine.ArcSection
                    ?state.setValue(com.nucleolab.machine.ArcSection.FACE,forward):state;
            put(cx+p.getX(),p.getY(),cz-petPlan.centerZ()+p.getZ(),oriented);
        });
        put(-8, 1, 5, PET_CT_SCANNER_CONSOLE.get().defaultBlockState()); // SPECT comparison desk!

        // CENTER HALL (0, 8): Neutron Cross-Section & Breit-Wigner Doppler Broadening Bench + Xe-135 Comparison Bench
        put(0, 1, 8, NEUTRON_CROSS_SECTION_BENCH.get().defaultBlockState());
        put(0, 1, 12, NEUTRON_CROSS_SECTION_BENCH.get().defaultBlockState());

        // RIGHT WING (+8, 8): Control Room Emergency Operating Procedure (EOP) Drill Simulator + Trophy Hall + Supplies
        put(8, 1, 8, EMERGENCY_DRILL_CONSOLE.get().defaultBlockState());
        put(8, 1, 12, FrontierContent.NUCLEAR_QUIZ_TERMINAL.get().defaultBlockState());
        put(11, 1, 8, FrontierContent.NUCLEAR_TROPHY_PEDESTAL.get().defaultBlockState());
        put(11, 1, 12, FrontierContent.NUCLEAR_TROPHY_PEDESTAL.get().defaultBlockState());
        put(5, 1, 6, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));

        CampusDesign.decorate(CampusDesign.Site.MEDICINE, blocks, origin, forward);
        var finish=ResearchCampus.compactClinic(source,blocks);
        if (!PlannedPlacement.place(source, level, blocks)) return 0;
        return PlannedPlacement.finish(() -> {
            finish.run();

            // Preload clinical tracers, nuclide samples & supply barrel (ZERO free discoveries!)
            if (level.getBlockEntity(at(cx, 1, cz - 3)) instanceof PetCtScannerBlockEntity pet) {
                pet.configure(ImagingModality.TOF_PET_CT, PetCrystal.LYSO_CE_TOF, true, true, 4.5);
                pet.inventory().setStackInSlot(0, new ItemStack(AcceleratorContent.FDG_F18_VIAL.get()));
                pet.inventory().setStackInSlot(1, new ItemStack(AC225_TAT_VIAL.get()));
            }
            if (level.getBlockEntity(at(-8, 1, 5)) instanceof PetCtScannerBlockEntity spect) {
                spect.configure(ImagingModality.SPECT_GAMMA_CAMERA, PetCrystal.LYSO_CE_TOF, true, true, 4.5);
                spect.inventory().setStackInSlot(0, new ItemStack(AppsContent.TRACER.get()));
            }
            if (level.getBlockEntity(at(0, 1, 8)) instanceof NeutronCrossSectionBlockEntity xs1) {
                xs1.configure(TargetIsotope.U238_CAPTURE, 1200, 1);
                xs1.inventory().setStackInSlot(0, SampleContent.sample("u238"));
            }
            if (level.getBlockEntity(at(0, 1, 12)) instanceof NeutronCrossSectionBlockEntity xs2) {
                xs2.configure(TargetIsotope.XE135_POISON, 600, 0);
                xs2.inventory().setStackInSlot(0, SampleContent.sample("xe135"));
            }
            if (level.getBlockEntity(at(11, 1, 8)) instanceof NuclearTrophyBlockEntity t1) t1.setHologramMode(5);
            if (level.getBlockEntity(at(11, 1, 12)) instanceof NuclearTrophyBlockEntity t2) t2.setHologramMode(6);
            if (level.getBlockEntity(at(5, 1, 6)) instanceof BarrelBlockEntity barrel) {
                barrel.setItem(0, new ItemStack(AcceleratorContent.FDG_F18_VIAL.get(), 4));
                barrel.setItem(1, new ItemStack(AppsContent.TRACER.get(), 4));
                barrel.setItem(2, new ItemStack(AC225_TAT_VIAL.get(), 4));
                barrel.setItem(3, SampleContent.sample("ac225"));
                barrel.setItem(4, SampleContent.sample("gd155"));
                barrel.setItem(5, SampleContent.sample("be10"));
                barrel.setItem(6, SampleContent.sample("u238"));
                barrel.setItem(7, SampleContent.sample("xe135"));
            }

            var center = at(0, 1, 8);
            source.sendSuccess(() -> Component.translatable("command.nucleolab.nuclear_medicine_center",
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
}
