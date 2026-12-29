package com.nucleolab.light;

import com.nucleolab.physics.climate.LightCycle;
import com.nucleolab.physics.climate.LightCycle.Fixture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT;

/** Every lit interval is prepaid. Breaking a wire, loss of a chunk, or a
 * second input on the same ring cannot leave an immortal light. */
public final class LightPoint extends BlockEntity {
    public final Fixture fixture;
    private long paidThrough;
    private boolean off;
    // Re-establish provenance at the next prepayment after a cold start.
    private long verifiedFrom=Long.MAX_VALUE,verifiedThrough;
    public boolean street(){return getBlockState().getBlock() instanceof LightBlock b && b.street;}
    public boolean certified(long now){
        return !off&&!isRemoved()&&now>=verifiedFrom&&now<verifiedThrough&&paidThrough>now&&getBlockState().getValue(LIT);
    }

    LightPoint(BlockPos p, BlockState state) {
        super(Lighting.LOAD.get(), p, state);
        fixture = ((LightBlock)state.getBlock()).fixture;
    }
    public boolean requested() {
        if(off||isRemoved())return false;
        if(!street())return true;
        if(!(level instanceof ServerLevel l))return false;
        var book=com.nucleolab.town.TownBook.get(l);
        var center=book.center(l,worldPosition);
        return center!=null&&book.reading(l,center).active()!=com.nucleolab.physics.climate.TownEvolution.Grade.VILLAGE
                &&com.nucleolab.team.Access.mayConnect(this,center);
    }
    public long remaining(long now) { return Math.max(0, paidThrough - now); }
    boolean due(long now) { return requested() && LightCycle.due(now, paidThrough); }

    int power(ServerLevel world, int budget, boolean clean) {
        long now = world.getGameTime();
        if (!clean && street() || !due(now) || budget < fixture.pulse() || world.getBlockEntity(worldPosition) != this) return 0;
        // A prepayment starts after the current service, even when its origin differs.
        long start=Math.max(now,paidThrough);
        paidThrough = LightCycle.renew(now, paidThrough);
        if(clean){
            if(verifiedThrough<start||verifiedFrom==Long.MAX_VALUE)verifiedFrom=start;
            verifiedThrough=paidThrough;
        }
        setChanged();
        expire(world);
        return fixture.pulse();
    }

    @Override public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel server && (getBlockState().getValue(LIT) || paidThrough > 0)
                && !isRemoved() && server.getBlockEntity(worldPosition) == this) expire(server);
    }
    void expire(ServerLevel world) {
        long left = remaining(world.getGameTime());
        boolean lit = requested() && left > 0;
        var state = getBlockState();
        if (lit != state.getValue(LIT)) world.setBlock(worldPosition, state.setValue(LIT, lit), Block.UPDATE_ALL);
        if (lit) world.scheduleTick(worldPosition, state.getBlock(), Math.clamp(left, 1, LightCycle.SERVICE + LightCycle.CHECK));
    }
    void tap(ServerPlayer user) {
        if (!user.mayBuild() || user.isSpectator()) return;
        // Opening the local switch preserves already paid time but does not pause its clock.
        off = !off;
        setChanged();
        expire(user.serverLevel());
        user.displayClientMessage(Lighting.say(off ? "lamp.off" : "lamp.on", fixture.rate, fixture.light), true);
    }
    @Override protected void loadAdditional(CompoundTag t, HolderLookup.Provider lookup) {
        super.loadAdditional(t, lookup);
        off = t.getBoolean("off");
        verifiedFrom=Long.MAX_VALUE;verifiedThrough=0;
        paidThrough = Math.max(0L, t.getLong("paidThrough"));
    }
    @Override protected void saveAdditional(CompoundTag t, HolderLookup.Provider lookup) {
        super.saveAdditional(t, lookup);
        t.putBoolean("off", off);
        t.putLong("paidThrough", paidThrough);
    }
}
