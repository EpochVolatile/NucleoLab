package com.nucleolab.expedition;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.nucleolab.physics.expedition.FieldPower;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** A bounded field book, handed between the driver, observer and analyst as a real item. */
public record Transect(ResourceLocation dimension, List<Point> points) {
    public static final int SIZE=3;
    public record Point(BlockPos pos, long tick, double rate) {
        public static final Codec<Point> CODEC=RecordCodecBuilder.create(b -> b.group(
                BlockPos.CODEC.fieldOf("pos").forGetter(Point::pos),
                Codec.LONG.fieldOf("tick").forGetter(Point::tick),
                Codec.doubleRange(0,Double.MAX_VALUE).fieldOf("doseRate").forGetter(Point::rate)
        ).apply(b,Point::new));
        public Point {
            pos=pos.immutable();
            if (tick<0 || rate<0 || !Double.isFinite(rate)) throw new IllegalArgumentException("field point");
        }
    }
    public static final Codec<Transect> CODEC=RecordCodecBuilder.create(b->b.group(
            ResourceLocation.CODEC.fieldOf("dimension").forGetter(Transect::dimension),
            Point.CODEC.listOf(0,SIZE).fieldOf("points").forGetter(Transect::points)
    ).apply(b,Transect::new));

    public Transect {
        points=List.copyOf(points);
        if (points.size()>SIZE) throw new IllegalArgumentException("full slate");
    }
    public static Transect read(ItemStack stack) {
        return stack.is(Expedition.SLATE.get()) ? stack.get(Expedition.LINE.get()) : null;
    }
    public boolean full() { return points.size()==SIZE; }
    public boolean spaced(BlockPos position) {
        for (var point:points) {
            var previous=point.pos;
            if (!FieldPower.separated(position.getX(),position.getZ(),previous.getX(),previous.getZ())) return false;
        }
        return true;
    }
    public Transect add(Point next) {
        if (full() || !spaced(next.pos)) throw new IllegalArgumentException("overlapping survey");
        var change=new ArrayList<>(points);
        change.add(next);
        return new Transect(dimension,change);
    }
}
