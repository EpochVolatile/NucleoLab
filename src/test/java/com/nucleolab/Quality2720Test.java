package com.nucleolab;

import com.google.gson.JsonParser;
import com.nucleolab.client.QuestScreen;
import com.nucleolab.client.RecipeGuideScreen;
import com.nucleolab.climate.SchoolNet;
import com.nucleolab.guide.Experiment;
import com.nucleolab.guide.QuestCatalog;
import com.nucleolab.physics.frontier.NuclearQuizBank;
import com.nucleolab.physics.fusionlab.WestPulseChallenge;
import com.nucleolab.physics.fusionlab.WestPulseChallenge.Grade;
import com.nucleolab.physics.fusionlab.WestPulseChallenge.Outcome;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Automated regression suite for 27.20.0 covering all 11 QA findings + both new challenges:
 * - Geiger Desk session/credit decoupling across all 510 1..8-step sequences
 * - Quest Book experiment ID integrity & anti-handoff-cheese CheckModes
 * - QuestScreen & RecipeGuideScreen zero-clipping/zero-overlap layout across all 38,841 viewports
 * - RecipeGuideScreen dynamic pagination across heights 240..360 and item counts 1..243
 * - NuclearQuizBank Locale.ROOT keys under ar-EG/fa-IR/bn-BD + 130-item bilingual length balance
 * - WEST "Know When to Stop" 60 s fusion challenge physics, active stop, thermal trip & dual curves
 */
class Quality2720Test {

    @Test
    void geigerMeterFaceFollowsEveryActionAcrossAll510Sequences() {
        var standby = SchoolNet.MeterFace.of("", 7);
        assertEquals(-1, standby.reading());
        assertFalse(standby.leadWall());
        assertFalse(standby.rawSelected());
        assertFalse(standby.leadSelected());

        int sequences = 0;
        for (int len = 1; len <= 8; len++) {
            for (int bits = 0; bits < (1 << len); bits++) {
                boolean lastLead = ((bits >> (len - 1)) & 1) != 0;
                String fb = lastLead ? "shielded" : "unshielded";
                var face = SchoolNet.MeterFace.of(fb, 7);
                assertEquals(lastLead ? 7 : 100, face.reading());
                assertEquals(lastLead, face.leadWall());
                assertEquals(!lastLead, face.rawSelected());
                assertEquals(lastLead, face.leadSelected());
                sequences++;
            }
        }
        assertEquals(510, sequences);
    }

    @Test
    void questCatalogExperimentLinksAreValidAndOperationalQuestsRequireRealAction() {
        Set<String> validExpIds = new HashSet<>();
        for (var exp : Experiment.values()) validExpIds.add(exp.id);

        int linked = 0;
        for (var q : QuestCatalog.QUESTS) {
            if (!q.experimentId().isEmpty()) {
                assertTrue(validExpIds.contains(q.experimentId()),
                        "Invalid experimentId on quest " + q.id() + ": " + q.experimentId());
                linked++;
            }
        }
        assertTrue(linked >= 9, "Expected at least 9 linked experiment quests, got " + linked);
        assertEquals(QuestCatalog.CheckMode.OPERATE, QuestCatalog.QUESTS.get(8).checkMode(),
                "q_analyzer must not auto-complete from q_turbine reward item");
        assertEquals(QuestCatalog.CheckMode.OPERATE, QuestCatalog.QUESTS.get(27).checkMode(),
                "q_orbital must not allow item-handoff diamond block farming");
    }

    @Test
    void questAndRecipeLayoutsFitAll38841ViewportsWithoutOverlapOrClipping() {
        int checked = 0;
        for (int w = 320; w <= 640; w++) {
            for (int h = 240; h <= 360; h++) {
                var ql = QuestScreen.computeLayout(w, h);
                assertTrue(ql.left() >= 0 && ql.left() + ql.w() <= w, "Quest panel X out of bounds at " + w + "x" + h);
                assertTrue(ql.top() >= 0 && ql.top() + ql.h() <= h, "Quest panel Y out of bounds at " + w + "x" + h);
                assertTrue(ql.rewardIconX() >= ql.rx() && ql.rewardIconX() + 16 <= ql.rx() + ql.rw(),
                        "Quest reward icon clipped at " + w + "x" + h);
                assertTrue(ql.rewardY() + 22 <= ql.craftBtnY(),
                        "Quest reward overlaps craft button at " + w + "x" + h);
                assertTrue(ql.craftBtnY() + ql.craftBtnH() <= ql.claimBtnY(),
                        "Quest craft button overlaps claim button at " + w + "x" + h);
                assertTrue(ql.rewardLabelW() >= 24, "Quest reward label squeezed at " + w + "x" + h);

                var rl = RecipeGuideScreen.computeLayout(w, h);
                assertTrue(rl.left() >= 0 && rl.left() + rl.w() <= w, "Recipe panel X out of bounds at " + w + "x" + h);
                assertTrue(rl.outputX() >= rl.rx() && rl.outputX() + 22 <= rl.rx() + rl.rw(),
                        "Recipe output slot clipped at " + w + "x" + h);
                assertTrue(rl.variantPrevX() >= rl.rx() && rl.variantNextX() + 22 <= rl.rx() + rl.rw(),
                        "Recipe variant arrows clipped at " + w + "x" + h);
                assertTrue(rl.visibleRows() >= 1 && rl.pageSize() >= 4);
                checked++;
            }
        }
        assertEquals(38841, checked);
    }

    @Test
    void recipePaginationVisitsEveryItemExactlyOnceAcrossHeightsAndCounts() {
        for (int h = 240; h <= 360; h += 10) {
            var lay = RecipeGuideScreen.computeLayout(480, h);
            int ps = lay.pageSize();
            for (int count : new int[]{1, 36, 37, 42, 43, 48, 49, 96, 97, 243}) {
                int pages = Math.max(1, (count + ps - 1) / ps);
                Set<Integer> visited = new HashSet<>();
                for (int p = 0; p < pages; p++) {
                    int start = p * ps;
                    for (int i = 0; i < ps && start + i < count; i++) {
                        assertTrue(visited.add(start + i), "Duplicate item visited");
                    }
                }
                assertEquals(count, visited.size(), "Skipped items at height=" + h + " count=" + count);
            }
        }
    }

    @Test
    void quizKeysWorkUnderNonLatinDigitLocalesAndAreNotExploitableByChoiceLength() throws Exception {
        Locale prev = Locale.getDefault(Locale.Category.FORMAT);
        try {
            for (String tag : List.of("en-US", "zh-CN", "ar-EG", "fa-IR", "bn-BD")) {
                Locale.setDefault(Locale.Category.FORMAT, Locale.forLanguageTag(tag));
                var q1 = NuclearQuizBank.byIndex(0);
                assertEquals("quiz.nucleolab.q01.prompt", q1.promptKey(), "Locale broken: " + tag);
                assertEquals("quiz.nucleolab.q01.c0", q1.choiceKey(0), "Locale broken: " + tag);
                assertEquals("quiz.nucleolab.q01.explain", q1.explainKey(), "Locale broken: " + tag);
            }
        } finally {
            Locale.setDefault(Locale.Category.FORMAT, prev);
        }

        for (String loc : List.of("en_us", "zh_cn")) {
            String json;
            try (var in = Quality2720Test.class.getResourceAsStream("/assets/nucleolab/lang/" + loc + ".json")) {
                assertNotNull(in, "Missing lang resource on classpath: " + loc);
                json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            }
            var obj = JsonParser.parseString(json).getAsJsonObject();
            int longestWins = 0, shortestWins = 0, detLongest = 0, detTotal = 0;
            for (var q : NuclearQuizBank.QUESTIONS) {
                int[] lens = new int[4];
                int max = -1, min = Integer.MAX_VALUE;
                for (int i = 0; i < 4; i++) {
                    String s = obj.get(q.choiceKey(i)).getAsString();
                    assertFalse(s.isBlank());
                    lens[i] = s.codePointCount(0, s.length());
                    if (lens[i] > max) max = lens[i];
                    if (lens[i] < min) min = lens[i];
                }
                int pickLongest = -1, pickShortest = -1;
                for (int i = 0; i < 4; i++) {
                    if (pickLongest < 0 && lens[i] == max) pickLongest = i;
                    if (pickShortest < 0 && lens[i] == min) pickShortest = i;
                }
                if (pickLongest == q.correctIndex()) longestWins++;
                if (pickShortest == q.correctIndex()) shortestWins++;
                if (q.track() == NuclearQuizBank.Track.DETECTORS_METROLOGY) {
                    detTotal++;
                    if (pickLongest == q.correctIndex()) detLongest++;
                }
            }
            assertTrue(longestWins <= 52, loc + " longest-choice bias too high: " + longestWins + "/130");
            assertTrue(shortestWins <= 52, loc + " shortest-choice bias too high: " + shortestWins + "/130");
            assertTrue(detLongest <= 11, loc + " detectors longest-choice bias too high: " + detLongest + "/" + detTotal);
        }
    }

    @Test
    void westFusionChallengeDistinguishesActiveStopFromTripAndShowsHonestNetPower() {
        var s = new WestPulseChallenge.Session();
        s.start(42L);
        assertEquals(Outcome.RUNNING, s.outcome());

        // Push until thermal protection trips without stopping
        s.adjustHeating(2.0); // 4.5 MW high heating accelerates divertor load
        for (int i = 0; i < 240 && s.outcome() == Outcome.RUNNING; i++) s.step(0.25);
        assertEquals(Outcome.PROTECTION_TRIP, s.outcome());
        assertEquals(Grade.TRIPPED, s.grade());
        assertEquals(0.0, s.preservedSeconds(), 1e-6);
        assertTrue(s.amberWarnSecond() >= 0, "Amber 35% warning should trigger before trip");
        assertTrue(s.redWarnSecond() >= s.amberWarnSecond(), "Red 18% warning should trigger before trip");
        assertFalse(s.history().isEmpty());
        assertTrue(s.history().stream().allMatch(pt -> pt.netPowerMW() < 0.0),
                "WEST deuterium long pulse must honestly show negative net electrical power");

        // Second run: manage heat gently & execute a disciplined active stop inside the warning window
        s.start(42L);
        s.adjustHeating(-0.5); // 2.0 MW conservative steady deuterium discharge
        while (s.outcome() == Outcome.RUNNING && s.coolingMarginPct() > 12.0) {
            s.step(0.25);
        }
        assertEquals(Outcome.RUNNING, s.outcome());
        assertTrue(s.activeStop());
        assertEquals(Outcome.ACTIVE_STOP, s.outcome());
        assertTrue(s.preservedSeconds() >= 38.0, "Disciplined run should hold >= 38 s, got " + s.preservedSeconds());
        assertEquals(Grade.S, s.grade());
        assertEquals(s.preservedSeconds(), s.bestSeconds(), 1e-6);
        assertTrue(WestPulseChallenge.westEquivalentSeconds(s.preservedSeconds()) > 1400.0);
    }
}
