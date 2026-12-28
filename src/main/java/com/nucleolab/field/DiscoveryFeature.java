package com.nucleolab.field;

import com.nucleolab.command.FieldSites;
import net.minecraft.core.*;
import net.minecraft.tags.*;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.*;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import static com.nucleolab.field.Field.*;

/** All writes stay inside the decorating chunk. Surface stations and cave finds use the same plans as demos. */
public final class DiscoveryFeature extends Feature<NoneFeatureConfiguration> {
    public DiscoveryFeature(){super(NoneFeatureConfiguration.CODEC);}
    @Override public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context){
        var l=context.level();var r=context.random();
        var c=context.origin().offset(8,0,8);
        int floor=l.getHeight(Heightmap.Types.WORLD_SURFACE_WG,c.getX(),c.getZ());
        var p=c.atY(floor);
        var biome=l.getBiome(p);
        boolean shore=biome.is(BiomeTags.IS_BEACH)||biome.is(BiomeTags.IS_RIVER);
        boolean salt=biome.is(Biomes.DESERT)||biome.is(BiomeTags.IS_BADLANDS);
        boolean placed=false;
        if(shore||salt){
            for(int i=0;i<32;i++){
                var q=p.offset(r.nextInt(11)-5,-1-r.nextInt(6),r.nextInt(11)-5);
                var s=l.getBlockState(q);
                if(s.is(BlockTags.SAND)||s.is(Blocks.GRAVEL)||s.is(BlockTags.DIRT)||s.is(Blocks.TERRACOTTA)
                      ||s.is(Blocks.SANDSTONE)||s.is(BlockTags.STONE_ORE_REPLACEABLES)){
                    l.setBlock(q,(shore?MONAZITE:BRINE).get().defaultBlockState().setValue(DepositBlock.NATURAL,true),2);placed=true;
                }
            }
        }
        var dir=Direction.from2DDataValue(r.nextInt(4));
        if(r.nextInt(48)==0){
            for(int y=-48;y<-8;y++){
                var q=c.atY(y);
                if(l.isEmptyBlock(q)&&l.isEmptyBlock(q.above(3)) && l.getBlockState(q.below()).isSolidRender(l,q.below())
                    && install(l,q,dir,"oklo_ruins"))return true;
            }
        }
        if(r.nextInt(floor>=105?24:144)==0 && floor>62 && floor+11<l.getMaxBuildHeight()
                && l.getBlockState(p.below()).getFluidState().isEmpty()){
            if(install(l,p,dir,floor>=105?"muon_dome":"field_dome"))return true;
        }
        return placed;
    }
    private static boolean install(WorldGenLevel l,BlockPos center,Direction dir,String name){
        var site=new FieldSites(center.relative(dir,-8),dir);
        site.draw(name);
        for(var q:site.blocks.keySet()){
            var s=l.getBlockState(q);
            if(s.hasBlockEntity()||!s.getFluidState().isEmpty()||!(s.isAir()||s.canBeReplaced()
                    ||s.is(BlockTags.BASE_STONE_OVERWORLD)||s.is(BlockTags.DIRT)||s.is(BlockTags.SAND)
                    ||s.is(Blocks.SNOW_BLOCK)||s.is(Blocks.GRAVEL)))return false;
        }
        for(var q:site.blocks.keySet()){
            if(q.getY()!=center.getY())continue;
            int n=1;
            while(n<=5 && l.isEmptyBlock(q.below(n)))n++;
            if(n>5)return false;
        }
        site.blocks.forEach((q,s)->{
            if(q.getY()==center.getY())
                for(int i=1;i<=5&&l.isEmptyBlock(q.below(i));i++)l.setBlock(q.below(i),Blocks.ANDESITE.defaultBlockState(),2);
            l.setBlock(q,s,2);
        });
        site.stock(l,name);return true;
    }
}
