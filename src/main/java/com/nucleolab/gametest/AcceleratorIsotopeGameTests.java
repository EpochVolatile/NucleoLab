package com.nucleolab.gametest;

import com.nucleolab.museum.Archive;
import com.nucleolab.museum.Piece;

import com.nucleolab.NucleoLab;
import com.nucleolab.accelerator.*;
import com.nucleolab.guide.Experiment;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.physics.accelerator.IsotopeProductionSimulator.TargetRecipe;
import com.nucleolab.physics.accelerator.RadiotherapySimulator.BeamModality;
import com.nucleolab.physics.nuclide.NuclideRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.accelerator.AcceleratorContent.*;
import static com.nucleolab.gametest.EndToEndMvpGameTests.run;
import static com.nucleolab.gametest.GuideGameTests.earned;

/**
 * End-to-End 7.0.0 GameTest verifying /nucleolab accelerator_isotope_center, Tandem/SRF LINAC,
 * Isochronous Cyclotron, Synchrotron FODO Resonance -> Beam Dump, LWFA, Dual-Route Isotope Production
 * (cooling burn-through vs Lu-177 & F-18), Lead-Glass HEPA Hot Cell QC -> FDG/Lu-177 vials,
 * Proton Bragg Peak zero exit dose, BNCT, Exp 56-62, unlock_all, and reset!
 */
@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class AcceleratorIsotopeGameTests {
    private AcceleratorIsotopeGameTests() {}

    @GameTest(template = "megaplant", timeoutTicks = 240)
    public static void acceleratorIsotopeCenterAllStationsAndExp56To62(GameTestHelper h) {
        var level = h.getLevel();
        var origin = h.absolutePos(new BlockPos(23, 1, 4));
        try (var player = new LabTestPlayer(level)) {
            player.setYRot(0f); // SOUTH: at(rx, dy, rz) = origin.offset(-rx, dy, rz)
            player.setPos(Vec3.atBottomCenterOf(origin));

            var obs = origin.offset(0, 1, 9);
            level.setBlockAndUpdate(obs, Blocks.STONE.defaultBlockState());
            h.assertTrue(run(player, "accelerator_isotope_center") == 0, "Obstructed center must abort");
            level.setBlockAndUpdate(obs, Blocks.AIR.defaultBlockState());

            h.assertTrue(run(player, "accelerator_isotope_center") == 1, "Clear center must build");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).completedExperiments().isEmpty(), "Zero free discoveries");

            // Wing 1: Tandem + 2K SRF LINAC -> Exp 56
            var lin = (TandemLinacBlockEntity) level.getBlockEntity(origin.offset(9, 1, 7));
            h.assertTrue(lin != null, "Tandem/LINAC missing");
            lin.configureTandem(10, 4, false);
            h.assertFalse(lin.fireBeam(player), "10 MV Tandem without SF6 must HV arc!");
            lin.configureTandem(10, 4, true);
            h.assertTrue(lin.fireBeam(player), "10 MV Tandem with SF6 + Stripper Foil must pass");
            lin.inventory().setStackInSlot(0, new ItemStack(NIOBIUM_SRF_CAVITY.get(), 4));
            lin.configureLinac(25, false, true);
            h.assertFalse(lin.fireBeam(player), "Warm Nb SRF LINAC must quench!");
            lin.configureLinac(25, true, true);
            h.assertTrue(lin.fireBeam(player), "2 K Nb SRF LINAC must extract beam");
            h.assertTrue(earned(player, Experiment.TANDEM_AND_SRF_LINAC), "Must earn exp_56");

            // Isochronous Cyclotron (Exp 57) + Synchrotron FODO Ring & LWFA (Exp 58)
            var ring = (RingAcceleratorBlockEntity) level.getBlockEntity(origin.offset(9, 1, 12));
            h.assertTrue(ring != null, "Ring Accelerator missing");
            ring.configureIsochronous(120, false, true);
            h.assertFalse(ring.operateRing(player), "Flat-B 120 MeV cyclotron must slip RF phase!");
            h.assertTrue(Archive.entry(player,Piece.UP)==null,"Failed orbit archived a proton model");
            ring.configureIsochronous(120, true, true);
            h.assertTrue(ring.operateRing(player), "Isochronous AVF 120 MeV cyclotron must pass");
            h.assertTrue(earned(player, Experiment.ISOCHRONOUS_CYCLOTRON), "Must earn exp_57");

            ring.configureSynchrotron(12, 4.50, true, true);
            h.assertFalse(ring.operateRing(player), "Half-integer tune Q=4.50 must trip BLM Beam Dump!");
            h.assertTrue(Archive.entry(player,Piece.DOWN)==null && Archive.entry(player,Piece.UP).source().equals("cyclotron"),
                    "Failed storage or lost composition record");
            ring.configureSynchrotron(12, 4.23, true, true);
            h.assertTrue(ring.operateRing(player), "Safe tune Q=4.23 with Beam Dump must store");
            ring.configureLwfa(200);
            h.assertTrue(ring.operateRing(player), "200 TW LWFA must lock wakefield");
            h.assertTrue(Archive.entry(player,Piece.DOWN).source().equals("ring")
                    && Archive.entry(player,Piece.ELECTRON).primary()==ring.evaluateLwfa().outputElectronEnergyGeV()
                    && player.getData(GuideContent.DISCOVERY).standardModel().isEmpty(),"Beam evidence changed collider answers");
            h.assertTrue(earned(player, Experiment.SYNCHROTRON_FODO_RING), "Must earn exp_58");

            // Wing 2: Dual-Route Isotope Production (Exp 59) + HEPA Hot Cell QC (Exp 60)
            var tgt = (IsotopeTargetBlockEntity) level.getBlockEntity(origin.offset(2, 1, 9));
            h.assertTrue(tgt != null, "Target Station missing");
            tgt.configure(TargetRecipe.F18_O18, 18, 60, false);
            h.assertFalse(tgt.irradiateTarget(player), "Uncooled high-current F-18 target must burn through!");
            tgt.configure(TargetRecipe.F18_O18, 18, 60, true);
            h.assertTrue(tgt.irradiateTarget(player), "Cooled F-18 target must yield capsule");
            var f18Cap = tgt.inventory().extractItem(2, 1, false);
            h.assertTrue(IrradiatedCapsuleItem.get(f18Cap).isIrradiated(), "F-18 capsule must carry MBq data");

            tgt.configure(TargetRecipe.LU177_YB, 0, 0, true);
            h.assertTrue(tgt.irradiateTarget(player), "Reactor Rabbit Lu-177 must yield capsule");
            var luCap = tgt.inventory().extractItem(2, 1, false);
            h.assertTrue(earned(player, Experiment.DUAL_ROUTE_ISOTOPES), "Must earn exp_59");

            var hc = (HotCellBlockEntity) level.getBlockEntity(origin.offset(-2, 1, 9));
            h.assertTrue(hc != null, "Hot Cell missing");
            hc.inventory().setStackInSlot(0, f18Cap);
            hc.configure(false, true, true);
            h.assertFalse(hc.processAndRelease(player), "Positive-pressure HEPA off must lock out Hot Cell!");
            hc.configure(true, true, true);
            h.assertTrue(hc.processAndRelease(player), "Negative-pressure HEPA + 6.0.0 QC must release F-18 FDG!");
            h.assertTrue(hc.inventory().extractItem(3, 1, false).is(FDG_F18_VIAL.get()), "Must emit FDG F-18 vial!");
            hc.inventory().setStackInSlot(0, luCap);
            h.assertTrue(hc.processAndRelease(player), "Hot Cell must release Lu-177 PSMA vial & discover lu177");
            h.assertTrue(hc.inventory().extractItem(3, 1, false).is(LU177_PSMA_VIAL.get()), "Must emit Lu-177 PSMA vial!");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).discoveredNuclides().contains("lu177"), "Must discover lu177");
            h.assertTrue(earned(player, Experiment.HOT_CELL_RADIOPHARMA), "Must earn exp_60");

            // Wing 3: Proton Bragg Peak (Exp 61) + BNCT (Exp 62)
            var rad = (RadiotherapyBlockEntity) level.getBlockEntity(origin.offset(-9, 1, 9));
            h.assertTrue(rad != null, "Radiotherapy Gantry missing");
            rad.configureBragg(BeamModality.XRAY_6MV, 15, 6, false);
            h.assertFalse(rad.deliverPlan(player), "6 MV X-ray has high entrance/exit dose vs Bragg Peak");
            rad.configureBragg(BeamModality.PROTON_BRAGG, 15, 147, false);
            h.assertTrue(rad.deliverPlan(player), "147 MeV Proton Bragg Peak @ 15 cm must pass");
            h.assertTrue(earned(player, Experiment.PROTON_BRAGG_GANTRY), "Must earn exp_61");

            rad.configureBnct(false);
            h.assertFalse(rad.deliverPlan(player), "Unfiltered fast neutrons must fail BNCT");
            rad.configureBnct(true);
            h.assertTrue(rad.deliverPlan(player), "Epithermal BNCT with Borax 10B must pass");
            h.assertTrue(earned(player, Experiment.BNCT_CELLULAR_THERAPY), "Must earn exp_62");

            GuideProgress.setAll(player, true);
            var full = player.getData(GuideContent.DISCOVERY);
            h.assertTrue(full.completedExperiments().size() == Experiment.values().length, "Expected all experiments");
            h.assertTrue(full.discoveredNuclides().size() == NuclideRegistry.core().size(), "Expected all 44 nuclides");
            GuideProgress.setAll(player, false);
            h.succeed();
        }
    }
}
