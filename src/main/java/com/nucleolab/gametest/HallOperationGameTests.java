package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.command.ScaleSites;
import com.nucleolab.frontier.HallConsole;
import com.nucleolab.frontier.MonumentalLayout;
import com.nucleolab.frontier.MonumentalScanner;
import com.nucleolab.megascience.OnionColliderBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.gametest.EndToEndMvpGameTests.run;

@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class HallOperationGameTests {
    private HallOperationGameTests() {}

    @GameTest(template="megaplant", timeoutTicks=300)
    public static void everyExperimentChecksBeforeConsumingOrAwarding(GameTestHelper h) {
        var level = h.getLevel();
        var base = h.absolutePos(new BlockPos(23,1,4));
        try (var player = new LabTestPlayer(level)) {
            for (var id : new String[]{
                    "onion_collider","containment_dome","proton_gantry","juno_sphere","ntr_rocket",
                    "ads_transmuter","linac_ring","fuel_canyon","csns_hall","ssrf_ring",
                    "metrology_hall","pet_ct_suite","bubble_chamber","super_k_tank","pound_rebka_tower",
                    "penning_trap","wu_cryostat","gamma_bunker","mmrtg_chamber","muography_telescope",
                    "tritium_plant","oklo_reactor","cp1_pile","ams_facility","neutron_sans",
                    "ucn_bottle","muon_g2_ring","alpha_g_tower","ligo_kilonova","solar_core_lab",
                    "medical_cyclotron","msr_chemistry_loop","divertor_testbed","legend_ge76","nep_thruster_bay",
                    "spi_mitigator","mri_3t_suite","radiobiology_lab","th229_nuclear_clock","heavy_water_tower",
                    "aneutronic_frc","nuclear_desalination"}) {
                player.setYRot(0);
                player.setPos(Vec3.atBottomCenterOf(base));
                h.assertTrue(run(player,"demo " + id) == 1, "Build " + id);
                var kind = ScaleSites.halls(id).getFirst().kind();
                var plan = com.nucleolab.frontier.ClassroomLayout.exhibit(kind);
                var key = plan.blocks().entrySet().stream().filter(e -> !e.getValue().hasBlockEntity()
                        && MonumentalScanner.matchBit(kind,e.getValue().getBlock()) >= 0).findFirst().orElseThrow().getKey();
                var gap = south(base,key);
                var intact = level.getBlockState(gap);
                int buttons = 0;
                for (var cell : plan.blocks().entrySet()) {
                    if (!cell.getValue().hasBlockEntity()) continue;
                    var pos = south(base,cell.getKey());
                    if (!(level.getBlockEntity(pos) instanceof HallConsole c)) continue;
                    buttons++;
                    int button = switch (id) {
                        case "linac_ring" -> 4;
                        case "fuel_canyon","ads_transmuter","csns_hall" -> 2;
                        case "bubble_chamber","super_k_tank","pound_rebka_tower","gamma_bunker" -> 4;
                        case "mmrtg_chamber","tritium_plant","neutron_sans","ucn_bottle" -> 4;
                        case "alpha_g_tower","ligo_kilonova","msr_chemistry_loop","divertor_testbed" -> 4;
                        case "legend_ge76","nep_thruster_bay","spi_mitigator","radiobiology_lab" -> 4;
                        case "aneutronic_frc","nuclear_desalination" -> 4;
                        case "pet_ct_suite","penning_trap","ams_facility","medical_cyclotron" -> 5;
                        case "mri_3t_suite","th229_nuclear_clock","heavy_water_tower" -> 5;
                        default -> 3;
                    };
                    var menu = player.inspect(c);
                    var stock = c.inventory().serializeNBT(level.registryAccess());
                    level.removeBlock(gap,false);
                    menu.clickMenuButton(player,button);
                    h.assertTrue(menu.hall(0) == HallConsole.MISSING && !c.running()
                            && new BlockPos(menu.hall(1),menu.hall(2),menu.hall(3)).equals(gap),id + " fault");
                    h.assertFalse(menu.clickMenuButton(player,HallConsole.RESTART),id + " premature reset");
                    level.setBlockAndUpdate(gap,intact);
                    menu.clickMenuButton(player,button);
                    h.assertTrue(menu.hall(0) == HallConsole.STOPPED && !c.running(),id + " automatic restart");
                    h.assertTrue(menu.clickMenuButton(player,HallConsole.RESTART) && !c.running()
                            && stock.equals(c.inventory().serializeNBT(level.registryAccess())),id + " changed stock");
                    h.assertTrue(menu.clickMenuButton(player,button) && c.running()
                            && c.getBlockState().getAnalogOutputSignal(level,pos) == 15,id + " failed to run");
                    h.assertTrue(menu.clickMenuButton(player,HallConsole.STOP)
                            && c.getBlockState().getAnalogOutputSignal(level,pos) == 0,id + " output still on");
                    player.closeContainer();
                }
                h.assertTrue(buttons == (id.equals("linac_ring") ? 2 : 1),id + " console count");
                for (var p : plan.blocks().keySet()) {
                    var pos = south(base,p);
                    level.removeBlockEntity(pos);
                    level.setBlock(pos,Blocks.AIR.defaultBlockState(),18);
                }
            }
        }
        h.succeed();
    }

    private static BlockPos south(BlockPos base, BlockPos local) {
        return base.offset(-local.getX(),local.getY(),local.getZ());
    }

    @GameTest(template="megaplant", timeoutTicks=180)
    public static void monitorTripsWithoutViewerAndCannotDowngradeAfterReload(GameTestHelper h) {
        var level = h.getLevel();
        var base = h.absolutePos(new BlockPos(23,1,4));
        var pos = base.offset(0,1,3);
        try (var p = new LabTestPlayer(level)) {
            p.setPos(Vec3.atBottomCenterOf(base));
            p.setYRot(0);
            h.assertTrue(run(p,"scale onion_collider") == 1,"Build barrel");
        }
        var c = (OnionColliderBlockEntity) level.getBlockEntity(pos);
        h.assertTrue(c != null && c.collideAndReconstruct(null) && c.running(),"Run barrel");
        var plinth = level.getBlockState(pos.below());
        level.removeBlock(pos.below(),false);
        h.runAfterDelay(7,() -> {
            h.assertTrue(!c.running() && c.hallReading(0) == HallConsole.MISSING,"Unattended trip");
            var tag = c.saveWithoutMetadata(level.registryAccess());
            c.loadWithComponents(tag,level.registryAccess());
            h.assertFalse(c.collideAndReconstruct(null),"Missing base became a standalone desk");
            level.setBlockAndUpdate(pos.below(),plinth.setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.EAST));
            try (var visitor = new LabTestPlayer(level)) {
                var menu = visitor.inspect(c);
                h.assertFalse(menu.clickMenuButton(visitor,HallConsole.RESTART),"Rotated plinth bypassed trip");
                level.setBlockAndUpdate(pos.below(),plinth);
                h.assertFalse(c.collideAndReconstruct(visitor),"Latched after repair");
                h.assertTrue(menu.clickMenuButton(visitor,HallConsole.RESTART) && c.collideAndReconstruct(visitor),
                        "Repaired barrel can run");
            }
            h.succeed();
        });
    }

    @GameTest(template="megaplant", timeoutTicks=180)
    public static void emergencyExerciseStopsThePileAndItsFieldLamp(GameTestHelper h) {
        var level = h.getLevel();
        var base = h.absolutePos(new BlockPos(23,1,4));
        try (var p = new LabTestPlayer(level)) {
            p.setPos(Vec3.atBottomCenterOf(base));
            p.setYRot(0);
            h.assertTrue(run(p,"scale cp1_pile") == 1,"Build CP-1");
            var equipment = ScaleSites.halls("cp1_pile").getFirst().plan().hardware().entrySet();
            var bulb = south(base,equipment.stream().filter(e -> e.getValue() == Blocks.WAXED_COPPER_BULB)
                    .findFirst().orElseThrow().getKey());
            var c = equipment.stream().map(e -> level.getBlockEntity(south(base,e.getKey())))
                    .filter(HallConsole.class::isInstance).map(HallConsole.class::cast).findFirst().orElseThrow();
            var menu = p.inspect(c);
            menu.clickMenuButton(p,3);
            h.assertTrue(c.running() && level.getBlockState(bulb).getValue(BlockStateProperties.LIT),"Lamp off");
            menu.clickMenuButton(p,2);
            menu.clickMenuButton(p,3);
            h.assertTrue(c.hallReading(0) == HallConsole.STOPPED
                    && !level.getBlockState(bulb).getValue(BlockStateProperties.LIT)
                    && c.getBlockState().getAnalogOutputSignal(level,c.getBlockPos()) == 0,"SCRAM left the pile on");
            var original = level.getBlockState(bulb);
            level.setBlockAndUpdate(bulb,Blocks.CHEST.defaultBlockState());
            h.assertFalse(menu.clickMenuButton(p,HallConsole.RESTART),"Reset with missing indicator");
            h.assertTrue(level.getBlockState(bulb).is(Blocks.CHEST) && menu.hall(0) == HallConsole.MISSING,
                    "Indicator replaced another block");
            level.setBlockAndUpdate(bulb,original);
            h.assertTrue(menu.clickMenuButton(p,HallConsole.RESTART) && !c.running(),"Reset replayed the exercise");
            menu.clickMenuButton(p,2);
            menu.clickMenuButton(p,3);
            h.assertTrue(c.running() && level.getBlockState(bulb).getValue(BlockStateProperties.LIT),"Restart CP-1");
            level.removeBlock(c.getBlockPos(),false);
            h.assertFalse(level.getBlockState(bulb).getValue(BlockStateProperties.LIT),"Orphan lamp");
        }
        h.succeed();
    }

    @GameTest(template="megaplant", timeoutTicks=180)
    public static void twoViewersCannotInvalidateACompletedBatch(GameTestHelper h) {
        var level = h.getLevel();
        var base = h.absolutePos(new BlockPos(23,1,4));
        try (var first = new LabTestPlayer(level); var second = new LabTestPlayer(level)) {
            first.setPos(Vec3.atBottomCenterOf(base));
            first.setYRot(0);
            h.assertTrue(run(first,"demo fuel_canyon") == 1,"Build fuel hall");
            var kind = ScaleSites.halls("fuel_canyon").getFirst().kind();
            var plan = MonumentalLayout.of(kind);
            var c = plan.blocks().keySet().stream().map(p -> level.getBlockEntity(south(base,p)))
                    .filter(HallConsole.class::isInstance).map(HallConsole.class::cast).findFirst().orElseThrow();
            var a = first.inspect(c);
            var b = second.inspect(c);
            a.clickMenuButton(first,2);
            var stock = c.inventory().serializeNBT(level.registryAccess());
            h.assertTrue(c.running() && c.inventory().getStackInSlot(0).isEmpty()
                    && !c.inventory().getStackInSlot(2).isEmpty(),"First batch");
            b.clickMenuButton(second,2);
            h.assertTrue(a.hall(0) == HallConsole.LIVE && b.hall(0) == HallConsole.LIVE
                    && c.getBlockState().getAnalogOutputSignal(level,c.getBlockPos()) == 15
                    && stock.equals(c.inventory().serializeNBT(level.registryAccess())),"Second click invalidated batch");
            var gap = south(base,plan.blocks().entrySet().stream().filter(e -> !e.getValue().hasBlockEntity()
                    && MonumentalScanner.matchBit(kind,e.getValue().getBlock()) >= 0).findFirst().orElseThrow().getKey());
            level.removeBlock(gap,false);
            b.clickMenuButton(second,2);
            h.assertTrue(a.hall(0) == HallConsole.MISSING && b.hall(0) == HallConsole.MISSING
                    && !c.running() && !a.clickMenuButton(first,HallConsole.RESTART)
                    && stock.equals(c.inventory().serializeNBT(level.registryAccess())),"Product masked a real fault");
        }
        h.succeed();
    }
}
