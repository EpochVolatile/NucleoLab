package com.nucleolab.plant;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Condenser rain-hall basin at the center of a 15x21x15 hyperbolic cooling tower. */
public final class CondenserBasinBlockEntity extends BlockEntity {
    private CoolingTowerStructure.TowerStatus status = new CoolingTowerStructure.TowerStatus(false, 0, 0, 5.5f);
    private boolean fitted;
    public boolean fitted(){return fitted;}
    private float plumeIntensity;
    private int visualHeight = CoolingTowerStructure.DEFAULT_HEIGHT;
    private float visualCrownRadius = 5.6f;

    public CondenserBasinBlockEntity(BlockPos pos, BlockState state) {
        super(PlantContent.CONDENSER_ENTITY.get(), pos, state);
    }

    public float plumeIntensity() { return plumeIntensity; }
    public int visualHeight() { return visualHeight; }
    public float visualCrownRadius() { return visualCrownRadius; }

    public CoolingTowerStructure.TowerStatus inspect() {
        if (level instanceof ServerLevel server) {
            status = CoolingTowerStructure.inspect(server, worldPosition);
        }
        return status;
    }

    void syncPlume(float nextPlume) {
        inspect();
        float clamped = status.valid() ? Math.clamp(nextPlume, 0f, 1f) : 0f;
        if (fitted==status.valid() && (clamped>0 || plumeIntensity==0) && Math.abs(clamped - plumeIntensity) < 0.03f && status.height() == visualHeight) return;
        fitted=status.valid();
        plumeIntensity = clamped;
        visualHeight = status.valid() ? status.height() : CoolingTowerStructure.DEFAULT_HEIGHT;
        visualCrownRadius = status.crownRadius();
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider lookup) {
        var tag = new CompoundTag();
        tag.putBoolean("Assist", fitted);
        tag.putFloat("plume", plumeIntensity);
        tag.putInt("h", visualHeight);
        tag.putFloat("cr", visualCrownRadius);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.saveAdditional(tag, lookup);
        tag.putFloat("plume", plumeIntensity);
        tag.putInt("h", visualHeight);
        tag.putFloat("cr", visualCrownRadius);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.loadAdditional(tag, lookup);
        plumeIntensity = Math.clamp(com.nucleolab.server.SavedValues.finite(tag.getFloat("plume"),0f), 0f, 1f);
        fitted=tag.getBoolean("Assist");
        if (tag.contains("h")) visualHeight = Math.clamp(tag.getInt("h"), 1, 30);
        if (tag.contains("cr")) visualCrownRadius = com.nucleolab.server.SavedValues.finite(tag.getFloat("cr"),0f);
    }
}
