package com.nucleolab.physics.plant;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PlantCycleTest {
    private static PlantAssemblySpec water(boolean scwr, boolean steamGenerator, boolean pressurizer) {
        return new PlantAssemblySpec(7,11,12,12,0,5,ModeratorType.LIGHT_WATER,
                scwr?CoolantType.SUPERCRITICAL_WATER:CoolantType.PRESSURIZED_WATER,
                FuelRoute.LEU_OXIDE,scwr?LoopTopology.SUPERCRITICAL_ONCE_THROUGH:LoopTopology.DUAL_STEAM_GENERATOR,
                pressurizer,true,steamGenerator,false,false,false,true,5,true,false);
    }

    private static PowerIslandState operate(PlantCycle route,PlantAssemblySpec spec) {
        var core=ModularReactorState.COLD;
        var island=PowerIslandState.IDLE;
        var classification=ReactorClassifier.classify(spec);
        assertTrue(classification.operable());
        var ctrl=new ModularReactorControl(.22,1,false,true,false,true,false);
        for(int i=0;i<120;i++) {
            core=ModularReactorSimulator.step(core,spec,classification,ctrl,.25);
            island=PowerIslandSimulator.step(island,spec,classification,core,1,.25,route);
        }
        return island;
    }

    @Test void onceThroughAndIndirectSteamAreNotInterchangeable() {
        var scwr=water(true,false,false);
        var pwr=water(false,true,true);
        assertTrue(PlantCycle.SCWR.connected(scwr));
        assertFalse(PlantCycle.PWR.connected(scwr));
        assertFalse(PlantCycle.SCWR.connected(water(true,true,false)));
        assertFalse(PlantCycle.SCWR.connected(water(true,false,true)));
        assertFalse(PlantCycle.PWR.connected(water(false,true,false)));
        var direct=operate(PlantCycle.SCWR,scwr);
        var indirect=operate(PlantCycle.PWR,pwr);
        assertTrue(direct.electricalFePerTick()>0 && indirect.electricalFePerTick()>0);
        assertEquals(0,direct.coolingPlumeIntensity());
        assertTrue(indirect.coolingPlumeIntensity()>0);
        assertTrue(direct.bwrTurbineN16Gamma()>0);
        assertEquals(0,indirect.bwrTurbineN16Gamma());
    }

    @Test void gasCycleOperatesWithoutSteamGeneratorAfterWarming() {
        var gas=new PlantAssemblySpec(7,11,10,0,10,5,ModeratorType.NONE,CoolantType.HELIUM_GAS,
                FuelRoute.MOX_PLUTONIUM,LoopTopology.INDIRECT_GAS_CYCLE,
                false,true,false,true,false,false,true,4,true,false);
        assertTrue(PlantCycle.GFR.connected(gas));
        var island=operate(PlantCycle.GFR,gas);
        assertTrue(island.electricalFePerTick()>0);
        assertEquals(0,island.coolingPlumeIntensity());
        assertEquals(0,island.bwrTurbineN16Gamma());
        assertFalse(PlantCycle.MSR.generates());
        assertFalse(PlantCycle.PRODUCTION.generates());
    }
}
