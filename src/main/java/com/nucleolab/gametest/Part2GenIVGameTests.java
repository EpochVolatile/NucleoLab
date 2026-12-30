package com.nucleolab.gametest;

import com.nucleolab.physics.plant.CoolantType;
import com.nucleolab.physics.plant.NeutronSpectrum;
import com.nucleolab.physics.plant.ReactorArchetype;
import com.nucleolab.physics.plant.ReactorPurpose;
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
public final class Part2GenIVGameTests {
    @GameTest(template = "megaplant")
    public static void monumentalLfrEnforcesFreezeHeaterAndRunsDirectTwoLoopWithoutSodiumHazard(GameTestHelper h) {
        var ctrlPos = new BlockPos(6, 3, 6);
        var front = Direction.NORTH;
        var be = PlantVesselGameTests.buildMonumentalVessel(
                h, ctrlPos, front, 7, 11, FUEL_MOX.get(), null, FERTILE_BLANKET.get(), false);
        var port = PlantTopologyScanner.vesselAt(ctrlPos, front, 7, 0, 2, 3);
        h.setBlock(port.east(1), COOLANT_PIPE.get());
        h.setBlock(port.east(2), COOLANT_PUMP.get());
        h.setBlock(port.east(3), COOLANT_PIPE.get());
        // Direct to water SG with NO intermediate HX — allowed for chemically inert Lead-Bismuth!
        h.setBlock(port.east(4), STEAM_GENERATOR.get());
        h.setBlock(port.east(5), COOLANT_PIPE.get());
        h.setBlock(port.east(6), COOLANT_PIPE.get());
        var turbine = PowerIslandGameTests.buildGiantTurbine(h, port.east(7), Direction.WEST, 5, 15);

        // Missing freeze heater -> must refuse startup with lfr_needs_heater
        be.configure(CoolantType.LEAD_BISMUTH, 0.20, true);
        h.assertTrue(be.classified().archetype() == ReactorArchetype.LFR
                && !be.classified().operable() && "lfr_needs_heater".equals(be.classified().diagnosticCode()),
                "LFR without freeze heater must diagnose lfr_needs_heater");

        // Add Lead-Bismuth Freeze-Protection Heater -> operates cleanly with direct 2-loop SG & breeds Pu-239!
        h.setBlock(port.east(3).north(1), COOLANT_HEATER.get());
        be.configure(CoolantType.LEAD_BISMUTH, 0.20, true);
        h.assertTrue(be.classified().operable() && be.classified().spectrum() == NeutronSpectrum.FAST,
                "LFR with freeze heater must operate cleanly in 2-loop mode");
        for (int i = 0; i < 80; i++) be.advance(0.25);
        h.assertTrue(be.reactorState().breedingRatio() > 1.05 && be.reactorState().breedingProgress() > 0.01,
                "LFR must breed Pu-239");
        h.assertTrue(turbine.visualRpm() > 1500f && be.powerIslandState().electricalFePerTick() > 300.0,
                "LFR direct 2-loop SG must spin giant 5x5x15 turbine");
        h.succeed();
    }

    @GameTest(template = "megaplant")
    public static void monumentalGfrBreedsFastHeliumAndDrivesReformerAndTurbine(GameTestHelper h) {
        var ctrlPos = new BlockPos(6, 3, 6);
        var front = Direction.NORTH;
        var be = PlantVesselGameTests.buildMonumentalVessel(
                h, ctrlPos, front, 7, 11, FUEL_MOX.get(), null, FERTILE_BLANKET.get(), false);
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

        be.configure(CoolantType.HELIUM_GAS, 0.20, true);
        h.assertTrue(be.classified().archetype() == ReactorArchetype.GFR
                && be.classified().spectrum() == NeutronSpectrum.FAST && be.classified().operable(),
                "Expected operable fast-spectrum GFR");
        for (int i = 0; i < 160; i++) be.advance(0.25);
        ProcessHeatReformerBlockEntity reformer = h.getBlockEntity(reformerPos);
        h.assertTrue(be.reactorState().coolantOutletK() > 920.0 && be.reactorState().breedingRatio() > 1.05,
                "GFR must sustain >920 K helium outlet and BR > 1.05 (got outlet="
                        + be.reactorState().coolantOutletK() + ")");
        h.assertTrue(reformer != null && reformer.storedHydrogen() >= 1, "GFR must synthesize hydrogen_cell");
        h.assertTrue(com.nucleolab.plant.IndustrialService.hot(be),"GFR process heat");
        h.assertTrue(turbine.visualRpm() > 1500f, "GFR must spin giant 5x5x15 turbine");
        h.succeed();
    }

    @GameTest(template = "megaplant")
    public static void monumentalScwrRuns25MPaZeroVoidDirectSupercriticalTurbine(GameTestHelper h) {
        var ctrlPos = new BlockPos(6, 3, 6);
        var front = Direction.NORTH;
        var be = PlantVesselGameTests.buildMonumentalVessel(
                h, ctrlPos, front, 7, 11, FUEL_LEU.get(), MOD_WATER.get(), null, false);
        var port = PlantTopologyScanner.vesselAt(ctrlPos, front, 7, 0, 2, 3);
        h.setBlock(port.east(1), COOLANT_PIPE.get());
        h.setBlock(port.east(2), COOLANT_PUMP.get());
        h.setBlock(port.east(3), COOLANT_PIPE.get());
        h.setBlock(port.east(3).north(1), PRESSURIZER.get());
        // Direct once-through supercritical steam -> Giant 5x5x15 Turbine (NO Steam Generator!)
        var turbine = PowerIslandGameTests.buildGiantTurbine(h, port.east(4), Direction.WEST, 5, 15);

        be.configure(CoolantType.SUPERCRITICAL_WATER, 0.20, true);
        h.assertTrue(be.classified().archetype() == ReactorArchetype.SCWR && be.classified().operable(),
                "Expected operable SCWR with 25 MPa pressurizer");
        for (int i = 0; i < 100; i++) be.advance(0.25);
        h.assertTrue(be.reactorState().pressureMPa() > 22.1 && be.reactorState().voidFraction() == 0.0,
                "SCWR must run above 22.1 MPa with zero boiling void");
        h.assertTrue(turbine.visualRpm() > 1800f && be.powerIslandState().thermalEfficiency() > 0.36,
                "SCWR direct supercritical cycle must spin giant turbine at high efficiency");
        h.succeed();
    }

    @GameTest(template = "megaplant")
    public static void compactNaval5x7x5ReactorClassifiesAsNavalPropulsionPurpose(GameTestHelper h) {
        var ctrlPos = new BlockPos(6, 3, 6);
        var front = Direction.NORTH;
        var be = PlantVesselGameTests.buildMonumentalVessel(
                h, ctrlPos, front, 5, 7, FUEL_NAVAL_COMPACT.get(), MOD_WATER.get(), null, false);
        var port = PlantTopologyScanner.vesselAt(ctrlPos, front, 5, 0, 2, 2);
        h.setBlock(port.east(1), COOLANT_PIPE.get());
        h.setBlock(port.east(2), COOLANT_PUMP.get());
        h.setBlock(port.east(3), COOLANT_PIPE.get());
        h.setBlock(port.east(3).north(1), PRESSURIZER.get());
        h.setBlock(port.east(4), STEAM_GENERATOR.get());
        h.setBlock(port.east(5), COOLANT_PIPE.get());
        var turbine = PowerIslandGameTests.buildGiantTurbine(h, port.east(6), Direction.WEST, 5, 11);

        be.configure(CoolantType.PRESSURIZED_WATER, 0.20, true);
        h.assertTrue(be.classified().archetype() == ReactorArchetype.PWR
                && be.classified().purpose() == ReactorPurpose.POWER_NAVAL_COMPACT && be.classified().operable(),
                "5x7x5 compact HEU core must classify as POWER_NAVAL_COMPACT, got "
                        + be.classified().purpose() + " / " + be.classified().diagnosticCode());
        for (int i = 0; i < 80; i++) be.advance(0.25);
        h.assertTrue(be.reactorState().pressureMPa() > 12.0 && be.reactorState().voidFraction() == 0.0
                && turbine.visualRpm() > 1000f,
                "Compact naval PWR must drive propulsion turbine (P=" + be.reactorState().pressureMPa()
                        + ", void=" + be.reactorState().voidFraction() + ", rpm=" + turbine.visualRpm() + ")");
        h.succeed();
    }
}
