package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.detector.CrystalFurnaceControllerBlock;
import com.nucleolab.detector.CrystalFurnaceControllerBlockEntity;
import com.nucleolab.detector.DetectorProbeItem;
import com.nucleolab.detector.GloveboxAssemblyBenchBlockEntity;
import com.nucleolab.detector.LscVialItem;
import com.nucleolab.detector.OpticalPolishingBenchBlockEntity;
import com.nucleolab.detector.PolymerizationBenchBlockEntity;
import com.nucleolab.detector.ScintillatorIngotItem;
import com.nucleolab.physics.detector.DetectorArchetype;
import com.nucleolab.physics.detector.OpticalChainModel;
import com.nucleolab.power.EnergyBufferBlock;
import com.nucleolab.power.PowerContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.detector.DetectorContent.*;

/**
 * WP-32 in-world GameTests verifying the complete Scintillation Detector fabrication pipeline:
 *  1. Organic plastic deoxygenation vs oxygen quenching & LSC vial preparation.
 *  2. 3x5x3 Bridgman/Czochralski crystal growth furnace (valid NaI(Tl), cracked off-gradient polycrystal,
 *     Czochralski puller-head interlock & LYSO(Ce)), optical polishing/BaSO4 coating, glovebox coupling/sealing,
 *     and live unsealed NaI(Tl) hygroscopic deliquescence ruin vs hermetic survival.
 */
@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class CrystalFabricationGameTests {
    private CrystalFabricationGameTests() {}

    @GameTest(template = "megaplant", timeoutTicks = 220)
    public static void organicPlasticAndLscOxygenQuenching(GameTestHelper h) {
        var pos = h.absolutePos(new BlockPos(4, 2, 4));
        h.getLevel().setBlockAndUpdate(pos, POLYMERIZATION_BENCH.get().defaultBlockState());
        var be = (PolymerizationBenchBlockEntity) h.getLevel().getBlockEntity(pos);
        h.assertTrue(be != null, "Missing PolymerizationBenchBlockEntity");

        // 1. Deoxygenated plastic EJ-200
        be.configure(false, 82, true);
        be.inventory().setStackInSlot(0, PURIFIED_STYRENE.toStack());
        be.inventory().setStackInSlot(1, ORGANIC_FLUOR_POWDER.toStack());
        be.inventory().setStackInSlot(2, INERT_GAS_CYLINDER.toStack());
        h.assertTrue(be.startProcess(), "Deoxygenated plastic polymerization failed to start");

        h.runAfterDelay(45, () -> {
            var goodOut = be.inventory().extractItem(3, 1, false);
            h.assertTrue(goodOut.is(SCINTILLATOR_INGOT.get()), "Expected plastic scintillator ingot");
            var goodData = ScintillatorIngotItem.data(goodOut);
            h.assertTrue(!goodData.oxygenQuenched() && goodData.crystalQuality() > 0.9,
                    "Deoxygenated plastic must be optical grade, quality=" + goodData.crystalQuality());

            // 2. Omit inert gas -> oxygen quenching!
            be.inventory().setStackInSlot(0, PURIFIED_STYRENE.toStack());
            be.inventory().setStackInSlot(1, ORGANIC_FLUOR_POWDER.toStack());
            h.assertTrue(be.startProcess(), "Oxygen-quenched comparison run failed to start");
        });

        h.runAfterDelay(95, () -> {
            var badOut = be.inventory().extractItem(3, 1, false);
            var badData = ScintillatorIngotItem.data(badOut);
            h.assertTrue(badData.oxygenQuenched(), "Omitting inert gas must cause oxygen quenching");
            h.assertTrue(badData.crystalQuality() < 0.6, "Oxygen quenching must reduce quality");

            // 3. Switch to LSC mode with inert gas -> low-background LSC vial
            be.configure(true, 25, true);
            be.inventory().setStackInSlot(0, PURIFIED_STYRENE.toStack());
            be.inventory().setStackInSlot(1, ORGANIC_FLUOR_POWDER.toStack());
            be.inventory().setStackInSlot(2, INERT_GAS_CYLINDER.toStack());
            h.assertTrue(be.startProcess(), "LSC cocktail preparation failed to start");
        });

        h.runAfterDelay(145, () -> {
            var lscOut = be.inventory().extractItem(3, 1, false);
            h.assertTrue(lscOut.is(LSC_VIAL.get()), "Expected LSC vial output");
            h.assertTrue(!LscVialItem.data(lscOut).oxygenQuenched(), "Deoxygenated LSC vial must be unquenched");
            h.succeed();
        });
    }

    @GameTest(template = "megaplant", timeoutTicks = 380)
    public static void bridgmanCzochralskiGrowthOpticsGloveboxAndDeliquescence(GameTestHelper h) {
        var ctrl = buildCrystalFurnace(h, new BlockPos(5, 2, 4), Direction.NORTH, false);
        var furnace = (CrystalFurnaceControllerBlockEntity) h.getLevel().getBlockEntity(ctrl);
        h.assertTrue(furnace != null, "Missing CrystalFurnaceControllerBlockEntity");

        // Attach charged energy buffer directly in front of controller (outside the 3x5x3 casing)
        var bufPos = ctrl.north();
        h.getLevel().setBlockAndUpdate(bufPos, PowerContent.BUFFER.get().defaultBlockState());
        if (h.getLevel().getBlockEntity(bufPos) instanceof EnergyBufferBlock.Entity eb) {
            for (int i = 0; i < 40; i++) eb.storage().receiveEnergy(512, false);
        }
        for (int i = 0; i < 5; i++) furnace.energy().receiveEnergy(4_000, false);

        var scan = furnace.inspect();
        h.assertTrue(scan.valid() && !scan.hasPullerHead(), "3x5x3 Bridgman furnace must scan valid without puller");

        // Czochralski LYSO must be blocked until puller head is mounted!
        furnace.configure(DetectorArchetype.LYSO_CE, 30, 14, 1500, 2015, 18, true);
        furnace.inventory().setStackInSlot(0, RARE_EARTH_OXIDE.toStack());
        furnace.inventory().setStackInSlot(1, CERIUM_DOPANT.toStack());
        furnace.inventory().setStackInSlot(2, INERT_GAS_CYLINDER.toStack());
        h.assertFalse(furnace.startGrowth(), "Czochralski LYSO must require Crystal Puller Head on top cap");
        furnace.inventory().extractItem(0, 1, false);
        furnace.inventory().extractItem(1, 1, false);
        furnace.inventory().extractItem(2, 1, false);

        // 1. Grow ideal Bridgman NaI(Tl)
        furnace.configure(DetectorArchetype.NAI_TL, 16, 20, 1000, 680, 0, true);
        furnace.inventory().setStackInSlot(0, PURIFIED_HALIDE_SALT.toStack());
        furnace.inventory().setStackInSlot(1, THALLIUM_DOPANT.toStack());
        furnace.inventory().setStackInSlot(2, INERT_GAS_CYLINDER.toStack());
        h.assertTrue(furnace.startGrowth(), "Ideal Bridgman NaI(Tl) growth should start");

        // Place optical bench & glovebox next door
        var optPos = ctrl.east(3);
        var glovePos = ctrl.east(5);
        h.getLevel().setBlockAndUpdate(optPos, OPTICAL_POLISHING_BENCH.get().defaultBlockState());
        h.getLevel().setBlockAndUpdate(glovePos, GLOVEBOX_ASSEMBLY_BENCH.get().defaultBlockState());

        h.runAfterDelay(106, () -> {
            var naiIngot = furnace.inventory().extractItem(3, 1, false);
            h.assertTrue(naiIngot.is(SCINTILLATOR_INGOT.get()), "Expected NaI(Tl) billet");
            var naiData = ScintillatorIngotItem.data(naiIngot);
            h.assertTrue(!naiData.cracked() && naiData.crystalQuality() > 0.9 && naiData.dopantEfficiency() > 0.95,
                    "Ideal Bridgman NaI(Tl) must be optical grade");

            // Polish & coat with BaSO4
            var opt = (OpticalPolishingBenchBlockEntity) h.getLevel().getBlockEntity(optPos);
            h.assertTrue(opt != null, "Missing OpticalPolishingBenchBlockEntity");
            opt.inventory().setStackInSlot(0, naiIngot);
            opt.inventory().setStackInSlot(1, BARIUM_SULFATE_COATING.toStack());
            h.assertTrue(opt.processNow(), "Optical polishing failed");
            var polishedNai = opt.inventory().extractItem(2, 1, false);
            h.assertTrue(ScintillatorIngotItem.data(polishedNai).polished()
                    && ScintillatorIngotItem.data(polishedNai).reflectorCoated(), "Expected polish + BaSO4");

            // Assemble sealed + coupled NaI(Tl)+PMT vs uncoupled/unsealed NaI(Tl)+PMT
            var glove = (GloveboxAssemblyBenchBlockEntity) h.getLevel().getBlockEntity(glovePos);
            h.assertTrue(glove != null, "Missing GloveboxAssemblyBenchBlockEntity");
            glove.inventory().setStackInSlot(0, polishedNai.copy());
            glove.inventory().setStackInSlot(1, PMT_TUBE.toStack());
            glove.inventory().setStackInSlot(2, OPTICAL_SILICONE_GREASE.toStack());
            glove.inventory().setStackInSlot(3, HERMETIC_WINDOW_SEAL.toStack());
            glove.inventory().setStackInSlot(4, LIGHT_TIGHT_HOUSING.toStack());
            h.assertTrue(glove.assembleNow(), "Full NaI(Tl)+PMT assembly failed");
            var goodProbe = glove.inventory().extractItem(5, 1, false);
            var goodComp = DetectorProbeItem.data(goodProbe);
            var goodReport = OpticalChainModel.evaluate(goodComp.toAssemblyInput(0, 0, 15));
            h.assertTrue(goodReport.usableForSpectroscopy() && goodReport.fwhmPercentAt662KeV() < 8.0,
                    "Full NaI(Tl)+PMT should have FWHM < 8%, got " + goodReport.fwhmPercentAt662KeV());

            // Uncoupled + Unsealed NaI(Tl) test
            glove.inventory().setStackInSlot(0, polishedNai.copy());
            glove.inventory().setStackInSlot(1, PMT_TUBE.toStack());
            glove.inventory().setStackInSlot(4, LIGHT_TIGHT_HOUSING.toStack());
            h.assertTrue(glove.assembleNow(), "Faulty NaI(Tl) assembly failed");
            var faultyProbe = glove.inventory().extractItem(5, 1, false);
            var faultyComp = DetectorProbeItem.data(faultyProbe);
            var faultyReport = OpticalChainModel.evaluate(faultyComp.toAssemblyInput(0, 0, 15));
            h.assertTrue(faultyReport.fwhmPercentAt662KeV() > goodReport.fwhmPercentAt662KeV() + 4.0,
                    "Missing optical silicone grease must severely worsen FWHM");

            // Simulate 20 s rain exposure -> unsealed NaI deliquesces to ruin while sealed survives!
            long t0 = Math.max(100L, faultyComp.crystal().lastMoistureTick());
            var soakedFaulty = faultyComp.advanceMoisture(t0, true).advanceMoisture(t0 + 400L, true);
            var soakedSealed = goodComp.advanceMoisture(t0, true).advanceMoisture(t0 + 400L, true);
            h.assertTrue(soakedFaulty.crystal().deliquescedRuined(), "Unsealed NaI must deliquesce in rain");
            h.assertFalse(soakedSealed.crystal().deliquescedRuined(), "Hermetically sealed NaI must survive rain");

            // 2. Grow off-gradient cracked polycrystal (42 K/cm)
            furnace.configure(DetectorArchetype.NAI_TL, 42, 20, 1000, 680, 0, true);
            furnace.inventory().setStackInSlot(0, PURIFIED_HALIDE_SALT.toStack());
            furnace.inventory().setStackInSlot(1, THALLIUM_DOPANT.toStack());
            furnace.inventory().setStackInSlot(2, INERT_GAS_CYLINDER.toStack());
            h.assertTrue(furnace.startGrowth(), "Off-gradient crack test growth should start");
        });

        h.runAfterDelay(212, () -> {
            var cracked = furnace.inventory().extractItem(3, 1, false);
            h.assertTrue(ScintillatorIngotItem.data(cracked).cracked(),
                    "Severe off-gradient growth must crack the crystal");

            // 3. Mount Czochralski Puller Head on top center and grow LYSO(Ce)
            var topCenter = ctrl.south().above(4);
            h.getLevel().setBlockAndUpdate(topCenter, CRYSTAL_PULLER_HEAD.get().defaultBlockState());
            h.assertTrue(furnace.inspect().hasPullerHead(), "Puller head must now be detected");

            furnace.configure(DetectorArchetype.LYSO_CE, 30, 14, 1500, 2015, 18, true);
            furnace.inventory().setStackInSlot(0, RARE_EARTH_OXIDE.toStack());
            furnace.inventory().setStackInSlot(1, CERIUM_DOPANT.toStack());
            furnace.inventory().setStackInSlot(2, INERT_GAS_CYLINDER.toStack());
            h.assertTrue(furnace.startGrowth(), "Czochralski LYSO(Ce) growth should start with puller head");
        });

        h.runAfterDelay(320, () -> {
            var lyso = furnace.inventory().extractItem(3, 1, false);
            var lysoData = ScintillatorIngotItem.data(lyso);
            h.assertTrue(lysoData.archetype() == DetectorArchetype.LYSO_CE
                    && !lysoData.cracked() && lysoData.crystalQuality() > 0.9,
                    "Czochralski LYSO(Ce) must grow cleanly");
            h.succeed();
        });
    }

    public static BlockPos buildCrystalFurnace(GameTestHelper h, BlockPos localCtrl, Direction front, boolean puller) {
        var ctrl = h.absolutePos(localCtrl);
        var level = h.getLevel();
        Direction back = front.getOpposite();
        Direction right = front.getClockWise();
        BlockPos center = ctrl.relative(back);

        for (int dy = 0; dy <= 4; dy++) {
            for (int rx = -1; rx <= 1; rx++) {
                for (int rz = -1; rz <= 1; rz++) {
                    BlockPos p = center.relative(right, rx).relative(back, rz).above(dy);
                    if (p.equals(ctrl)) {
                        level.setBlockAndUpdate(p, CRYSTAL_FURNACE_CONTROLLER.get().defaultBlockState()
                                .setValue(CrystalFurnaceControllerBlock.FACING, front));
                    } else if (dy == 0) {
                        level.setBlockAndUpdate(p, CRYSTAL_FURNACE_CASING.get().defaultBlockState());
                    } else if (dy <= 3) {
                        if (rx == 0 && rz == 0) {
                            level.setBlockAndUpdate(p, Blocks.AIR.defaultBlockState());
                        } else if (rx == 0 && rz == -1) {
                            level.setBlockAndUpdate(p, Blocks.GLASS.defaultBlockState());
                        } else {
                            level.setBlockAndUpdate(p, CRYSTAL_FURNACE_CASING.get().defaultBlockState());
                        }
                    } else {
                        if (rx == 0 && rz == 0 && puller) {
                            level.setBlockAndUpdate(p, CRYSTAL_PULLER_HEAD.get().defaultBlockState());
                        } else {
                            level.setBlockAndUpdate(p, CRYSTAL_FURNACE_CASING.get().defaultBlockState());
                        }
                    }
                }
            }
        }
        return ctrl;
    }
}
