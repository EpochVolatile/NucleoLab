package com.nucleolab.metrology;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;

import static net.minecraft.world.level.block.Blocks.*;
import static com.nucleolab.metrology.MetrologyContent.*;

/** Coordinates are relative to the console. +z points down the room, away from the visitor. */
public enum StandardsRoom {
    XRAY(-7, 2, "01  X · ISO 4037", "X 射线校准", CYAN_CONCRETE),
    GAMMA(7, 2, "02  γ · ISO 4037", "γ 射线校准", ORANGE_CONCRETE),
    FREE_AIR(-17,25,"03  FAIC","自由空气电离室",LIGHT_BLUE_CONCRETE),
    GRAPHITE(-6,25,"04  CAVITY","石墨空腔室",GRAY_CONCRETE),
    WATER(6,25,"05  CALORIMETER","水吸收剂量",BLUE_CONCRETE),
    BATH(17,25,"06  MnSO4","锰浴发射率",LIME_CONCRETE),
    COINCIDENCE(-17,38,"07  4π β · γ","符合计数",RED_CONCRETE),
    TDCR(-6,38,"08  TDCR","三光管液闪",PURPLE_CONCRETE),
    WELL(6,38,"09  WELL","井型活度计",GREEN_CONCRETE),
    HPGE(17,38,"10  HPGe","锗谱与符合修正",MAGENTA_CONCRETE);

    public final int x, front;
    public final String code, title;
    public final Block accent;
    private final Map<BlockPos,Block> parts = new LinkedHashMap<>();

    StandardsRoom(int x, int front, String code, String title, Block accent) {
        this.x=x; this.front=front; this.code=code; this.title=title; this.accent=accent;
    }

    static {
        for (var lab : values()) lab.plan();
    }

    public boolean rail() { return this==XRAY || this==GAMMA; }
    public int trackEdge() { return this==GAMMA ? 1 : 2; }
    public int trackEnd() { return this==GAMMA ? 12 : 9; }
    public int minDistanceCm() { return this==GAMMA ? 100 : 60; }
    public int maxDistanceCm() { return this==GAMMA ? 700 : 460; }

    public int nextDistanceCm(int cm) {
        if (cm>=maxDistanceCm()) return minDistanceCm();
        if (this==XRAY && cm>=400) return maxDistanceCm(); // park beyond the measurement interval
        return Math.max(100,(cm/50+1)*50);
    }
    public int desk() { return front + (rail() ? 3 : 2); }
    public int right() { return this==GAMMA ? 3 : 4; }
    public int depth() { return this==XRAY ? 18 : this==GAMMA ? 20 : 10; }
    public Map<BlockPos,Block> parts() { return java.util.Collections.unmodifiableMap(parts); }
    public static BlockPos at(BlockPos desk, Direction forward, BlockPos p) {
        return desk.relative(forward,p.getZ()).relative(forward.getClockWise(),p.getX()).above(p.getY());
    }

    public Block console() {
        return switch (this) {
            case XRAY,GAMMA -> ISO_DOSIMETRY_RAIL.get();
            case FREE_AIR,GRAPHITE,WATER -> DOSIMETRY_PRIMARY_STANDARD.get();
            case BATH -> MANGANESE_BATH_TANK.get();
            case COINCIDENCE,TDCR -> ABSOLUTE_ACTIVITY_BENCH.get();
            case WELL,HPGE -> CLINICAL_CALIBRATOR_BENCH.get();
        };
    }

    public static final BlockPos PILOT = new BlockPos(2,1,1);
    private void put(int x,int y,int z,Block b) { parts.put(new BlockPos(x,y,z),b); }

    private void plan() {
        put(0,-1,0,accent);
        put(2,0,1,POLISHED_DEEPSLATE);
        put(2,1,1,WAXED_COPPER_BULB);
        if (rail()) {
            int edge=trackEdge();
            for (int z=4;z<=trackEnd();z++) {
                for (int x=-edge;x<=edge;x++) {
                    put(x,0,z, Math.abs(x)==edge ? IRON_BLOCK : SMOOTH_STONE);
                    put(x,1,z,AIR);
                    put(x,2,z,AIR);
                }
                put(-edge-1,0,z,z%2==0 ? YELLOW_CONCRETE : BLACK_CONCRETE);
            }
            for (int x=-1;x<=1;x++) put(x,1,2,LIGHT_BLUE_STAINED_GLASS);
            if (this==XRAY) {
                for (int x=-2;x<=2;x++) {
                    put(x,0,11,POLISHED_DEEPSLATE);
                    put(x,2,11,CYAN_CONCRETE);
                    if (x!=0) {
                        put(x,1,11,IRON_BLOCK);
                        put(x,1,10,GRAY_CONCRETE);
                    }
                }
                put(-2,1,12,SMOOTH_QUARTZ);
                put(2,1,12,SMOOTH_QUARTZ);
            } else {
                for (int x=-1;x<=1;x++) for (int y=0;y<=2;y++) {
                    put(x,y,15,y==1 ? ORANGE_CONCRETE : POLISHED_DEEPSLATE);
                    put(x,y,14,IRON_BLOCK);
                }
                put(0,1,13,BLACK_CONCRETE);
                put(0,3,15,WAXED_CUT_COPPER_SLAB);
                put(1,0,13,POLISHED_ANDESITE);
            }
            return;
        }
        // Each station has a dedicated readout rack and its own measurement head.
        put(-2,0,4,IRON_BLOCK);
        put(-2,1,4,BLACK_CONCRETE);
        put(-2,2,4,accent);
        put(0,0,4,SMOOTH_QUARTZ);
        switch (this) {
            case FREE_AIR -> {
                for(int x=-1;x<=1;x++) {
                    put(x,1,4,x==0 ? LIGHT_BLUE_STAINED_GLASS : IRON_BLOCK);
                    put(x,2,4,WAXED_CUT_COPPER_SLAB);
                }
                put(2,1,4,GRAY_CONCRETE);
                put(2,0,4,IRON_BLOCK);
            }
            case GRAPHITE -> {
                put(0,1,4,COAL_BLOCK);
                put(0,2,4,POLISHED_BLACKSTONE_SLAB);
                put(0,1,5,WAXED_COPPER_BLOCK);
                put(0,0,5,POLISHED_ANDESITE);
            }
            case WATER -> {
                put(0,1,4,LIGHT_BLUE_STAINED_GLASS);
                put(0,2,4,SMOOTH_QUARTZ_SLAB);
                put(1,0,4,IRON_BLOCK);
                put(1,1,4,BLUE_CONCRETE);
                put(1,2,4,END_ROD);
            }
            case BATH -> {
                put(0,1,4,LIME_STAINED_GLASS);
                put(0,2,4,IRON_BARS);
                for (int x : new int[]{-1,1}) {
                    put(x,0,5,IRON_BLOCK);
                    put(x,1,5,OXIDIZED_COPPER);
                    put(x,2,5,POLISHED_ANDESITE_SLAB);
                    put(x,1,4,IRON_BARS);
                }
            }
            case COINCIDENCE -> {
                put(0,1,4,RED_STAINED_GLASS);
                put(0,2,4,IRON_BLOCK);
                put(0,3,4,SMOOTH_STONE_SLAB);
                put(1,1,4,RED_CONCRETE);
                put(1,0,4,POLISHED_ANDESITE);
            }
            case TDCR -> {
                put(0,1,4,TINTED_GLASS);
                for (int[] arm:new int[][]{{-1,4},{1,4},{0,5}}) {
                    put(arm[0],0,arm[1],SMOOTH_QUARTZ);
                    put(arm[0],1,arm[1],PURPLE_CONCRETE);
                }
            }
            case WELL -> {
                put(0,1,4,CAULDRON);
                put(0,2,4,CHAIN);
                put(0,3,4,POLISHED_ANDESITE_SLAB);
                put(1,0,4,SMOOTH_QUARTZ);
                put(1,1,4,GREEN_CONCRETE);
            }
            case HPGE -> {
                put(0,0,4,LIGHT_BLUE_CONCRETE);
                put(0,1,4,IRON_BLOCK);
                put(0,2,4,GLASS);
                put(0,3,4,POLISHED_DEEPSLATE_SLAB);
                for(int x : new int[]{-1,1}) for(int y=1;y<3;y++) put(x,y,4,GRAY_CONCRETE);
            }
            default -> throw new IllegalStateException(name());
        }
    }
}
