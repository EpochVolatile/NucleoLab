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
        int cx = c.getX() >> 4, cz = c.getZ() >> 4;
        if (isRegionAnchor(l.getSeed(), cx, cz, 10, 0x4F4B4C4FL) && r.nextInt(2) == 0) {
            for(int y=-48;y<-8;y++){
                var q=c.atY(y);
                if(l.isEmptyBlock(q)&&l.isEmptyBlock(q.above(3)) && l.getBlockState(q.below()).isSolidRender(l,q.below())
                    && install(l,q,dir,"oklo_ruins"))return true;
            }
        }
        // Regional 16x16-chunk (256x256-block) spacing guard prevents atmospheric/muon domes from clustering.
        if (isRegionAnchor(l.getSeed(), cx, cz, 16, 0x444F4D45L)
                && r.nextInt(floor >= 105 ? 2 : 3) == 0
                && floor > 62 && floor + 11 < l.getMaxBuildHeight()
                && l.getBlockState(p.below()).getFluidState().isEmpty()) {
            if (install(l, p, dir, floor >= 105 ? "muon_dome" : "field_dome")) return true;
        }
        return placed;
    }

    private static boolean isRegionAnchor(long seed, int cx, int cz, int span, long salt) {
        int rx = Math.floorDiv(cx, span), rz = Math.floorDiv(cz, span);
        long h = seed ^ (rx * 341873128712L) ^ (rz * 132897987541L) ^ salt;
        h ^= (h >>> 33);
        h *= 0xff51afd7ed558ccdL;
        h ^= (h >>> 33);
        int targetX = Math.floorMod((int) h, span);
        int targetZ = Math.floorMod((int) (h >>> 16), span);
        return Math.floorMod(cx, span) == targetX && Math.floorMod(cz, span) == targetZ;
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
