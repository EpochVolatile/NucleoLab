package com.nucleolab.plant;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Telemetry core of a monumental 3x9x3 PWR pressurizer cylinder animating its liquid/steam meniscus. */
public final class PressurizerBlockEntity extends BlockEntity {
    private float pressureMPa = 0.1f;
    private float levelFraction = 0.5f;
    private int towerHeight = 9;

    public PressurizerBlockEntity(BlockPos pos, BlockState state) {
        super(PlantContent.PRESSURIZER_ENTITY.get(), pos, state);
    }

    public float pressureMPa() { return pressureMPa; }
    public float levelFraction() { return levelFraction; }
    public int towerHeight() { return towerHeight; }

    public void syncState(float pressure, float levelFrac, int height) {
        if (Math.abs(pressure - pressureMPa) < 0.15f && Math.abs(levelFrac - levelFraction) < 0.02f
                && height == towerHeight) return;
        pressureMPa = Math.clamp(pressure, 0.1f, 30f);
        levelFraction = Math.clamp(levelFrac, 0.15f, 0.85f);
        towerHeight = Math.clamp(height, 3, 13);
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider lookup) {
        var tag = new CompoundTag();
        tag.putFloat("p", pressureMPa);
        tag.putFloat("lvl", levelFraction);
        tag.putInt("h", towerHeight);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.saveAdditional(tag, lookup);
        tag.putFloat("p", pressureMPa);
        tag.putFloat("lvl", levelFraction);
        tag.putInt("h", towerHeight);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.loadAdditional(tag, lookup);
        if (tag.contains("p")) pressureMPa = com.nucleolab.server.SavedValues.finite(tag.getFloat("p"),0f);
        if (tag.contains("lvl")) levelFraction = com.nucleolab.server.SavedValues.finite(tag.getFloat("lvl"),0f);
        if (tag.contains("h")) towerHeight = Math.clamp(tag.getInt("h"), 3, 13);
    }
}
