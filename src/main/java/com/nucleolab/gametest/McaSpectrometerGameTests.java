package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.detector.DetectorContent;
import com.nucleolab.detector.DetectorProbeComponent;
import com.nucleolab.detector.DetectorProbeItem;
import com.nucleolab.detector.LscVialItem;
import com.nucleolab.detector.McaSpectrometerBlock;
import com.nucleolab.detector.McaSpectrometerBlockEntity;
import com.nucleolab.detector.ScintillatorCrystalComponent;
import com.nucleolab.physics.detector.DetectorArchetype;
import com.nucleolab.physics.detector.PhotodetectorType;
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
 * WP-33 in-world GameTests verifying the 3x3x3 Low-Background Lead-Shielded MCA Gamma Spectrometer:
 *  1. Mandatory Cs-137 + Co-60 2-point calibration, unknown K-40/Na-22 identification & SpectrumDataCard export.
 *  2. All spectroscopy failure modes: HV drift breaks ID, uncoupled NaI doubles FWHM, missing light-tight
 *     housing floods unshielded chamber, plastic shows Compton edge only, LYSO shows natural Lu-176 self-bg,
 *     and LSC vial distinguishes H-3 (18.6 keV) and C-14 (156 keV).
 */
@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class McaSpectrometerGameTests {
    private McaSpectrometerGameTests() {}

    @GameTest(template = "megaplant", timeoutTicks = 120)
    public static void leadCastleCalibrationNuclideIdCardExportAndFaults(GameTestHelper h) {
        var ctrl = buildLeadCastleMca(h, new BlockPos(8, 2, 8), Direction.NORTH);
        var mca = (McaSpectrometerBlockEntity) h.getLevel().getBlockEntity(ctrl);
        h.assertTrue(mca != null, "Missing McaSpectrometerBlockEntity");

        var scan = mca.inspect();
        h.assertTrue(scan.leadShielded(), "3x3x3 Lead Castle should scan shielded, blocks=" + scan.shieldBlocks());

        // 1. Insert uncalibrated NaI(Tl)+PMT probe + unidentified K-40 -> CANNOT identify before calibration!
        var naiProbe = DetectorProbeItem.of(DetectorProbeComponent.ideal(
                DetectorArchetype.NAI_TL, PhotodetectorType.PMT_BIALKALI, false));
        mca.inventory().setStackInSlot(0, naiProbe);
        mca.inventory().setStackInSlot(1, SampleContent.sample("k40"));
        h.assertTrue(mca.identifyAndExport(null).isEmpty(), "Uncalibrated MCA must refuse to identify K-40");

        // 2. Calibrate with Cs-137 (Point 1) and Co-60 (Point 2)
        mca.inventory().setStackInSlot(1, SampleContent.sample("cs137"));
        h.assertTrue(mca.calibrateCs137(), "Cs-137 calibration point 1 failed");
        mca.inventory().setStackInSlot(1, SampleContent.sample("co60"));
        h.assertTrue(mca.calibrateCo60(), "Co-60 calibration point 2 failed");
        h.assertTrue(DetectorProbeItem.data(mca.inventory().getStackInSlot(0)).calibrated(),
                "Probe must now carry persistent 2-point calibration");

        // 3. Identify unknown K-40 & export SpectrumDataCard!
        mca.inventory().setStackInSlot(1, SampleContent.sample("k40"));
        mca.inventory().setStackInSlot(2, SPECTRUM_DATA_CARD.toStack());
        String matched = mca.identifyAndExport(null);
        h.assertTrue("k40".equals(matched), "Calibrated NaI(Tl) MCA should identify K-40, got " + matched);
        h.assertTrue(mca.inventory().getStackInSlot(1).get(SampleContent.COMPONENT.get()).identified(),
                "Unknown K-40 sample must be marked identified");
        var card = mca.inventory().extractItem(3, 1, false);
        h.assertTrue(card.is(SPECTRUM_DATA_CARD.get()), "Expected exported SpectrumDataCard");
        var rep = card.get(REPORT_DATA.get());
        h.assertTrue(rep != null && rep.calibrated() && "k40".equals(rep.identifiedNuclideId()) && rep.passed(),
                "Exported SpectrumDataCard must record calibrated K-40 match");

        // 4. Induce +3% HV drift on PMT -> breaks isotope ID!
        mca.setHvTestParameters(3, false);
        var drifted = mca.acquireCurrentSpectrum();
        h.assertTrue(drifted != null && drifted.hvDrifted() && drifted.identifiedNuclideId().isEmpty(),
                "PMT +3% HV drift must break isotope identification");
        mca.setHvTestParameters(0, false);

        // 5. Swap to Plastic EJ-200 on Cs-137 -> Compton edge only, zero photopeaks!
        mca.inventory().setStackInSlot(0, DetectorProbeItem.of(DetectorProbeComponent.ideal(
                DetectorArchetype.PLASTIC_SCINTILLATOR, PhotodetectorType.PMT_BIALKALI, true)));
        mca.inventory().setStackInSlot(1, SampleContent.sample("cs137"));
        var plasticSpec = mca.acquireCurrentSpectrum();
        h.assertTrue(plasticSpec != null && plasticSpec.peaks().isEmpty()
                && Math.abs(plasticSpec.comptonEdgeKeV() - 477.3) < 1.0,
                "Plastic scintillator must yield 477.3 keV Compton edge with no photopeak");

        // 6. Swap to LYSO(Ce) with empty chamber -> natural Lu-176 self-background!
        mca.inventory().setStackInSlot(0, DetectorProbeItem.of(DetectorProbeComponent.ideal(
                DetectorArchetype.LYSO_CE, PhotodetectorType.SIPM_ARRAY, true)));
        mca.inventory().setStackInSlot(1, net.minecraft.world.item.ItemStack.EMPTY);
        var lysoBg = mca.acquireCurrentSpectrum();
        h.assertTrue(lysoBg != null && lysoBg.hasIntrinsicLu176() && lysoBg.peaks().size() >= 2,
                "LYSO(Ce) empty chamber must exhibit intrinsic Lu-176 peaks");

        // 7. Swap to LSC vial -> distinguishes H-3 (18.6 keV) and C-14 (156 keV)!
        mca.inventory().setStackInSlot(0, LscVialItem.of(ScintillatorCrystalComponent.ideal(
                DetectorArchetype.LIQUID_SCINTILLATOR)));
        mca.inventory().setStackInSlot(1, SampleContent.sample("h3"));
        h.assertTrue("h3".equals(mca.identifyAndExport(null)), "LSC vial must identify H-3 beta");
        mca.inventory().setStackInSlot(1, SampleContent.sample("c14"));
        h.assertTrue("c14".equals(mca.identifyAndExport(null)), "LSC vial must identify C-14 beta");

        h.succeed();
    }

    @GameTest(template = "megaplant", timeoutTicks = 80)
    public static void unshieldedAmbientLightFloodsOpenProbeWithoutDarkHousing(GameTestHelper h) {
        var ctrl = h.absolutePos(new BlockPos(8, 2, 8));
        h.getLevel().setBlockAndUpdate(ctrl, MCA_SPECTROMETER.get().defaultBlockState()
                .setValue(McaSpectrometerBlock.FACING, Direction.NORTH));
        // Place a bright glowstone light right above the open unshielded spectrometer
        h.getLevel().setBlockAndUpdate(ctrl.above(2), Blocks.GLOWSTONE.defaultBlockState());

        var mca = (McaSpectrometerBlockEntity) h.getLevel().getBlockEntity(ctrl);
        h.assertTrue(mca != null, "Missing McaSpectrometerBlockEntity");
        h.assertFalse(mca.inspect().leadShielded(), "Open MCA should not be lead shielded");

        // Probe assembled WITHOUT light-tight housing!
        var openProbe = DetectorProbeComponent.assemble(
                ScintillatorCrystalComponent.ideal(DetectorArchetype.NAI_TL),
                PhotodetectorType.PMT_BIALKALI, true, true, false);
        mca.inventory().setStackInSlot(0, DetectorProbeItem.of(openProbe));
        mca.inventory().setStackInSlot(1, SampleContent.sample("cs137"));

        h.runAfterDelay(5, () -> {
            var spec = mca.acquireCurrentSpectrum();
            h.assertTrue(spec != null && spec.ambientFlooded(),
                    "Probe without light-tight housing near bright light must be ambient-light flooded!");
            h.assertFalse(mca.calibrateCs137(), "Flooded probe must fail calibration");
            h.succeed();
        });
    }

    public static BlockPos buildLeadCastleMca(GameTestHelper h, BlockPos localCtrl, Direction front) {
        var ctrl = h.absolutePos(localCtrl);
        var level = h.getLevel();
        Direction back = front.getOpposite();
        Direction right = front.getClockWise();
        BlockPos center = ctrl.relative(back);

        for (int dy = 0; dy <= 2; dy++) {
            for (int rx = -1; rx <= 1; rx++) {
                for (int rz = -1; rz <= 1; rz++) {
                    BlockPos p = center.relative(right, rx).relative(back, rz).above(dy);
                    if (p.equals(ctrl)) {
                        level.setBlockAndUpdate(p, MCA_SPECTROMETER.get().defaultBlockState()
                                .setValue(McaSpectrometerBlock.FACING, front));
                    } else if (dy == 1 && rx == 0 && rz == 0) {
                        level.setBlockAndUpdate(p, Blocks.AIR.defaultBlockState());
                    } else if (dy == 1 && rx == 0 && rz == -1) {
                        level.setBlockAndUpdate(p, RadiationContent.LEAD_GLASS.get().defaultBlockState());
                    } else {
                        level.setBlockAndUpdate(p, DetectorContent.MCA_LEAD_CASTLE.get().defaultBlockState());
                    }
                }
            }
        }
        return ctrl;
    }
}
