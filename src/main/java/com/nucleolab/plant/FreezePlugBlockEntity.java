package com.nucleolab.plant;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** MSR bottom freeze plug animating icy-solid seal vs incandescent molten-salt passive drain into tank below. */
public final class FreezePlugBlockEntity extends BlockEntity {
    private boolean melted;
    private float drainFill;

    public FreezePlugBlockEntity(BlockPos pos, BlockState state) {
        super(PlantContent.FREEZE_PLUG_ENTITY.get(), pos, state);
    }

    public boolean melted() { return melted; }
    public float drainFill() { return drainFill; }

    public void syncState(boolean isMelted, float fill) {
        if (isMelted == melted && Math.abs(fill - drainFill) < 0.03f) return;
        melted = isMelted;
        drainFill = Math.clamp(fill, 0f, 1f);
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider lookup) {
        var tag = new CompoundTag();
        tag.putBoolean("melt", melted);
        tag.putFloat("fill", drainFill);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.saveAdditional(tag, lookup);
        tag.putBoolean("melt", melted);
        tag.putFloat("fill", drainFill);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.loadAdditional(tag, lookup);
        melted = tag.getBoolean("melt");
        drainFill = Math.clamp(com.nucleolab.server.SavedValues.finite(tag.getFloat("fill"),0f), 0f, 1f);
    }
}
