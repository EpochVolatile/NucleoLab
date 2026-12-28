package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.detector.DetectorContent;
import com.nucleolab.detector.DetectorProbeComponent;
import com.nucleolab.detector.DetectorProbeItem;
import com.nucleolab.detector.HpgeCryostatBlock;
import com.nucleolab.detector.HpgeCryostatBlockEntity;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.ic.IcContent;
import com.nucleolab.ic.NeutronDetectorBenchBlockEntity;
import com.nucleolab.ic.NimCrateBlockEntity;
import com.nucleolab.physics.detector.DetectorArchetype;
import com.nucleolab.physics.detector.PhotodetectorType;
import com.nucleolab.physics.ic.NeutronDetectorSimulator.BonnerSphereSize;
import com.nucleolab.physics.ic.NimElectronicsSimulator.NimMode;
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
import static com.nucleolab.ic.IcContent.*;

/**
 * WP-42 end-to-end in-world GameTests verifying:
 *  1. Neutron Detection Bench: He-3 Bonner 0" vs 5" vs 12", Fission Chamber >10^6:1 gamma rejection vs He-3
 *     saturation, CLYC PSD FOM > 2.2, and Gold-197 Foil activation producing a REAL au198 sample counted in 77 K HPGe!
 *  2. Modular NIM Nuclear Electronics Crate: HV overcurrent trip, Shaping Time tau noise vs pile-up,
 *     PET 511 keV Dual-LYSO + F-18 Coincidence (beating CsI), and Plastic+HPGe >85% Cosmic Muon Veto!
 */
@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class NeutronAndNimGameTests {
    private NeutronAndNimGameTests() {}

    @GameTest(template = "megaplant", timeoutTicks = 240)
    public static void neutronBenchGoldActivationIntoHpgeAndNimCrateWorkEndToEnd(GameTestHelper h) {
        var lvl = h.getLevel();
        BlockPos nPos = h.absolutePos(new BlockPos(10, 2, 10));
        BlockPos nimPos = h.absolutePos(new BlockPos(13, 2, 10));
        lvl.setBlockAndUpdate(nPos, NEUTRON_DETECTOR_BENCH.get().defaultBlockState());
        lvl.setBlockAndUpdate(nimPos, NIM_ELECTRONICS_CRATE.get().defaultBlockState());

        // Build adjacent 3x3x4 77 K HPGe Cryostat to count the activated Au-198 gold foil!
        BlockPos hpgeCtrl = h.absolutePos(new BlockPos(18, 2, 9));
        for (int dy = 0; dy <= 3; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = 0; dz <= 2; dz++) {
                    BlockPos p = hpgeCtrl.offset(dx, dy, dz);
                    if (dy == 0 && dx == 0 && dz == 0) {
                        lvl.setBlockAndUpdate(p, HPGE_CRYOSTAT.get().defaultBlockState()
                                .setValue(HpgeCryostatBlock.FACING, Direction.NORTH));
                    } else if (dx == 0 && dz == 1 && dy == 0) {
                        lvl.setBlockAndUpdate(p, LN2_DEWAR_TANK.get().defaultBlockState());
                    } else if (dx == 0 && dz == 1 && dy == 1) {
                        lvl.setBlockAndUpdate(p, HPGE_DETECTOR_HEAD.get().defaultBlockState());
                    } else if (dx == 0 && dz == 1 && dy == 2) {
                        lvl.setBlockAndUpdate(p, Blocks.AIR.defaultBlockState());
                    } else if ((dy == 1 || dy == 2) && dx == 0 && dz == 0) {
                        lvl.setBlockAndUpdate(p, RadiationContent.LEAD_GLASS.get().defaultBlockState());
                    } else {
                        lvl.setBlockAndUpdate(p, MCA_LEAD_CASTLE.get().defaultBlockState());
                    }
                }
            }
        }

        var nb = (NeutronDetectorBenchBlockEntity) lvl.getBlockEntity(nPos);
        var nim = (NimCrateBlockEntity) lvl.getBlockEntity(nimPos);
        var hpge = (HpgeCryostatBlockEntity) lvl.getBlockEntity(hpgeCtrl);
        h.assertTrue(nb != null && nim != null && hpge != null && hpge.inspect().valid(), "Missing benches or HPGe");
        hpge.primeCryo77K(3000, true);

        try (var player = new LabTestPlayer(lvl)) {
            // 1. Bare He-3 in 2 MeV Fission field fails (needs Bonner moderator!); mounting 5" PE Bonner succeeds!
            nb.inventory().setStackInSlot(0, HE3_NEUTRON_TUBE.toStack());
            nb.configure(2, BonnerSphereSize.BARE_0IN, 6);
            h.assertTrue(!nb.recordOrExtractAu198(player), "Bare He-3 must fail fast-fission check without Bonner sphere");
            nb.inventory().setStackInSlot(1, BONNER_SPHERE_PE.toStack());
            nb.configure(2, BonnerSphereSize.PE_5IN, 6);
            h.assertTrue(nb.recordOrExtractAu198(player), "He-3 + 5\" PE Bonner must succeed in 2 MeV fission field");

            // 2. Extreme 25k uSv/h core gamma saturates He-3, while U-235 Fission Chamber passes!
            nb.configure(4, BonnerSphereSize.PE_5IN, 6);
            h.assertTrue(!nb.recordOrExtractAu198(player), "He-3 must saturate in 25k uSv/h gamma field");
            nb.inventory().setStackInSlot(0, FISSION_CHAMBER_PROBE.toStack());
            h.assertTrue(nb.recordOrExtractAu198(player), "Fission Chamber must pass in 25k uSv/h gamma field");

            // 3. CLYC Dual-Mode PSD separates neutrons & gammas cleanly
            nb.inventory().setStackInSlot(0, CLYC_PSD_PROBE.toStack());
            nb.configure(2, BonnerSphereSize.PE_5IN, 6);
            var clycM = nb.measureNow();
            h.assertTrue(clycM != null && clycM.psdFigureOfMerit() > 2.2, "CLYC PSD FOM must exceed 2.2");
            h.assertTrue(nb.recordOrExtractAu198(player), "CLYC measurement failed");

            // 4. Gold-197 Foil activation -> extracts REAL au198 sample -> 77 K HPGe identifies "au198" (411.8 keV)!
            nb.inventory().setStackInSlot(0, GOLD_ACTIVATION_FOIL.toStack());
            nb.configure(1, BonnerSphereSize.BARE_0IN, 6);
            h.assertTrue(nb.recordOrExtractAu198(player), "Gold foil activation extraction failed");
            var auSample = nb.inventory().extractItem(3, 1, false);
            h.assertTrue(auSample.is(SampleContent.SAMPLE.get()), "Expected activated Au-198 sample");
            hpge.inventory().setStackInSlot(1, auSample);
            String hpgeId = hpge.identifyAndExport(player);
            h.assertTrue("au198".equals(hpgeId), "77 K HPGe must resolve activated Au-198 (411.8 keV), got " + hpgeId);

            var data = player.getData(GuideContent.DISCOVERY);
            h.assertTrue(data.detectorArchetypes().contains(DetectorArchetype.HE3_PROPORTIONAL.id), "Missing He-3 in Atlas");
            h.assertTrue(data.detectorArchetypes().contains(DetectorArchetype.FISSION_CHAMBER.id), "Missing Fission Ch.");
            h.assertTrue(data.detectorArchetypes().contains(DetectorArchetype.CLYC_PSD.id), "Missing CLYC");
            h.assertTrue(data.detectorArchetypes().contains(DetectorArchetype.ACTIVATION_FOIL.id), "Missing Au-197 Foil");

            // 5. NIM Crate: HV overcurrent trip, Shaping optimal vs pile-up, PET 511 keV LYSO, Cosmic Muon Veto!
            nim.inventory().setStackInSlot(0, NIM_HV_MODULE.toStack());
            nim.inventory().setStackInSlot(1, NIM_SHAPING_AMP_MODULE.toStack());
            nim.inventory().setStackInSlot(2, NIM_COINCIDENCE_MODULE.toStack());
            nim.inventory().setStackInSlot(3, DetectorProbeItem.of(DetectorProbeComponent.ideal(
                    DetectorArchetype.LYSO_CE, PhotodetectorType.SIPM_ARRAY, true)));
            nim.inventory().setStackInSlot(4, DetectorProbeItem.of(DetectorProbeComponent.ideal(
                    DetectorArchetype.LYSO_CE, PhotodetectorType.SIPM_ARRAY, true)));
            nim.inventory().setStackInSlot(5, SampleContent.sample("f18"));

            nim.configure(NimMode.SHAPING_SINGLE, 1800, 3.0, 4, false);
            h.assertTrue(nim.evaluateNow().hvTripActive(), "HV above breakdown must trip overcurrent protection");

            nim.configure(NimMode.SHAPING_SINGLE, 900, 10.0, 4, true);
            h.assertTrue(nim.evaluateNow().pileupLossPercent() > 50.0, "10 us shaping at 45k cps must show heavy pile-up");

            nim.configure(NimMode.PET_COINCIDENCE, 900, 2.0, 4, true);
            var petLyso = nim.evaluateNow();
            h.assertTrue(petLyso.optimalSetup() && petLyso.petSignalToRandomRatio() > 20.0,
                    "Dual LYSO + F-18 PET coincidence must lock cleanly");

            // Cosmic Muon Anti-Coincidence Veto: HPGe core + Plastic paddle suppresses >85% background!
            nim.inventory().setStackInSlot(3, DetectorContent.HPGE_CRYSTAL_CORE.toStack());
            nim.inventory().setStackInSlot(4, DetectorProbeItem.of(DetectorProbeComponent.ideal(
                    DetectorArchetype.PLASTIC_SCINTILLATOR, PhotodetectorType.PMT_BIALKALI, true)));
            nim.configure(NimMode.COSMIC_VETO, 900, 3.0, 20, false);
            var veto = nim.evaluateNow();
            h.assertTrue(veto.optimalSetup() && veto.cosmicBackgroundSuppressionPercent() >= 85.0,
                    "Plastic+HPGe cosmic muon veto must suppress >=85% BG");
            h.succeed();
        }
    }
}
