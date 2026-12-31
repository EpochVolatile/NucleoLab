package com.nucleolab.plant;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Core of a monumental 3x5x3 centrifugal primary coolant pump with spinning impeller & top flywheel. */
public final class CoolantPumpBlockEntity extends BlockEntity {
    private float rpm;
    private int colorRgb = 0x38a6ff;

    public CoolantPumpBlockEntity(BlockPos pos, BlockState state) {
        super(PlantContent.PUMP_ENTITY.get(), pos, state);
    }

    public float rpm() { return rpm; }
    public int colorRgb() { return colorRgb; }

    public void syncState(float nextRpm, int rgb) {
        if (Math.abs(nextRpm - rpm) < 8f && rgb == colorRgb) return;
        rpm = Math.clamp(nextRpm, 0f, 2400f);
        colorRgb = rgb;
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider lookup) {
        var tag = new CompoundTag();
        tag.putFloat("rpm", rpm);
        tag.putInt("rgb", colorRgb);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.saveAdditional(tag, lookup);
        tag.putFloat("rpm", rpm);
        tag.putInt("rgb", colorRgb);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.loadAdditional(tag, lookup);
        rpm = Math.clamp(com.nucleolab.server.SavedValues.finite(tag.getFloat("rpm"),0f), 0f, 2400f);
        if (tag.contains("rgb")) colorRgb = tag.getInt("rgb");
    }
}
