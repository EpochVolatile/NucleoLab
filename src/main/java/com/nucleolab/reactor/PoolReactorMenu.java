package com.nucleolab.reactor;

import net.minecraft.core.BlockPos;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.physics.reactor.XenonPoisonModel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;

public final class PoolReactorMenu extends AbstractContainerMenu {
    private final ContainerLevelAccess access;
    private final BlockPos pos;
    private final PoolReactorControllerBlockEntity reactor;
    private final Player viewer;

    public PoolReactorMenu(int id, Inventory inventory, BlockPos pos) {
        super(ReactorContent.MENU.get(), id);
        this.pos = pos.immutable();
        this.viewer = inventory.player;
        var level = inventory.player.level();
        access = ContainerLevelAccess.create(level, pos);
        this.reactor = level.getBlockEntity(pos) instanceof PoolReactorControllerBlockEntity controller ? controller : null;
    }

    public BlockPos pos() { return pos; }
    public PoolReactorControllerBlockEntity reactor() { return reactor; }

    @Override public boolean stillValid(Player player) {
        return reactor != null && !reactor.isRemoved() && player.level() == reactor.getLevel()
                && stillValid(access, player, ReactorContent.CONTROLLER.get());
    }

    @Override public void broadcastChanges() {
        if (viewer instanceof ServerPlayer player && viewer.containerMenu == this && stillValid(viewer)
                && reactor.assembled() && reactor.xenonEnabled()
                && reactor.xenon().phase() == XenonPoisonModel.Phase.PAST_PEAK) {
            GuideProgress.observePeak(player);
        }
        super.broadcastChanges();
    }

    @Override public ItemStack quickMoveStack(Player player, int index) { return ItemStack.EMPTY; }
}
