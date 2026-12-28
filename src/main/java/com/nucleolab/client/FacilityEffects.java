package com.nucleolab.client;

import com.nucleolab.LabClientConfig;
import com.nucleolab.LabSounds;
import com.nucleolab.NucleoLab;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

final class FacilityEffects {
    enum Kind { POOL, RING, PLUME, STEAM, FOG, DEWAR }
    private record Vent(long tick, Kind kind, double x, double y, double z, double radius) {}
    private static final WeakHashMap<BlockEntity, Vent> VENTS = new WeakHashMap<>();

    static int detail(int high) {
        return high * (LabClientConfig.DETAIL.get() + 1) / 4;
    }

    static boolean near(BlockEntity be) {
        if (be.getLevel() == null) return false;
        int r = LabClientConfig.RANGE.get();
        // Solid fittings must remain visible even with short particle distances.
        if (r < 32 && com.nucleolab.geometry.FittingIndex.match(be) != null) r = 32;
        return be.getBlockPos().closerToCenterThan(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition(), r);
    }

    // A renderer can run multiple times per frame with shader shadow passes.
    static void vent(BlockEntity be, Kind kind, double x, double y, double z, double radius) {
        if (!near(be)) return;
        long now = be.getLevel().getGameTime();
        var old = VENTS.get(be);
        if (old == null || now != old.tick) VENTS.put(be, new Vent(now, kind, x, y, z, radius));
    }

    static void tick(ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        var level = mc.level;
        if (level == null) { VENTS.clear(); return; }
        if (mc.isPaused()) return;
        long now = level.getGameTime();
        int budget = 12 * LabClientConfig.DETAIL.get();
        var it = VENTS.entrySet().iterator();
        while (it.hasNext()) {
            var entry = it.next();
            var be = entry.getKey();
            var v = entry.getValue();
            if (be == null || be.isRemoved() || be.getLevel() != level || now - v.tick > 3 || !near(be)) {
                it.remove();
                continue;
            }
            var pos = be.getBlockPos();
            long phase = now + pos.hashCode();
            if (LabClientConfig.MACHINE_VOLUME.get() > 0) {
                if (v.kind == Kind.STEAM && phase % 40 == 0)
                    level.playLocalSound(pos, LabSounds.TURBINE.get(), SoundSource.BLOCKS, 1, 1, false);
                if (v.kind == Kind.DEWAR && phase % 100 == 0)
                    level.playLocalSound(pos, LabSounds.CRYO.get(), SoundSource.BLOCKS, 1, 1, false);
            }
            if (!LabClientConfig.PARTICLES.get() || budget <= 0 || phase % (4 - LabClientConfig.DETAIL.get()) != 0)
                continue;
            int count = v.kind == Kind.PLUME ? 4 : 1;
            for (int i = 0; i < count && budget > 0; i++, budget--) {
                double a = level.random.nextDouble() * Math.PI * 2;
                double r = v.radius * Math.sqrt(level.random.nextDouble());
                double x = pos.getX() + v.x + Math.cos(a) * r, y = pos.getY() + v.y;
                double z = pos.getZ() + v.z + Math.sin(a) * r;
                switch (v.kind) {
                    case POOL, RING -> {
                        if(v.kind==Kind.RING){
                            x=pos.getX()+v.x+Math.cos(a)*v.radius;
                            z=pos.getZ()+v.z+Math.sin(a)*v.radius;
                        }
                        level.addParticle(new net.minecraft.core.particles.DustParticleOptions(
                                new org.joml.Vector3f(.14f,.47f,1f),.42f),x,y,z,0,.018,0);
                        if(v.kind==Kind.POOL)level.addParticle(ParticleTypes.BUBBLE,x,y,z,0,.06,0);
                    }
                    case PLUME -> level.addParticle(ParticleTypes.CLOUD, x, y, z, .025, .24, .012);
                    case STEAM -> level.addParticle(ParticleTypes.POOF, x, y, z, .012, .075, .015);
                    case FOG -> level.addParticle(ParticleTypes.WHITE_SMOKE, x, y, z, .002, -.014, 0);
                    case DEWAR -> level.addParticle(ParticleTypes.CLOUD, x, y, z, .008, -.055, .005);
                }
            }
        }
    }

    // Scale both vanilla server sound packets and local facility ambience on this client only.
    static void volume(PlaySoundEvent event) {
        var sound = event.getSound();
        if (sound == null || sound.getSource() != SoundSource.BLOCKS
                || !sound.getLocation().getNamespace().equals(NucleoLab.MODID)) return;
        float volume = LabClientConfig.MACHINE_VOLUME.get().floatValue();
        event.setSound(volume == 0 ? null : new SimpleSoundInstance(sound.getLocation(), sound.getSource(),
                volume, 1, RandomSource.create(), false, 0, sound.getAttenuation(),
                sound.getX(), sound.getY(), sound.getZ(), false));
    }
}
