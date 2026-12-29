package com.nucleolab.process;

import java.util.List;
import org.junit.jupiter.api.Test;
import static com.nucleolab.process.ProcessSpec.Mode.*;
import static org.junit.jupiter.api.Assertions.*;

class ProcessSpecTest {
    @Test void integralPricesHaveNoRoundingCredit(){
        for(int price:List.of(0,1,77,1920,160000)){
            var spec=new ProcessSpec("gas_centrifuge",DIRECT,1,2,price,101,0,"");
            assertNull(spec.error());
            int delivered=0;
            for(int step=0;step<spec.ticks();step++){
                int fee=spec.debit(step);
                assertTrue(fee>=0);
                delivered+=fee;
                assertEquals(price*(step+1)/spec.ticks(),delivered);
            }
            assertEquals(price,delivered);
        }
    }
    @Test void rejectInvalidDatapackOperationsBeforeAnyDebit(){
        for(var spec:List.of(
                new ProcessSpec("radiopharmacy_qc",CHECKED,1,1,200,20,0,""),
                new ProcessSpec("radiopharmacy_qc",CHECKED,1,1,200,20,0,"f18"),
                new ProcessSpec("isl_wellhead",WELL,0,1,2400,10,0,""),
                new ProcessSpec("vitrification_kiln",DIRECT,3,1,10,50,0,""),
                new ProcessSpec("gas_centrifuge",DIRECT,1,3,10,1,0,""),
                new ProcessSpec("breeding_chamber",SELECTION,1,1,80,20,0,"pb206"),
                new ProcessSpec("dac_tower",CAPTURE,0,1,0,10,0,""),
                new ProcessSpec("pgna_sorter",PGNA,1,4,600,20,0,""),
                new ProcessSpec("heps_nano",DIRECT,1,1,-1,30,0,""),
                new ProcessSpec("separation_tower",DIRECT,1,1,12,0,0,"")))
            assertNotNull(spec.error(),spec.toString());
    }

    @org.junit.jupiter.api.Test void sorterCardsAgreeWithBothProductionRolls(){
        for(boolean tailings:new boolean[]{false,true}){
            int[] counts=new int[5];
            for(int i=0;i<100;i++)counts[com.nucleolab.physics.field.FieldPhysics.pgna(i/100.,tailings).ordinal()]++;
            for(int i=0;i<5;i++)org.junit.jupiter.api.Assertions.assertEquals(counts[i],
                    com.nucleolab.physics.field.FieldPhysics.pgnaPercent(i,tailings));
        }
    }
    @org.junit.jupiter.api.Test void vehicleEstimateIsConservativeAtCruise(){
        int fe=12000;
        for(int seats=1;seats<=2;seats++){
            var motor=com.nucleolab.physics.expedition.Traverse.command(.30,1,0,false,seats,fe);
            double distance=com.nucleolab.physics.expedition.Traverse.nominalRange(fe,seats);
            org.junit.jupiter.api.Assertions.assertEquals((fe/motor.energy())*motor.speed(),distance);
        }
    }
}
