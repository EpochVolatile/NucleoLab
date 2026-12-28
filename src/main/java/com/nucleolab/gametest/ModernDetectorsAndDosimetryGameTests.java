package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.advanced.BeamProfiler2DBlockEntity;
import com.nucleolab.advanced.DosimetryReaderBlockEntity;
import com.nucleolab.advanced.ModernSpectrometerBlockEntity;
import com.nucleolab.advanced.PassiveDosimeterBadgeItem;
import com.nucleolab.detector.DetectorContent;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.physics.detector.DetectorArchetype;
import com.nucleolab.sample.SampleContent;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.advanced.AdvancedContent.*;

/**
 * WP-48 end-to-end GameTests proving ALL 5 new 5.1.0 detectors live (22/22 Unified Atlas!):
 *  1. CZT: Planar hole-tailing fails, Frisch Grid room-temp 1.45% FWHM identifies Cs-137.
 *  2. LaBr3(Ce): Empty chamber reveals natural La-138 self-BG (789/1436 keV); unsealed moisture ruins it.
 *  3. SDD: Peltier OFF fails; -30 C Peltier resolves 125 eV Copper K-alpha XRF cleanly.
 *  4. Wearable TLD/OSL: Exposed badge -> Glow Curve / OSL readout -> 200 C incomplete anneal leaves bias ->
 *     350 C anneal zeroes cleanly -> 460 C overheat permanently destroys luminescence centers!
 *  5. 2D Beam Profiler: MWPC wire sag shorts & 1.2 MHz saturates; Triple-GEM locks 70 um MHz profile & sparks >450 V!
 */
@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class ModernDetectorsAndDosimetryGameTests {
    private ModernDetectorsAndDosimetryGameTests() {}

    @GameTest(template = "megaplant", timeoutTicks = 240)
    public static void cztLabr3SddWearableTldOslAndMwpcGemWorkEndToEnd(GameTestHelper h) {
        var lvl = h.getLevel();
        BlockPos sPos = h.absolutePos(new BlockPos(10, 2, 10));
        BlockPos dPos = h.absolutePos(new BlockPos(12, 2, 10));
        BlockPos bPos = h.absolutePos(new BlockPos(14, 2, 10));
        lvl.setBlockAndUpdate(sPos, MODERN_SPECTROMETER_BENCH.get().defaultBlockState());
        lvl.setBlockAndUpdate(dPos, DOSIMETRY_READER_OVEN.get().defaultBlockState());
        lvl.setBlockAndUpdate(bPos, BEAM_PROFILER_2D.get().defaultBlockState());

        var spec = (ModernSpectrometerBlockEntity) lvl.getBlockEntity(sPos);
        var dos = (DosimetryReaderBlockEntity) lvl.getBlockEntity(dPos);
        var beam = (BeamProfiler2DBlockEntity) lvl.getBlockEntity(bPos);
        h.assertTrue(spec != null && dos != null && beam != null, "WP-48 benches missing");

        try (var player = new LabTestPlayer(lvl)) {
            // 1. CZT Room-Temp Spectrometer: Planar fails hole-tailing; Frisch Grid 1.45% FWHM passes Cs-137!
            spec.inventory().setStackInSlot(0, CZT_DETECTOR_PROBE.toStack());
            spec.inventory().setStackInSlot(1, SampleContent.sample("cs137"));
            spec.configureCzt(false, true, 800);
            h.assertTrue(spec.acquireAndExport(player).isEmpty(), "Planar CZT hole tailing must not pass");
            spec.configureCzt(true, true, 800);
            h.assertTrue("cs137".equals(spec.acquireAndExport(player)), "Frisch Grid CZT must resolve Cs-137");

            // 2. LaBr3(Ce): Empty chamber reveals natural La-138 self-BG; rapid moisture deliquescence ruins it!
            spec.inventory().setStackInSlot(0, LABR3_DETECTOR_PROBE.toStack());
            spec.inventory().setStackInSlot(1, net.minecraft.world.item.ItemStack.EMPTY);
            spec.configureLaBr3(true, 0, true);
            h.assertTrue("la138".equals(spec.acquireAndExport(player)), "Empty LaBr3(Ce) must reveal La-138 self-BG");
            spec.configureLaBr3(false, 65, false);
            h.assertTrue(spec.acquireAndExport(player).isEmpty(), "Deliquesced LaBr3(Ce) must fail");

            // 3. SDD XRF: Warm Peltier OFF fails; -30 C resolves Copper K-alpha (8.05 keV) cleanly!
            spec.inventory().setStackInSlot(0, SDD_XRF_PROBE.toStack());
            spec.inventory().setStackInSlot(1, Items.COPPER_INGOT.getDefaultInstance());
            spec.configureSdd(false, true);
            h.assertTrue(spec.acquireAndExport(player).isEmpty(), "Warm SDD must fail 125 eV XRF");
            spec.configureSdd(true, true);
            h.assertTrue("copper_cu".equals(spec.acquireAndExport(player)), "Cold -30 C SDD must resolve Copper XRF");

            // 4. Wearable TLD/OSL Personal Dosimetry Loop + Annealing Failures!
            var tld = TLD_BADGE.toStack();
            PassiveDosimeterBadgeItem.expose(tld, 85.0);
            dos.inventory().setStackInSlot(0, tld);
            dos.inventory().setStackInSlot(1, DetectorContent.SPECTRUM_DATA_CARD.toStack(2));
            h.assertTrue(dos.readAndExport(player) && !dos.inventory().extractItem(2, 1, false).isEmpty(),
                    "Exposed TLD badge readout and QA card export failed");

            // Incomplete 200 C anneal leaves residual bias!
            dos.setAnnealTempC(200);
            h.assertTrue(!dos.runAnneal(player).cleanZero(), "200 C anneal must be incomplete");
            h.assertTrue(!dos.readAndExport(player), "Incomplete anneal residual bias must flag invalid readout");

            // Proper 350 C anneal cleanly zeroes for reuse!
            dos.setAnnealTempC(350);
            h.assertTrue(dos.runAnneal(player).cleanZero(), "350 C anneal must cleanly zero badge");

            // Overheating at 460 C permanently destroys luminescence centers!
            dos.setAnnealTempC(460);
            dos.runAnneal(player);
            h.assertTrue(PassiveDosimeterBadgeItem.state(dos.inventory().getStackInSlot(0)).thermalCenterDamaged(),
                    "460 C overheat must permanently destroy luminescence centers");

            // 5. 2D Beam Profiler: MWPC wire sag short & MHz saturation vs Triple-GEM 70 um MHz lock & >450 V spark!
            beam.inventory().setStackInSlot(0, MWPC_WIRE_PLANE.toStack());
            beam.configure(2100, false, 0.0, 0.0, false);
            h.assertTrue(!beam.acquireProfile(player), "MWPC wire sag short must fail");
            beam.configure(2100, true, 0.0, 0.0, true);
            h.assertTrue(!beam.acquireProfile(player), "MWPC must space-charge saturate at 1.2 MHz");

            beam.inventory().setStackInSlot(0, GEM_TRIPLE_FOIL.toStack());
            beam.configure(480, true, 0.0, 0.0, true);
            h.assertTrue(!beam.acquireProfile(player), "Triple-GEM >450 V must fail micro-hole spark");
            beam.configure(390, true, 0.0, 0.0, true);
            h.assertTrue(beam.acquireProfile(player), "Triple-GEM at 390 V & 1.2 MHz must lock 70 um 2D profile");

            // Verify all 5 new detectors recorded into Tab 8 Detector Atlas!
            var found = player.getData(GuideContent.DISCOVERY).detectorArchetypes();
            h.assertTrue(found.contains(DetectorArchetype.CZT_SEMICONDUCTOR.id), "Missing CZT in Atlas");
            h.assertTrue(found.contains(DetectorArchetype.LABR3_CE.id), "Missing LaBr3 in Atlas");
            h.assertTrue(found.contains(DetectorArchetype.SDD_XRF.id), "Missing SDD in Atlas");
            h.assertTrue(found.contains(DetectorArchetype.TLD_OSL_DOSIMETER.id), "Missing TLD/OSL in Atlas");
            h.assertTrue(found.contains(DetectorArchetype.MWPC_GEM_TRACKER.id), "Missing MWPC/GEM in Atlas");
            h.succeed();
        }
    }
}
