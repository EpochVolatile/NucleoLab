package com.nucleolab.command;

import com.nucleolab.machine.FieldMeshes;
import com.nucleolab.machine.Vault;
import com.nucleolab.megascience.BeamHardware;
import com.nucleolab.megascience.CosmicRibBlockEntity;
import com.nucleolab.megascience.SynchrotronLightBlockEntity;
import com.nucleolab.sample.SampleContent;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.properties.RotationSegment;

import static com.nucleolab.megascience.MegascienceContent.*;
import static java.lang.Math.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Independent exhibits. Coordinates relative to the visitor, near the middle of long lines. */
final class BeamGallery {
    private final FieldSites site;
    private final Direction f;
    private final Vault vault;
    private final Map<BlockPos,String> labels=new LinkedHashMap<>();
    private BlockPos desk;
    private BeamHardware hardware;

    BeamGallery(FieldSites site,Direction f){
        this.site=site;
        this.f=f;
        vault=new Vault(f,(x,y,z,state)->site.blocks.put(site.at(x,y,z),state));
    }

    void draw(String id){
        switch(id){
            case "flash" -> flash();
            case "hiaf" -> separator();
            case "lhaaso" -> observatory();
            default -> throw new IllegalArgumentException(id);
        }
        for(var part:hardware.parts())mesh(part.id(),part.origin(desk,f));
        site.blocks.put(desk,(hardware==BeamHardware.FLASH?SYNCHROTRON_LIGHT_SOURCE:COSMIC_RIB_OBSERVATORY)
                .get().defaultBlockState());
    }

    private void put(int x,int y,int z,Block block){
        site.blocks.put(site.at(x,y,z),block.defaultBlockState());
    }
    private void mesh(String name,BlockPos anchor){
        FieldMeshes.draw(name,f,(p,s)->site.blocks.put(anchor.relative(f.getClockWise(),p.getX())
                .relative(f,p.getZ()).above(p.getY()),s));
    }
    private void label(int x,int z,Direction facing,String text){
        var p=site.at(x,1,z);
        site.blocks.put(p,DARK_OAK_SIGN.defaultBlockState().setValue(StandingSignBlock.ROTATION,
                RotationSegment.convertToSegment(facing)));
        labels.put(p,text);
    }
    private void line(int lo,int hi,int end,Vault.Finish finish){
        for(int z=lo;z<=hi;z++){
            for(int x=2;x<=end;x++)
                put(x,0,z,x==2||x==end?finish.frame():x==6?YELLOW_CONCRETE:
                        x==3&&z%10==0?SEA_LANTERN:x==4?finish.band():SMOOTH_STONE);
            if(z%10==0){
                for(int x:new int[]{2,end})if(abs(z)>3||x==end)vault.column(x,z,1,4,finish);
                vault.bow(1+end/2,4,z,(end-2)/2.,3,false,false);
            }
            put(end,4,z,finish.band());
            put(2,4,z,finish.band());
            put(1+end/2,7,z,z%5==0?SEA_LANTERN:finish.frame());
        }
        for(int i=-1;i<=1;i++)
            site.blocks.put(site.at(2,0,i),SMOOTH_QUARTZ_STAIRS.defaultBlockState()
                    .setValue(StairBlock.FACING,f.getClockWise()));
    }

    private void flash(){
        hardware=BeamHardware.FLASH;
        desk=site.at(5,1,85);
        line(-157,157,14,Vault.IRIS);
        vault.barrel(8,4,65,6,3,40,5,false,Vault.IRIS);
        // Seven superconducting strings, followed by the historical fixed-gap FLASH1 line.
        for(int z=-157;z<=157;z++){
            if(z>=72&&z<=98)continue;
            int i=z+157,kind=i%4==0?1:0;
            for(int start:new int[]{8,36,49,77,90,103,116}){
                int t=i-start;
                if(t>=0&&t<12)kind=t==0||t==11?3:2;
            }
            if(i==0||i==127||i==314)kind=7;
            if(i==25||i==29||i==64||i==68)kind=5;
            if(z==69||z==101||z==140)kind=6;
            mesh("transport"+kind,site.at(8,1,z));
        }
        mesh("heps13",site.at(11,1,151));
        mesh("scan1",site.at(13,1,151));
        label(5,2,f.getOpposite(),"DESY · FLASH1/RF  -157 m/FEL  +85 m/紫线到波荡器");
        label(5,-151,f,"RF gun/射频电子枪/7 modules/七组超导腔");
        label(5,71,f.getOpposite(),"FLASH1/6 × 4.5 m/λu = 27.3 mm/K = 1.23");
        label(5,149,f.getOpposite(),"Pump • Probe/泵浦与探测/XUV/极紫外");
    }

    private void separator(){
        hardware=BeamHardware.HFRS;
        desk=site.at(5,1,0);
        line(-90,89,18,Vault.MAGNET);
        vault.barrel(10,4,-16,8,3,32,8,false,Vault.MAGNET);
        for(int i=-90;i<=89;i++){
            int x=8+BeamHardware.offset(i);
            if(abs(i)>14)mesh("transport"+BeamHardware.separator(i),site.at(x,1,i));
            if(i>-90&&BeamHardware.offset(i-1)!=BeamHardware.offset(i)){
                int prev=8+BeamHardware.offset(i-1);
                int side=prev<x?-1:1;
                // Bridge the discretised transverse step with a vacuum elbow.
                site.blocks.putIfAbsent(site.at(x+side,2,i),WAXED_CUT_COPPER.defaultBlockState());
            }
        }
        mesh("scan12",site.at(14,1,89));
        label(5,-2,f.getCounterClockWise(),"HIAF · HFRS/180 m/前级 → 主级/焦平面读出");
        label(5,-88,f,"Fragmentation/碎裂靶/²³⁸U/→ ¹³²Sn");
        label(5,88,f.getOpposite(),"Focal plane/末端焦平面/TOF • ΔE/飞行时间");
    }

    private void observatory(){
        hardware=BeamHardware.ARRAY;
        desk=site.at(0,1,5);
        for(int x=-22;x<=25;x++)for(int z=2;z<=47;z++){
            if(abs(x)>17&&z<6||abs(x)>17&&z>43)continue;
            put(x,0,z,abs(x)<2||z==13?SMOOTH_STONE:z%15==8?MOSS_BLOCK:
                    floorMod(x*3+z*5,11)<2?TUFF:ANDESITE);
        }
        for(int i=-1;i<=1;i++)site.blocks.put(site.at(i,0,2),SMOOTH_QUARTZ_STAIRS.defaultBlockState()
                .setValue(StairBlock.FACING,f));
        for(int row=0;row<3;row++)for(int col=0;col<3;col++){
            int x=-20+col*15+(row%2)*7;
            if(!(row==0&&col==1||row==1&&col==0))mesh("ed",site.at(x,1,8+15*row));
        }
        mesh("md",site.at(21,1,36));
        for(int dx=0;dx<3;dx++)for(int dz=0;dz<2;dz++)
            if(dx+dz>0)mesh("wcda",site.at(-3-5*dx,1,17+5*dz));
        for(int step=0;step<5;step++)for(int lane=1;lane<=2;lane++){
            for(int y=1;y<=step;y++)put(lane,y,11+step,POLISHED_ANDESITE);
            site.blocks.put(site.at(lane,1+step,11+step),POLISHED_ANDESITE_STAIRS.defaultBlockState()
                    .setValue(StairBlock.FACING,f));
        }
        for(int z=16;z<=25;z++){
            for(int x=0;x<=3;x++)put(x,5,z,x==0||x==3?CYAN_CONCRETE:SMOOTH_QUARTZ);
            for(int x:new int[]{0,3}){
                if(z%4==0)for(int y=1;y<=4;y++)put(x,y,z,IRON_BLOCK);
                put(x,6,z,GLASS_PANE);
            }
        }
        for(int x=1;x<=2;x++)put(x,6,25,GLASS_PANE);
        label(-2,5,f.getOpposite(),"LHAASO/ED · 1 m²/电磁粒子/←");
        label(3,5,f.getOpposite(),"MD/μ 子水箱/Ø 6.8 m/→");
        label(-2,13,f.getOpposite(),"WCDA/5 × 5 m/4.5 m/池体剖面");
    }

    void stock(LevelAccessor level){
        labels.forEach((pos,text)->{
            if(level.getBlockEntity(pos) instanceof SignBlockEntity sign){
                var face=new SignText().setColor(DyeColor.WHITE).setHasGlowingText(true);
                int row=0;
                for(var s:text.split("/"))face=face.setMessage(row++,Component.literal(s));
                sign.setText(face,true);sign.setText(face,false);sign.setChanged();
            }
        });
        if(level.getBlockEntity(desk) instanceof SynchrotronLightBlockEntity source){
            source.installFlash(f);
            source.inventory().setStackInSlot(0,UNDULATOR_MAGNET_ARRAY.toStack());
        }else if(level.getBlockEntity(desk) instanceof CosmicRibBlockEntity station){
            boolean rib=hardware==BeamHardware.HFRS;
            station.installArray(f,rib);
            station.inventory().setStackInSlot(rib?1:0,rib?SampleContent.sample("u238"):LHAASO_SCINTILLATOR_TILE.toStack());
        }
    }
}
