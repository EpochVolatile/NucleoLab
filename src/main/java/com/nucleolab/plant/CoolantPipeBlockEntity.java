package com.nucleolab.plant;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Transparent industrial coolant pipe displaying animated color-coded coolant pulses. */
public final class CoolantPipeBlockEntity extends BlockEntity {
    private int colorRgb = 0x38a6ff;
    private float flowSpeed;
    private int flowDir = Direction.NORTH.ordinal();

    public CoolantPipeBlockEntity(BlockPos pos, BlockState state) {
        super(PlantContent.PIPE_ENTITY.get(), pos, state);
    }

    public int colorRgb() { return colorRgb; }
    public float flowSpeed() { return flowSpeed; }
    public Direction flowDirection() { return Direction.values()[Math.clamp(flowDir, 0, 5)]; }

    public void syncFlow(int rgb, float speed, Direction dir) {
        int ord = dir.ordinal();
        if (rgb == colorRgb && Math.abs(speed - flowSpeed) < 0.04f && ord == flowDir) return;
        colorRgb = rgb;
        flowSpeed = Math.clamp(speed, 0f, 3f);
        flowDir = ord;
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider lookup) {
        var tag = new CompoundTag();
        tag.putInt("rgb", colorRgb);
        tag.putFloat("spd", flowSpeed);
        tag.putInt("dir", flowDir);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.saveAdditional(tag, lookup);
        tag.putInt("rgb", colorRgb);
        tag.putFloat("spd", flowSpeed);
        tag.putInt("dir", flowDir);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.loadAdditional(tag, lookup);
        if (tag.contains("rgb")) colorRgb = tag.getInt("rgb");
        flowSpeed = com.nucleolab.server.SavedValues.finite(tag.getFloat("spd"),0f);
        flowDir = Math.clamp(tag.getInt("dir"), 0, 5);
    }
}
