package com.nucleolab.plant;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Roof-mounted Control Rod Drive Mechanism syncing rod stroke for 3D animated vertical motion. */
public final class CrdmDriveBlockEntity extends BlockEntity {
    private float insertion = 1.0f;
    private boolean scrammed;

    public CrdmDriveBlockEntity(BlockPos pos, BlockState state) {
        super(PlantContent.CRDM_ENTITY.get(), pos, state);
    }

    public float insertion() { return insertion; }
    public boolean scrammed() { return scrammed; }

    public void syncState(float nextInsertion, boolean nextScrammed) {
        if (Math.abs(nextInsertion - insertion) < 0.005f && nextScrammed == scrammed) return;
        insertion = Math.clamp(nextInsertion, 0f, 1f);
        scrammed = nextScrammed;
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider lookup) {
        var tag = new CompoundTag();
        tag.putFloat("ins", insertion);
        tag.putBoolean("scram", scrammed);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.saveAdditional(tag, lookup);
        tag.putFloat("ins", insertion);
        tag.putBoolean("scram", scrammed);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.loadAdditional(tag, lookup);
        if (tag.contains("ins")) insertion = Math.clamp(com.nucleolab.server.SavedValues.finite(tag.getFloat("ins"),1f), 0f, 1f);
        scrammed = tag.getBoolean("scram");
    }
}
