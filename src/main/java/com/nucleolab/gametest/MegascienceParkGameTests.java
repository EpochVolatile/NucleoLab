package com.nucleolab.gametest;

import com.nucleolab.museum.Archive;
import com.nucleolab.museum.Piece;

import com.nucleolab.NucleoLab;
import com.nucleolab.guide.Experiment;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.megascience.*;
import com.nucleolab.physics.megascience.CosmicAndRibSimulator;
import com.nucleolab.physics.megascience.CosmicAndRibSimulator.RibInput;
import com.nucleolab.physics.megascience.CosmicAndRibSimulator.RibTargetMode;
import com.nucleolab.physics.megascience.OnionColliderSimulator.PhysicsChannel;
import com.nucleolab.physics.megascience.SynchrotronLightSimulator.InsertionDevice;
import com.nucleolab.physics.nuclide.NuclideRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.gametest.EndToEndMvpGameTests.run;
import static com.nucleolab.gametest.GuideGameTests.earned;
import static com.nucleolab.megascience.MegascienceContent.*;

/**
 * End-to-End 8.0.0 GameTest verifying /nucleolab megascience_park & ALL FIVE Non-Fusion Megascience Facilities:
 * CSNS Spallation, SSRF/XFEL Light Source, 6-Layer Onion Collider Hall, Deep Underground JUNO & PandaX,
 * LHAASO PeV Array & HIAF RIB/Superheavy Separator, Exp 63-69, unlock_all (69/69 & 47/47), and reset!
 */
@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class MegascienceParkGameTests {
    private MegascienceParkGameTests() {}

    @GameTest(template = "megaplant", timeoutTicks = 240)
    public static void megascienceParkAllFiveFacilitiesAndExp63To69(GameTestHelper h) {
        var level = h.getLevel();
        var origin = h.absolutePos(new BlockPos(23, 1, 4));
        try (var player = new LabTestPlayer(level)) {
            player.setYRot(0f); // SOUTH: at(rx, dy, rz) = origin.offset(-rx, dy, rz)
            player.setPos(Vec3.atBottomCenterOf(origin));

            var obs = origin.offset(0, 1, 11);
            level.setBlockAndUpdate(obs, Blocks.STONE.defaultBlockState());
            h.assertTrue(run(player, "megascience_park") == 0, "Obstructed megascience_park must abort");
            level.setBlockAndUpdate(obs, Blocks.AIR.defaultBlockState());

            h.assertTrue(run(player, "megascience_park") == 1, "Clear megascience_park must build");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).completedExperiments().isEmpty(), "Zero free discoveries");

            // 1. CSNS Spallation (Exp 63)
            var csns = (SpallationSourceBlockEntity) level.getBlockEntity(origin.offset(10, 1, 8));
            h.assertTrue(csns != null, "CSNS missing");
            csns.configure(1.6, false);
            h.assertFalse(csns.fireSpallation(player), "Unmoderated warm CSNS must not lock cold TOF");
            csns.configure(1.6, true);
            h.assertTrue(csns.fireSpallation(player), "1.6 GeV + 20 K H2 CSNS must lock TOF");
            h.assertTrue(earned(player, Experiment.CSNS_SPALLATION_TOF), "Must earn exp_63");

            // 2. SSRF/XFEL Light Source (Exp 64)
            var ssrf = (SynchrotronLightBlockEntity) level.getBlockEntity(origin.offset(10, 1, 14));
            h.assertTrue(ssrf != null, "SSRF missing");
            ssrf.configure(InsertionDevice.WIGGLER, 12, true);
            h.assertFalse(ssrf.resolveCrystal(player), "Broad Wiggler must ask for coherent Undulator");
            h.assertTrue(Archive.entry(player,Piece.PHOTON)==null,"Unresolved crystal entered collection");
            ssrf.configure(InsertionDevice.UNDULATOR, 12, true);
            h.assertTrue(ssrf.resolveCrystal(player), "Undulator Si(111) Bragg must pass");
            h.assertTrue(Archive.entry(player,Piece.PHOTON).source().equals("light"),"No diffraction record");
            h.assertTrue(earned(player, Experiment.SSRF_UNDULATOR_BRAGG), "Must earn exp_64");

            // 3. 6-Layer Onion Collider Hall (Exp 65)
            var onion = (OnionColliderBlockEntity) level.getBlockEntity(origin.offset(0, 1, 11));
            h.assertTrue(onion != null, "Onion Collider missing");
            var savedEcal = onion.inventory().extractItem(2, 1, false);
            onion.configure(PhysicsChannel.HIGGS_DIPHOTON, true, true);
            h.assertFalse(onion.collideAndReconstruct(player), "Missing Crystal ECAL must blind H->gg!");
            onion.inventory().setStackInSlot(2, savedEcal);
            h.assertTrue(onion.collideAndReconstruct(player), "All 6 Onion layers must reconstruct H->gg");
            h.assertTrue(earned(player, Experiment.ONION_COLLIDER_LAYERS), "Must earn exp_65");

            // 4. Deep Underground JUNO (Exp 66) & PandaX (Exp 67)
            var deep = (DeepUndergroundBlockEntity) level.getBlockEntity(origin.offset(-10, 1, 8));
            h.assertTrue(deep != null, "Deep Lab missing");
            deep.configureJuno(20, 53);
            h.assertFalse(deep.acquireDeepData(player), "Surface 20 m overburden must fail JUNO!");
            deep.configureJuno(2400, 53);
            h.assertTrue(deep.acquireDeepData(player), "2400 m Jinping JUNO 53 km + Gd-157 must pass");
            h.assertTrue(earned(player, Experiment.JUNO_REACTOR_NEUTRINOS), "Must earn exp_66");

            deep.inventory().setStackInSlot(0, new ItemStack(LIQUID_XENON_BOTTLE.get()));
            deep.configurePandaX(2400, true, false);
            h.assertFalse(deep.acquireDeepData(player), "ER background must be rejected");
            deep.configurePandaX(2400, true, true);
            h.assertTrue(deep.acquireDeepData(player), "Deep 2400 m PandaX WIMP NR band must pass & unlock xe136");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).discoveredNuclides().contains("xe136"), "Must discover xe136");
            h.assertTrue(earned(player, Experiment.PANDAX_XENON_DARK_MATTER), "Must earn exp_67");

            // 5. LHAASO PeV Array (Exp 68) & HIAF RIB/Superheavy (Exp 69)
            var cr = (CosmicRibBlockEntity) level.getBlockEntity(origin.offset(-10, 1, 14));
            h.assertTrue(cr != null, "Cosmic/RIB missing");
            cr.configureLhaaso(true, false);
            h.assertFalse(cr.observeFrontier(player), "Hadronic proton shower must be rejected by muon veto");
            cr.configureLhaaso(true, true);
            h.assertTrue(cr.observeFrontier(player), "Muon-poor PeV gamma shower must pass LHAASO");
            try(var peer=new LabTestPlayer(level)){
                peer.setPos(player.position());
                cr.configureLhaaso(true,false);
                h.assertTrue(!cr.observeFrontier(peer) && Archive.entry(peer,Piece.PHOTON)==null,"Vetoed shower");
                cr.configureLhaaso(true,true);
                h.assertTrue(cr.observeFrontier(peer) && Archive.entry(peer,Piece.PHOTON).source().equals("shower")
                        && Archive.entry(player,Piece.PHOTON).source().equals("light"),"Lost first photon or wrong collector");
            }
            h.assertTrue(earned(player, Experiment.LHAASO_PEV_COSMIC), "Must earn exp_68");

            double snBrho = CosmicAndRibSimulator.evaluateRib(new RibInput(RibTargetMode.DOUBLY_MAGIC_SN132, 0, false)).requiredBrhoTm();
            cr.configureRib(RibTargetMode.DOUBLY_MAGIC_SN132, snBrho);
            h.assertTrue(cr.observeFrontier(player), "Tuned B*rho must isolate doubly magic Sn-132!");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).discoveredNuclides().contains("sn132"), "Must discover sn132");
            h.assertTrue(earned(player, Experiment.HIAF_RIB_SUPERHEAVY), "Must earn exp_69");

            GuideProgress.setAll(player, true);
            var full = player.getData(GuideContent.DISCOVERY);
            h.assertTrue(full.completedExperiments().size() == Experiment.values().length, "Expected all experiments");
            h.assertTrue(full.discoveredNuclides().size() == NuclideRegistry.core().size(), "Expected all 47 nuclides");
            GuideProgress.setAll(player, false);
            h.succeed();
        }
    }
}
