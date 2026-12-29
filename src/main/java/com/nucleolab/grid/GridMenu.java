package com.nucleolab.grid;

import com.nucleolab.team.FacilityMenu;
import com.nucleolab.team.Access;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;

/** Observations belong to the present viewer, not to the installation. */
public final class GridMenu extends FacilityMenu {
    private final Inverter origin;
    private final Player viewer;
    private final SimpleContainerData data=new SimpleContainerData(30);
    private boolean sawBackup, restored;
    public GridMenu(int id,Inventory inv) { this(id,inv,null); }
    GridMenu(int id, Inventory inv, Inverter board) {
        super(Grid.MENU.get(),id);
        origin=board;
        viewer=inv.player;
        sample();
        addDataSlots(data);
        watch(viewer,origin==null?null:origin.getBlockPos());
    }
    public int v(int index) { return data.get(index); }
    public int stored() { return (v(2)&65535) | (v(3)<<16); }
    public long total(int start) {
        long n=0;
        for (int i=start+3;i>=start;i--) n=(n<<16)|(v(i)&65535L);
        return n;
    }
    private void sample() {
        if (origin==null) return;
        for (int i=0;i<data.getCount();i++) data.set(i, origin.read(i));
    }
    @Override public void broadcastChanges() {
        if (origin!=null && stillValid(viewer)) {
            sample();
            if (viewer instanceof ServerPlayer user && !user.isSpectator() && !readOnly() && !waiting()) {
                if (!sawBackup && v(17)>0 && v(13)>0 && v(18)==0) {
                    Grid.award(user,"island");
                    sawBackup=true;
                }
                if (sawBackup && !restored && v(16)>0 && v(6)==0 && v(9)==0) {
                    Grid.award(user,"return");
                    restored=true;
                }
            }
        }
        super.broadcastChanges();
    }
    @Override public boolean clickMenuButton(Player p, int id) {
        if (origin==null || !stillValid(p) || !p.mayBuild() || p.isSpectator() || !Access.write(p,origin) || !origin.change(id)) return false;
        sample();
        return true;
    }
    @Override public boolean stillValid(Player p) {
        return p==viewer && (origin==null || Access.view(p,origin) && !origin.isRemoved() && origin.getLevel()==p.level()
                && p.level().isLoaded(origin.getBlockPos()) && p.level().getBlockEntity(origin.getBlockPos())==origin
                && p.canInteractWithBlock(origin.getBlockPos(),1.0));
    }
    @Override public ItemStack quickMoveStack(Player p,int slot) { return ItemStack.EMPTY; }
}
