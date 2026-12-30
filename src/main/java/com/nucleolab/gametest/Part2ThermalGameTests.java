package com.nucleolab.gametest;

import com.nucleolab.physics.plant.CoolantType;
import com.nucleolab.physics.plant.ReactorArchetype;
import com.nucleolab.plant.OnlineRefuelMachineBlockEntity;
import com.nucleolab.plant.PlantTopologyScanner;
import com.nucleolab.plant.ProcessHeatReformerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.plant.PlantContent.*;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class Part2ThermalGameTests {
    @GameTest(template = "megaplant")
    public static void monumentalPhwrCanduRunsNaturalUraniumAndRefuelsOnline(GameTestHelper h) {
        var ctrlPos = new BlockPos(6, 3, 6);
        var front = Direction.NORTH;
        var be = PlantVesselGameTests.buildMonumentalVessel(
                h, ctrlPos, front, 7, 11, FUEL_NATURAL_U.get(), MOD_HEAVY_WATER.get(), null, false);
        // Attach CANDU Online Refueling Gantry to the left wall of the vessel
        var refuelPos = PlantTopologyScanner.vesselAt(ctrlPos, front, 7, 6, 2, 3);
        h.setBlock(refuelPos, ONLINE_REFUEL_MACHINE.get());

        var port = PlantTopologyScanner.vesselAt(ctrlPos, front, 7, 0, 2, 3);
        h.setBlock(port.east(1), COOLANT_PIPE.get());
        h.setBlock(port.east(2), COOLANT_PUMP.get());
        h.setBlock(port.east(3), STEAM_GENERATOR.get());

        be.configure(CoolantType.HEAVY_WATER, 0.22, true);
        h.assertTrue(be.classified().archetype() == ReactorArchetype.PHWR_CANDU && be.classified().operable(),
                "Expected operable PHWR_CANDU, got " + be.classified().archetype() + " / " + be.classified().diagnosticCode());
        for (int i = 0; i < 100; i++) be.advance(0.25);
        h.assertTrue(be.reactorState().thermalPowerMW() > 40.0 && be.reactorState().fuelDepletion() > 0.08,
                "PHWR natural uranium must sustain critical power and deplete fuel");
        double depletionBefore = be.reactorState().fuelDepletion();
        h.assertTrue(be.triggerOnlineRefuel(), "Online refueling must succeed at full power");
        h.assertTrue(be.enabled() && !be.reactorState().scramLatched()
                && be.reactorState().onlineRefuelCount() == 1
                && be.reactorState().fuelDepletion() < depletionBefore,
                "Online refueling must refresh fuel without shutting down the PHWR");
        OnlineRefuelMachineBlockEntity dock = h.getBlockEntity(refuelPos);
        h.assertTrue(dock != null && dock.refuelCount() == 1, "Refueler BE must sync cycle count");
        try(var player=new LabTestPlayer(h.getLevel())){
            player.setPos(be.getBlockPos().south().getBottomCenter());
            for(var kit:java.util.List.of(net.minecraft.world.item.Items.LAPIS_LAZULI,net.minecraft.world.item.Items.QUARTZ,com.nucleolab.field.Field.YB.get())){
                for(int i=0;i<140&&be.batchProgress()<100;i++)be.advance(.25);
                var input=new net.minecraft.world.item.ItemStack(kit,2);
                h.assertTrue(com.nucleolab.plant.IndustrialService.service(be,player,input)
                        &&input.getCount()==1&&be.batchProgress()==0,"Online processing "+kit+" "+be.batchProgress());
                com.nucleolab.plant.IndustrialService.service(be,player,input);
                h.assertTrue(input.getCount()==1,"No duplicate output between production cycles");
            }
            h.assertTrue(player.getInventory().countItem(com.nucleolab.sample.SampleContent.SAMPLE.get())==4
                    &&player.getInventory().countItem(com.nucleolab.accelerator.AcceleratorContent.IRRADIATED_TARGET_CAPSULE.get())==2,
                    "Actual PHWR batch delivery");
        }
        h.succeed();
    }

    @GameTest(template = "megaplant")
    public static void monumentalVhtrPebbleBedProducesProcessHeatHydrogenAndSpinsTurbine(GameTestHelper h) {
        var ctrlPos = new BlockPos(6, 3, 6);
        var front = Direction.NORTH;
        var be = PlantVesselGameTests.buildMonumentalVessel(
                h, ctrlPos, front, 7, 11, FUEL_TRISO.get(), MOD_GRAPHITE.get(), null, false);
        var port = PlantTopologyScanner.vesselAt(ctrlPos, front, 7, 0, 2, 3);
        var reformerPos = port.east(3).north(1);
        h.setBlock(port.east(1), COOLANT_PIPE.get());
        h.setBlock(port.east(2), COOLANT_PUMP.get());
        h.setBlock(port.east(3), COOLANT_PIPE.get());
        h.setBlock(reformerPos, PROCESS_HEAT_REFORMER.get());
        h.setBlock(port.east(4), STEAM_GENERATOR.get());
        h.setBlock(port.east(5), COOLANT_PIPE.get());
        h.setBlock(port.east(6), COOLANT_PIPE.get());
        var turbine = PowerIslandGameTests.buildGiantTurbine(h, port.east(7), Direction.WEST, 5, 15);

        be.configure(CoolantType.HELIUM_GAS, 0.18, true);
        h.assertTrue(be.classified().archetype() == ReactorArchetype.HTGR_VHTR && be.classified().operable(),
                "Expected operable HTGR_VHTR, got " + be.classified().archetype() + " / " + be.classified().diagnosticCode());
        for (int i = 0; i < 160; i++) be.advance(0.25);
        ProcessHeatReformerBlockEntity reformer = h.getBlockEntity(reformerPos);
        h.assertTrue(be.reactorState().coolantOutletK() > 950.0 && !be.reactorState().scramLatched(),
                "VHTR TRISO core must sustain >950 K helium outlet cleanly (got outlet="
                        + be.reactorState().coolantOutletK() + ", scram=" + be.reactorState().scramLatched() + ")");
        h.assertTrue(com.nucleolab.plant.IndustrialService.hot(be),"VHTR high heat K "+be.reactorState().coolantOutletK());
        h.setBlock(ctrlPos.north(2),com.nucleolab.field.Field.HYDRO.get());
        com.nucleolab.field.ProcessUnit plant=h.getBlockEntity(ctrlPos.north(2));
        try(var player=new LabTestPlayer(h.getLevel())){
            player.setPos(plant.getBlockPos().south().getBottomCenter());
            plant.use(player,new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.WATER_BUCKET),net.minecraft.world.item.ItemStack.EMPTY);
            h.assertTrue(player.getInventory().countItem(com.nucleolab.field.Field.H2.get())==1
                    &&player.getInventory().countItem(HYDROGEN_CELL.get())==1,"Process heat coproduct");
        }
        h.assertTrue(reformer != null && reformer.storedHydrogen() >= 1 && reformer.processHeatMW() > 15.0,
                "VHTR high-temp reformer must synthesize clean hydrogen_cell (got stored="
                        + (reformer == null ? -1 : reformer.storedHydrogen()) + ")");
        h.assertTrue(turbine.visualRpm() > 1500f && be.powerIslandState().thermalEfficiency() > 0.36,
                "High-temp helium VHTR must spin giant 5x5x15 turbine efficiently");
        h.succeed();
    }

    @GameTest(template = "megaplant")
    public static void monumentalRbmkDemonstratesPositiveVoidExcursionCaughtBySafetyInterlock(GameTestHelper h) {
        var ctrlPos = new BlockPos(6, 3, 6);
        var front = Direction.NORTH;
        var be = PlantVesselGameTests.buildMonumentalVessel(
                h, ctrlPos, front, 7, 11, FUEL_LEU.get(), MOD_GRAPHITE.get(), null, false);
        var port = PlantTopologyScanner.vesselAt(ctrlPos, front, 7, 0, 2, 3);
        h.setBlock(port.east(1), COOLANT_PIPE.get());
        h.setBlock(port.east(2), COOLANT_PUMP.get());
        h.setBlock(port.east(3), COOLANT_PIPE.get());
        PowerIslandGameTests.buildGiantTurbine(h, port.east(4), Direction.WEST, 5, 15);

        be.configure(CoolantType.BOILING_WATER, 0.24, true);
        h.assertTrue(be.classified().archetype() == ReactorArchetype.GRAPHITE_WATER_RBMK
                && be.classified().voidReactivityCoeff() > 0.0, "Expected RBMK with positive void coefficient");
        for (int i = 0; i < 50; i++) be.advance(0.25);
        // Slash coolant flow & withdraw rods to induce boiling void surge -> safety interlock must catch it cleanly!
        be.setPumpDemand(0.30);
        be.configure(CoolantType.BOILING_WATER, 0.18, true);
        boolean tripped = false;
        for (int i = 0; i < 120; i++) {
            be.advance(0.25);
            if (be.reactorState().scramLatched()) { tripped = true; break; }
        }
        h.assertTrue(tripped && !be.enabled() && "scram".equals(be.reactorState().statusCode()),
                "RBMK positive void excursion must latch safety SCRAM cleanly");
        h.succeed();
    }
}
