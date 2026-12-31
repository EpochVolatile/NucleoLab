package com.nucleolab.plant;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class OnlineRefuelMachineBlockEntity extends BlockEntity {
    private int refuelCount;
    private float fuelDepletion;

    public OnlineRefuelMachineBlockEntity(BlockPos pos, BlockState state) {
        super(PlantContent.REFUELER_ENTITY.get(), pos, state);
    }

    public int refuelCount() { return refuelCount; }
    public float fuelDepletion() { return fuelDepletion; }

    void syncState(int count, float depletion) {
        if (count != refuelCount || Math.abs(depletion - fuelDepletion) > 0.01f) {
            refuelCount = count;
            fuelDepletion = depletion;
            setChanged();
        }
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.saveAdditional(tag, lookup);
        tag.putInt("cnt", refuelCount);
        tag.putFloat("dep", fuelDepletion);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.loadAdditional(tag, lookup);
        refuelCount = tag.getInt("cnt");
        fuelDepletion = com.nucleolab.server.SavedValues.finite(tag.getFloat("dep"),0f);
    }
}
