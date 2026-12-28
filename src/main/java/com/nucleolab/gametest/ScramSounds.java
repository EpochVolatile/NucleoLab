package com.nucleolab.gametest;

import com.nucleolab.LabSounds;
import java.util.function.Consumer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.PlayLevelSoundEvent;

/** Listen only during the synchronous controller calls under test. */
final class ScramSounds implements AutoCloseable, Consumer<PlayLevelSoundEvent> {
    int count;

    ScramSounds() {
        NeoForge.EVENT_BUS.addListener(PlayLevelSoundEvent.class, this);
    }

    @Override public void accept(PlayLevelSoundEvent event) {
        if (event.getSound().value() == LabSounds.SCRAM.get()) count++;
    }

    @Override public void close() {
        NeoForge.EVENT_BUS.unregister(this);
    }
}
