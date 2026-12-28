package com.nucleolab.command;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;

import static net.minecraft.world.level.block.Blocks.*;

/**
 * Original 23.5 exterior. WorkingVessel adds the section and working network.
 * Keep this exact footprint available for non-destructive in-place upgrades.
 * See RELEASE-23.5.0 for the measured surfaces and provenance of each dimension.
 */
public final class VesselGallery {
    public enum Exhibit {
        PWR("pwr_plant", "AP1000", 6, 12, BLUE_CONCRETE),
        BWR("bwr_plant", "英国 ABWR", 7, 21, CYAN_CONCRETE),
        MSR("msr_plant", "橡树岭 MSRE", 2, 3, WAXED_CUT_COPPER),
        SFR("sfr_plant", "Superphénix", 21, 19, YELLOW_TERRACOTTA),
        PHWR("phwr_plant", "CANDU", 8, 8, CYAN_CONCRETE),
        VHTR("vhtr_plant", "HTR-PM", 8, 25, RED_CONCRETE),
        RBMK("rbmk_plant", "RBMK-1000", 11, 7, RED_CONCRETE),
        LFR("lfr_plant", "ALFRED 方案", 10, 11, CYAN_CONCRETE),
        GFR("gfr_plant", "ALLEGRO 概念图", 3, 14, BLUE_CONCRETE),
        SCWR("scwr_plant", "美国 SCWR 概念设计", 6, 13, YELLOW_TERRACOTTA),
        NAVAL("naval_reactor", "民用破冰船 RITM-200", 3, 8, BLUE_CONCRETE),
        MAGNOX("magnox_plant", "Calder Hall", 11, 22, WAXED_CUT_COPPER),
        SMR("smr_plant", "NuScale", 5, 23, CYAN_CONCRETE),
        PRODUCTION("production_reactor", "Hanford B 馆藏", 11, 11, YELLOW_TERRACOTTA);

        public final String id, reference;
        public final int diameter, height;
        final Block stripe;

        Exhibit(String id, String reference, int diameter, int height, Block stripe) {
            this.id = id;
            this.reference = reference;
            this.diameter = diameter;
            this.height = height;
            this.stripe = stripe;
        }

        public String displayName() {
            return switch(this) {
                case BWR -> "ABWR";
                case MSR -> "MSRE";
                case NAVAL -> "RITM-200";
                case LFR -> "ALFRED";
                case GFR -> "ALLEGRO";
                case SCWR -> "SCWR";
                case PRODUCTION -> "Hanford B";
                default -> reference;
            };
        }

        public int depth() {
            return this==PHWR?6:this==PRODUCTION?9:diameter;
        }

        public int radius() {
            return this == VHTR ? 16 : Math.max(7, (diameter + 1) / 2 + 5);
        }

        public int axis() {
            return 8 + diameter / 2;
        }

        public int labX() {
            return radius() + 18;
        }
    }

    private static final Block BASE = POLISHED_DEEPSLATE, STEEL = POLISHED_ANDESITE,
            PALE = SMOOTH_QUARTZ, WHITE = WHITE_CONCRETE, COPPER = WAXED_CUT_COPPER;
    private static final int[] SIDES = {-1, 1};
    private final Map<BlockPos,BlockState> blocks = new LinkedHashMap<>();
    private final Exhibit type;
    private final int z, d, h;
    private final Block band;

    private VesselGallery(Exhibit type) {
        this.type = type;
        z = type.axis();
        d = type.diameter;
        h = type.height;
        band = type.stripe;
    }

    /** Local coordinates +X right, +Z forward. */
    public static Map<BlockPos,BlockState> layout(Exhibit type) {
        return new VesselGallery(type).build();
    }

    private void put(int x, int y, int a, Block b) {
        blocks.put(new BlockPos(x, y, a), b.defaultBlockState());
    }

    private void box(int x, int y, int a, int w, int height, int length, Block b) {
        for (int u = 0; u < w; u++) for (int v = 0; v < height; v++)
            for (int k = 0; k < length; k++) put(x+u, y+v, a+k, b);
    }

    private void disk(int x, int y, int a, int width, int wall, Block b) {
        double r = width / 2.0;
        for (int i = 0; i < width; i++) for (int j = 0; j < width; j++) {
            double q = Math.hypot(i+.5-r, j+.5-r);
            if (q <= r && q > r-wall) put(x+i-width/2, y, a+j-width/2, b);
        }
    }

    // Diameter of the inner bore is d-2 on the three inner-diameter references.
    // Keep the opening between the circumferential ribs, never shrink the waist.
    private void upright(int axis, boolean pool, boolean halfTop) {
        int straight = h - (halfTop ? 1 : 0);
        int head = pool ? 0 : Math.min(3, Math.min(d/2, straight/4));
        for (int j = 0; j < straight; j++) {
            int edge = Math.min(j, straight-1-j);
            int width = Math.max(d % 2 == 0 ? 2 : 1, d - 2 * Math.max(0, head-edge));
            Block finish = edge == 0 ? BASE : edge == head+1 ? band
                    : j % 5 == 0 ? STEEL : type == Exhibit.MAGNOX ? LIGHT_GRAY_TERRACOTTA : PALE;
            disk(axis, j+1, z, width, edge <= head ? width : 1, finish);
        }
        if (halfTop) disk(axis, h, z, Math.max(1,d-2*head), d, SMOOTH_QUARTZ_SLAB);
        int r = (d+1)/2;
        for (int s : SIDES) {
            int x = axis+s*r-(d%2 == 0 && s > 0 ? 1 : 0);
            box(x, 1, z-1, 1, Math.max(1,head+1), 3, STEEL);
        }
    }

    private void frame(int span, int height, int a, Block beam) {
        for (int s : SIDES) {
            box(span*s, 1, a, 1, height-1, 1, STEEL);
            put(span*s, 1, a, BASE);
            put(span*s, height-1, a, SEA_LANTERN);
        }
        box(-span, height, a, 2*span+1, 1, 1, beam);
        box(-1, height-1, a, 3, 1, 1, BASE);
    }

    private void jacket(int x, int a, int height, Block paint) {
        for (int y = 1; y <= height; y++) {
            disk(x,y,a,3,3,y==1 || y==height ? BASE : y%5==2 ? paint : STEEL);
        }
        put(x,height+1,a,paint);
    }

    private void horizontal() {
        for (int k = 0; k < 6; k++) for (int x = -4; x < 4; x++) for (int j = 0; j < 8; j++) {
            double r = Math.hypot(x+.5,j-3.5);
            if (r > 4) continue;
            Block b = r>3.2 ? (k == 0 || k == 5 ? band : STEEL)
                    : (x+j)%2 == 0 ? CHISELED_STONE_BRICKS : DEEPSLATE_TILES;
            put(x,j+2,z+k-3,b);
        }
        for (int s : SIDES) {
            box(-4,1,z+2*s,8,1,1,BASE);
            box(s*5,1,z-3,1,10,1,COPPER);
            box(s*5,10,z-3,1,1,6,STEEL);
        }
    }

    private void channels() {
        if (type == Exhibit.PRODUCTION) {
            box(-5,1,z-4,11,11,9,DEEPSLATE_BRICKS);
            for (int x=-5;x<=5;x++) for (int j=1;j<=11;j++)
                put(x,j,z-4,(x+j)%2==0 ? CHISELED_STONE_BRICKS : POLISHED_BLACKSTONE);
            for (int s:SIDES) {
                box(s*6,1,z-5,1,12,11,STEEL);
                box(s*7,1,z-5,1,12,1,band);
            }
            box(-6,12,z-5,13,1,11,STEEL);
            frame(9,15,z-6,band);
        } else {
            for (int y=1;y<=7;y++) disk(0,y,z,11,11,y==7 ? CHISELED_STONE_BRICKS : DEEPSLATE_TILES);
            disk(0,8,z,13,1,band);
            for (int s:SIDES) {
                box(7*s,1,z-4,1,11,9,STEEL);
                box(7*s,12,z-5,1,1,11,COPPER);
            }
            box(-7,13,z,15,1,1,band);
            box(-1,10,z,3,3,1,WHITE);
        }
    }

    private void details() {
        switch (type) {
            case PHWR -> horizontal();
            case PRODUCTION, RBMK -> channels();
            case MSR -> {
                upright(0,true,true);
                box(-4,1,z-1,1,4,2,COPPER);
                box(3,1,z,1,3,1,STEEL);
                box(-4,2,z+1,8,1,1,BASE);
                frame(5,6,z+2,band);
            }
            case VHTR -> {
                for (int s:SIDES) {
                    upright(6*s,false,false);
                    box(Math.min(0,5*s),5,z,6,2,1,COPPER);
                }
                jacket(0,z+2,17,band);
                frame(13,29,z+1,band);
            }
            case SFR, LFR -> {
                upright(0,true,false);
                int rim=d/2;
                disk(0,h+1,z,d+4,2,STEEL);
                disk(0,h+2,z,d+4,1,band);
                disk(0,h+1,z,d-2,d,BASE);
                disk(0,h+2,z,d/2,d,PALE);
                int count=type==Exhibit.SFR ? 8 : 4;
                for(int k=0;k<count;k++) {
                    double a=k*2*Math.PI/count;
                    int x=(int)Math.round((rim-1)*Math.sin(a));
                    int b=z+(int)Math.round((rim-1)*Math.cos(a));
                    box(x-1,h+1,b-1,2,3,2,STEEL);
                    box(x-1,h+4,b-1,2,1,2,band);
                }
                for(int s:SIDES) for(int t:SIDES)
                    box(s*(rim+1),1,z+t*2,1,h,1,BASE);
            }
            case NAVAL -> {
                upright(0,false,true);
                for(int s:SIDES) {
                    box(3*s,1,z-4,1,2,9,STEEL);
                    box(3*s,3,z-4,1,1,9,band);
                }
                for(int a=0;a<4;a++) box(-4,1,z-4+a*3,9,1,1,BASE);
                frame(5,10,z+2,WHITE);
            }
            case MAGNOX -> {
                upright(0,false,true);
                for(int s:SIDES) {
                    jacket(s*8,z,17,COPPER);
                    box(Math.min(s*8,s*5),15,z,4,2,2,COPPER);
                }
                frame(10,26,z+2,STEEL);
            }
            case SMR -> {
                upright(0,false,false);
                for(int s:SIDES) {
                    box(s*4,1,z-3,1,8,7,LIGHT_BLUE_STAINED_GLASS);
                    box(s*4,9,z-3,1,1,7,band);
                    box(s*4,1,z+3,1,24,1,STEEL);
                }
                box(-4,24,z+3,9,1,1,band);
                box(0,23,z+1,1,1,3,BASE);
            }
            case BWR -> {
                upright(0,false,false);
                for(int y:new int[]{5,15,18}) disk(0,y,z,9,1,STEEL);
                for(int s:SIDES) {
                    box(s*5,1,z-1,1,16,1,band);
                    box(Math.min(s*5,s*3),16,z-1,3,1,1,band);
                }
                frame(7,25,z+2,band);
            }
            case GFR -> {
                upright(0,false,false);
                for(int s:SIDES) {
                    jacket(s*4,z+1,9,band);
                    box(Math.min(0,s*4),9,z+1,5,1,1,COPPER);
                }
                frame(6,17,z+2,STEEL);
            }
            case SCWR, PWR -> {
                upright(0,false,type==Exhibit.SCWR);
                if(type==Exhibit.PWR) {
                    for(int s:SIDES) {
                        jacket(s*6,z+1,14,band);
                        box(Math.min(s*6,s*2),6,z,5,1,2,STEEL);
                    }
                } else {
                    jacket(-6,z+1,10,band);
                    box(4,1,z,1,11,1,COPPER);
                    box(-6,9,z,11,1,1,STEEL);
                }
                frame(8,17,z+3,band);
            }
        }
    }

    private Map<BlockPos,BlockState> build() {
        int r=type.radius();
        for(int x=-r;x<=r;x++) for(int a=2;a<=2*z-2;a++) {
            Block b = Math.abs(x)==r || a==2*z-2 ? BASE
                    : Math.abs(x)==r-1 || a==2 ? (x+a)%5==0 ? SEA_LANTERN : STEEL
                    : Math.abs(x)==2 && a<7 ? band : x%5==0 || a%5==0 ? POLISHED_ANDESITE : SMOOTH_STONE;
            put(x,0,a,b);
        }
        for(int x=-2;x<=2;x++) blocks.put(new BlockPos(x,0,1),
                SMOOTH_QUARTZ_STAIRS.defaultBlockState().setValue(StairBlock.FACING,Direction.SOUTH));
        for(int x=r;x<type.labX()-9;x++) for(int a=2;a<=4;a++)
            put(x,0,a,a==3 ? SMOOTH_STONE : x%5==0 ? SEA_LANTERN : band);
        for(int a=2;a<=4;a++) blocks.put(new BlockPos(type.labX()-9,0,a),
                SMOOTH_QUARTZ_STAIRS.defaultBlockState().setValue(StairBlock.FACING,Direction.WEST));
        details();
        return blocks;
    }
}
