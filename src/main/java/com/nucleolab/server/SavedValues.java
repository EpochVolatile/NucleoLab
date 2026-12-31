package com.nucleolab.server;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.items.ItemStackHandler;

/** A machine owns its slot count. Older saves may omit outlets added later. */
public final class SavedValues {
    private SavedValues() {}

    /** Keep a bad numeric field from invalidating the other readings on a player. */
    public static final Codec<Double> NONNEGATIVE = Codec.DOUBLE.xmap(
            value -> Double.isFinite(value) && value >= 0 ? value : 0d, value -> value);

    /** Unknown names must be a codec error, never an unchecked exception during chunk load. */
    public static <T extends Enum<T>> Codec<T> enumName(Class<T> type) {
        return Codec.STRING.comapFlatMap(name -> {
            try {
                return DataResult.success(Enum.valueOf(type, name));
            } catch (IllegalArgumentException unknown) {
                return DataResult.error(() -> "Unknown " + type.getSimpleName() + " value: " + name);
            }
        }, Enum::name);
    }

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
