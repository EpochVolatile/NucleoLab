package com.nucleolab.detector;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.nucleolab.physics.detector.CrystalGrowthSimulator;
import com.nucleolab.physics.detector.DetectorArchetype;
import com.nucleolab.physics.detector.OpticalChainModel;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;

/**
 * Persistent item DataComponent tracking a grown scintillation crystal or polymerized billet through
 * annealing, optical polishing, BaSO4 reflector coating, hermetic window sealing, and moisture damage.
 */
public record ScintillatorCrystalComponent(
        String archetypeId,
        double crystalQuality,
        double dopantEfficiency,
        double dopantPpm,
        boolean cracked,
        boolean oxygenQuenched,
        boolean annealed,
        boolean polished,
        boolean reflectorCoated,
        boolean hermeticSealed,
        double moistureDamage,
        long lastMoistureTick
) {
    public static final Codec<ScintillatorCrystalComponent> CODEC = RecordCodecBuilder.create(b -> b.group(
            Codec.STRING.fieldOf("archetype").forGetter(ScintillatorCrystalComponent::archetypeId),
            Codec.DOUBLE.fieldOf("quality").forGetter(ScintillatorCrystalComponent::crystalQuality),
            Codec.DOUBLE.fieldOf("dopant_eff").forGetter(ScintillatorCrystalComponent::dopantEfficiency),
            Codec.DOUBLE.fieldOf("dopant_ppm").forGetter(ScintillatorCrystalComponent::dopantPpm),
            Codec.BOOL.fieldOf("cracked").forGetter(ScintillatorCrystalComponent::cracked),
            Codec.BOOL.fieldOf("oxygen_quenched").forGetter(ScintillatorCrystalComponent::oxygenQuenched),
            Codec.BOOL.fieldOf("annealed").forGetter(ScintillatorCrystalComponent::annealed),
            Codec.BOOL.fieldOf("polished").forGetter(ScintillatorCrystalComponent::polished),
            Codec.BOOL.fieldOf("reflector").forGetter(ScintillatorCrystalComponent::reflectorCoated),
            Codec.BOOL.fieldOf("hermetic").forGetter(ScintillatorCrystalComponent::hermeticSealed),
            Codec.DOUBLE.fieldOf("moisture").forGetter(ScintillatorCrystalComponent::moistureDamage),
            Codec.LONG.optionalFieldOf("moisture_tick", 0L).forGetter(ScintillatorCrystalComponent::lastMoistureTick)
    ).apply(b, ScintillatorCrystalComponent::new));

    public static final StreamCodec<ByteBuf, ScintillatorCrystalComponent> STREAM_CODEC = new StreamCodec<>() {
        @Override public ScintillatorCrystalComponent decode(ByteBuf buf) {
            int len = buf.readInt();
            byte[] bytes = new byte[len];
            buf.readBytes(bytes);
            String arch = new String(bytes, java.nio.charset.StandardCharsets.UTF_8);
            double quality = buf.readDouble();
            double dopEff = buf.readDouble();
            double dopPpm = buf.readDouble();
            int flags = buf.readUnsignedByte();
            double moisture = buf.readDouble();
            long tick = buf.readLong();
            return new ScintillatorCrystalComponent(arch, quality, dopEff, dopPpm,
                    (flags & 1) != 0, (flags & 2) != 0, (flags & 4) != 0,
                    (flags & 8) != 0, (flags & 16) != 0, (flags & 32) != 0,
                    moisture, tick);
        }

        @Override public void encode(ByteBuf buf, ScintillatorCrystalComponent v) {
            byte[] bytes = v.archetypeId.getBytes(java.nio.charset.StandardCharsets.UTF_8);
            buf.writeInt(bytes.length);
            buf.writeBytes(bytes);
            buf.writeDouble(v.crystalQuality);
            buf.writeDouble(v.dopantEfficiency);
            buf.writeDouble(v.dopantPpm);
            int flags = (v.cracked ? 1 : 0) | (v.oxygenQuenched ? 2 : 0) | (v.annealed ? 4 : 0)
                    | (v.polished ? 8 : 0) | (v.reflectorCoated ? 16 : 0) | (v.hermeticSealed ? 32 : 0);
            buf.writeByte(flags);
            buf.writeDouble(v.moistureDamage);
            buf.writeLong(v.lastMoistureTick);
        }
    };

    public DetectorArchetype archetype() {
        return DetectorArchetype.byId(archetypeId);
    }

    public static ScintillatorCrystalComponent fromGrowth(CrystalGrowthSimulator.GrowthOutcome outcome, long gameTime) {
        return new ScintillatorCrystalComponent(
                outcome.archetype().id,
                outcome.crystalQuality(),
                outcome.dopantEfficiency(),
                outcome.dopantPpm(),
                outcome.cracked(),
                outcome.oxygenQuenched(),
                outcome.annealed(),
                false,
                false,
                outcome.archetype().lowEnergyBetaLsc,
                0.0,
                gameTime
        );
    }

    public static ScintillatorCrystalComponent ideal(DetectorArchetype archetype) {
        return new ScintillatorCrystalComponent(
                archetype.id, 1.0, 1.0, archetype.optimalDopantPpm,
                false, false, true, true, true, true, 0.0, 0L
        );
    }

    public ScintillatorCrystalComponent withOpticalFinish(boolean polished, boolean reflectorCoated) {
        return new ScintillatorCrystalComponent(archetypeId, crystalQuality, dopantEfficiency, dopantPpm,
                cracked, oxygenQuenched, annealed, this.polished || polished,
                this.reflectorCoated || reflectorCoated, hermeticSealed, moistureDamage, lastMoistureTick);
    }

    public ScintillatorCrystalComponent withHermeticSeal(boolean sealed) {
        return new ScintillatorCrystalComponent(archetypeId, crystalQuality, dopantEfficiency, dopantPpm,
                cracked, oxygenQuenched, annealed, polished, reflectorCoated, sealed, moistureDamage, lastMoistureTick);
    }

    public ScintillatorCrystalComponent advanceMoisture(long currentTick, boolean inRain) {
        var arch = archetype();
        if (hermeticSealed || arch.hygroscopicity <= 0.0) {
            return lastMoistureTick == currentTick ? this : withTick(currentTick);
        }
        if (lastMoistureTick <= 0L || currentTick <= lastMoistureTick) {
            return withTick(currentTick);
        }
        double dtSeconds = Math.min(180.0, (currentTick - lastMoistureTick) / 20.0);
        double next = OpticalChainModel.advanceMoisture(arch, false, moistureDamage, inRain, dtSeconds);
        return new ScintillatorCrystalComponent(archetypeId, crystalQuality, dopantEfficiency, dopantPpm,
                cracked, oxygenQuenched, annealed, polished, reflectorCoated, false, next, currentTick);
    }

    private ScintillatorCrystalComponent withTick(long tick) {
        return new ScintillatorCrystalComponent(archetypeId, crystalQuality, dopantEfficiency, dopantPpm,
                cracked, oxygenQuenched, annealed, polished, reflectorCoated, hermeticSealed, moistureDamage, tick);
    }

    public boolean deliquescedRuined() {
        return archetype().hygroscopicity >= 0.8 && moistureDamage >= 0.85;
    }
}
