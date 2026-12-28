package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.advancedeng.*;
import com.nucleolab.fuel.FuelContent;
import com.nucleolab.guide.Experiment;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.physics.advancedeng.ContainmentSafetySimulator.CoreLoadingPattern;
import com.nucleolab.physics.advancedeng.ForensicsAndInterdisciplinarySimulator.*;
import com.nucleolab.physics.advancedeng.MaterialsPieSimulator.NuclearAlloy;
import com.nucleolab.physics.nuclide.NuclideRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.advancedeng.AdvancedEngContent.*;
import static com.nucleolab.gametest.EndToEndMvpGameTests.run;
import static com.nucleolab.gametest.GuideGameTests.earned;

/**
 * End-to-End 9.0.0 Ultimate Edition GameTest verifying /nucleolab nuclear_city & ALL Stage 11 Experiments (70-76):
 * Closed Fuel Cycle (UF6 SWU + PUREX MOX + 100-kyr Repository), Containment Safety (PAR/PRHR/KI) & Core Loading Fq,
 * PIE Irradiated Alloys (dpa), IAEA Nuclear Forensics (Pu-240), Radiometric Dating & Supernova Ni-56,
 * Aerospace TMR SEE & Dual-Beam X/n NDT, unlock_all (76/76 & 50/50), and reset!
 */
@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class NuclearCityGameTests {
    private NuclearCityGameTests() {}

    @GameTest(template = "megaplant", timeoutTicks = 240)
    public static void nuclearCityUltimateEditionAndExp70To76(GameTestHelper h) {
        var level = h.getLevel();
        var origin = h.absolutePos(new BlockPos(23, 1, 4));
        try (var player = new LabTestPlayer(level)) {
            player.setYRot(0f); // SOUTH: at(rx, dy, rz) = origin.offset(-rx, dy, rz)
            player.setPos(Vec3.atBottomCenterOf(origin));

            var obs = origin.offset(0, 1, 11);
            level.setBlockAndUpdate(obs, Blocks.STONE.defaultBlockState());
            h.assertTrue(run(player, "nuclear_city") == 0, "Obstructed nuclear_city must abort");
            level.setBlockAndUpdate(obs, Blocks.AIR.defaultBlockState());

            h.assertTrue(run(player, "nuclear_city") == 1, "Clear nuclear_city must build");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).completedExperiments().isEmpty(), "Zero free discoveries");

            // 1. Closed Fuel Cycle: UF6 Cascade + PUREX MOX + Geological Repository (Exp 70)
            var fc = (FuelCascadePurexBlockEntity) level.getBlockEntity(origin.offset(10, 1, 8));
            h.assertTrue(fc != null, "Fuel Cascade station missing");
            fc.configureCascade(4.5);
            h.assertTrue(fc.runProcess(player), "UF6 cascade must pass");
            fc.inventory().setStackInSlot(0, new ItemStack(FuelContent.SPENT.get()));
            fc.inventory().setStackInSlot(2, ItemStack.EMPTY);
            fc.configurePurex(false);
            h.assertFalse(fc.runProcess(player), "Stopped PUREX column must fail");
            fc.configurePurex(true);
            h.assertTrue(fc.runProcess(player), "PUREX TBP must recover recycled MOX");
            h.assertTrue(fc.inventory().getStackInSlot(2).is(RECYCLED_MOX_PELLET.get()), "Must output MOX pellet");
            fc.configureRepository(50, true);
            h.assertFalse(fc.runProcess(player), "Shallow 50 m vault must fail");
            fc.configureRepository(500, true);
            h.assertTrue(fc.runProcess(player), "500 m multi-barrier granite vault must pass");
            h.assertTrue(earned(player, Experiment.CLOSED_FUEL_PUREX_REPO), "Must earn exp_70");

            // 2. Containment Safety & Core Loading Fq Optimizer (Exp 71)
            var cs = (ContainmentSafetyBlockEntity) level.getBlockEntity(origin.offset(10, 1, 14));
            h.assertTrue(cs != null, "Containment Console missing");
            cs.configureContainment(true, false, true);
            h.assertFalse(cs.runDrill(player), "Missing PAR H2 recombiner must fail");
            cs.configureContainment(true, true, true);
            h.assertTrue(cs.runDrill(player), "Full Defense-in-Depth + KI must pass");
            cs.configureCoreLoading(CoreLoadingPattern.ALL_HIGH_CENTER);
            h.assertFalse(cs.runDrill(player), "Hot-center Fq must fail");
            cs.configureCoreLoading(CoreLoadingPattern.LOW_LEAKAGE_GD_POISON);
            h.assertTrue(cs.runDrill(player), "Low-leakage + Gd-157 must flatten Fq & unlock sm149");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).discoveredNuclides().contains("sm149"), "Must discover sm149");
            h.assertTrue(earned(player, Experiment.CONTAINMENT_AND_CORE_FQ), "Must earn exp_71");

            // 3. Nuclear Materials dpa PIE Hot Cell (Exp 72)
            var pie = (MaterialsPieBlockEntity) level.getBlockEntity(origin.offset(0, 1, 8));
            h.assertTrue(pie != null, "PIE Hot Cell missing");
            pie.configure(NuclearAlloy.CARBON_STEEL, 95, 750);
            h.assertFalse(pie.examineCoupon(player), "Carbon steel must fail at 95 dpa");
            pie.configure(NuclearAlloy.ODS_STEEL, 95, 750);
            h.assertTrue(pie.examineCoupon(player), "ODS nano-oxide steel must survive 95 dpa");
            h.assertTrue(earned(player, Experiment.MATERIALS_DPA_PIE), "Must earn exp_72");

            // 4. IAEA Nuclear Forensics & Safeguards (Exp 73)
            var nf = (NuclearForensicsBlockEntity) level.getBlockEntity(origin.offset(0, 1, 14));
            h.assertTrue(nf != null, "Forensics bench missing");
            nf.configure(ForensicCase.REACTOR_GRADE_PU, ForensicCase.COMMERCIAL_PWR_LEU, true, true, true);
            h.assertFalse(nf.submitReport(player), "Wrong forensic origin must fail");
            nf.configure(ForensicCase.REACTOR_GRADE_PU, ForensicCase.REACTOR_GRADE_PU, true, true, true);
            h.assertTrue(nf.submitReport(player), "Solved IAEA Pu-240 case must pass & unlock pu240");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).discoveredNuclides().contains("pu240"), "Must discover pu240");
            h.assertTrue(earned(player, Experiment.IAEA_NUCLEAR_FORENSICS), "Must earn exp_73");

            // 5. Radiometric Dating (Exp 74) & Stellar Astrophysics Ni-56 (Exp 75)
            var da = (DatingAstrophysicsBlockEntity) level.getBlockEntity(origin.offset(-10, 1, 8));
            h.assertTrue(da != null, "Dating/Astro lab missing");
            da.configureDating(DatingClock.U238_PB206_ZIRCON);
            h.assertTrue(da.runAnalysis(player), "U-Pb zircon dating must pass");
            h.assertTrue(earned(player, Experiment.RADIOMETRIC_DATING_CLOCKS), "Must earn exp_74");
            da.configureAstro(StellarProcess.SUPERNOVA_NI56);
            h.assertTrue(da.runAnalysis(player), "Supernova Ni-56 astrophysics must pass & unlock ni56");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).discoveredNuclides().contains("ni56"), "Must discover ni56");
            h.assertTrue(earned(player, Experiment.NUCLEAR_ASTROPHYSICS_NI56), "Must earn exp_75");

            // 6. Aerospace TMR SEE & Dual-Beam X/n NDT Radiography (Exp 76)
            var an = (AerospaceNdtBlockEntity) level.getBlockEntity(origin.offset(-10, 1, 14));
            h.assertTrue(an != null, "Aerospace/NDT bench missing");
            var savedChip = an.inventory().extractItem(0, 2, false);
            an.configureSee(45);
            h.assertFalse(an.runScan(player), "Commercial CMOS must fail SEL latchup at LET=45");
            an.inventory().setStackInSlot(0, savedChip);
            h.assertTrue(an.runScan(player), "TMR Rad-Hard chip must survive LET=45");
            an.configureNdt(NdtBeamType.X_GAMMA_RAY, NdtTargetDefect.WATER_CHANNEL_INSIDE_STEEL);
            h.assertFalse(an.runScan(player), "X-ray must be blind to water channel inside steel");
            an.configureNdt(NdtBeamType.THERMAL_NEUTRON, NdtTargetDefect.WATER_CHANNEL_INSIDE_STEEL);
            h.assertTrue(an.runScan(player), "Thermal Neutron NDT must resolve water inside steel");
            h.assertTrue(earned(player, Experiment.AEROSPACE_SEE_AND_NDT), "Must earn exp_76");

            GuideProgress.setAll(player, true);
            var full = player.getData(GuideContent.DISCOVERY);
            h.assertTrue(full.completedExperiments().size() == Experiment.values().length, "Expected all 76 experiments");
            h.assertTrue(full.discoveredNuclides().size() == NuclideRegistry.core().size(), "Expected all 50 nuclides");
            GuideProgress.setAll(player, false);
            h.succeed();
        }
    }
}
