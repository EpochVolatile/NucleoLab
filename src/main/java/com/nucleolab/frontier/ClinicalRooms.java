package com.nucleolab.frontier;

import com.nucleolab.machine.ClinicMeshes;
import com.nucleolab.machine.ClinicMeshes.Unit;
import com.nucleolab.machine.InstrumentBlock;
import com.nucleolab.medicine.MedicineContent;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.quantumbio.QuantumBioContent;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static com.nucleolab.frontier.FrontierContent.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Current treatment floors. Keep the old galleries, control desks and interlocks in place. */
public final class ClinicalRooms extends FacilityLayout {
    static boolean revised(MonumentalKind kind) {
        return switch(kind) {
            case MRI_3T_SUITE_1TO1, PET_CT_SUITE_1TO1, PROTON_GANTRY_1TO1 -> true;
            default -> false;
        };
    }
    static boolean current(Block base) {
        return base==PURPLE_GLAZED_TERRACOTTA || base==WHITE_GLAZED_TERRACOTTA;
    }
    static HumanScaleLayout.Plan previous(MonumentalKind kind) {
        return FacilityLayout.upgrade(kind,HumanScaleLayout.prior(kind));
    }
    private static class Gamma {
        static final HumanScaleLayout.Plan PLAN=build(Unit.SPECT,FacilityLayout.spect());
    }
    public static HumanScaleLayout.Plan spect() { return Gamma.PLAN; }

    static HumanScaleLayout.Plan draw(MonumentalKind kind) {
        return build(switch(kind) {
            case MRI_3T_SUITE_1TO1 -> Unit.MRI;
            case PET_CT_SUITE_1TO1 -> Unit.PET;
            case PROTON_GANTRY_1TO1 -> Unit.PROTON;
            default -> throw new IllegalArgumentException(kind.name());
        },previous(kind));
    }
    static Map<BlockPos,BlockState> equipment(Unit unit,int mode) {
        var anchor=switch(unit) {
            case MRI -> new BlockPos(-2,1,13);
            case PET -> new BlockPos(1,1,11);
            case SPECT -> new BlockPos(0,1,10);
            case PROTON -> new BlockPos(0,6,8);
        };
        return ClinicMeshes.draw(unit,mode,anchor);
    }
    private static boolean replace(Unit unit,BlockPos p) {
        int x=p.getX(),y=p.getY(),z=p.getZ();
        if(y==0)return false;
        return switch(unit) {
            case MRI -> x>=-5&&x<=1&&z>=9&&z<=17&&y<=7;
            case PET -> x>=-2&&x<=4&&z>=7&&z<=15;
            case SPECT -> Math.abs(x)<=3&&z>=6&&z<=12;
            case PROTON -> Math.abs(x)<=3&&z>=5&&z<=14&&y<=8;
        };
    }

    private static HumanScaleLayout.Plan build(Unit unit,HumanScaleLayout.Plan prior) {
        var d=new ClinicalRooms();
        prior.blocks().forEach((p,s)->{
            if(s.getBlock() instanceof InstrumentBlock)
                d.console(p,s.getBlock(),unit==Unit.SPECT?PURPLE_GLAZED_TERRACOTTA:WHITE_GLAZED_TERRACOTTA);
            else if(!replace(unit,p)) {
                d.blocks.put(p,s);
                if(prior.hardware().containsKey(p))d.parts.put(p,s.getBlock());
            }
        });
        switch(unit) {
            case MRI -> {
                // Cryogen riser and service heads outside the patient envelope.
                d.box(-2,4,14,1,5,1,IRON_BLOCK);
                d.put(-2,8,15,IRON_BLOCK);
                d.put(3,1,13,QuantumBioContent.SUPERCONDUCTING_MRI_BORE.get());
                d.put(3,1,14,SOLENOID_CRYOSTAT_RING.get());
                for(int z=10;z<=16;z++)d.put(-4,0,z,z%3==0?SEA_LANTERN:BLUE_CONCRETE);
            }
            case PET -> {
                for(int z=7;z<=15;z+=2)d.put(-1,0,z,WAXED_EXPOSED_COPPER_BULB);
                d.put(5,1,11,MedicineContent.CT_HELICAL_GANTRY_ARCH.get());
                d.put(5,1,12,MedicineContent.PET_LYSO_DETECTOR_RING.get());
                d.put(5,1,13,TREATMENT_COUCH_BLOCK.get());
            }
            case SPECT -> {
                d.box(-4,1,8,1,1,5,PURPLE_CONCRETE);
                d.put(-4,2,9,SEA_LANTERN);
                d.put(-4,2,10,TREATMENT_COUCH_BLOCK.get());
                for(int x:SIDES)d.box(x*2,0,7,1,1,6,PURPLE_CONCRETE);
            }
            case PROTON -> d.treatmentFloor();
        }
        var fixed=equipment(unit,0);
        var second=unit==Unit.PET||unit==Unit.SPECT?equipment(unit,1):fixed;
        fixed.forEach((p,s)->{
            d.blocks.put(p,s);
            if(s==second.get(p))d.parts.put(p,s.getBlock());
        });
        for(var p:second.keySet())d.blocks.putIfAbsent(p,AIR.defaultBlockState());
        return d.plan();
    }

    private void treatmentFloor() {
        // The drum extends into the service pit. Raise the walkable floor to its axis.
        box(-3,5,6,7,1,8,SMOOTH_QUARTZ);
        for(int s:SIDES) {
            box(3*s,1,6,1,4,8,POLISHED_ANDESITE);
            box(3*s,5,6,1,1,8,CYAN_CONCRETE);
            for(int z=6;z<=13;z+=3)put(3*s,5,z,SEA_LANTERN);
            box(3*s,6,10,1,1,4,LIGHT_BLUE_STAINED_GLASS_PANE);
        }
        for(int step=0;step<5;step++)for(int x=1;x<=2;x++) {
            if(step>0)box(x,1,step+1,1,step,1,BLUE_CONCRETE);
            put(x,step+1,step+1,SMOOTH_QUARTZ_STAIRS);
            blocks.put(new BlockPos(x,step+1,step+1),SMOOTH_QUARTZ_STAIRS.defaultBlockState()
                    .setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH));
        }
        put(0,5,7,TREATMENT_COUCH_BLOCK.get());
        put(0,5,6,WAXED_EXPOSED_COPPER_BULB);
        put(0,2,8,WAXED_WEATHERED_COPPER_BULB);
        box(-1,10,8,3,1,1,SUPERCONDUCTING_BENDING_MAGNET.get());
        box(2,8,8,1,3,6,SUPERCONDUCTING_BENDING_MAGNET.get());
        box(0,10,9,1,1,4,SUPERCONDUCTING_BENDING_MAGNET.get());
        box(0,11,8,1,1,1,BLUE_CONCRETE);
    }
}
