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
        long lastMoistureTick,
        boolean orbital
) {
    public ScintillatorCrystalComponent(String archetypeId, double crystalQuality, double dopantEfficiency, double dopantPpm,
        boolean cracked, boolean oxygenQuenched, boolean annealed, boolean polished,
        boolean reflectorCoated, boolean hermeticSealed, double moistureDamage, long lastMoistureTick){
        this(archetypeId, crystalQuality, dopantEfficiency, dopantPpm, cracked, oxygenQuenched, annealed,
        polished, reflectorCoated, hermeticSealed, moistureDamage, lastMoistureTick, false);
    }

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
            Codec.LONG.optionalFieldOf("moisture_tick", 0L).forGetter(ScintillatorCrystalComponent::lastMoistureTick),
            Codec.BOOL.optionalFieldOf("orbital",false).forGetter(ScintillatorCrystalComponent::orbital)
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
                    moisture, tick, (flags & 64) != 0);
        }

        @Override public void encode(ByteBuf buf, ScintillatorCrystalComponent v) {
            byte[] bytes = v.archetypeId.getBytes(java.nio.charset.StandardCharsets.UTF_8);
            buf.writeInt(bytes.length);
            buf.writeBytes(bytes);
            buf.writeDouble(v.crystalQuality);
            buf.writeDouble(v.dopantEfficiency);
            buf.writeDouble(v.dopantPpm);
            int flags = (v.cracked ? 1 : 0) | (v.oxygenQuenched ? 2 : 0) | (v.annealed ? 4 : 0)
                    | (v.polished ? 8 : 0) | (v.reflectorCoated ? 16 : 0) | (v.hermeticSealed ? 32 : 0) | (v.orbital ? 64 : 0);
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

    /** The furnace anneals the boule. Polish, coat and encapsulate it on Earth as usual. */
    public static ScintillatorCrystalComponent flight(DetectorArchetype type,long tick){
        if(type!=DetectorArchetype.NAI_TL && type!=DetectorArchetype.LYSO_CE)
            throw new IllegalArgumentException("Orbital growth route");
        return new ScintillatorCrystalComponent(type.id,1,1,type.optimalDopantPpm,false,false,true,
                false,false,false,0,tick,true);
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
                this.reflectorCoated || reflectorCoated, hermeticSealed, moistureDamage, lastMoistureTick, orbital);
    }

    public ScintillatorCrystalComponent withHermeticSeal(boolean sealed) {
        return new ScintillatorCrystalComponent(archetypeId, crystalQuality, dopantEfficiency, dopantPpm,
                cracked, oxygenQuenched, annealed, polished, reflectorCoated, sealed, moistureDamage, lastMoistureTick, orbital);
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
                cracked, oxygenQuenched, annealed, polished, reflectorCoated, false, next, currentTick, orbital);
    }

    ScintillatorCrystalComponent withTick(long tick) {
        return new ScintillatorCrystalComponent(archetypeId, crystalQuality, dopantEfficiency, dopantPpm,
                cracked, oxygenQuenched, annealed, polished, reflectorCoated, hermeticSealed, moistureDamage, tick, orbital);
    }

    public boolean deliquescedRuined() {
        return archetype().hygroscopicity >= 0.8 && moistureDamage >= 0.85;
    }
}
