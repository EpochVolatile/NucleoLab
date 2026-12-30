package com.nucleolab.engineering;

import com.nucleolab.NucleoLab;
import com.nucleolab.grid.*;
import com.nucleolab.guide.Survey.Cell;
import com.nucleolab.hv.*;
import com.nucleolab.machine.*;
import com.nucleolab.oncology.FlashSuite;
import com.nucleolab.team.Access;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.server.level.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.EventHooks;

/** An assembly may have dozens of non-item sections. Pay once, include all
 * sections in the same normal NeoForge placement event, undo a veto as a unit. */
final class Installation {
    private Installation() {}

    static BlockPos parent(Cell c) {
        var s=c.state();
        var p=c.pos();
        if(s.getBlock() instanceof LineSection)return LineSection.root(s,p);
        if(s.getBlock() instanceof InstrumentSection)return InstrumentSection.root(s,p);
        if(s.is(NucleoLab.STATION_TOP.get()))return p.below();
        if(s.getBlock() instanceof FlashSuite)return p.subtract(FlashSuite.offset(s.getValue(FlashSuite.PART),s.getValue(FlashSuite.FACE)));
        return p;
    }

    static boolean vacant(Cell cell,net.minecraft.world.level.block.state.BlockState actual) {
        if(actual.isAir())return true;
        // Buckets may replace flow of the same liquid, never a source, a
        // waterlogged player block, a plant, or a different fluid.
        return cell.state().getBlock() instanceof net.minecraft.world.level.block.LiquidBlock
                && actual.is(cell.state().getBlock()) && !actual.getFluidState().isSource();
    }

    // Signed only for the exact snapshots being posted. Nested unrelated block events
    // must go through ordinary player placement, even on the same server thread.
    private record Approval(ServerPlayer supervisor,Set<BlockSnapshot> changes) {}
    private static final ThreadLocal<Approval> CURRENT=new ThreadLocal<>();
    static boolean signed(ServerPlayer p,BlockSnapshot change){
        var a=CURRENT.get();
        return a!=null && p==a.supervisor && a.changes.contains(change);
    }
    private static boolean veto(ServerPlayer p,List<BlockSnapshot> changes){
        Set<BlockSnapshot> permitted=Collections.newSetFromMap(new IdentityHashMap<>());
        permitted.addAll(changes);
        CURRENT.set(new Approval(p,permitted));
        try{
            return changes.size()==1?EventHooks.onBlockPlace(p,changes.getFirst(),Direction.UP)
                    :EventHooks.onMultiBlockPlace(p,changes,Direction.UP);
        }finally{CURRENT.remove();}
    }

    static boolean assemble(Works machine,ServerPlayer p,BlockPos origin,List<Cell> cells,
                            UUID worker,String drawing,Stores.Bill bill) {
        ServerLevel l=p.serverLevel();
        if(l.captureBlockSnapshots || !l.capturedBlockSnapshots.isEmpty() || l.restoringBlockSnapshots
                || CURRENT.get()!=null || machine.isRemoved() || machine.getLevel()!=l || cells.isEmpty())return false;
        List<BlockSnapshot> changes=new ArrayList<>(cells.size());
        var job=machine.project();
        boolean approved=false;
        try{
            l.captureBlockSnapshots=true;
            try{
                for(Cell c:cells){
                    var pos=origin.offset(c.pos());
                    if(!l.isLoaded(pos)||!vacant(c,l.getBlockState(pos)) ||
                            !l.setBlock(pos,c.state(),Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE))return false;
                }
            }finally{
                l.captureBlockSnapshots=false;
                changes.addAll(l.capturedBlockSnapshots);
                l.capturedBlockSnapshots.clear();
            }
            if(changes.size()!=cells.size() || veto(p,changes) || machine.isRemoved())return false;
            for(Cell c:cells)if(l.getBlockState(origin.offset(c.pos()))!=c.state())return false;
            if(machine.project()!=job||!Access.write(p,machine)||!bill.debit(p))return false;
            approved=true;
        }finally{
            if(!approved){
                l.restoringBlockSnapshots=true;
                try{
                    for(var snap:changes.reversed())snap.restore(snap.getFlags()|Block.UPDATE_CLIENTS);
                }finally{l.restoringBlockSnapshots=false;}
            }
        }
        for(var snap:changes){
            var pos=snap.getPos();
            var state=l.getBlockState(pos);
            state.onPlace(l,pos,snap.getState(),false);
            l.markAndNotifyBlock(pos,l.getChunkAt(pos),snap.getState(),state,snap.getFlags(),512);
        }
        for(var c:cells){
            if(c.quantity()==0)continue;
            var pos=origin.offset(c.pos());
            var state=c.state();
            var be=l.getBlockEntity(pos);
            Precision.remember(l,pos,state.getBlock());
            if(be instanceof LineEntity line)line.commission();
            if(state.getBlock() instanceof AnchorBlock || state.getBlock() instanceof FloorInstrumentBlock
                    && state.getValue(FloorInstrumentBlock.MODE)==FloorInstrumentBlock.Mode.COMPACT)
                state.getBlock().setPlacedBy(l,pos,state,p,new ItemStack(c.item()));
            if(Access.equipment(be)){
                Access.placed(be,p);
                if(Precision.tier(state.getBlock())>0){
                    var tag=be.getPersistentData();
                    if(worker!=null)tag.putUUID("nucleolab:calibrated_by",worker);
                    tag.putString("nucleolab:drawing",drawing);
                    if(!p.isCreative()&&(state.is(com.nucleolab.field.Field.NANO.get())||state.is(com.nucleolab.field.Field.CDI.get())
                            ||be instanceof com.nucleolab.xfel.BeamLine||be instanceof com.nucleolab.orbital.Helm))
                        tag.putBoolean("nucleolab:requires_utility",true);
                    tag.putLong("nucleolab:calibrated_tick",l.getGameTime());
                    be.setChanged();
                }
            }
        }
        return true;
    }
}
