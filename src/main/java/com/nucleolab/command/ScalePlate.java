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
    static ScalePlate machine(Map<BlockPos,BlockState> states,BlockPos origin,Direction forward,
                              com.nucleolab.plant.WorkingVessel unit) {
        var type=unit.type;
        if(unit.heatOnly())return null;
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