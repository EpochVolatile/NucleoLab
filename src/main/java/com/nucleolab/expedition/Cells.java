package com.nucleolab.expedition;

import com.nucleolab.grid.Grid;
import com.nucleolab.grid.Pack;
import com.nucleolab.isotope.Isotopes;
import com.nucleolab.isotope.SourceLot;
import com.nucleolab.physics.expedition.FieldPower;
import com.nucleolab.physics.radiation.*;
import java.util.Optional;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

/** Exactly one module and one physical drawer, shared between rover and station implementations. */
final class Cells {
    private ItemStack module=ItemStack.EMPTY, drawer=ItemStack.EMPTY;
    private double fraction;
    private long stamp=-1;

    boolean hasDrawer() { return !drawer.isEmpty(); }
    boolean hasModule() { return !module.isEmpty(); }
    boolean empty() { return !hasModule() && !hasDrawer(); }
    int charge() { return Pack.charge(drawer); }
    SourceLot lot() { return SourceLot.read(module); }
    int type() { var lot=lot(); return lot==null ? 0 : lot.isotope().ordinal()+1; }
    double output(long now) {
        var lot=lot();
        return lot==null ? 0 : lot.isotope().fe(lot.remaining(now));
    }
    Optional<PointRadiationSource> emission(long now, Vec3d at) {
        var lot=lot();
        if (lot==null) return Optional.empty();
        var spectrum=lot.isotope().external(lot.remaining(now));
        return spectrum.total()>0 ? Optional.of(new PointRadiationSource(at,spectrum)) : Optional.empty();
    }
    static boolean fits(ItemStack stack) { return stack.is(Grid.PACK.get()) || Isotopes.module(stack); }
    boolean insert(ItemStack stack,long now) {
        if (stack.is(Grid.PACK.get()) && !hasDrawer()) drawer=stack.split(1);
        else if (Isotopes.module(stack) && !hasModule()) module=stack.split(1);
        else return false;
        stamp=now;
        return true;
    }
    ItemStack eject(boolean cell) {
        if (cell) {
            var s=module;
            module=ItemStack.EMPTY;
            return s;
        }
        var s=drawer;
        drawer=ItemStack.EMPTY;
        fraction=0;
        return s;
    }
    long elapsed(long now) { return stamp<0 ? 0 : Math.max(0,now-stamp); }
    long advance(long now, boolean recorder) {
        long ticks=elapsed(now);
        long start=stamp;
        stamp=now;
        if (ticks==0) return 0;
        var lot=lot();
        if (lot!=null && start<lot.epoch()) {
            long future=lot.epoch();
            long first=settle(start,Math.min(ticks,future-start),null,recorder);
            return first + (future<now ? settle(future,now-future,lot,recorder) : 0);
        }
        return settle(start,ticks,lot,recorder);
    }
    private long settle(long start,long ticks,SourceLot lot,boolean recorder) {
        var flow=FieldPower.advance(lot==null?null:lot.isotope(),lot==null?0:lot.remaining(start),
                charge()+fraction,hasDrawer(),recorder,ticks);
        if (hasDrawer()) {
            int n=flow.whole();
            if (n!=charge()) Pack.set(drawer,n);
            fraction=Math.max(0,flow.stored()-n);
        }
        return flow.active();
    }
    /** Read-only settled charge estimate at {@code now} without mutating drawer, stamp, or recorder state. */
    int previewCharge(long now, boolean recorder) {
        if (!hasDrawer()) return 0;
        long ticks=elapsed(now);
        if (ticks==0) return charge();
        long start=stamp;
        var lot=lot();
        double stored=charge()+fraction;
        if (lot!=null && start<lot.epoch()) {
            long first=Math.min(ticks,lot.epoch()-start);
            stored=FieldPower.advance(null,0,stored,true,recorder,first).stored();
            if (lot.epoch()<now) {
                return FieldPower.advance(lot.isotope(),lot.remaining(lot.epoch()),stored,true,recorder,now-lot.epoch()).whole();
            }
            return (int) Math.floor(Math.max(0,stored));
        }
        return FieldPower.advance(lot==null?null:lot.isotope(),lot==null?0:lot.remaining(start),
                stored,true,recorder,ticks).whole();
    }
    int lifetime(long now) {
        var l=lot();
        return FieldPower.lifetime(l==null?null:l.isotope(),l==null?0:l.remaining(now),charge()+fraction,hasDrawer());
    }
    int intake(){return hasDrawer()?FieldPower.CAPACITY-charge()-(fraction>0?1:0):0;}
    void topUp(int n){
        if(n<0||n>intake())throw new IllegalArgumentException("Drawer overflow");
        if(n>0)Pack.set(drawer,charge()+n);
    }
    void pay(int amount) {
        if (amount<0 || amount>charge()) throw new IllegalStateException("unfunded draw");
        if (amount>0) Pack.set(drawer,charge()-amount);
    }
    void save(CompoundTag t, HolderLookup.Provider registry) {
        if (hasDrawer()) t.put("drawer",drawer.save(registry));
        if (hasModule()) t.put("module",module.save(registry));
        t.putDouble("portion",fraction);
        t.putLong("lastPowerTick",stamp);
    }
    void load(CompoundTag t, HolderLookup.Provider registry) {
        var d=ItemStack.parseOptional(registry,t.getCompound("drawer"));
        var m=ItemStack.parseOptional(registry,t.getCompound("module"));
        drawer=d.is(Grid.PACK.get()) ? d : ItemStack.EMPTY;
        module=Isotopes.module(m) ? m : ItemStack.EMPTY;
        double part=t.getDouble("portion");
        fraction=hasDrawer() && charge()<FieldPower.CAPACITY && part>=0 && part<1 ? part : 0;
        stamp=t.contains("lastPowerTick") ? Math.max(-1,t.getLong("lastPowerTick")) : -1;
    }
}
