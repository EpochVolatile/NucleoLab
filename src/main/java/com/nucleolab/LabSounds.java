package com.nucleolab;

import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.function.Supplier;

public final class LabSounds {
    private static final DeferredRegister<SoundEvent> EVENTS =
            DeferredRegister.create(Registries.SOUND_EVENT, NucleoLab.MODID);
    public static final Supplier<SoundEvent> CLICK = sound("geiger_click");
    public static final Supplier<SoundEvent> RIVET = sound("assembly_rivet");
    public static final Supplier<SoundEvent> SCRAM = sound("reactor_scram_alarm");
    public static final Supplier<SoundEvent> MRI = sound("mri_larmor_pulse");
    public static final Supplier<SoundEvent> TURBINE = sound("turbine_hum");
    public static final Supplier<SoundEvent> IGNITE = sound("tokamak_ignite");
    public static final Supplier<SoundEvent> CRYO = sound("cryo_ln2_hiss");
    public static final Supplier<SoundEvent> BEAM = sound("beam_pulse");
    public static final Supplier<SoundEvent> CALIBRATED = sound("calibration_chime");

    public static final Supplier<SoundEvent> MOTOR = sound("rover_drive");

    public static final Supplier<SoundEvent> BRAKE = sound("rover_brake");
    public static final Supplier<SoundEvent> MAINS = sound("substation_hum");

    private LabSounds() {}
    static void register(IEventBus bus) { EVENTS.register(bus); }

    private static Supplier<SoundEvent> sound(String id) {
        return EVENTS.register(id, () -> SoundEvent.createVariableRangeEvent(NucleoLab.id(id)));
    }

    public static void play(BlockEntity machine, Supplier<SoundEvent> sound) {
        if (machine.getLevel() instanceof ServerLevel level)
            level.playSound(null, machine.getBlockPos(), sound.get(), SoundSource.BLOCKS, 1.0f, 1.0f);
    }
}
