package com.nucleolab.plant;

import com.nucleolab.machine.AutomationPorts;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

public final class ProcessHeatReformerBlockEntity extends BlockEntity {
    private final ItemStackHandler output = new ItemStackHandler(1) {
        @Override public boolean isItemValid(int slot, ItemStack stack) {
            return stack.is(PlantContent.HYDROGEN_CELL.get());
        }
        @Override protected void onContentsChanged(int slot) { setChanged(); }
    };
    private final AutomationPorts automation = new AutomationPorts(this, output, i -> false,
            i -> true);
    public AutomationPorts automation() { return automation; }

    private float outletK = 300f;
    private float processHeatMW;
    private float hydrogenProgress;

    public ProcessHeatReformerBlockEntity(BlockPos pos, BlockState state) {
        super(PlantContent.REFORMER_ENTITY.get(), pos, state);
    }

    public ItemStackHandler inventory() { return output; }
    public float outletK() { return outletK; }
    public float processHeatMW() { return processHeatMW; }
    public float hydrogenProgress() { return hydrogenProgress; }
    public int storedHydrogen() { return output.getStackInSlot(0).getCount(); }

    void syncState(float outletK, float processHeatMW, float hydrogenProgress) {
        this.outletK = outletK;
        this.processHeatMW = processHeatMW;
        this.hydrogenProgress = hydrogenProgress;
        setChanged();
    }

    boolean depositHydrogen() {
        var rem = output.insertItem(0, PlantContent.HYDROGEN_CELL.toStack(), false);
        return rem.isEmpty();
    }

    public ItemStack extractHydrogen() {
        return output.extractItem(0, 64, false);
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.saveAdditional(tag, lookup);
        tag.put("out", output.serializeNBT(lookup));
        tag.putFloat("ok", outletK);
        tag.putFloat("ph", processHeatMW);
        tag.putFloat("hp", hydrogenProgress);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        tag=com.nucleolab.server.SavedValues.finiteReadings(tag);
        super.loadAdditional(tag, lookup);
        if (tag.contains("out")) output.deserializeNBT(lookup,com.nucleolab.server.SavedValues.fixedSlots(tag.getCompound("out"),output));
        if (tag.contains("ok")) outletK = tag.getFloat("ok");
        processHeatMW = tag.getFloat("ph");
        hydrogenProgress = tag.getFloat("hp");
    }
}
