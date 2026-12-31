package com.nucleolab.server;

import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.items.ItemStackHandler;

/** A machine owns its slot count. Older saves may omit outlets added later. */
public final class SavedValues {
    private SavedValues() {}

    public static CompoundTag fixedSlots(CompoundTag data, ItemStackHandler handler) {
        if(data.getInt("Size")==handler.getSlots())return data;
        var copy=data.copy();
        copy.putInt("Size",handler.getSlots());
        return copy;
    }

    /** Use the reader's existing missing-field defaults. Preserve the original tag and its item components. */
    public static CompoundTag finiteReadings(CompoundTag tag) {
        var result=tag;
        for(String field:tag.getAllKeys()){
            if(tag.get(field) instanceof net.minecraft.nbt.NumericTag value && !Double.isFinite(value.getAsDouble())){
                if(result==tag)result=tag.copy();
                result.remove(field);
            }
        }
        return result;
    }

    public static float finite(float value,float fallback) {
        return Float.isFinite(value)?value:fallback;
    }
}
