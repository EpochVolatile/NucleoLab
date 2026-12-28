package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.applied.AppliedContent;
import com.nucleolab.centennial.CentennialContent;
import com.nucleolab.cosmos.CosmosContent;
import com.nucleolab.engfrontier.EngFrontierContent;
import com.nucleolab.grand20.Grand20Content;
import com.nucleolab.frontier.FrontierContent;
import com.nucleolab.quantumbio.QuantumBioContent;
import com.nucleolab.civ22.Civ22Content;
import com.nucleolab.detector.CvdReactorBlockEntity;
import com.nucleolab.detector.CvdReactorControllerBlock;
import com.nucleolab.detector.DetectorContent;
import com.nucleolab.history.HistoryContent;
import com.nucleolab.megascience.CosmicRibBlockEntity;
import com.nucleolab.megascience.MegascienceContent;
import com.nucleolab.nobel.NobelContent;
import com.nucleolab.precision.PrecisionContent;
import com.nucleolab.quantum.QuantumContent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * 15.1.0 Automated Stress, Fuzz & Regression GameTest Suite:
 *  1. Exercises EVERY registered EntityBlock (~91 BlockEntities!) through placement, full NBT save/load,
 *     empty-NBT reload resilience, client getUpdateTag -> handleUpdateTag sync, and Menu clickMenuButton fuzzing
 *     for id in {-5, -1, 0..10, 99, 999}!
 *  2. Regression test for CvdReactorBlockEntity: verifies full 20,000 FE NBT reload (previously clamped to 2,000 FE)
 *     and genuine 45 FE/tick energy consumption during live MPCVD plasma deposition!
 *  3. Regression test for CosmicRibBlockEntity: verifies negative corrupted NBT target ordinal cannot throw AIOOBE!
 */
@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class AllBlockEntitiesStressGameTests {
    private static final int[] FUZZ_BUTTONS = {-5, -1, 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 99, 999};

    private AllBlockEntitiesStressGameTests() {}

    @GameTest(template = "megaplant", timeoutTicks = 240)
    public static void everyEntityBlockSurvivesNbtSyncAndButtonFuzz(GameTestHelper h) {
        var level = h.getLevel();
        var reg = level.registryAccess();
        var testPos = h.absolutePos(new BlockPos(23, 3, 23));
        int tested = 0;
        int menusTested = 0;

        try (var player = new LabTestPlayer(level)) {
            player.setPos(Vec3.atBottomCenterOf(testPos.offset(0, 0, -2)));
            for (var holder : NucleoLab.BLOCKS.getEntries()) {
                var block = holder.get();
                if (!(block instanceof EntityBlock)) continue;
                String blockId = holder.getId().getPath();
                try {
                    level.setBlockAndUpdate(testPos, block.defaultBlockState());
                    var be = level.getBlockEntity(testPos);
                    h.assertTrue(be != null, "Missing BlockEntity for EntityBlock: " + blockId);

                    // 1. Full NBT round-trip
                    var saved = be.saveWithoutMetadata(reg);
                    be.loadWithComponents(saved, reg);

                    // 2. Client update tag sync round-trip
                    var syncTag = be.getUpdateTag(reg);
                    be.handleUpdateTag(syncTag, reg);

                    // 3. Empty NBT load resilience (fresh/corrupted minimal NBT must never crash)
                    be.loadWithComponents(new CompoundTag(), reg);
                    be.loadWithComponents(saved, reg);

                    // 4. Menu creation, broadcastChanges & button fuzzing (-5, -1, 0..10, 99, 999)
                    if (be instanceof MenuProvider provider) {
                        var menu = provider.createMenu(1, player.getInventory(), player);
                        h.assertTrue(menu != null, "Null menu from MenuProvider: " + blockId);
                        player.containerMenu = menu;
                        menu.broadcastChanges();
                        for (int btn : FUZZ_BUTTONS) {
                            boolean handled = menu.clickMenuButton(player, btn);
                            if (btn < 0 || btn >= 99) {
                                h.assertFalse(handled, "Out-of-range button " + btn + " should return false on " + blockId);
                            }
                        }
                        menu.broadcastChanges();
                        menusTested++;
                    }
                    tested++;
                } catch (Throwable t) {
                    throw new AssertionError("Stress/Fuzz failure on EntityBlock [" + blockId + "]: " + t.getMessage(), t);
                } finally {
                    level.removeBlockEntity(testPos);
                    level.setBlockAndUpdate(testPos, Blocks.AIR.defaultBlockState());
                }
            }
        }

        h.assertTrue(tested >= 112, "Expected >= 112 EntityBlocks tested, got " + tested);
        h.assertTrue(menusTested >= 97, "Expected >= 97 MenuProviders fuzzed, got " + menusTested);
        h.succeed();
    }

    @GameTest(template = "megaplant", timeoutTicks = 80)
    public static void allSurvivalFieldInstrumentsExecuteCleanlyWithoutCrash(GameTestHelper h) {
        var level = h.getLevel();
        var ground = h.absolutePos(new BlockPos(12, 1, 12));
        level.setBlockAndUpdate(ground, Blocks.SANDSTONE.defaultBlockState());
        var hit = new BlockHitResult(Vec3.atCenterOf(ground), Direction.UP, ground, false);
        try (var player = new LabTestPlayer(level)) {
            player.setPos(Vec3.atBottomCenterOf(ground.above()));
            for (var item : new net.minecraft.world.item.Item[]{
                    QuantumContent.NUCLEAR_EMERGENCY_KIT.get(),
                    CentennialContent.MUON_POCKET_SCANNER.get(),
                    PrecisionContent.NEUTRON_SPIN_COMPASS.get(),
                    CosmosContent.ANTIMATTER_CONTAINMENT_FLASK.get(),
                    EngFrontierContent.RAD_DOSIMETER_WATCH.get(),
                    Grand20Content.RADIATION_SURVEY_TABLET.get(),
                    QuantumBioContent.GAUSS_MAGNETOMETER_WAND.get(),
                    Civ22Content.TRITIUM_WATER_TESTER.get(),
                    FrontierContent.ACADEMICIAN_MEDALLION.get()
            }) {
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
                item.use(level, player, InteractionHand.MAIN_HAND);
            }
            for (var item : new net.minecraft.world.item.Item[]{
                    NobelContent.BLUEPRINT_SCALE_INSPECTOR.get(),
                    AppliedContent.GAMMA_RADIOGRAPHY_CAMERA.get(),
                    HistoryContent.OKLO_GEOCHRON_HAMMER.get()
            }) {
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
                item.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
            }
        }
        h.succeed();
    }

    @GameTest(template = "megaplant", timeoutTicks = 120)
    public static void cvdReactorBatteryPersistenceAndConsumptionVerified(GameTestHelper h) {
        var level = h.getLevel();
        var reg = level.registryAccess();
        var ctrlPos = h.absolutePos(new BlockPos(10, 2, 10));
        Direction front = Direction.NORTH;
        Direction back = front.getOpposite();
        Direction right = front.getClockWise();
        BlockPos centerBase = ctrlPos.relative(back);

        // Build valid 3x3x3 MPCVD Diamond Reactor shell
        for (int dy = 0; dy <= 2; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    BlockPos p = centerBase.relative(right, dx).relative(back, dz).above(dy);
                    if (p.equals(ctrlPos)) continue;
                    if (dy == 1 && dx == 0 && dz == 0) {
                        level.setBlockAndUpdate(p, Blocks.AIR.defaultBlockState());
                    } else {
                        level.setBlockAndUpdate(p, DetectorContent.CVD_CHAMBER_CASING.get().defaultBlockState());
                    }
                }
            }
        }
        level.setBlockAndUpdate(ctrlPos, DetectorContent.CVD_REACTOR_CONTROLLER.get().defaultBlockState()
                .setValue(CvdReactorControllerBlock.FACING, front));

        var be = (CvdReactorBlockEntity) level.getBlockEntity(ctrlPos);
        h.assertTrue(be != null, "CvdReactorBlockEntity missing");
        h.assertTrue(be.inspect().valid(), "3x3x3 CVD reactor shell must scan valid: " + be.inspect().fault());

        // Charge to 20,000 FE (10 pushes of 2,000 FE)
        for (int i = 0; i < 10; i++) be.energy().receiveEnergy(2_000, false);
        h.assertTrue(be.energy().getEnergyStored() == 20_000, "Expected 20,000 FE charged, got " + be.energy().getEnergyStored());
        h.assertTrue(be.energy().extractEnergy(100, false) == 0, "External FE cable extraction must remain blocked (sink-only)");

        // Regression check #1: NBT save/load MUST preserve full 20,000 FE (not clamp to 2,000 FE!)
        var saved = be.saveWithoutMetadata(reg);
        be.loadWithComponents(new CompoundTag(), reg);
        be.loadWithComponents(saved, reg);
        h.assertTrue(be.energy().getEnergyStored() == 20_000,
                "REGRESSION: NBT reload clamped CVD FE to " + be.energy().getEnergyStored() + " instead of 20,000!");

        // Regression check #2: Start live deposition and assert internal FE genuinely drops by >= 45 FE/tick!
        be.inventory().setStackInSlot(0, new ItemStack(DetectorContent.METHANE_HYDROGEN_GAS.get()));
        be.inventory().setStackInSlot(1, new ItemStack(DetectorContent.DIAMOND_SEED_SUBSTRATE.get()));
        h.assertTrue(be.startDeposition(), "CVD deposition must start with gas + 20,000 FE");

        h.runAfterDelay(8, () -> {
            int remaining = be.energy().getEnergyStored();
            h.assertTrue(remaining < 20_000 && remaining <= 20_000 - CvdReactorBlockEntity.ENERGY_PER_TICK * 5,
                    "REGRESSION: CVD reactor did not consume FE during deposition! Remaining=" + remaining);
            h.succeed();
        });
    }

    @GameTest(template = "megaplant", timeoutTicks = 80)
    public static void cosmicRibNegativeOrdinalCorruptedNbtSafe(GameTestHelper h) {
        var level = h.getLevel();
        var reg = level.registryAccess();
        var pos = h.absolutePos(new BlockPos(18, 2, 18));
        level.setBlockAndUpdate(pos, MegascienceContent.COSMIC_RIB_OBSERVATORY.get().defaultBlockState());
        var be = (CosmicRibBlockEntity) level.getBlockEntity(pos);
        h.assertTrue(be != null, "CosmicRibBlockEntity missing");

        var corrupt = new CompoundTag();
        corrupt.putBoolean("Rib", true);
        corrupt.putInt("Tgt", -7);
        be.loadWithComponents(corrupt, reg);
        try (var player = new LabTestPlayer(level)) {
            var menu = player.inspect(be);
            h.assertTrue(menu.clickMenuButton(player, 1), "Cycling RIB target after corrupted negative NBT must succeed");
        }
        h.succeed();
    }
}
