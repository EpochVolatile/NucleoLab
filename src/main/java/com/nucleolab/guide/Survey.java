package com.nucleolab.guide;

import com.nucleolab.hv.LineSection;
import com.nucleolab.machine.*;
import com.nucleolab.oncology.*;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.*;

/** Relative to the front edge, at the lowest surveyed elevation. Clearance is
 * checked separately so empty sky never pads the player's completion percentage. */
public final class Survey {
    public enum Mark { UNSEEN, OUTSIDE, MATCH, MISSING, WRONG }
    public record Cell(BlockPos pos,BlockState state,Item item,int quantity){
        public boolean clear(){return state.isAir();}
        public boolean socket(){
            return quantity>0&&(state.getBlock() instanceof FlashSuite||state.getBlock() instanceof com.nucleolab.hv.LineBlock
                    ||state.getBlock() instanceof FloorInstrumentBlock&&state.getValue(FloorInstrumentBlock.MODE).front!=null);
        }
    }
    public final Direction bearing;
    public final int width,height,depth,total,solidHeight;
    public final List<Cell> cells;
    private final Map<BlockPos,Integer> indices;
    public Survey(Map<BlockPos,BlockState> drawing,Direction d){
        bearing=d;
        var along=d.getAxis();
        int sign=d.getAxisDirection().getStep();
        var across=d.getClockWise().getAxis();
        var x=new IntSummaryStatistics();
        var y=new IntSummaryStatistics();
        var z=new IntSummaryStatistics();
        for(var p:drawing.keySet()){
            x.accept(p.get(across));y.accept(p.getY());z.accept(p.get(along)*sign);
        }
        width=x.getMax()-x.getMin()+1;
        height=y.getMax()-y.getMin()+1;
        depth=z.getMax()-z.getMin()+1;
        var base=BlockPos.ZERO.above(y.getMin()).relative(d,z.getMin());
        var sorted=new ArrayList<Cell>(drawing.size());
        for(var entry:drawing.entrySet()){
            var s=entry.getValue();
            Item item=material(s);
            int n=item==Items.AIR?0:s.hasProperty(SLAB_TYPE)&&s.getValue(SLAB_TYPE)
                    ==net.minecraft.world.level.block.state.properties.SlabType.DOUBLE?2:1;
            sorted.add(new Cell(entry.getKey().subtract(base),s,item,n));
        }
        sorted.sort(Comparator.comparingInt(c->c.pos.getY()));
        indices=HashMap.newHashMap(sorted.size());
        int solids=0,highest=0;
        for(int i=0;i<sorted.size();i++){
            Cell cell=sorted.get(i);
            indices.put(cell.pos,i);
            if(!cell.clear()){solids++;highest=Math.max(highest,cell.pos.getY()+1);}
        }
        total=solids;solidHeight=highest;
        cells=List.copyOf(sorted);
    }
    public int index(BlockPos relative){return indices.getOrDefault(relative,-1);}
    public Cell at(BlockPos relative){int i=index(relative);return i<0?null:cells.get(i);}
    public static Item material(BlockState s){
        if(s.is(Blocks.WATER))return Items.WATER_BUCKET;
        if(s.is(Blocks.LAVA))return Items.LAVA_BUCKET;
        if(s.getBlock() instanceof LineSection || s.getBlock() instanceof StationTop
                || s.getBlock() instanceof FlashSuite && s.getValue(FlashSuite.PART)!=1)return Items.AIR;
        return s.getBlock().asItem();
    }
    public static boolean matches(BlockState s,BlockState actual){
        if(s==actual)return true;
        if(s.isAir())return actual.isAir();
        if(!actual.is(s.getBlock()))return false;
        if(s.is(Blocks.WATER)||s.is(Blocks.LAVA))return actual.getFluidState().isSource();
        if(s.getBlock() instanceof FloorInstrumentBlock&&s.getValue(FloorInstrumentBlock.MODE)!=actual.getValue(FloorInstrumentBlock.MODE))return false;
        if(s.getBlock() instanceof InstrumentSection || s.getBlock() instanceof ArcSection || s.getBlock() instanceof LineSection ||
                s.getBlock() instanceof FlashSuite)return false;
        if(s.hasProperty(HORIZONTAL_FACING)&&s.getValue(HORIZONTAL_FACING)!=actual.getValue(HORIZONTAL_FACING))return false;
        if(s.hasProperty(AXIS)&&s.getValue(AXIS)!=actual.getValue(AXIS))return false;
        if(s.hasProperty(SLAB_TYPE)&&s.getValue(SLAB_TYPE)!=actual.getValue(SLAB_TYPE))return false;
        return !s.hasProperty(HALF)||s.getValue(HALF)==actual.getValue(HALF);
    }
    /** The same narrow rule for the preview and the paid placement. Do not
     * infer permission from canBeReplaced (which includes player-built blocks). */
    public static boolean meadow(BlockState s){
        if(s.hasBlockEntity() || !s.getFluidState().isEmpty())return false;
        return s.is(Blocks.SHORT_GRASS)||s.is(Blocks.FERN)||s.is(Blocks.VINE)
                ||s.is(Blocks.SNOW)&&s.getValue(SnowLayerBlock.LAYERS)==1
                ||s.is(Blocks.DANDELION)||s.is(Blocks.POPPY)||s.is(Blocks.BLUE_ORCHID)
                ||s.is(Blocks.ALLIUM)||s.is(Blocks.AZURE_BLUET)||s.is(Blocks.CORNFLOWER)
                ||s.is(Blocks.RED_TULIP)||s.is(Blocks.WHITE_TULIP)||s.is(Blocks.PINK_TULIP)
                ||s.is(Blocks.ORANGE_TULIP)||s.is(Blocks.OXEYE_DAISY)||s.is(Blocks.LILY_OF_THE_VALLEY);
    }
    public static boolean placeable(BlockState target,BlockState actual){
        if(actual.isAir())return true;
        if(target.isAir())return false;
        if(target.getBlock() instanceof LiquidBlock)
            return actual.is(target.getBlock())&&!actual.getFluidState().isSource();
        return meadow(actual);
    }
    public static Mark assess(BlockState target,BlockState actual){
        if(matches(target,actual))return Mark.MATCH;
        return placeable(target,actual)?Mark.MISSING:Mark.WRONG;
    }

    /** Bookkeeping is differential. No second whole-hall scan for the inventory panel. */
    public final class Progress {
        private final Mark[] marks=new Mark[cells.size()];
        private final int[] layers=new int[height],filled=new int[height];
        private final class Stock {
            final Map<Item,Integer> pending=new LinkedHashMap<>();
            final Map<BlockState,Integer> shaped=new IdentityHashMap<>();
            void adjust(Cell cell,int delta){
                if(cell.quantity==0)return;
                pending.merge(cell.item,cell.quantity*delta,Integer::sum);
                if(cell.state.getBlock() instanceof ArcSection)shaped.merge(cell.state,delta,Integer::sum);
            }
        }
        private final List<Stock> stock=new ArrayList<>();
        private int correct,wrong,outside,unknown;
        public Progress(){
            unknown=marks.length;
            Arrays.fill(marks,Mark.UNSEEN);
            for(int y=-1;y<height;y++)stock.add(new Stock());
            for(Cell c:cells)if(!c.clear()){
                layers[c.pos.getY()]++;
                stock.getFirst().adjust(c,1);
                stock.get(c.pos.getY()+1).adjust(c,1);
            }
        }
        public int onLayer(int y){return layers[y];}
        public int done(int y){return filled[y];}
        public int correct(){return correct;}
        public int wrong(){return wrong;}
        public int outside(){return outside;}
        public int unknown(){return unknown;}
        public boolean complete(){return correct==total&&wrong+outside+unknown==0;}
        public Map<Item,Integer> pending(){return pending(-1);}
        public Map<Item,Integer> pending(int layer){return Collections.unmodifiableMap(stock.get(layer+1).pending);}
        public int shaped(int layer,BlockState profile){return stock.get(layer+1).shaped.getOrDefault(profile,0);}
        public Mark mark(int i){return marks[i];}
        public boolean update(int i,Mark value){
            var old=marks[i];
            if(old==value)return false;
            var c=cells.get(i);
            wrong+=delta(old,value,Mark.WRONG);
            outside+=delta(old,value,Mark.OUTSIDE);
            unknown+=delta(old,value,Mark.UNSEEN);
            int change=delta(old,value,Mark.MATCH);
            if(change!=0&&!c.clear()){
                correct+=change;
                filled[c.pos.getY()]+=change;
                stock.getFirst().adjust(c,-change);
                stock.get(c.pos.getY()+1).adjust(c,-change);
            }
            marks[i]=value;
            return true;
        }
        private static int delta(Mark was,Mark now,Mark want){return (now==want?1:0)-(was==want?1:0);}
    }
}
