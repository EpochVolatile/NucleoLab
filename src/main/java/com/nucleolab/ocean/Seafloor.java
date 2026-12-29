package com.nucleolab.ocean;

import com.mojang.serialization.Codec;
import com.nucleolab.NucleoLab;
import com.nucleolab.command.PlannedPlacement;
import com.nucleolab.physics.ocean.OceanModel;
import com.nucleolab.team.Access;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.core.*;
import net.minecraft.server.level.*;
import net.minecraft.tags.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockEvent;

/** Single-column echo soundings. Never resolve a chunk via a generating lookup. */
public final class Seafloor {
    private Seafloor(){}
    static void register(){net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(Seafloor::laidIce);}
    public enum Bed { NO_ECHO, SHALLOWS, INLAND, ROCK, NODULE, VISITED, LINE, BLOCKED, ICE }
    public record Echo(BlockPos bed, int depth, Bed kind) {
        public BlockPos target(){return bed.above();}
        public boolean marine(){return kind==Bed.ROCK || kind==Bed.NODULE || kind==Bed.VISITED;}
    }
    private static final Supplier<AttachmentType<List<Long>>> LAID=NucleoLab.ATTACHMENTS.register("placed_floe",
            ()->AttachmentType.<List<Long>>builder(()->List.of()).serialize(Codec.LONG.listOf()).build());
    static LevelChunk loaded(ServerLevel l,BlockPos p){
        return l.getChunkSource().getChunkNow(p.getX()>>4,p.getZ()>>4);
    }
    private static boolean clearWater(BlockState state){
        return state.is(Blocks.WATER) && state.getFluidState().isSource() || state.is(SeaLab.LIGHT.get());
    }
    public static boolean wet(BlockState s){return s.getFluidState().is(FluidTags.WATER);}
    static boolean raw(BlockState s){return s.is(Blocks.WATER)&&s.getFluidState().isSource();}
    static boolean ice(BlockState s){return s.is(Blocks.ICE)||s.is(Blocks.FROSTED_ICE);}
    public static Echo sound(ServerLevel l,BlockPos surface){
        var chunk=loaded(l,surface);
        if(chunk==null || !l.getWorldBorder().isWithinBounds(surface))return new Echo(surface,0,Bed.NO_ECHO);
        var first=chunk.getBlockState(surface);
        if(ice(first))return new Echo(surface,0,Bed.ICE);
        if(!wet(first))return new Echo(surface,0,Bed.BLOCKED);
        for(int i=1;i<=OceanModel.RANGE&&surface.getY()-i>=l.getMinBuildHeight();i++){
            var pos=surface.below(i);
            var s=chunk.getBlockState(pos);
            if(s.is(SeaLab.CABLE.get()) || s.is(SeaLab.BASE.get())){
                var base=Mooring.origin(s,pos);
                return new Echo(base,surface.getY()-base.getY()+1,Bed.LINE);
            }
            if(wet(s)){
                if(!clearWater(s)&&!s.getCollisionShape(l,pos).isEmpty())return new Echo(pos,i,Bed.BLOCKED);
                continue;
            }
            if(!s.isFaceSturdy(l,pos,Direction.UP))return new Echo(pos,i,Bed.BLOCKED);
            if(i<OceanModel.DEEP)return new Echo(pos,i,Bed.SHALLOWS);
            if(l.dimension()!=Level.OVERWORLD || !l.getBiome(surface).is(BiomeTags.IS_OCEAN))
                return new Echo(pos,i,Bed.INLAND);
            if(!(s.is(Blocks.GRAVEL)||s.is(Blocks.CLAY)||s.is(Blocks.SAND)||s.is(BlockTags.BASE_STONE_OVERWORLD)))
                return new Echo(pos,i,Bed.ROCK);
            int bit=OceanModel.sector(pos.getX(),pos.getZ());
            return new Echo(pos,i,(chunk.getData(SeaLab.SITES)&bit)==0?Bed.NODULE:Bed.VISITED);
        }
        return new Echo(surface,0,Bed.NO_ECHO);
    }

    static boolean collect(ServerLevel l, Echo echo){
        if(echo.kind()!=Bed.NODULE)return false;
        BlockPos p=echo.bed();
        var chunk=loaded(l,p);
        if(chunk==null)return false;
        int bit=OceanModel.sector(p.getX(),p.getZ()), old=chunk.getData(SeaLab.SITES);
        if((old&bit)!=0)return false;
        chunk.setData(SeaLab.SITES,old|bit);
        chunk.setUnsaved(true);
        return true;
    }
    static boolean mayWork(ServerPlayer p,BlockPos pos){
        var l=p.serverLevel();
        return loaded(l,pos)!=null && l.getWorldBorder().isWithinBounds(pos)
                && !l.isOutsideBuildHeight(pos) && !PlannedPlacement.reserved(l,pos)
                && Access.write(p,pos);
    }

    // Do not drive through an ice pier. Leave a conservative mark even if the builder
    // later removes the block. The marker cannot identify pre-upgrade building work.
    static void laidIce(BlockEvent.EntityPlaceEvent event){
        if(event.isCanceled()||!(event.getLevel() instanceof ServerLevel l))return;
        if(event instanceof BlockEvent.EntityMultiPlaceEvent multi){
            for(var snapshot:multi.getReplacedBlockSnapshots())mark(l,snapshot.getPos());
        }else mark(l,event.getPos());
    }
    static void mark(ServerLevel l,BlockPos pos){
        var c=loaded(l,pos);
        if(c==null||!ice(c.getBlockState(pos)))return;
        var entries=c.getData(LAID);
        if(entries.contains(pos.asLong()))return;
        var next=new ArrayList<>(entries);
        next.add(pos.asLong());
        c.setData(LAID,List.copyOf(next));c.setUnsaved(true);
    }
    static boolean floe(ServerPlayer user,BlockPos pos){
        var l=user.serverLevel();
        var c=loaded(l,pos);
        if(c==null || !ice(c.getBlockState(pos)) || !raw(c.getBlockState(pos.below()))
                || !c.getBlockState(pos.above()).isAir() || !mayWork(user,pos))return false;
        return !c.getData(LAID).contains(pos.asLong()) && l.dimension()==Level.OVERWORLD
                && l.getBiome(pos).is(BiomeTags.IS_OCEAN) && (l.getBiome(pos).value().coldEnoughToSnow(pos)
                || l.getBiome(pos).is(net.minecraft.world.level.biome.Biomes.DEEP_FROZEN_OCEAN)
                || l.getBiome(pos).is(net.minecraft.world.level.biome.Biomes.FROZEN_OCEAN));
    }
    static boolean consent(ServerPlayer user,BlockPos pos){
        var l=user.serverLevel();
        return !NeoForge.EVENT_BUS.post(new BlockEvent.BreakEvent(l,pos,l.getBlockState(pos),user)).isCanceled();
    }
}
