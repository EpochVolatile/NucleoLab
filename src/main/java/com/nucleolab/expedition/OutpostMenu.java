package com.nucleolab.expedition;

import com.nucleolab.team.FacilityMenu;
import com.nucleolab.team.Access;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;

public final class OutpostMenu extends FacilityMenu {
    private final Player viewer;
    private final Outpost unit;
    private boolean recognized;
    private final SimpleContainerData data=new SimpleContainerData(44);

    public OutpostMenu(int id,Inventory inv) { this(id,inv,null); }
    OutpostMenu(int id,Inventory inv,Outpost origin) {
        super(Expedition.MENU.get(),id);
        viewer=inv.player;
        unit=origin;
        if (origin!=null) origin.sample(this);
        addDataSlots(data);
        watch(viewer,unit==null?null:unit.getBlockPos());
    }
    void put(int i,int v) { data.set(i,v); }
    public int v(int i) { return data.get(i); }
    void pair(int i,int value) {
        put(i,value & 65535);
        put(i+1,value >>> 16);
    }
    public int pair(int i) { return (v(i)&65535) | (v(i+1)<<16); }
    void wide(int i,long value) {
        for (int k=0;k<4;k++) put(i+k,(int)(value>>>(k*16))&65535);
    }
    public long wide(int i) {
        long n=0;
        for (int k=3;k>=0;k--) n=(n<<16)|(v(i+k)&65535L);
        return n;
    }
    @Override public boolean stillValid(Player p) {
        return p==viewer && (unit==null || Access.view(p,unit) && unit.getLevel()==p.level() && !unit.isRemoved()
                && p.level().isLoaded(unit.getBlockPos()) && p.level().getBlockEntity(unit.getBlockPos())==unit
                && p.canInteractWithBlock(unit.getBlockPos(),1.0));
    }
    @Override public boolean clickMenuButton(Player p,int id) {
        if (unit==null || !(p instanceof ServerPlayer user) || p.isSpectator() || !p.mayBuild() || !stillValid(p)
                || !user.serverLevel().mayInteract(user,unit.getBlockPos()) || !Access.write(user,unit) || !unit.change(user,id)) return false;
        unit.sample(this);
        return true;
    }
    void recognizeShift() {
        if (!recognized && !readOnly() && unit!=null && viewer.containerMenu==this && viewer instanceof ServerPlayer user
                && !user.isSpectator() && stillValid(viewer) && unit.active()
                && unit.uninterrupted()>=com.nucleolab.physics.expedition.FieldPower.RUN) {
            Expedition.award(user,"continuity");
            recognized=true;
        }
    }
    @Override public void broadcastChanges() {
        if (unit!=null && viewer.tickCount%5==0 && stillValid(viewer)) {
            unit.sample(this);
            recognizeShift();
        }
        super.broadcastChanges();
    }
    @Override public ItemStack quickMoveStack(Player p,int i) { return ItemStack.EMPTY; }
}
