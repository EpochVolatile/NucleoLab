package com.nucleolab.metrology;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.registries.DeferredBlock;

import static net.minecraft.world.level.block.Blocks.*;

/** One independently replaceable assembly per room. Old desk plans remain in StandardsRoom. */
public enum ReferenceStation {
    FREE_AIR("Parallel-plate free-air chamber","平行板自由空气电离室",Items.COPPER_INGOT,-1,3,4,4,11),
    GRAPHITE("Spherical graphite cavity chamber","球形石墨空腔电离室",Items.COAL,0,3,4,3,10),
    WATER("Sealed water calorimeter","密封水量热计",Items.WATER_BUCKET,1,3,3,4,10),
    BATH("Spherical manganese bath","球形硫酸锰浴槽",Items.CAULDRON,0,3,4,5,11),
    COINCIDENCE("Coincidence chamber lift","符合计数升降探头",Items.PISTON,-1,3,4,3,10),
    TDCR("Three-channel optical chamber","三路液闪光室",Items.TINTED_GLASS,0,3,4,3,9),
    WELL("Well ionization chamber","井型电离室与读数器",Items.HOPPER,1,3,3,3,9),
    HPGE("Germanium spectrometer shield","锗谱仪与屏蔽铅室",Items.IRON_TRAPDOOR,0,4,4,5,12);

    public final String english, mandarin;
    public final int left,right,depth;
    public final Item component;
    public final BlockPos head;
    public final DeferredBlock<ReferenceHeadBlock> block;

    ReferenceStation(String en,String zh,Item component,int x,int z,int left,int right,int depth) {
        english=en; mandarin=zh; this.component=component;
        this.left=left; this.right=right; this.depth=depth;
        head=new BlockPos(x,1,z);
        block=com.nucleolab.NucleoLab.block("reference_"+name().toLowerCase(java.util.Locale.ROOT),
                ()->new ReferenceHeadBlock(this));
    }

    public static ReferenceStation of(StandardsRoom lab) {
        return lab==null || lab.rail() ? null : valueOf(lab.name());
    }
    public boolean probe() { return this==FREE_AIR || this==GRAPHITE || this==WATER; }

    /** Datum is the console. The auxiliary rooms have different support and service arrangements. */
    public Map<BlockPos,Block> plan() {
        var p=new Plan();
        p.at(0,-1,0,StandardsRoom.valueOf(name()).accent);
        p.at(2,0,1,POLISHED_DEEPSLATE);
        p.cells.put(StandardsRoom.PILOT,WAXED_COPPER_BULB);
        p.cells.put(head,block.get());
        p.cells.put(head.above(),AIR);
        switch(this) {
            case FREE_AIR -> {
                for(int x=-2;x<=2;x++) p.at(x,0,3,x==-1?SMOOTH_QUARTZ:SMOOTH_STONE);
                p.at(2,1,3,IRON_BLOCK);
                p.at(2,2,3,CUT_COPPER_SLAB);
                p.at(-2,1,3,POLISHED_BLACKSTONE_SLAB);
                p.at(0,1,3,AIR); p.at(1,1,3,AIR);
                p.cabinet(2,6,CYAN_TERRACOTTA);
            }
            case GRAPHITE -> {
                p.at(0,0,3,POLISHED_ANDESITE);
                for(int z=4;z<=5;z++) {
                    p.at(0,0,z,SMOOTH_STONE);
                    p.at(0,1,z,AIR);
                }
                p.at(0,0,6,IRON_BLOCK);p.at(0,1,6,COAL_BLOCK);p.at(0,2,6,SMOOTH_STONE_SLAB);
                p.cabinet(-3,4,GRAY_CONCRETE);
            }
            case WATER -> {
                p.at(1,0,3,QUARTZ_PILLAR);
                p.at(1,0,4,IRON_BLOCK);p.at(1,1,4,BLUE_CONCRETE);
                p.at(1,2,4,SMOOTH_STONE_SLAB);
                p.at(2,0,4,OXIDIZED_COPPER);p.at(2,1,4,END_ROD);
                p.cabinet(-2,5,BLUE_TERRACOTTA);
            }
            case BATH -> {
                p.at(0,0,3,IRON_BLOCK);
                p.at(0,0,4,OXIDIZED_COPPER);
                p.at(1,0,4,CUT_COPPER);
                for(int x:new int[]{0,2}) {
                    p.at(x,0,6,POLISHED_ANDESITE);
                    p.at(x,1,6,OXIDIZED_COPPER);
                    p.at(x,2,6,OXIDIZED_CUT_COPPER_SLAB);
                }
                p.at(1,0,6,IRON_BLOCK);
                p.cabinet(-3,3,LIGHT_GRAY_CONCRETE);
            }
            case COINCIDENCE -> {
                p.at(-1,0,3,IRON_BLOCK);
                p.at(-1,0,4,SMOOTH_QUARTZ);
                p.at(-1,1,4,RED_TERRACOTTA);
                p.at(-2,0,4,POLISHED_BLACKSTONE);
                p.cabinet(1,4,RED_CONCRETE);
            }
            case TDCR -> {
                p.at(0,0,3,POLISHED_BLACKSTONE);
                p.at(-1,0,3,SMOOTH_QUARTZ);
                p.at(1,0,3,SMOOTH_QUARTZ);
                p.at(-1,1,3,PURPLE_STAINED_GLASS_PANE);
                p.at(1,1,3,PURPLE_STAINED_GLASS_PANE);
                p.cabinet(-2,5,PURPLE_CONCRETE);
            }
            case WELL -> {
                for(int z=2;z<=5;z++) p.at(1,0,z,SMOOTH_QUARTZ);
                p.at(0,0,5,SMOOTH_QUARTZ);
                p.at(0,1,5,LIGHT_GRAY_CONCRETE);
                p.at(1,1,5,POLISHED_ANDESITE_SLAB);
            }
            case HPGE -> {
                p.at(0,0,4,LIGHT_BLUE_CONCRETE);
                p.at(0,0,5,IRON_BLOCK);
                p.at(1,0,5,CHISELED_QUARTZ_BLOCK);
                p.cabinet(-2,5,GRAY_CONCRETE);
                p.cabinet(-2,6,MAGENTA_TERRACOTTA);
            }
        }
        return java.util.Collections.unmodifiableMap(p.cells);
    }

    private static final class Plan {
        final Map<BlockPos,Block> cells=new LinkedHashMap<>();
        void at(int x,int y,int z,Block block) { cells.put(new BlockPos(x,y,z),block); }
        void cabinet(int x,int z,Block band) {
            at(x,0,z,IRON_BLOCK); at(x,1,z,BLACK_CONCRETE); at(x,2,z,band);
        }
    }
}
