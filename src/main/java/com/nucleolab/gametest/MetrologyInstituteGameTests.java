package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.guide.Experiment;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.ic.IcContent;
import com.nucleolab.metrology.*;
import com.nucleolab.physics.metrology.ActivityStandardsSimulator.ClinicalNuclide;
import com.nucleolab.physics.metrology.DosimetryStandardsSimulator.IsoReferenceField;
import com.nucleolab.physics.metrology.DosimetryStandardsSimulator.PrimaryDosimetryMode;
import com.nucleolab.physics.nuclide.NuclideRegistry;
import com.nucleolab.sample.SampleContent;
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
import static com.nucleolab.metrology.MetrologyContent.*;

/**
 * End-to-End 6.0.0 Metrology GameTest verifying /nucleolab metrology_institute, obstruction checks,
 * zero free discoveries, ALL 6 Primary/Secondary Standards across Dosimetry, Activity & Neutron domains,
 * persistent ISO/IEC 17025 Calibration Certificates, Exp 51-55, unlock_all, and reset!
 */
@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class MetrologyInstituteGameTests {
    private MetrologyInstituteGameTests() {}

    @GameTest(template = "megaplant", timeoutTicks = 240)
    public static void metrologyInstituteAllThreePillarsAndExp51To55(GameTestHelper h) {
        var level = h.getLevel();
        var origin = h.absolutePos(new BlockPos(23, 1, 4));
        try (var player = new LabTestPlayer(level)) {
            player.setYRot(0f); // Facing SOUTH (+Z): right = WEST (-X), so at(rx, dy, rz) = origin.offset(-rx, dy, rz)
            player.setPos(Vec3.atBottomCenterOf(origin));

            // 1. Obstruction check rejects cleanly without partial build
            var blockPos = origin.offset(0, 1, 9);
            level.setBlockAndUpdate(blockPos, Blocks.STONE.defaultBlockState());
            h.assertTrue(run(player, "metrology_institute") == 0, "Obstructed metrology_institute must fail cleanly");
            level.setBlockAndUpdate(blockPos, Blocks.AIR.defaultBlockState());

            // 2. Build /nucleolab metrology_institute — grants ZERO free discoveries
            h.assertTrue(run(player, "metrology_institute") == 1, "Clear metrology_institute build must succeed");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).completedExperiments().isEmpty(),
                    "Institute build must grant zero free discoveries");

            // 3. Wing 1 Dosimetry (rx = -8 -> +8 X): FAIC (fail without kTP, pass with kTP) + Water Calorimeter -> Exp 51
            var dosBe = (DosimetryStandardBlockEntity) level.getBlockEntity(origin.offset(8, 1, 7));
            h.assertTrue(dosBe != null, "Dosimetry Primary Standard missing");
            dosBe.configure(PrimaryDosimetryMode.FREE_AIR_CHAMBER, 26, 96, false, true, true, true);
            h.assertFalse(dosBe.runStandardAndCertify(player), "FAIC without kTP at non-STP must refuse cert");
            dosBe.configure(PrimaryDosimetryMode.FREE_AIR_CHAMBER, 26, 96, true, true, true, true);
            h.assertTrue(dosBe.runStandardAndCertify(player), "FAIC with kTP must issue primary cert");
            var certOut = dosBe.inventory().getStackInSlot(1);
            h.assertTrue(certOut.is(CALIBRATION_CERTIFICATE.get()) && CalibrationCertificateItem.get(certOut).isIssued(),
                    "Signed primary dosimetry certificate must be emitted!");
            dosBe.inventory().setStackInSlot(1, ItemStack.EMPTY);
            dosBe.configure(PrimaryDosimetryMode.WATER_CALORIMETER, 20, 101, true, true, true, true);
            h.assertTrue(dosBe.runStandardAndCertify(player), "Water Calorimeter must pass");
            h.assertTrue(earned(player, Experiment.DOSIMETRY_PRIMARY_STANDARDS), "Must earn exp_51");

            // ISO 4037 Rail (rx = -8 -> +8 X): free-in-air fails Hp(10), Water Slab Phantom passes -> Exp 52
            var railBe = (IsoDosimetryRailBlockEntity) level.getBlockEntity(origin.offset(8, 1, 12));
            h.assertTrue(railBe != null, "ISO Rail missing");
            var savedPhantom = railBe.inventory().extractItem(1, 1, false);
            h.assertFalse(railBe.calibrateAndIssueCert(player), "Free-in-air Hp(10) without phantom must fail");
            railBe.inventory().setStackInSlot(1, savedPhantom);
            railBe.configure(IsoReferenceField.N120_XRAY, 200, true, true);
            h.assertTrue(railBe.calibrateAndIssueCert(player), "Water Slab Phantom Hp(10) must pass");
            h.assertTrue(earned(player, Experiment.ISO_PHANTOM_CALIBRATION), "Must earn exp_52");

            // 4. Wing 2 Activity (rx = -2 -> +2 X; rx = +2 -> -2 X): 4pi-beta-gamma & 3-PMT TDCR -> Exp 53
            var actBe = (AbsoluteActivityBlockEntity) level.getBlockEntity(origin.offset(2, 1, 9));
            h.assertTrue(actBe != null, "Absolute Activity Bench missing");
            actBe.configure4Pi(55, 10, true);
            h.assertTrue(actBe.certifyAbsolute(player), "4pi-beta-gamma must certify regardless of efficiency");
            actBe.inventory().setStackInSlot(2, ItemStack.EMPTY);
            actBe.inventory().setStackInSlot(0, SampleContent.sample("h3"));
            actBe.configureTdcr(true, 15);
            h.assertTrue(actBe.certifyAbsolute(player), "3-PMT TDCR must certify H-3 without standards");
            h.assertTrue(earned(player, Experiment.ACTIVITY_ABSOLUTE_METROLOGY), "Must earn exp_53");

            // Clinical 4pi-gamma Well (wrong dial fails, right dial passes) + HPGe Eu-152 & Co-60 TCS -> Exp 54
            var clinBe = (ClinicalCalibratorBlockEntity) level.getBlockEntity(origin.offset(-2, 1, 9));
            h.assertTrue(clinBe != null, "Clinical Calibrator Bench missing");
            clinBe.inventory().setStackInSlot(0, SampleContent.sample("f18"));
            clinBe.configureWell(ClinicalNuclide.TC99M, true, true);
            h.assertFalse(clinBe.runAndCertify(player), "Wrong dial (Tc-99m for F-18) must fail!");
            clinBe.configureWell(ClinicalNuclide.F18, true, true);
            h.assertTrue(clinBe.runAndCertify(player), "Matching F-18 dial must pass");
            clinBe.inventory().setStackInSlot(2, ItemStack.EMPTY);
            clinBe.configureHpgeTcs(0, false, false);
            clinBe.inventory().setStackInSlot(0, SampleContent.sample("eu152"));
            h.assertTrue(clinBe.runAndCertify(player), "Eu-152 must calibrate HPGe efficiency curve");
            clinBe.inventory().setStackInSlot(0, SampleContent.sample("co60"));
            h.assertFalse(clinBe.runAndCertify(player), "Close-shelf Co-60 without TCS correction must fail!");
            clinBe.configureHpgeTcs(0, true, true);
            h.assertTrue(clinBe.runAndCertify(player), "Co-60 with TCS 2505 keV correction must pass");
            h.assertTrue(earned(player, Experiment.CLINICAL_WELL_AND_TCS), "Must earn exp_54");

            // 5. Wing 3 Neutron (rx = +8 -> -8 X): MnSO4 Bath (Cf-252 -> Mn-56) + Shadow Cone + Thermal Pile R_Cd -> Exp 55
            var bathBe = (ManganeseBathBlockEntity) level.getBlockEntity(origin.offset(-8, 1, 7));
            h.assertTrue(bathBe != null, "Manganese Bath missing");
            h.assertTrue(bathBe.activateAndCertify(player), "MnSO4 Bath must certify Cf-252 & discover mn56/cf252");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).discoveredNuclides().contains("mn56"),
                    "MnSO4 Bath must discover mn56!");

            var ncalBe = (NeutronCalibrationBlockEntity) level.getBlockEntity(origin.offset(-8, 1, 12));
            h.assertTrue(ncalBe != null, "Neutron Calibration Hall missing");
            h.assertTrue(ncalBe.runAndCertify(player), "ISO 8529 Shadow Cone subtraction must pass");
            ncalBe.inventory().setStackInSlot(3, ItemStack.EMPTY);
            ncalBe.inventory().setStackInSlot(0, new ItemStack(IcContent.GOLD_ACTIVATION_FOIL.get()));
            ncalBe.inventory().setStackInSlot(1, new ItemStack(CADMIUM_FOIL_COVER.get()));
            ncalBe.configureThermalPile(true);
            h.assertTrue(ncalBe.runAndCertify(player), "Thermal Graphite Pile Cadmium Ratio must pass");
            h.assertTrue(earned(player, Experiment.NEUTRON_METROLOGY_STANDARDS), "Must earn exp_55");

            // 6. Verify unlock_all = all experiments & all core nuclides; reset clears cleanly
            GuideProgress.setAll(player, true);
            var full = player.getData(GuideContent.DISCOVERY);
            h.assertTrue(full.completedExperiments().size() == Experiment.values().length, "Expected all experiments unlocked");
            h.assertTrue(full.discoveredNuclides().size() == NuclideRegistry.core().size(), "Expected all core nuclides unlocked");
            GuideProgress.setAll(player, false);
            h.assertTrue(player.getData(GuideContent.DISCOVERY).completedExperiments().isEmpty(), "Reset must clear experiments");
            h.succeed();
        }
    }

    @GameTest(template = "megaplant", timeoutTicks = 200)
    public static void installedRailPositionAndInterlocks(GameTestHelper h) {
        var level=h.getLevel();
        var pos=h.absolutePos(new BlockPos(23,2,14));
        var lab=StandardsRoom.XRAY;
        var dir=net.minecraft.core.Direction.SOUTH;
        lab.parts().forEach((offset,block)->level.setBlock(StandardsRoom.at(pos,dir,offset),block.defaultBlockState(),18));
        level.setBlockAndUpdate(pos,lab.console().defaultBlockState());
        var rail=(IsoDosimetryRailBlockEntity)level.getBlockEntity(pos);
        rail.install(lab,dir);
        rail.configure(IsoReferenceField.N120_XRAY,200,true,true);
        var inv=rail.inventory();
        inv.setStackInSlot(0,new ItemStack(com.nucleolab.advanced.AdvancedContent.TLD_BADGE.get()));
        inv.setStackInSlot(1,new ItemStack(ISO_WATER_PHANTOM.get()));
        inv.setStackInSlot(2,new ItemStack(CALIBRATION_CERTIFICATE.get(),2));
        try (var a=new LabTestPlayer(level)) {
            var menu=a.inspect(rail);
            h.assertTrue(menu.clickMenuButton(a,1) && rail.moving(),"Rail must travel rather than jump");
            h.assertFalse(menu.clickMenuButton(a,4),"No measurement until arrival");
        }
        var gap=rail.part(new BlockPos(-2,0,5));
        h.runAfterDelay(4,()->{
            int actual=rail.distanceCm();
            h.assertTrue(actual>200 && actual<250,"Expected intermediate encoder reading");
            var saved=rail.saveWithFullMetadata(level.registryAccess());
            rail.loadWithComponents(saved,level.registryAccess());
            level.removeBlock(gap,false);
            h.runAfterDelay(6,()->{
                h.assertTrue(rail.obstructed() && rail.distanceCm()==actual,"Missing rail must stop the carriage");
                try (var b=new LabTestPlayer(level)) {
                    var menu=b.inspect(rail);
                    h.assertFalse(menu.clickMenuButton(b,4),"No certification while broken");
                    h.assertTrue(menu.value(5)==2 && menu.value(6)==gap.getX() && menu.value(7)==gap.getY()
                            && menu.value(8)==gap.getZ() && menu.value(9)==net.minecraft.core.registries.BuiltInRegistries.BLOCK.getId(Blocks.IRON_BLOCK),
                            "Menu must report the missing rail and its three coordinates");
                }
                level.setBlockAndUpdate(gap,Blocks.IRON_BLOCK.defaultBlockState());
            });
        });
        h.runAfterDelay(32,()->{
            h.assertTrue(rail.room()==lab && !rail.moving() && rail.distanceCm()==250,"Repair must resume saved travel");
            try(var a=new LabTestPlayer(level); var b=new LabTestPlayer(level)) {
                var first=a.inspect(rail);
                var second=b.inspect(rail);
                var phantom=inv.extractItem(1,1,false);
                h.assertFalse(first.clickMenuButton(a,4),"Phantom is required");
                inv.setStackInSlot(1,phantom);
                h.assertTrue(first.clickMenuButton(a,4) && !second.clickMenuButton(b,4),"Only one certificate per free output");
                h.assertTrue(inv.getStackInSlot(2).getCount()==1 && inv.getStackInSlot(3).has(CERT_DATA.get()),"One blank consumed");
                h.assertTrue(first.clickMenuButton(a,5),"X-ray tube switch must engage transverse drive");
            }
        });
        h.runAfterDelay(61,()->{
            h.assertTrue(!rail.moving() && rail.transverseCm()==-100 && rail.distanceCm()==250,"Independent axes");
            rail.configure(IsoReferenceField.N120_XRAY,460,true,true);
            inv.extractItem(3,1,false);
            h.assertFalse(rail.calibrateAndIssueCert(null),"The park position is outside the X-ray measurement range");
            try (var a=new LabTestPlayer(level)) {
                h.assertTrue(a.inspect(rail).clickMenuButton(a,1),"Return from park");
            }
        });
        h.runAfterDelay(151,()->{
            h.assertTrue(rail.distanceCm()==60 && !rail.moving() && rail.calibrateAndIssueCert(null),
                    "After four metres of travel the X-ray encoder must reach the near position");
            h.succeed();
        });
    }

    @GameTest(template = "megaplant", timeoutTicks = 80)
    public static void dedicatedWellRejectsUnrecognisedSample(GameTestHelper h) {
        var level=h.getLevel();
        var pos=h.absolutePos(new BlockPos(21,2,18));
        var lab=StandardsRoom.WELL;
        var dir=net.minecraft.core.Direction.WEST;
        lab.parts().forEach((offset,block)->level.setBlock(StandardsRoom.at(pos,dir,offset),block.defaultBlockState(),18));
        level.setBlockAndUpdate(pos,lab.console().defaultBlockState());
        var well=(ClinicalCalibratorBlockEntity)level.getBlockEntity(pos);
        well.install(lab,dir);
        well.configureWell(ClinicalNuclide.TC99M,true,true);
        var inv=well.inventory();
        inv.setStackInSlot(0,SampleContent.sample("h3"));
        inv.setStackInSlot(1,new ItemStack(CALIBRATION_CERTIFICATE.get()));
        h.assertFalse(well.runAndCertify(null),"Unknown samples must not inherit the Tc-99m dial");
        inv.setStackInSlot(0,SampleContent.sample("tc99m"));
        h.assertTrue(well.runAndCertify(null) && inv.getStackInSlot(2).has(CERT_DATA.get()),"Matched well geometry");
        h.succeed();
    }

    @GameTest(template = "megaplant", timeoutTicks = 100)
    public static void gammaReplacementAndLongTravel(GameTestHelper h) {
        var level=h.getLevel();
        var pos=h.absolutePos(new BlockPos(23,2,14));
        var lab=StandardsRoom.GAMMA;
        var dir=net.minecraft.core.Direction.SOUTH;
        lab.parts().forEach((offset,block)->level.setBlock(StandardsRoom.at(pos,dir,offset),block.defaultBlockState(),18));
        var state=lab.console().defaultBlockState();
        level.setBlockAndUpdate(pos,state);
        var rail=(IsoDosimetryRailBlockEntity)level.getBlockEntity(pos);
        try(var a=new LabTestPlayer(level)) {
            lab.console().setPlacedBy(level,pos,state,a,new ItemStack(lab.console()));
            h.assertTrue(rail.room()==lab && rail.forward()==dir && rail.inventory().getStackInSlot(0).isEmpty(),
                    "Replacing a desk must reconnect to the correct room without providing new consumables");
            rail.configure(IsoReferenceField.CS137_GAMMA,650,true,true);
            var m=a.inspect(rail);
            h.assertFalse(m.clickMenuButton(a,5),"Gamma bench has no transverse tube selection");
            var p=rail.part(new BlockPos(0,1,11));
            var guard=new net.minecraft.world.entity.decoration.ArmorStand(level,p.getX()+.5,p.getY(),p.getZ()+.5);
            level.addFreshEntity(guard);
            h.assertFalse(m.clickMenuButton(a,1),"Occupants must block motion at the extended end of the track");
            guard.discard();
            h.assertTrue(m.clickMenuButton(a,1),"Cleared track must start moving");
        }
        h.runAfterDelay(21,()->{
            h.assertTrue(rail.distanceCm()==700 && !rail.moving() && rail.transverseCm()==0,"Six-metre gamma stroke");
            h.succeed();
        });
    }
}
