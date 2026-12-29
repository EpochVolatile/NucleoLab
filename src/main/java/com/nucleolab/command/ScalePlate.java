package com.nucleolab.command;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RotationSegment;

/** Put a two-sided datum beside the entry, leaving the centre lane clear. */
record ScalePlate(BlockPos pos,String reference,String dimension,String third,String fourth) {
    static ScalePlate survey(Map<BlockPos,BlockState> states,BlockPos origin,Direction forward,String name){
        var text=switch(name){
            case "cp1_pile" -> new String[]{"CP-1 · 1942","≈7.6 × 6.1 m","削顶 · 外形估计","Width × height"};
            case "pound_rebka_tower" -> new String[]{"Tower 25 m","塔架 25 格","测点 Δh≈22.6 m","Gold marks"};
            case "fuel_canyon" -> new String[]{"Grade +12 m","原地面 · 抬升","3 展件 · 前吊动","Front live"};
            case "gamma_bunker" -> new String[]{"γ · Labyrinth","迷道 · 样篮","13 · Rail lamps","吊运路径示意"};
            case "heavy_water_tower" -> new String[]{"D₂O · 1 pair","双塔 ≈36.6 m","塔盘为放大截面","Tray cutaway"};
            case "tritium_plant" -> new String[]{"Cold column","芯柱 7 m","厂房示意","Bay illustrative"};
            case "nuclear_desalination" -> new String[]{"MED · 2 × 2","塔高 39 m","泵层 5 m","七效 · 7 effects"};
            case "msr_chemistry_loop" -> new String[]{"MSR · model","回路示意","左采样 · 右分析","Sample · Read"};
            case "metrology_hall" -> new String[]{"Neutron · n","中子厅 · 测距","0.75–3.00 m","步长 25 cm"};
            case "neutron_sans" -> new String[]{"SANS · stops","样品至探测器","4 · 8 · 12 m","青线 · 行程"};
            case "ucn_bottle" -> new String[]{"UCNτ · Δh","深 0.50 m","小样按实高","Height only"};
            case "oklo_reactor" -> new String[]{"Oklo","≈2 Ga","约 20 亿年前","Outcrop model"};
            default -> null;
        };
        if(text==null)return null;
        var p=plan(states,origin,forward,text[0],text[1]);
        return p==null?null:new ScalePlate(p.pos,text[0],text[1],text[2],text[3]);
    }

    static String vesselSize(com.nucleolab.plant.WorkingVessel unit) {
        String prefix=unit.heatOnly()?"Model ":"Ref. ";
        return prefix+unit.type.diameter+"×"+unit.vesselHeight+" m";
    }

    static ScalePlate machine(Map<BlockPos,BlockState> states,BlockPos origin,Direction forward,
                              com.nucleolab.plant.WorkingVessel unit) {
        var type=unit.type;
        if(unit.heatOnly()){
            boolean river=type==VesselGallery.Exhibit.PRODUCTION;
            var p=plan(states,origin,forward,river?"Hanford B":"MSRE",river?"River water":"2 blowers");
            return p==null?null:new ScalePlate(p.pos,p.reference,p.dimension,river?"直流水冷":"双风机散热","0 FE · 无汽机");
        }
        var p=plan(states,origin,forward,"Model shaft",
                (type==VesselGallery.Exhibit.SFR?"2 × ":"")+unit.shaftLength+" m");
        if(p==null)return null;
        return switch(type){
            case GFR -> new ScalePlate(p.pos,p.reference,p.dimension,"发电段为设想","Concept only");
            case SMR -> new ScalePlate(p.pos,p.reference,p.dimension,"单机 · 副壳示意","1 live unit");
            case SFR -> new ScalePlate(p.pos,p.reference,p.dimension,"双列共用母线","Shared bus");
            case VHTR -> new ScalePlate(p.pos,p.reference,p.dimension,"两堆共用汽机","2 cores");
            default -> new ScalePlate(p.pos,p.reference,p.dimension,"轴长按展厅布置","吊架为展件");
        };
    }

    static ScalePlate plan(Map<BlockPos,BlockState> states,BlockPos origin,Direction forward,
                           String label,String size) {
        for(int z=2;z<=5;z++)for(int side:new int[]{-1,1})for(int width=3;width<=6;width++){
            var p=origin.relative(forward,z).relative(forward.getClockWise(),width*side).above();
            if(states.containsKey(p)||states.containsKey(p.above()))continue;
            var below=states.get(p.below());
            if(below!=null && (below.hasBlockEntity()||below.getBlock() instanceof net.minecraft.world.level.block.StairBlock))continue;
            states.putIfAbsent(p.below(),Blocks.POLISHED_ANDESITE.defaultBlockState());
            states.put(p,Blocks.DARK_OAK_SIGN.defaultBlockState().setValue(StandingSignBlock.ROTATION,
                    RotationSegment.convertToSegment(forward.getOpposite())));
            return new ScalePlate(p,label,size,"1 格 = 1 m","Steve 1.8 m");
        }
        return null;
    }

    void write(ServerLevel level) {
        if(level.getBlockEntity(pos) instanceof SignBlockEntity sign){
            var face=new SignText().setMessage(0,Component.literal(reference))
                    .setMessage(1,Component.literal(dimension))
                    .setMessage(2,Component.literal(third))
                    .setMessage(3,Component.literal(fourth))
                    .setColor(DyeColor.WHITE).setHasGlowingText(true);
            sign.setText(face,true);sign.setText(face,false);sign.setChanged();
        }
    }
}