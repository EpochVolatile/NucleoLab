package com.nucleolab.sample;

import com.nucleolab.team.FacilityMenu;
import com.nucleolab.team.Access;

import com.nucleolab.guide.GuideProgress;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

import static com.nucleolab.sample.SampleContent.*;

public final class NuclideAnalyzerMenu extends FacilityMenu {
    private final NuclideAnalyzerBlockEntity analyzer;
    private final ContainerLevelAccess access;
    private final Player viewer;

    public NuclideAnalyzerMenu(int id, Inventory inventory, BlockPos pos) {
        super(MENU.get(), id);
        viewer = inventory.player;
        var level = inventory.player.level();
        access = ContainerLevelAccess.create(level, pos);
        watch(viewer,pos);
        analyzer = !level.isClientSide && level.getBlockEntity(pos) instanceof NuclideAnalyzerBlockEntity be ? be : null;
        var storage = analyzer == null ? new ItemStackHandler(1) : analyzer.samples();
        addSlot(new SlotItemHandler(storage, 0, 34, 37) {
            @Override public boolean mayPlace(ItemStack stack) {
                return stack.is(SAMPLE.get()) && stack.has(COMPONENT.get());
            }
        });
        for (int i = 0; i < 27; i++) addSlot(new Slot(inventory, i + 9, 36 + 18 * (i % 9), 126 + 18 * (i / 9)));
        for (int i = 0; i < 9; i++) addSlot(new Slot(inventory, i, 36 + 18 * i, 184));
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (button != 0 || !(player instanceof ServerPlayer server) || player.containerMenu != this
                || player.isSpectator() || analyzer == null || !writable(player)) return false;
        boolean success = analyzer.identify(server);
        if (success) broadcastChanges();
        return success;
    }

    @Override
    public void broadcastChanges() {
        if (analyzer != null && !analyzer.isRemoved() && viewer instanceof ServerPlayer current
                && Access.right(current,analyzer.getBlockPos())==com.nucleolab.team.AccessPolicy.Right.WRITE) {
            analyzer.refresh();
            if (viewer instanceof ServerPlayer player && player.containerMenu == this
                    && player.level().getGameTime() % 20 == 0 && stillValid(player)) {
                GuideProgress.observeSample(player, analyzer.samples().getStackInSlot(0).get(COMPONENT.get()));
            }
        }
        super.broadcastChanges();
    }

    @Override
    public boolean stillValid(Player player) {
        return player==viewer && Access.view(player,analyzer) && (analyzer == null || !analyzer.isRemoved()) && stillValid(access, player, ANALYZER.get());
    }

    private boolean writable(Player p) {
        if(!(p instanceof ServerPlayer user))return true;
        return p==viewer && !p.isSpectator() && stillValid(p) && Access.write(user,analyzer);
    }

    @Override public void clicked(int index,int button,net.minecraft.world.inventory.ClickType kind,Player p) {
        if(writable(p))super.clicked(index,button,kind,p);
        else sendAllDataToRemote();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if(!writable(player))return ItemStack.EMPTY;
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        var inSlot = slot.getItem();
        var before = inSlot.copy();
        boolean moved = index == 0 ? moveItemStackTo(inSlot, 1, slots.size(), true)
                : moveItemStackTo(inSlot, 0, 1, false);
        if (!moved) return ItemStack.EMPTY;
        if (inSlot.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, inSlot);
        return before;
    }
}
