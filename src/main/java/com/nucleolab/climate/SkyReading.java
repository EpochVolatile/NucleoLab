package com.nucleolab.climate;

import com.nucleolab.NucleoLab;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public record SkyReading(int band) implements CustomPacketPayload {
    static final Type<SkyReading> TYPE=new Type<>(NucleoLab.id("haze"));
    public static final java.util.function.Supplier<AttachmentType<Integer>> BAND=NucleoLab.ATTACHMENTS.register("sky_band",()->AttachmentType.builder(()->0).build());
    public static void bind(net.neoforged.bus.api.IEventBus bus){bus.addListener(SkyReading::register);}
    private static void register(RegisterPayloadHandlersEvent event){
        event.registrar("1").playToClient(TYPE,ByteBufCodecs.VAR_INT.map(SkyReading::new,SkyReading::band),
            (s,ctx)->ctx.player().setData(BAND,s.band));
    }
    @Override public Type<SkyReading> type(){return TYPE;}
}
