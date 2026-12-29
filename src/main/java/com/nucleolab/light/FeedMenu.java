package com.nucleolab.light;

import com.nucleolab.team.FacilityMenu;
import com.nucleolab.team.Access;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public final class FeedMenu extends FacilityMenu {
    private final Feed origin;
    private final Player viewer;
    private boolean firstRead = true;
    private final SimpleContainerData data = new SimpleContainerData(19);

    public FeedMenu(int id, Inventory inv) { this(id, inv, null); }
    FeedMenu(int id, Inventory inv, Feed source) {
        super(Lighting.MENU.get(), id);
        viewer = inv.player;
        origin = source;
        sample();
        addDataSlots(data);
        watch(viewer,origin==null?null:origin.getBlockPos());
    }
    private void sample() {
        if (origin != null) for (int i=0;i<data.getCount();i++) data.set(i, origin.read(i));
    }
    public int v(int i) { return data.get(i); }
    public long meter() {
        long total = 0;
        for (int i=18; i>=15; i--) total = (total << 16) | (data.get(i) & 65535L);
        return total;
    }
    @Override public void broadcastChanges() {
        if (origin != null && stillValid(viewer)) {
            sample();
            if (viewer instanceof ServerPlayer user && !readOnly() && !waiting() && (firstRead || user.level().getGameTime() % 20 == 0)) {
                origin.reward(user);
                firstRead = false;
            }
        }
        super.broadcastChanges();
    }
    @Override public boolean clickMenuButton(Player p, int id) {
        if (origin == null || !stillValid(p) || !p.mayBuild() || p.isSpectator() || !Access.write(p,origin) || !origin.change(id)) return false;
        sample();
        return true;
    }
    @Override public boolean stillValid(Player p) {
        return p == viewer && (origin == null || Access.view(p,origin) && !origin.isRemoved() && origin.getLevel() == p.level()
                && p.level().isLoaded(origin.getBlockPos()) && p.level().getBlockEntity(origin.getBlockPos()) == origin
                && p.canInteractWithBlock(origin.getBlockPos(), 1.0));
    }
    @Override public ItemStack quickMoveStack(Player p, int slot) { return ItemStack.EMPTY; }
}
