package com.nucleolab.client;

import java.util.concurrent.CompletableFuture;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;

/** PlaySoundEvent fires before SoundEngine resolves the randomized sample.
 * Preserve the original source and apply the machine slider only at mix time. */
final class MachineCue implements SoundInstance {
    private final SoundInstance source;
    private final float gain;

    MachineCue(SoundInstance source, float gain) {
        this.source = source;
        this.gain = gain;
    }

    @Override public float getVolume() { return source.getVolume() * gain; }
    @Override public float getPitch() { return source.getPitch(); }
    @Override public WeighedSoundEvents resolve(SoundManager manager) { return source.resolve(manager); }
    @Override public ResourceLocation getLocation() { return source.getLocation(); }
    @Override public Sound getSound() { return source.getSound(); }
    @Override public SoundSource getSource() { return source.getSource(); }
    @Override public boolean isLooping() { return source.isLooping(); }
    @Override public boolean isRelative() { return source.isRelative(); }
    @Override public int getDelay() { return source.getDelay(); }
    @Override public double getX() { return source.getX(); }
    @Override public double getY() { return source.getY(); }
    @Override public double getZ() { return source.getZ(); }
    @Override public Attenuation getAttenuation() { return source.getAttenuation(); }
    @Override public boolean canPlaySound() { return source.canPlaySound(); }
    @Override public boolean canStartSilent() { return source.canStartSilent(); }
    @Override public CompletableFuture<AudioStream> getStream(SoundBufferLibrary lib, Sound sound, boolean loop) {
        return source.getStream(lib, sound, loop);
    }
}
