package com.nucleolab.physics;

import com.nucleolab.physics.accelerator.IsotopeProductionSimulator;
import com.nucleolab.physics.accelerator.RadiotherapySimulator.*;
import com.nucleolab.physics.climate.Atmosphere;
import com.nucleolab.physics.detector.*;
import com.nucleolab.physics.engfrontier.MedicalCyclotronSimulator;
import com.nucleolab.physics.field.FieldPhysics;
import com.nucleolab.physics.fusion.*;
import com.nucleolab.physics.fusionlab.*;
import com.nucleolab.physics.metrology.ActivityStandardsSimulator;
import com.nucleolab.physics.metrology.ActivityStandardsSimulator.*;
import com.nucleolab.physics.nuclide.*;
import com.nucleolab.physics.oncology.*;
import com.nucleolab.physics.oncology.Theranostics.Isotope;
import com.nucleolab.physics.radiation.*;
import com.nucleolab.physics.reactor.*;
import java.util.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class EndToEndPhysicsTest {
    @Test void aBlankCannotPassAnActivityCalibration() {
        var tc = ClinicalNuclide.TC99M;
        for (double activity : new double[]{0, -1}) {
            var well = ActivityStandardsSimulator.evaluateWellCalibrator(new WellCalibratorInput(tc,tc,activity,true,true));
            assertFalse(well.clinicalPass());
            assertEquals(0,well.displayedActivityMBq());
            assertFalse(ActivityStandardsSimulator.evaluate4PiCoincidence(
                    new Coincidence4PiInput(activity,.9,.2,200,true)).primaryQualified());
            assertFalse(ActivityStandardsSimulator.evaluateTdcr(new TdcrInput(TdcrNuclide.H3,activity,.1,true)).qualified());
            assertFalse(ActivityStandardsSimulator.evaluateHpgeEfficiencyAndTcs(
                    new HpgeEfficiencyInput(3,true,true,activity)).activityQualified());
        }
        assertEquals(.125, ActivityStandardsSimulator.evaluateWellCalibrator(
                new WellCalibratorInput(tc,tc,.125,true,true)).displayedActivityMBq(), 1e-10);
    }

    @Test void everyNuclideConservesResidualPopulationAndGivesNonnegativeReadings() {
        var oversized = new HashMap<String, Double>();
        NuclideRegistry.all().keySet().forEach(id -> oversized.put(id, Double.MAX_VALUE));
        assertThrows(IllegalArgumentException.class, () -> DecayEngine.activityBq(oversized));
        assertThrows(IllegalArgumentException.class, () -> DecayEngine.instantaneousSourceStrength(oversized));
        for (var spec : NuclideRegistry.all().values()) {
            var input = Map.of(spec.id(), 10000d);
            for (double seconds : new double[]{0,1,30,3600,1e9}) {
                var result = DecayEngine.step(input,seconds);
                assertEquals(10000, result.values().stream().mapToDouble(Double::doubleValue).sum(),1e-7,spec.id());
                var activity = DecayEngine.activityBq(result);
                assertTrue(Double.isFinite(activity) && activity>=0,spec.id());
                if (spec.stable()) assertEquals(0,activity);
                for (var intensity : DecayEngine.instantaneousSourceStrength(result).values())
                    assertTrue(Double.isFinite(intensity) && intensity>=0,spec.id());
            }
        }
    }

    @Test void batchPhysicalDecayThenUptakeUsesSeparateClocks() {
        for (var isotope : Isotope.values()) {
            var id = isotope.name().toLowerCase(Locale.ROOT);
            String[] real = NuclideRegistry.require(id).realHalfLifeDisplay().split(" ");
            double minutes = Double.parseDouble(real[0]) * switch (real[1]) {
                case "min" -> 1; case "h" -> 60; case "d" -> 1440; default -> throw new AssertionError(id);
            };
            assertEquals(minutes,isotope.minutes,1e-7,id);
            long ticks = Math.round(1200 * minutes);
            double remaining = Isotope.vial(100,minutes,ticks);
            assertEquals(50,remaining,.0002,id);
            assertEquals(remaining, MedicalCyclotronSimulator.remaining(100,minutes,ticks),1e-12);
            double effective = isotope.effective(isotope.biologicalExample);
            assertTrue(effective>0 && effective < Math.min(minutes,isotope.biologicalExample));
            assertEquals(.5,isotope.retained(effective),1e-12);
            var dial = ActivityStandardsSimulator.ClinicalNuclide.valueOf(isotope.name());
            var readout = ActivityStandardsSimulator.evaluateWellCalibrator(
                    new ActivityStandardsSimulator.WellCalibratorInput(dial,dial,remaining,false,true));
            assertTrue(readout.clinicalPass());
            assertEquals(remaining,readout.displayedActivityMBq(),1e-10);
        }
        for (double invalid : new double[]{0,-1,Double.NaN,Double.POSITIVE_INFINITY}) {
            var lot = IsotopeProductionSimulator.evaluateHotCell(
                    new IsotopeProductionSimulator.HotCellInput("i131",invalid,true,true,true,true));
            assertFalse(lot.clinicalReleaseApproved());
            assertEquals(0,lot.finalVialActivityMBq());
            assertEquals(0,Isotope.vial(100,invalid,0));
        }
        assertFalse(Theranostics.pulse(-5,80).qualified());
        assertEquals(0,Theranostics.pulse(-5,80).target());
    }

    @Test void shieldedDoseAndRadonRemainDistinct() {
        var source = new PointRadiationSource(new Vec3d(0,0,0),new DoseBreakdown(0,0,3600,0));
        var rate = DoseCalculator.from(source,new Vec3d(3,0,0),(x,y,z) -> ShieldingProfile.LEAD);
        assertEquals(Exposure.lnt(3600,120,3,3*ShieldingProfile.LEAD.muGamma()),rate.doseForSeconds(120),1e-12);
        double high = Exposure.room(10,true,20,3,false,false,150);
        assertEquals(100,Exposure.REFERENCE);
        assertTrue(high>Exposure.REFERENCE && Exposure.room(high,true,20,3,false,true,15)<Exposure.REFERENCE);
        assertEquals(50,Exposure.radon(100,0,0,3.8235*24),1e-10);
        assertEquals(0,Exposure.radon(-20,0,0,0));
        assertThrows(IllegalArgumentException.class,() -> Exposure.radon(Double.NaN,0,0,0));
        for (double energy : new double[]{1,100,511,662,1332}) {
            assertEquals(energy,GammaSpectrumSimulator.comptonEdgeKeV(energy)
                    + GammaSpectrumSimulator.backscatterKeV(energy),1e-9);
        }
    }

    @Test void energyBalanceAndShutdownTransients() {
        assertEquals(820d/12,Atmosphere.grams(4000,false)/Atmosphere.grams(4000,true),1e-10);
        assertEquals(5.35*Math.log(2),Atmosphere.forcing(560)-Atmosphere.forcing(280),1e-12);
        assertTrue(Atmosphere.netCapture(Atmosphere.DAC_FE,true)>0);
        assertTrue(Atmosphere.netCapture(Atmosphere.DAC_FE,false)<0);
        assertEquals(100,Atmosphere.cleanPercent(7,-7));
        assertEquals(0,Atmosphere.cleanPercent(0,0));
        var running = XenonPoisonModel.equilibrium(1);
        var peak = XenonPoisonModel.step(running,0,50);
        assertTrue(peak.xenon()>running.xenon() && peak.deltaK()<running.deltaK());
        assertTrue(XenonPoisonModel.step(peak,0,3600).xenon()<running.xenon());
        assertEquals(.5,DecayHeatModel.step(1,true,DecayHeatModel.HALF_SECONDS));
        assertEquals(1,DecayHeatModel.step(1,false,DecayHeatModel.HALF_SECONDS));
        for (var fuel : FusionFuel.values()) {
            double optimum = TokamakSimulator.lawson(fuel,fuel.optimumKeV,1);
            assertEquals(fuel.minimumTriple,optimum,1e-10);
            assertTrue(TokamakSimulator.lawson(fuel,fuel.optimumKeV/2,1)>optimum);
        }
        for (var fuel : FusionPlasmaFuel.values())
            assertEquals(fuel.minimumTriple,McfFacilitySimulator.lawson(fuel,fuel.optimumKeV,1),1e-10);
    }

    @Test void beamRangeLightSourcesAndFieldProcesses() {
        double prior = 0;
        for (int energy=70;energy<=200;energy+=10) {
            var peak = BeamModels.evaluateBraggPeak(new BraggInput(BeamModality.PROTON_BRAGG,15,energy,false));
            assertTrue(peak.peakDepthCm()>prior);
            if (energy==150) assertEquals(15.8,peak.peakDepthCm(),.4);
            for (double dose : peak.depthDose30Cm()) assertTrue(Double.isFinite(dose) && dose>=0);
            prior = peak.peakDepthCm();
        }
        assertEquals(6,FieldPhysics.HEPS.gev());
        assertEquals(3.5,FieldPhysics.SSRF.gev());
        assertEquals(336,FieldPhysics.HEPS.cells()*FieldPhysics.HEPS.bends());
        assertEquals(217,Math.round(FieldPhysics.HEPS.radius()));
        assertTrue(FieldPhysics.HEPS.brightnessIndex(100)>FieldPhysics.SSRF.brightnessIndex(100));
        assertTrue(FieldPhysics.Spectrum.BACKGROUND.add(FieldPhysics.Layer.URANIUM,65536,0,0).bi()<2.01);
        assertTrue(FieldPhysics.breedingRatio(.8)<1 && FieldPhysics.breedingRatio(1)>1);
        assertEquals(0,FieldPhysics.hydrogenEfficiency(900));
        assertTrue(FieldPhysics.hydrogenEfficiency(1100)<1-300d/1100);
        assertTrue(FieldPhysics.leakage(true,9,9)<FieldPhysics.leakage(true,8,9));
        assertThrows(IllegalArgumentException.class,() -> FieldPhysics.transmission(true,-1,0));
        assertThrows(IllegalArgumentException.class,() -> FieldPhysics.HEPS.coherentIndex(Double.POSITIVE_INFINITY));
    }
}
