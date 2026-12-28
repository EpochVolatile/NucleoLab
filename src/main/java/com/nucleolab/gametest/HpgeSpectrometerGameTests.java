package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.detector.HpgeCryostatBlock;
import com.nucleolab.detector.HpgeCryostatBlockEntity;
import com.nucleolab.physics.detector.HpgeDetectorSimulator;
import com.nucleolab.radiation.RadiationContent;
import com.nucleolab.sample.SampleContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.detector.DetectorContent.*;

/**
 * WP-36 in-world GameTest verifying the 3x3x4 77 K LN2-Cooled HPGe Semiconductor Spectrometer:
 *  - Warm 295 K germanium trips the thermal HV bias interlock.
 *  - Loading Liquid Nitrogen canisters cools the crystal to 77.4 K.
 *  - At 77 K with +3500 V HV bias engaged, HPGe resolves U-235 (185.7 keV) vs Ra-226 (186.2 keV)
 *    at ~0.19% FWHM and exports a calibrated SpectrumDataCard!
 */
@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class HpgeSpectrometerGameTests {
    private HpgeSpectrometerGameTests() {}

    @GameTest(template = "megaplant", timeoutTicks = 140)
    public static void hpgeCryostatCoolingInterlockAndU235VsRa226DoubletResolution(GameTestHelper h) {
        var ctrl = buildHpgeCryostat(h, new BlockPos(8, 2, 8), Direction.NORTH);
        var hpge = (HpgeCryostatBlockEntity) h.getLevel().getBlockEntity(ctrl);
        h.assertTrue(hpge != null, "Missing HpgeCryostatBlockEntity");

        var scan = hpge.inspect();
        h.assertTrue(scan.valid() && scan.leadShielded(), "3x3x4 HPGe cryostat vault must scan valid & shielded");

        // Warm 295 K crystal must reject HV bias and refuse identification!
        hpge.inventory().setStackInSlot(1, SampleContent.sample("u235"));
        h.assertFalse(hpge.acquireSpectrum().hvBiasEngaged(), "Warm 295 K HPGe must block HV bias");
        h.assertTrue(hpge.identifyAndExport(null).isEmpty(), "Warm HPGe must not identify isotopes");

        // Feed Liquid Nitrogen canisters -> cools rapidly to 77.4 K!
        hpge.inventory().setStackInSlot(0, LIQUID_NITROGEN_CANISTER.toStack());
        h.runAfterDelay(55, () -> {
            h.assertTrue(hpge.crystalTempK() <= HpgeDetectorSimulator.MAX_OPERATING_TEMP_K,
                    "LN2 Dewar must cool HPGe below 105 K, got " + hpge.crystalTempK());
            hpge.primeCryo77K(2000, true);

            // 1. Cleanly identifies U-235 (185.7 keV) & exports SpectrumDataCard!
            hpge.inventory().setStackInSlot(1, SampleContent.sample("u235"));
            hpge.inventory().setStackInSlot(2, SPECTRUM_DATA_CARD.toStack());
            String idU = hpge.identifyAndExport(null);
            h.assertTrue("u235".equals(idU), "77 K HPGe must uniquely identify U-235 (185.7 keV), got " + idU);
            var card = hpge.inventory().extractItem(3, 1, false);
            var rep = card.get(REPORT_DATA.get());
            h.assertTrue(rep != null && rep.fwhm662() < 0.25 && "u235".equals(rep.identifiedNuclideId()),
                    "Exported HPGe report card must show <0.25% FWHM and U-235 ID");

            // 2. Cleanly distinguishes Ra-226 (186.2 keV) right next door!
            hpge.inventory().setStackInSlot(1, SampleContent.sample("ra226"));
            String idRa = hpge.identifyAndExport(null);
            h.assertTrue("ra226".equals(idRa), "77 K HPGe must uniquely identify Ra-226 (186.2 keV), got " + idRa);
            h.succeed();
        });
    }

    public static BlockPos buildHpgeCryostat(GameTestHelper h, BlockPos localCtrl, Direction front) {
        var ctrl = h.absolutePos(localCtrl);
        var level = h.getLevel();
        Direction back = front.getOpposite();
        Direction right = front.getClockWise();
        BlockPos center = ctrl.relative(back);

        for (int dy = 0; dy <= 3; dy++) {
            for (int rx = -1; rx <= 1; rx++) {
                for (int rz = -1; rz <= 1; rz++) {
                    BlockPos p = center.relative(right, rx).relative(back, rz).above(dy);
                    if (p.equals(ctrl)) {
                        level.setBlockAndUpdate(p, HPGE_CRYOSTAT.get().defaultBlockState()
                                .setValue(HpgeCryostatBlock.FACING, front));
                    } else if (rx == 0 && rz == 0 && dy == 0) {
                        level.setBlockAndUpdate(p, LN2_DEWAR_TANK.get().defaultBlockState());
                    } else if (rx == 0 && rz == 0 && dy == 1) {
                        level.setBlockAndUpdate(p, HPGE_DETECTOR_HEAD.get().defaultBlockState());
                    } else if (rx == 0 && rz == 0 && dy == 2) {
                        level.setBlockAndUpdate(p, Blocks.AIR.defaultBlockState());
                    } else if ((dy == 1 || dy == 2) && rx == 0 && rz == -1) {
                        level.setBlockAndUpdate(p, RadiationContent.LEAD_GLASS.get().defaultBlockState());
                    } else {
                        level.setBlockAndUpdate(p, MCA_LEAD_CASTLE.get().defaultBlockState());
                    }
                }
            }
        }
        return ctrl;
    }
}
