package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.advanced.MetrologyBenchBlockEntity;
import com.nucleolab.advanced.OptoelectronicsFabBlockEntity;
import com.nucleolab.advanced.ZoneRefiningBlockEntity;
import com.nucleolab.detector.DetectorContent;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.advanced.AdvancedContent.*;

/**
 * WP-47 end-to-end GameTests proving upstream semiconductor purification, optoelectronics & metrology:
 *  1. 12N Ge Zone Refining (fails <8 passes or uncropped tail; succeeds 9 passes + tail crop -> hpge_12n_ingot).
 *  2. CZ vs Crucible-Free FZ Silicon fork (producing n_type vs high_resistivity wafers).
 *  3. Vacuum PMT cathode leak poisoning vs clean 10-stage gain -> PMT_TUBE; SiPM overvoltage crosstalk vs optimal -> SIPM_SENSOR.
 *  4. Precision Metrology: C-V curve V_fd depletion (FZ passes, CZ fails), 4-Point Sorter, and He Mass-Spec UHV leak test.
 */
@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class UpstreamMetrologyGameTests {
    private UpstreamMetrologyGameTests() {}

    @GameTest(template = "megaplant", timeoutTicks = 200)
    public static void zoneRefiningOptoFabAndCvMetrologyWorkEndToEnd(GameTestHelper h) {
        var lvl = h.getLevel();
        BlockPos zPos = h.absolutePos(new BlockPos(10, 2, 10));
        BlockPos oPos = h.absolutePos(new BlockPos(12, 2, 10));
        BlockPos mPos = h.absolutePos(new BlockPos(14, 2, 10));
        lvl.setBlockAndUpdate(zPos, ZONE_REFINING_FURNACE.get().defaultBlockState());
        lvl.setBlockAndUpdate(oPos, OPTOELECTRONICS_FAB_BENCH.get().defaultBlockState());
        lvl.setBlockAndUpdate(mPos, METROLOGY_BENCH.get().defaultBlockState());

        var zone = (ZoneRefiningBlockEntity) lvl.getBlockEntity(zPos);
        var opto = (OptoelectronicsFabBlockEntity) lvl.getBlockEntity(oPos);
        var qa = (MetrologyBenchBlockEntity) lvl.getBlockEntity(mPos);
        h.assertTrue(zone != null && opto != null && qa != null, "Upstream benches missing");

        try (var player = new LabTestPlayer(lvl)) {
            // 1. 12N Ge Zone Refining: 3 passes or uncropped tail fails; 9 passes + crop produces hpge_12n_ingot!
            zone.inventory().setStackInSlot(0, RAW_GE_6N_INGOT.toStack(2));
            zone.configure(0, 3, true);
            h.assertTrue(!zone.runProcess(player), "3 passes must not reach 12N HPGe");
            zone.configure(0, 9, false);
            h.assertTrue(!zone.runProcess(player), "Uncropped tail must fail 12N HPGe");
            zone.configure(0, 9, true);
            h.assertTrue(zone.runProcess(player), "9 passes + tail crop must succeed");
            var hpge12n = zone.inventory().extractItem(1, 1, false);
            h.assertTrue(hpge12n.is(HPGE_12N_INGOT.get()), "Expected hpge_12n_ingot");

            // 2. CZ vs FZ Silicon Fork
            zone.inventory().setStackInSlot(0, POLYSILICON_ROD.toStack(2));
            zone.configure(1, 9, true);
            h.assertTrue(zone.runProcess(player), "CZ silicon pull failed");
            var czWafer = zone.inventory().extractItem(1, 2, false);
            h.assertTrue(czWafer.is(DetectorContent.N_TYPE_SILICON_WAFER.get()), "CZ must yield n-type SBD wafer");

            zone.configure(2, 9, true);
            h.assertTrue(zone.runProcess(player), "FZ silicon pull failed");
            var fzWafer = zone.inventory().extractItem(1, 2, false);
            h.assertTrue(fzWafer.is(DetectorContent.HIGH_RESISTIVITY_SILICON_WAFER.get()), "FZ must yield high-rho PIN wafer");

            // 3. Optoelectronics: Vacuum PMT leak poisoning vs clean 10-stage; SiPM crosstalk vs optimal!
            opto.inventory().setStackInSlot(0, DYNODE_CHAIN_ASSEMBLY.toStack());
            opto.inventory().setStackInSlot(1, Items.GLASS_BOTTLE.getDefaultInstance());
            opto.configurePmt(10, true, true);
            h.assertTrue(!opto.fabricate(player), "Leaking PMT must poison cathode and fail");
            opto.configurePmt(10, true, false);
            h.assertTrue(opto.fabricate(player) && opto.inventory().extractItem(2, 2, false).is(DetectorContent.PMT_TUBE.get()),
                    "Clean 10-stage UHV PMT must yield PMT_TUBE");

            opto.inventory().setStackInSlot(0, SPAD_MICROCELL_WAFER.toStack());
            opto.configureSipm(6.5, 20, true);
            h.assertTrue(!opto.fabricate(player), "Excess SiPM overvoltage crosstalk must fail");
            opto.configureSipm(3.0, 20, true);
            h.assertTrue(opto.fabricate(player) && opto.inventory().extractItem(2, 2, false).is(DetectorContent.SIPM_SENSOR.get()),
                    "Optimal 3.0 V SiPM must yield SIPM_SENSOR");

            // 4. Precision Metrology: C-V full depletion knee, 4-Point Sorter, He Mass-Spec Leak + QA card export!
            qa.inventory().setStackInSlot(0, czWafer);
            qa.configure(0, 200, false, true);
            h.assertTrue(!qa.exportQaReport(player), "Low-rho CZ wafer must fail 200 V full depletion C-V test");

            qa.inventory().setStackInSlot(0, fzWafer);
            qa.inventory().setStackInSlot(1, DetectorContent.SPECTRUM_DATA_CARD.toStack(2));
            h.assertTrue(qa.exportQaReport(player) && !qa.inventory().extractItem(2, 1, false).isEmpty(),
                    "High-rho FZ wafer must pass C-V full depletion and export QA card");
            qa.configure(1, 200, false, true);
            h.assertTrue(qa.evaluateFourPoint().highResistivityFz(), "4-Point probe must classify FZ wafer");

            qa.inventory().setStackInSlot(0, DetectorContent.HPGE_DETECTOR_HEAD.toStack());
            qa.configure(2, 200, true, true);
            h.assertTrue(!qa.exportQaReport(player), "Breached seal must fail Helium Mass-Spec leak test");
            qa.configure(2, 200, false, true);
            h.assertTrue(qa.exportQaReport(player), "Intact UHV seal must pass Helium Mass-Spec leak test");
            h.succeed();
        }
    }
}
