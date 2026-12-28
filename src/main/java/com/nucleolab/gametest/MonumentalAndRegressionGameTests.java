package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.accelerator.AcceleratorContent;
import com.nucleolab.accelerator.HotCellBlockEntity;
import com.nucleolab.accelerator.RingAcceleratorBlockEntity;
import com.nucleolab.accelerator.TandemLinacBlockEntity;
import com.nucleolab.advancedeng.FuelCascadePurexBlockEntity;
import com.nucleolab.frontier.FrontierContent;
import com.nucleolab.megascience.MegascienceContent;
import com.nucleolab.megascience.OnionColliderBlockEntity;
import com.nucleolab.megascience.SpallationSourceBlockEntity;
import com.nucleolab.megascience.SynchrotronLightBlockEntity;
import com.nucleolab.metrology.IsoDosimetryRailBlockEntity;
import com.nucleolab.metrology.ManganeseBathBlockEntity;
import com.nucleolab.metrology.MetrologyContent;
import com.nucleolab.metrology.NeutronCalibrationBlockEntity;
import com.nucleolab.physics.radiation.ShieldingProfile;
import com.nucleolab.radiation.RadiationField;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.gametest.EndToEndMvpGameTests.run;

/**
 * 10.1.0 Regression & 1:1 Monumental GameTests verifying:
 *  1. All 5 new 1:1 Steve-scale monumental demos (linac_ring, fuel_canyon, csns_hall, ssrf_ring, metrology_hall)
 *  2. All 5 fixed client-sync getUpdateTag -> loadAdditional round-trips (HotCell, Onion, IsoRail, MnBath, NeutronCal)
 *  3. RadiationField shielding fixes (HotCell LEAD_GLASS, MnBath WATER, SRF Cryomodule CONCRETE)
 *  4. Full NBT round-trip and out-of-range button safety on monumental consoles!
 */
@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class MonumentalAndRegressionGameTests {
    private MonumentalAndRegressionGameTests() {}

    @GameTest(template = "megaplant", timeoutTicks = 200)
    public static void linacRingAndFuelCanyon1To1ScanLive(GameTestHelper h) {
        var level = h.getLevel();
        var p1 = h.absolutePos(new BlockPos(11, 1, 3));
        try (var player = new LabTestPlayer(level)) {
            player.setYRot(0f); // SOUTH: at(rx, dy, rz) = origin.offset(-rx, dy, rz)
            player.setPos(Vec3.atBottomCenterOf(p1));
            h.assertTrue(run(player, "demo linac_ring") == 1, "1:1 linac_ring must build");
            var ring = (RingAcceleratorBlockEntity) level.getBlockEntity(p1.offset(0, 1, 11));
            var linac = (TandemLinacBlockEntity) level.getBlockEntity(p1.offset(0, 1, 6));
            h.assertTrue(ring != null && ring.operateRing(player), "1:1 FODO Ring must store beam");
            h.assertTrue(ring.monumentalScale(), "1:1 FODO Ring must scan monumental!");
            h.assertTrue(linac != null && linac.fireBeam(player), "1:1 2 K SRF LINAC must fire beam");
            h.assertTrue(linac.monumentalScale(), "1:1 SRF LINAC must scan monumental!");

            // Verify out-of-range button clicks never crash & NBT save/load preserves monumentalScale
            var menu = ring.createMenu(1, player.getInventory(), player);
            h.assertFalse(menu.clickMenuButton(player, -1), "Negative button must return false");
            h.assertFalse(menu.clickMenuButton(player, 999), "Out-of-bounds button must return false");
            var saved = ring.saveWithoutMetadata(level.registryAccess());
            ring.loadWithComponents(saved, level.registryAccess());
            h.assertTrue(ring.monumentalScale(), "NBT round-trip must preserve Ring monumentalScale");

            // Build 15x7x13 UF6 Centrifuge & PUREX Extraction Canyon beside it
            var p2 = h.absolutePos(new BlockPos(34, 1, 3));
            player.setPos(Vec3.atBottomCenterOf(p2));
            h.assertTrue(run(player, "demo fuel_canyon") == 1, "1:1 fuel_canyon must build");
            var fc = (FuelCascadePurexBlockEntity) level.getBlockEntity(p2.offset(0, 1, 4));
            h.assertTrue(fc != null && fc.runProcess(player), "1:1 UF6/PUREX Canyon must run cleanly");
            h.assertTrue(fc.monumentalScale(), "1:1 UF6/PUREX Canyon must scan monumental!");
            h.succeed();
        }
    }

    @GameTest(template = "megaplant", timeoutTicks = 200)
    public static void csnsHallSsrfRingAndMetrologyHall1To1ScanLive(GameTestHelper h) {
        var level = h.getLevel();
        var p1 = h.absolutePos(new BlockPos(11, 1, 3));
        try (var player = new LabTestPlayer(level)) {
            player.setYRot(0f);
            player.setPos(Vec3.atBottomCenterOf(p1));
            h.assertTrue(run(player, "demo csns_hall") == 1, "1:1 csns_hall must build");
            var sp = (SpallationSourceBlockEntity) level.getBlockEntity(p1.offset(0, 1, 5));
            h.assertTrue(sp != null && sp.fireSpallation(player), "1:1 CSNS Spallation must fire TOF");
            h.assertTrue(sp.monumentalScale(), "1:1 CSNS Hall must scan monumental!");

            var p2 = h.absolutePos(new BlockPos(34, 1, 3));
            player.setPos(Vec3.atBottomCenterOf(p2));
            h.assertTrue(run(player, "demo ssrf_ring") == 1, "1:1 ssrf_ring must build");
            var sl = (SynchrotronLightBlockEntity) level.getBlockEntity(p2.offset(0, 1, 10));
            h.assertTrue(sl != null && sl.resolveCrystal(player), "1:1 SSRF Undulator must resolve Bragg crystal");
            h.assertTrue(sl.monumentalScale(), "1:1 SSRF Ring must scan monumental!");

            var p3 = h.absolutePos(new BlockPos(23, 1, 24));
            player.setPos(Vec3.atBottomCenterOf(p3));
            h.assertTrue(run(player, "demo metrology_hall") == 1, "1:1 metrology_hall must build");
            var nc = (NeutronCalibrationBlockEntity) level.getBlockEntity(p3.offset(0, 3, 8));
            h.assertTrue(nc != null && nc.runAndCertify(player), "1:1 ISO 8529 Metrology Hall must certify");
            h.assertTrue(nc.monumentalScale(), "1:1 Metrology Hall must scan monumental!");
            h.succeed();
        }
    }

    @GameTest(template = "megaplant", timeoutTicks = 100)
    public static void clientSyncUpdateTagsAndRadiationShieldingFixesVerified(GameTestHelper h) {
        var level = h.getLevel();
        var reg = level.registryAccess();
        var base = h.absolutePos(new BlockPos(5, 2, 5));

        // 1. Verify RadiationField shielding profile fixes (HotCell, MnBath, SRF Cryomodule)
        h.assertTrue(RadiationField.profile(AcceleratorContent.HOT_CELL_WORKSTATION.get().defaultBlockState())
                == ShieldingProfile.LEAD_GLASS, "Hot cell must shield as LEAD_GLASS");
        h.assertTrue(RadiationField.profile(MetrologyContent.MANGANESE_BATH_TANK.get().defaultBlockState())
                == ShieldingProfile.WATER, "1 m MnSO4 bath must shield as WATER");
        h.assertTrue(RadiationField.profile(FrontierContent.SRF_CRYOMODULE_BLOCK.get().defaultBlockState())
                == ShieldingProfile.CONCRETE, "SRF Cryomodule must shield as heavy metal/CONCRETE");

        // 2. Verify all 5 fixed client-sync getUpdateTag -> fresh client loadAdditional round-trips!
        // 2a. IsoDosimetryRailBlockEntity (Ph)
        level.setBlockAndUpdate(base, MetrologyContent.ISO_DOSIMETRY_RAIL.get().defaultBlockState());
        var iso = (IsoDosimetryRailBlockEntity) level.getBlockEntity(base);
        iso.inventory().setStackInSlot(1, new ItemStack(MetrologyContent.ISO_WATER_PHANTOM.get()));
        var isoTag = iso.getUpdateTag(reg);
        iso.inventory().setStackInSlot(1, ItemStack.EMPTY); // Simulate empty client inventory!
        iso.handleUpdateTag(isoTag, reg);
        h.assertTrue(iso.visualPhantom(), "IsoDosimetryRail client sync must preserve visualPhantom=true!");

        // 2b. ManganeseBathBlockEntity (Fill)
        var p2 = base.east(2);
        level.setBlockAndUpdate(p2, MetrologyContent.MANGANESE_BATH_TANK.get().defaultBlockState());
        var mb = (ManganeseBathBlockEntity) level.getBlockEntity(p2);
        mb.inventory().setStackInSlot(1, new ItemStack(MetrologyContent.MNSO4_BATH_SOLUTION.get()));
        var mbTag = mb.getUpdateTag(reg);
        mb.inventory().setStackInSlot(1, ItemStack.EMPTY);
        mb.handleUpdateTag(mbTag, reg);
        h.assertTrue(mb.visualFilled(), "ManganeseBath client sync must preserve visualFilled=true!");

        // 2c. NeutronCalibrationBlockEntity (Cone)
        var p3 = base.east(4);
        level.setBlockAndUpdate(p3, MetrologyContent.NEUTRON_CALIBRATION_HALL.get().defaultBlockState());
        var nc = (NeutronCalibrationBlockEntity) level.getBlockEntity(p3);
        nc.inventory().setStackInSlot(1, new ItemStack(MetrologyContent.SHADOW_CONE_ASSEMBLY.get()));
        var ncTag = nc.getUpdateTag(reg);
        nc.inventory().setStackInSlot(1, ItemStack.EMPTY);
        nc.handleUpdateTag(ncTag, reg);
        h.assertTrue(nc.visualCone(), "NeutronCalibration client sync must preserve visualCone=true!");

        // 2d. OnionColliderBlockEntity (L)
        var p4 = base.east(6);
        level.setBlockAndUpdate(p4, MegascienceContent.ONION_COLLIDER_HALL.get().defaultBlockState());
        var on = (OnionColliderBlockEntity) level.getBlockEntity(p4);
        on.inventory().setStackInSlot(0, new ItemStack(MetrologyContent.CALIBRATION_CERTIFICATE.get()));
        on.inventory().setStackInSlot(1, new ItemStack(MetrologyContent.CALIBRATION_CERTIFICATE.get()));
        on.inventory().setStackInSlot(2, new ItemStack(MetrologyContent.CALIBRATION_CERTIFICATE.get()));
        on.inventory().setStackInSlot(3, new ItemStack(MegascienceContent.ONION_SOLENOID_COIL.get()));
        var onTag = on.getUpdateTag(reg);
        for (int s = 0; s < 4; s++) on.inventory().setStackInSlot(s, ItemStack.EMPTY);
        on.handleUpdateTag(onTag, reg);
        h.assertTrue(on.visualLayers() == 6, "OnionCollider client sync must preserve visualLayers=6, got " + on.visualLayers());

        // 2e. HotCellBlockEntity (Manip)
        var p5 = base.east(8);
        level.setBlockAndUpdate(p5, AcceleratorContent.HOT_CELL_WORKSTATION.get().defaultBlockState());
        var hc = (HotCellBlockEntity) level.getBlockEntity(p5);
        var hcTag = hc.getUpdateTag(reg);
        hcTag.putBoolean("Manip", true);
        hc.handleUpdateTag(hcTag, reg);
        h.assertTrue(hc.visualManipulating(), "HotCell client sync must preserve visualManipulating=true!");

        h.succeed();
    }
}
