package com.nucleolab.command;

import com.nucleolab.machine.FieldMeshes;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static net.minecraft.world.level.block.Blocks.*;

/** Nonstructural fixtures within existing plots. Keep the control aisle and every sample port clear. */
record SurveyGallery(Map<BlockPos,BlockState> blocks, BlockPos origin, Direction forward) {
    private BlockPos at(int x,int y,int z){
        return origin.relative(forward.getClockWise(),x).above(y).relative(forward,z);
    }
    private void fixture(String key,int x,int y,int z){
        FieldMeshes.draw(key,forward,(p,s)->blocks.putIfAbsent(at(x+p.getX(),y+p.getY(),z+p.getZ()),s));
    }
    private void put(int x,int y,int z,Block b){
        blocks.putIfAbsent(at(x,y,z),b.defaultBlockState());
    }
    private void mast(int x,int z,int h,Block b){
        for(int i=1;i<=h;i++)put(x,i,z,b);
    }

    void compactInstitute(){
        // A tabletop comparison, not a second 7 m range.
        for(int z=11;z<=15;z++){
            fixture("rule",-10,1,z);
            fixture("rule",-6,1,z);
        }
        fixture("nzero",-8,1,16);
        fixture("slabphantom",-8,1,14);
        fixture("dock2",-7,1,14);
        fixture("thermostat",-10,1,7);
        fixture("tdcrcut",-3,1,11);
        fixture("specimenwell",3,1,11);
        fixture("bathpump",10,1,7);
        fixture("surveyport",10,1,14);
        for(int x=-10;x<=-6;x++)put(x,2,16,x==-8?SEA_LANTERN:WAXED_COPPER_GRATE);
        for(int x:new int[]{-10,-6})put(x,1,16,POLISHED_DEEPSLATE);
    }

    void department(int x,int z,int mode,boolean compact){
        int side=mode<2?-1:1;
        int offset=compact?3:2;
        Block trim=switch(mode){
            case 0 -> ORANGE_CONCRETE;
            case 1 -> BLUE_TERRACOTTA;
            case 2 -> GREEN_TERRACOTTA;
            default -> CYAN_CONCRETE;
        };
        int edge=x+side*offset;
        int back=z+(compact?2:3);
        switch(mode){
            case 0 -> {
                fixture("hotlock",edge,1,z);
                for(int k=0;k<=2;k++){
                    int a=edge-side*k;
                    put(a,1,back,trim);
                    put(a,2,back,ORANGE_STAINED_GLASS);
                    put(a,3,back,k==1?SEA_LANTERN:POLISHED_DEEPSLATE);
                }
                mast(edge,back-1,3,GRAY_CONCRETE);
                put(edge,4,back-1,WAXED_COPPER_GRATE);
                put(edge-side,4,back-1,CHAIN);
            }
            case 1 -> {
                fixture("vialset",edge,1,z);
                fixture("sampleview",edge,1,back-1);
                for(int a=0;a<3;a++){
                    put(edge-side*a,1,back,trim);
                    put(edge-side*a,2,back,TINTED_GLASS);
                }
                put(edge,3,back,SEA_LANTERN);
            }
            case 2 -> {
                fixture("archivecase",edge,1,z);
                fixture("surveyport",edge,1,back-1);
                for(int a=0;a<3;a++){
                    put(edge-side*a,1,back,a==1?CALCITE:DRIPSTONE_BLOCK);
                    put(edge-side*a,2,back,a==0?MOSS_BLOCK:a==1?GRANITE:TUFF);
                }
                put(edge,3,back,trim);
            }
            default -> {
                fixture("surveyport",edge,1,z);
                fixture("cablepost",edge,1,back-1);
                for(int a=0;a<3;a++){
                    put(edge-side*a,1,back,trim);
                    put(edge-side*a,2,back,a==1?SEA_LANTERN:POLISHED_ANDESITE);
                    put(edge-side*a,3,back,WAXED_COPPER_GRATE);
                }
            }
        }
        if(compact){
            for(int a=-3;a<=3;a++)blocks.put(at(x+a,0,z+1),trim.defaultBlockState());
            for(int h=1;h<4;h++)put(x-side*3,h,back,h==3?SEA_LANTERN:trim);
        }
    }

    void annex(String name){
        switch(name){
            case "muography_telescope" -> {
                // Two outboard feet and a wind mast. The hodoscopes keep their acceptance cone.
                fixture("cablepost",-4,1,5);
                fixture("viewdesk",4,1,6);
                for(int dx:new int[]{-5,5}){
                    mast(dx,6,2,POLISHED_ANDESITE);
                    put(dx,3,6,WAXED_COPPER_GRATE);
                }
                mast(-5,8,6,IRON_BARS);
                put(-5,7,8,END_ROD);
                put(-4,6,8,ORANGE_WOOL);
                put(-3,6,8,WHITE_WOOL);
            }
            case "tritium_plant" -> {
                fixture("cablepost",4,1,5);
                fixture("surveyport",-5,1,5);
            }
            case "heavy_water_tower" -> {
                fixture("viewdesk",-6,1,3);
                fixture("cablepost",6,1,3);
            }
            case "nuclear_desalination" -> {
                fixture("cablepost",-7,1,5);
                fixture("medplan",7,1,5);
            }
            case "msr_chemistry_loop" -> {
                fixture("vialset",-4,1,4);
                fixture("cablepost",3,1,4);
            }
            case "oklo_reactor" -> {
                fixture("archivecase",3,1,5);
                for(int j=0;j<3;j++){
                    put(4+j,1,6,TUFF);
                    put(4+j,2,6,j==0?RAW_IRON_BLOCK:j==1?DRIPSTONE_BLOCK:GRANITE);
                }
            }
            case "ams_facility" -> fixture("vialset",4,1,4);
            case "cp1_pile" -> {
                fixture("archivecase",-4,1,4);
                put(5,1,6,SPRUCE_FENCE);
                put(5,2,6,LANTERN);
            }
            case "ucn_bottle" -> fixture("halfmetre",4,1,4);
            case "muon_g2_ring" -> {
                for(int s:new int[]{-1,1}){
                    for(int k=19;k<=23;k++)fixture("cablepost",s*4,1,k);
                    for(int x=1;x<=3;x++)fixture("rule",x*s,1,23);
                }
            }
            case "neutron_sans" -> fixture("vialset",2,1,5);
            case "mri_3t_suite" -> {
                fixture("vialset",4,1,5);
                fixture("thermostat",5,1,5);
                fixture("slabphantom",4,1,7);
            }
            case "radiobiology_lab" -> {
                // A small hood with a clear side. Leave the path in front of the microscope open.
                for(int i=2;i<=6;i++){
                    for(int d=5;d<=8;d++)put(i,5,d,i==2?CYAN_CONCRETE:BLACK_CONCRETE);
                }
                for(int d=5;d<=8;d++){
                    for(int h=1;h<=4;h++)put(6,h,d,h==2||h==3?TINTED_GLASS:POLISHED_DEEPSLATE);
                }
                fixture("vialset",4,1,5);
            }
            case "th229_nuclear_clock" -> {
                // Twin light baffles and slotted roof above the optical table.
                for(int a:new int[]{-4,4}){
                    for(int d=5;d<=9;d++){
                        for(int h=1;h<=4;h++)put(a,h,d,h==3?BLUE_STAINED_GLASS:BLACK_CONCRETE);
                    }
                }
                for(int a=-4;a<=4;a++)for(int d=6;d<=9;d++)
                    put(a,5,d,a%3==0?WAXED_COPPER_GRATE:POLISHED_DEEPSLATE);
                fixture("surveyport",3,1,4);
                fixture("cablepost",-3,1,4);
            }
            default -> {}
        }
    }
}
