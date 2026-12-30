package com.nucleolab.client;

import java.lang.reflect.Proxy;
import net.minecraft.client.resources.sounds.SoundInstance;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MachineCueTest {
    @Test void hammeringIsQuieterThanIgnitionAndRetainsItsRandomPitch() {
        boolean[] resolved={false};
        var source=(SoundInstance)Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{SoundInstance.class}, (obj,method,args)->switch(method.getName()){
                    case "resolve" -> { resolved[0]=true; yield null; }
                    case "getVolume" -> { assertTrue(resolved[0]); yield .32f; }
                    case "getPitch" -> 1.13f;
                    case "getX" -> 14.5;
                    case "getAttenuation" -> SoundInstance.Attenuation.LINEAR;
                    default -> throw new AssertionError(method);
                });
        var cue=new MachineCue(source,.35f);
        assertFalse(resolved[0]);
        cue.resolve(null);
        assertEquals(.112f,cue.getVolume(),1e-6f);
        assertEquals(1.13f,cue.getPitch());
        assertEquals(14.5,cue.getX());
        assertEquals(SoundInstance.Attenuation.LINEAR,cue.getAttenuation());
    }
}
