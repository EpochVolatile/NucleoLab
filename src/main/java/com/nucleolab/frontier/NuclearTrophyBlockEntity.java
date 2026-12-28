package com.nucleolab.frontier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.frontier.FrontierContent.TROPHY_ENTITY;

/** Stores the selected 3D Hologram Monument (33 Unlockable Nuclear & Megascience Monument Holograms!). */
public final class NuclearTrophyBlockEntity extends BlockEntity {
    public static final int MODES = 33;
    private int hologramMode = 0;

    public NuclearTrophyBlockEntity(BlockPos pos, BlockState state) {
        super(TROPHY_ENTITY.get(), pos, state);
    }

    public int hologramMode() { return hologramMode; }

    public int cycleHologram() {
        hologramMode = (hologramMode + 1) % MODES;
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        setChanged();
        return hologramMode;
    }

    public void setHologramMode(int mode) {
        hologramMode = Math.floorMod(mode, MODES);
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        setChanged();
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.putInt("Holo", hologramMode);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        hologramMode = Math.floorMod(tag.getInt("Holo"), MODES);
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) {
        var tag = new CompoundTag();
        tag.putInt("Holo", hologramMode);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
