package com.nucleolab.physics.quantum;

import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.physics.frontier.NuclearQuizBank;
import com.nucleolab.physics.nuclide.NuclideRegistry;
import com.nucleolab.physics.quantum.BindingEnergySimulator.ReactionChannel;
import com.nucleolab.physics.quantum.PenningTrapSimulator.*;
import com.nucleolab.physics.quantum.WuParitySimulator.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class QuantumNuclearPhysicsTest {
    @Test
    void nuclideRegistryReaches60CoreNuclidesWithLi11AndFe56() {
        assertTrue(NuclideRegistry.core().size() >= 60);
        assertEquals("be11", NuclideRegistry.require("li11").branches().get(0).daughterId());
        assertEquals("b11", NuclideRegistry.require("be11").branches().get(0).daughterId());
        assertTrue(NuclideRegistry.require("fe56").stable());
        assertTrue(MonumentalKind.values().length >= 17);
        assertTrue(NuclearQuizBank.QUESTIONS.size() >= 60);
    }

    @Test
    void semfBindingCurvePeaksNearFe56AndProvesEndothermicIronWall() {
        double baHe4 = BindingEnergySimulator.bindingPerNucleon(4, 2);
        double baFe56 = BindingEnergySimulator.bindingPerNucleon(56, 26);
        double baU235 = BindingEnergySimulator.bindingPerNucleon(235, 92);
        assertTrue(baFe56 > baHe4 && baFe56 > baU235, "Fe-56 must sit above both He-4 and U-235 on B/A curve!");
        assertTrue(baFe56 > 8.4 && baFe56 < 9.2);

        var dt = BindingEnergySimulator.evaluate(ReactionChannel.DT_FUSION);
        var u235 = BindingEnergySimulator.evaluate(ReactionChannel.U235_FISSION);
        var iron = BindingEnergySimulator.evaluate(ReactionChannel.IRON_WALL_FUSION);
        assertTrue(dt.exothermic() && dt.qValueMeV() > 17.0);
        assertTrue(u235.exothermic() && u235.qValueMeV() > 190.0);
        assertFalse(iron.exothermic());
        assertTrue(iron.qValueMeV() < -50.0, "Fe-56 + Fe-56 fusion must be strongly endothermic!");
        assertEquals(32, iron.baCurve32().length);
    }

    @Test
    void penningTrapRequiresUhvQuadrupole7TAndResonantRfToWeighLi11Halo() {
        var noVac = PenningTrapSimulator.evaluate(new TrapInput(TrappedIon.LI11_HALO, 7.0, true, false, 0.0, false));
        assertFalse(noVac.massDefectMeasured());
        var noV0 = PenningTrapSimulator.evaluate(new TrapInput(TrappedIon.LI11_HALO, 7.0, false, true, 0.0, false));
        assertFalse(noV0.massDefectMeasured());
        var detuned = PenningTrapSimulator.evaluate(new TrapInput(TrappedIon.LI11_HALO, 7.0, true, true, 40.0, false));
        assertFalse(detuned.massDefectMeasured());
        var ok = PenningTrapSimulator.evaluate(new TrapInput(TrappedIon.LI11_HALO, 7.0, true, true, 0.0, true));
        assertTrue(ok.massDefectMeasured() && ok.cyclotronFreqMHz() > 9.0 && ok.relativePrecisionPpb() < 2.0);
    }

    @Test
    void wuCobalt60ParityViolationFlipsWithBFieldPolarityAt10mKOnly() {
        var warm = WuParitySimulator.evaluate(new WuInput(true, 4.2, +1, false));
        assertFalse(warm.parityViolationProven(), "4.2 K is too warm — thermal kT destroys Co-60 nuclear alignment!");
        var bUp = WuParitySimulator.evaluate(new WuInput(true, 0.01, +1, true));
        var bDown = WuParitySimulator.evaluate(new WuInput(true, 0.01, -1, true));
        assertTrue(bUp.parityViolationProven() && bDown.parityViolationProven());
        assertTrue(bUp.betaCountOppositeSpin() > bUp.betaCountAlongSpin(), "With B Up, β- prefer DOWN opposite spin!");
        assertTrue(bDown.betaCountAlongSpin() > bDown.betaCountOppositeSpin(), "Flipping B Down reverses β- asymmetry!");
        assertEquals(-bUp.measuredAsymmetryPct(), bDown.measuredAsymmetryPct(), 1e-6);
        assertEquals(1.0, bUp.gammaSymmetryRatio(), 1e-6);
    }

    @Test void frequencyUsesChargeAndMassInUnifiedAtomicMassUnits() {
        var li=PenningTrapSimulator.evaluate(new TrapInput(TrappedIon.LI11_HALO,7,true,true,0,true));
        var sn=PenningTrapSimulator.evaluate(new TrapInput(TrappedIon.SN132_DOUBLY_MAGIC,7,true,true,0,true));
        assertEquals(9.733389,li.cyclotronFreqMHz(),1e-6);
        assertEquals(8.147157,sn.cyclotronFreqMHz(),1e-6);
    }
}
