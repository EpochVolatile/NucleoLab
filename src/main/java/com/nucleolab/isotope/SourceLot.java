package com.nucleolab.isotope;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.nucleolab.physics.apps.SourceModel.Isotope;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

/** One physical game item, no global ownership table. Moving or mounting it never resets its clock. */
public record SourceLot(UUID id, Isotope isotope, long epoch, double initial) {
    private static final Codec<Isotope> ISOTOPE = Codec.STRING.comapFlatMap(
            key -> Isotope.find(key).map(com.mojang.serialization.DataResult::success)
                    .orElseGet(() -> com.mojang.serialization.DataResult.error(() -> "Unknown sealed lot " + key)),
            value -> value.id);
    public static final Codec<SourceLot> CODEC = RecordCodecBuilder.create(b -> b.group(
            UUIDUtil.CODEC.fieldOf("lot").forGetter(SourceLot::id),
            ISOTOPE.fieldOf("isotope").forGetter(SourceLot::isotope),
            Codec.LONG.validate(v -> v < 0 ? com.mojang.serialization.DataResult.error(() -> "Negative epoch")
                    : com.mojang.serialization.DataResult.success(v)).fieldOf("epoch").forGetter(SourceLot::epoch),
            Codec.doubleRange(Double.MIN_VALUE, 1).fieldOf("initial").forGetter(SourceLot::initial)
    ).apply(b, SourceLot::new));
    public static final StreamCodec<ByteBuf, SourceLot> STREAM = ByteBufCodecs.fromCodec(CODEC);

    public SourceLot {
        if (id == null || isotope == null || epoch < 0 || !(initial > 0 && initial <= 1))
            throw new IllegalArgumentException("Invalid lot");
    }

    public static SourceLot create(Isotope isotope, long epoch, double initial) {
        return new SourceLot(UUID.randomUUID(), isotope, epoch, initial);
    }

    public double remaining(long now) { return isotope.remaining(initial, epoch, now); }
    public String tag() { return id.toString().substring(0, 8); }
    public ItemStack mark(ItemStack item) {
        item.set(Isotopes.LOT.get(), this);
        return item;
    }

    public static SourceLot read(ItemStack item) {
        return item.isEmpty() ? null : item.get(Isotopes.LOT.get());
    }
}
