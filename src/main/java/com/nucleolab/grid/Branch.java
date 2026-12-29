package com.nucleolab.grid;

import com.nucleolab.physics.climate.Dispatch;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.grid.GridBlock.MODE;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT;

/** Tap above a sink, or a resistive teaching load below a tap. No stored energy. */
public final class Branch extends BlockEntity {
    private long meter, last=-1;
    private int previous=1;
    private int delivered;
    Branch(BlockPos p, BlockState s) { super(Grid.BRANCH.get(),p,s); }
    public long meter() { return meter; }
    public int setting() { return getBlockState().getValue(MODE); }
    public boolean loadBank() { return getBlockState().is(Grid.BANK.get()); }

    void use(ServerPlayer user) {
        int step=setting();
        if (user.mayBuild()) {
            if (loadBank()) {
                if (!user.isShiftKeyDown()) step=(step+1)%5;
            } else if (user.isShiftKeyDown()) {
                if (step<3) { previous=step; step=3; }
                else if (step==3) step=previous;
            } else if (step<3) step=(step+1)%3;
            if (step!=setting()) setMode(step);
        }
        var label=loadBank() ? Grid.say("test",Dispatch.testRate(step)) : Grid.say("lane."+step);
        user.displayClientMessage(Grid.say("branch",label,delivered,meter),true);
    }
    private void setMode(int step) {
        last=-1;
        delivered=0;
        level.setBlock(worldPosition,getBlockState().setValue(MODE,step).setValue(LIT,false),Block.UPDATE_ALL);
        setChanged();
    }
    int priority(ServerLevel world) {
        int step=setting();
        if (step==3) return step;
        boolean lock=false;
        for (var side:Direction.values()) {
            var near=worldPosition.relative(side);
            if (world.isLoaded(near) && world.getBlockState(near).getSignal(world,near,side)>0) {
                lock=true;
                break;
            }
        }
        if (lock && step!=4) { previous=step; setMode(4); }
        if (!lock && step==4) setMode(previous);
        return setting();
    }

    void record(ServerLevel level, int amount) {
        if (amount<=0 || isRemoved()) return;
        meter+=amount;
        last=level.getGameTime();
        delivered=amount;
        var state=getBlockState();
        if (!state.getValue(LIT)) level.setBlock(worldPosition,state.setValue(LIT,true),Block.UPDATE_ALL);
        level.scheduleTick(worldPosition,state.getBlock(),Dispatch.PERIOD+1);
        setChanged();
    }
    @Override public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel world && getBlockState().getValue(LIT))
            world.scheduleTick(worldPosition,getBlockState().getBlock(),1);
    }
    void expire(ServerLevel level) {
        var state=getBlockState();
        long age=level.getGameTime()-last;
        if (last>=0 && age>=0 && age<=Dispatch.PERIOD)
            level.scheduleTick(worldPosition,state.getBlock(),Dispatch.PERIOD+1-(int)age);
        else {
            delivered=0;
            if (state.getValue(LIT)) level.setBlock(worldPosition,state.setValue(LIT,false),Block.UPDATE_ALL);
        }
    }
    @Override protected void saveAdditional(CompoundTag t, HolderLookup.Provider lookup) {
        super.saveAdditional(t,lookup);
        t.putLong("meter",meter);
        t.putInt("previous",previous);
    }
    @Override protected void loadAdditional(CompoundTag t, HolderLookup.Provider lookup) {
        super.loadAdditional(t,lookup);
        meter=Math.max(0,t.getLong("meter"));
        previous=Math.clamp(t.getInt("previous"),0,2);
    }
}
