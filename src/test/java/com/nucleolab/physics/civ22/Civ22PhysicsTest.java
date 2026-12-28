package com.nucleolab.physics.civ22;

import com.nucleolab.physics.civ22.AneutronicFrcSimulator.*;
import com.nucleolab.physics.civ22.HeavyWaterSeparationSimulator.*;
import com.nucleolab.physics.civ22.NuclearCogenerationSimulator.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class Civ22PhysicsTest {
    @Test
    void girdlerSulfideEnforcesH2sSafetyThermalGradientAndVacuumFinish() {
        // Toxic H2S containment open -> immediate failsafe trip
        var h2sTrip = HeavyWaterSeparationSimulator.evaluate(
                new SeparationInput(IsotopeRoute.GIRDLER_SULFIDE, true, true, false, true, true));
        assertFalse(h2sTrip.reactorGradeD2O());
        assertEquals("h2s_interlock_trip", h2sTrip.statusCode());
        assertEquals(0.015, h2sTrip.productPurityPct(), 1e-6);

        // Missing hot tower -> zero bithermal gradient!
        var noGrad = HeavyWaterSeparationSimulator.evaluate(
                new SeparationInput(IsotopeRoute.GIRDLER_SULFIDE, true, false, true, true, true));
        assertFalse(noGrad.reactorGradeD2O());
        assertEquals("no_thermal_gradient", noGrad.statusCode());

        // Without vacuum finish -> pre-enriched ~18% only
        var pre = HeavyWaterSeparationSimulator.evaluate(
                new SeparationInput(IsotopeRoute.GIRDLER_SULFIDE, true, true, true, false, true));
        assertFalse(pre.reactorGradeD2O());
        assertTrue(pre.productPurityPct() > 15.0 && pre.productPurityPct() < 25.0);

        // Full 1:1 Girdler-Sulfide + Vacuum Distillation -> 99.75% reactor-grade D2O & ~5670 moderating ratio!
        var teaching = HeavyWaterSeparationSimulator.evaluate(
                new SeparationInput(IsotopeRoute.GIRDLER_SULFIDE, true, true, true, true, false));
        assertTrue(teaching.productPurityPct() < 99.75);
        assertFalse(teaching.reactorGradeD2O());
        assertEquals("teaching_batch", teaching.statusCode());

        var full = HeavyWaterSeparationSimulator.evaluate(
                new SeparationInput(IsotopeRoute.GIRDLER_SULFIDE, true, true, true, true, true));
        assertTrue(full.reactorGradeD2O());
        assertEquals("reactor_grade_d2o", full.statusCode());
        assertEquals(99.75, full.productPurityPct(), 0.05);
        assertTrue(full.netAlphaRatio() > 1.25 && full.netAlphaRatio() < 1.35);
        assertTrue(full.moderationRatio() > 5000.0);
    }

    @Test
    void aneutronicFrcProvesDirectConversionAndPB11BremsstrahlungWall() {
        // D-T baseline has 80% neutrons and 35% steam efficiency
        var dt = AneutronicFrcSimulator.evaluate(new FrcInput(AneutronicFuel.DT_BASELINE, true, true, true, true));
        assertFalse(dt.cleanDirectNetGain());
        assertEquals(80.0, dt.neutronFractionPct(), 1e-6);

        // D-He3 with high-beta FRC + direct electrostatic recovery hits >65% efficiency & <5% neutrons!
        var dhe3 = AneutronicFrcSimulator.evaluate(new FrcInput(AneutronicFuel.D_HE3_FRC, true, true, false, true));
        assertTrue(dhe3.cleanDirectNetGain());
        assertEquals("dhe3_direct_recovery", dhe3.statusCode());
        assertTrue(dhe3.electricEfficiencyPct() > 65.0);
        assertTrue(dhe3.neutronFractionPct() < 5.0);

        // p-B11 without hot-ion decoupling hits the Bremsstrahlung radiation wall!
        var pb11Fail = AneutronicFrcSimulator.evaluate(new FrcInput(AneutronicFuel.P_B11_FRC, true, true, false, true));
        assertFalse(pb11Fail.cleanDirectNetGain());
        assertEquals("bremsstrahlung_wall", pb11Fail.statusCode());
        assertTrue(pb11Fail.fusionToBremRatio() < 1.0);

        // p-B11 with Ti >> Te hot-ion decoupling beats Bremsstrahlung with <0.1% neutrons!
        var pb11Ok = AneutronicFrcSimulator.evaluate(new FrcInput(AneutronicFuel.P_B11_FRC, true, true, true, true));
        assertTrue(pb11Ok.cleanDirectNetGain());
        assertEquals("pb11_aneutronic_lock", pb11Ok.statusCode());
        assertTrue(pb11Ok.neutronFractionPct() < 0.1);
    }

    @Test
    void nuclearCogenerationEnforces3LoopPositivePressureZeroBqDelivery() {
        // Electricity-only dumps 67% waste heat
        var elec = NuclearCogenerationSimulator.evaluate(new CogenInput(CogenMode.ELECTRICITY_ONLY, true, true, true, true));
        assertFalse(elec.safeZeroBqDelivery());
        assertEquals(33.0, elec.totalThermalEffPct(), 0.1);

        // Missing barrier or pressure reversal trips safety interlock!
        var noBar = NuclearCogenerationSimulator.evaluate(new CogenInput(CogenMode.MED_DESALINATION, false, true, true, true));
        assertFalse(noBar.safeZeroBqDelivery());
        assertEquals("missing_barrier_loop", noBar.statusCode());

        var revP = NuclearCogenerationSimulator.evaluate(new CogenInput(CogenMode.DISTRICT_HEAT_AND_DESAL, true, false, true, true));
        assertFalse(revP.safeZeroBqDelivery());
        assertEquals("pressure_reversal_interlock", revP.statusCode());

        // Full 1:1 City CHP + MED Desalination delivers >80% thermal utilization & strictly 0.00 Bq/L!
        var city = NuclearCogenerationSimulator.evaluate(new CogenInput(CogenMode.DISTRICT_HEAT_AND_DESAL, true, true, true, true));
        assertTrue(city.safeZeroBqDelivery());
        assertEquals(0.0, city.productTritiumBqPerL(), 1e-12);
        assertTrue(city.totalThermalEffPct() > 80.0);
        assertTrue(city.freshwaterM3PerDay() > 90000.0);
        assertTrue(city.districtHeatMwTh() > 400.0);
    }
}
