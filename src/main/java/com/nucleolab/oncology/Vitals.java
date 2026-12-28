package com.nucleolab.oncology;

import com.nucleolab.NucleoLab;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public record Vitals(double radon,double pm,double dose,double risk,int stage,boolean fan) implements CustomPacketPayload {
    static final Type<Vitals> TYPE=new Type<>(NucleoLab.id("vitals"));
    public static final java.util.function.Supplier<AttachmentType<Vitals>> LAST=NucleoLab.ATTACHMENTS.register("vitals",
            ()->AttachmentType.builder(()->new Vitals(10,0,0,0,0,false)).build());
    static void bind(net.neoforged.bus.api.IEventBus bus){bus.addListener(Vitals::register);}
    private static void register(RegisterPayloadHandlersEvent event){
        event.registrar("1").playToClient(TYPE,StreamCodec.composite(
            ByteBufCodecs.DOUBLE,Vitals::radon,ByteBufCodecs.DOUBLE,Vitals::pm,ByteBufCodecs.DOUBLE,Vitals::dose,
            ByteBufCodecs.DOUBLE,Vitals::risk,ByteBufCodecs.VAR_INT,Vitals::stage,ByteBufCodecs.BOOL,Vitals::fan,Vitals::new),
            (v,c)->c.player().setData(LAST,v));
    }
    @Override public Type<Vitals> type(){return TYPE;}
}
