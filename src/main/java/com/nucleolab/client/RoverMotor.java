package com.nucleolab.client;

import com.nucleolab.LabClientConfig;
import com.nucleolab.LabSounds;
import com.nucleolab.expedition.Rover;
import com.nucleolab.physics.expedition.Traverse;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

/** The low-level drive sound is heard at either seat. No server audio events. */
final class RoverMotor extends AbstractTickableSoundInstance {
    private final Rover car;
    private static RoverMotor current;

    private RoverMotor(Rover car) {
        super(LabSounds.MOTOR.get(),SoundSource.PLAYERS,RandomSource.create());
        this.car=car;
        looping=true;
        relative=true;
        attenuation=Attenuation.NONE;
        volume=.01f;
        pitch=.74f;
    }

    static void update(Minecraft mc) {
        Rover seated=mc.player!=null && mc.player.getVehicle() instanceof Rover r ? r : null;
        boolean enabled=seated!=null && !seated.isRemoved() && LabClientConfig.MACHINE_VOLUME.get()>0
                && mc.options.getSoundSourceVolume(SoundSource.PLAYERS)>0
                && mc.options.getSoundSourceVolume(SoundSource.MASTER)>0;
        var engine=mc.getSoundManager();
        if (current!=null && (!enabled || current.car!=seated || current.isStopped()
                || seated.tickCount%20==0 && !engine.isActive(current))) {
            current.stop();
            current=null;
        }
        if (current==null && enabled && Math.abs(seated.speed())>.001) {
            current=new RoverMotor(seated);
            engine.play(current);
        }
    }

    @Override public void tick() {
        var player=Minecraft.getInstance().player;
        if (player==null || player.getVehicle()!=car || car.isRemoved()) {
            stop();
            return;
        }
        float motion=(float)Math.min(1,Math.abs(car.speed())/Traverse.TOP);
        float level=(float)Math.sqrt(motion)*.38f*LabClientConfig.MACHINE_VOLUME.get().floatValue();
        volume+=(level-volume)*.42f;
        pitch+=(.74f+.73f*motion-pitch)*.31f;
        if (motion==0 && volume<.004f) stop();
    }
}
