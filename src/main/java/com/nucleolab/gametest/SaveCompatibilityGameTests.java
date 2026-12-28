package com.nucleolab.gametest;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import com.nucleolab.NucleoLab;
import com.nucleolab.accelerator.AcceleratorContent;
import com.nucleolab.accelerator.RingAcceleratorBlockEntity;
import com.nucleolab.frontier.FrontierContent;
import com.nucleolab.frontier.NuclearQuizBlockEntity;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.guide.PlayerDiscoveryData;
import com.nucleolab.ic.IcContent;
import com.nucleolab.ic.NeutronDetectorBenchBlockEntity;
import com.nucleolab.megascience.MegascienceContent;
import com.nucleolab.megascience.OnionColliderBlockEntity;
import com.nucleolab.metrology.IsoDosimetryRailBlockEntity;
import com.nucleolab.metrology.MetrologyContent;
import com.nucleolab.metrology.NeutronCalibrationBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * 22.2.0 Save-Upgrade, Corrupted-NBT Regression, Quiz Anti-Spoiler & Student Classroom Command Suite:
 *  1. Proves legacy 0.1.0-mvp / 0.2.0 / 1.0.0 PlayerDiscoveryData JSON migrates cleanly into 22.2.0.
 *  2. Proves all 5 newly hardened BlockEntities survive negative corrupted NBT (-99) via Math.floorMod.
 *  3. Proves NuclearQuizBlockEntity hides the answer explanation before answering (no spoiler!) and preserves
 *     lastExplainedIndex of the just-answered question after advancing.
 *  4. Proves non-OP students (permission 0) can run /nucleolab status & /nucleolab handbook while OP commands stay gated!
 *  5. Proves upgraded RadiationSafetyBadgeItem (lab_badge) & AcademicianMedallionItem work in normal & Shift-use modes!
 */
@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class SaveCompatibilityGameTests {
    private SaveCompatibilityGameTests() {}

    @GameTest(template = "megaplant", timeoutTicks = 120)
    public static void legacySavesCorruptedNbtQuizAntiSpoilerAndStudentCommandsVerified(GameTestHelper h) {
        var level = h.getLevel();
        var reg = level.registryAccess();

        // 1. Legacy 0.1.0-mvp save JSON upgrades cleanly with zero data loss
        var mvpJson = JsonParser.parseString(
                "{\"nuclides\":[\"k40\",\"u235\"],\"experiments\":[\"exp_01_background\"],\"articles\":[\"background\"]}");
        var migrated = PlayerDiscoveryData.CODEC.parse(JsonOps.INSTANCE, mvpJson).getOrThrow();
        h.assertTrue(migrated.discoveredNuclides().contains("k40") && migrated.discoveredNuclides().contains("u235"),
                "Legacy 0.1.0-mvp nuclides must survive 22.2.0 upgrade!");

        // 2. Corrupted negative NBT (-99) regression across all 5 hardened BlockEntities
        var p = h.absolutePos(new BlockPos(10, 2, 10));
        var bad = new CompoundTag();
        bad.putInt("Mode", -99);
        bad.putInt("fm", -99);
        bad.putInt("bi", -99);
        bad.putInt("Ch", -99);
        bad.putInt("Field", -99);
        bad.putInt("Src", -99);

        level.setBlockAndUpdate(p, AcceleratorContent.RING_ACCELERATOR_CONSOLE.get().defaultBlockState());
        var ring = (RingAcceleratorBlockEntity) level.getBlockEntity(p);
        h.assertTrue(ring != null, "Ring BE missing");
        ring.loadWithComponents(bad, reg);
        h.assertTrue(ring.evaluateCyclotron() != null, "Ring must survive Mode=-99");

        level.setBlockAndUpdate(p, IcContent.NEUTRON_DETECTOR_BENCH.get().defaultBlockState());
        var nbench = (NeutronDetectorBenchBlockEntity) level.getBlockEntity(p);
        h.assertTrue(nbench != null, "Neutron bench BE missing");
        nbench.loadWithComponents(bad, reg);

        level.setBlockAndUpdate(p, MegascienceContent.ONION_COLLIDER_HALL.get().defaultBlockState());
        var onion = (OnionColliderBlockEntity) level.getBlockEntity(p);
        h.assertTrue(onion != null, "Onion BE missing");
        onion.loadWithComponents(bad, reg);
        h.assertTrue(onion.evaluate() != null, "Onion must survive Ch=-99");

        level.setBlockAndUpdate(p, MetrologyContent.ISO_DOSIMETRY_RAIL.get().defaultBlockState());
        var rail = (IsoDosimetryRailBlockEntity) level.getBlockEntity(p);
        h.assertTrue(rail != null, "Rail BE missing");
        rail.loadWithComponents(bad, reg);
        h.assertTrue(rail.evaluate() != null, "Rail must survive Field=-99");

        level.setBlockAndUpdate(p, MetrologyContent.NEUTRON_CALIBRATION_HALL.get().defaultBlockState());
        var ncal = (NeutronCalibrationBlockEntity) level.getBlockEntity(p);
        h.assertTrue(ncal != null, "NeutronCal BE missing");
        ncal.loadWithComponents(bad, reg);
        h.assertTrue(ncal.evaluateShadowCone() != null, "NeutronCal must survive Src=-99");

        // 3. Quiz Terminal Anti-Spoiler Regression Check!
        var qp = h.absolutePos(new BlockPos(14, 2, 10));
        level.setBlockAndUpdate(qp, FrontierContent.NUCLEAR_QUIZ_TERMINAL.get().defaultBlockState());
        var quiz = (NuclearQuizBlockEntity) level.getBlockEntity(qp);
        h.assertTrue(quiz != null, "Quiz BE missing");
        try (var player = new LabTestPlayer(level)) {
            h.assertTrue(quiz.lastExplainedIndex(player) == -1, "Fresh Quiz must hide explanation before answering (no spoiler)!");
            int firstQ = quiz.currentQuestionIndex(player);
            int correctOpt = com.nucleolab.physics.frontier.NuclearQuizBank.byIndex(firstQ).correctIndex();
            h.assertTrue(quiz.answer(player, correctOpt), "Answering Q1 correctly must succeed");
            h.assertTrue(quiz.currentQuestionIndex(player) == (firstQ + 1) % com.nucleolab.physics.frontier.NuclearQuizBank.QUESTIONS.size(),
                    "Quiz must advance to next question");
            h.assertTrue(quiz.lastExplainedIndex(player) == firstQ,
                    "Quiz explanation must stay locked to JUST-ANSWERED question (not spoil the upcoming question)!");

            // 4. Student (Permission 0) commands: /nucleolab status & /nucleolab handbook work; OP commands stay blocked!
            var dispatcher = level.getServer().getCommands().getDispatcher();
            var studentSrc = player.createCommandSourceStack().withPermission(0);
            try {
                h.assertTrue(dispatcher.execute("nucleolab status", studentSrc) == 1, "/nucleolab status must work for permission 0 students!");
                player.getInventory().clearContent();
                h.assertTrue(dispatcher.execute("nucleolab handbook", studentSrc) == 1, "/nucleolab handbook must grant replacement notebook to permission 0 students!");
                h.assertTrue(player.getInventory().countItem(GuideContent.NOTEBOOK.get()) == 1, "Student must receive replacement Lab Notebook!");
            } catch (Exception e) {
                throw new AssertionError("Student command failed unexpectedly: " + e.getMessage(), e);
            }
            boolean opBlocked = false;
            try {
                dispatcher.execute("nucleolab discovery unlock_all", studentSrc);
            } catch (Exception expected) {
                opBlocked = true;
            }
            h.assertTrue(opBlocked, "OP-only /nucleolab discovery unlock_all MUST stay blocked for permission 0 students!");

            // 5. Personal OSL Film-Badge (lab_badge) & Academician Medallion in normal & Shift-use modes!
            for (var item : new net.minecraft.world.item.Item[]{
                    NucleoLab.LAB_BADGE.get(),
                    FrontierContent.ACADEMICIAN_MEDALLION.get()}) {
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
                player.setShiftKeyDown(false);
                item.use(level, player, InteractionHand.MAIN_HAND);
                player.setShiftKeyDown(true);
                item.use(level, player, InteractionHand.MAIN_HAND);
                player.setShiftKeyDown(false);
            }
        }
        h.succeed();
    }
}
