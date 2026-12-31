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
    public static final StreamCodec<net.minecraft.network.FriendlyByteBuf,Vitals> CODEC=StreamCodec.composite(
            ByteBufCodecs.DOUBLE,Vitals::radon,ByteBufCodecs.DOUBLE,Vitals::pm,ByteBufCodecs.DOUBLE,Vitals::dose,
            ByteBufCodecs.DOUBLE,Vitals::risk,ByteBufCodecs.VAR_INT,Vitals::stage,ByteBufCodecs.BOOL,Vitals::fan,Vitals::new);
    public void publish(net.minecraft.server.level.ServerPlayer p){
        // Sampling is staggered by entity ID. Refresh an unchanged monitor every ten seconds.
        if(p.hasData(LAST) && equals(p.getData(LAST)) && (p.tickCount+p.getId())%200!=0)return;
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(p,this);
        p.setData(LAST,this);
    }
    private static void register(RegisterPayloadHandlersEvent event){
        event.registrar("1").playToClient(TYPE,CODEC,
            (v,c)->c.player().setData(LAST,v));
    }
    @Override public Type<Vitals> type(){return TYPE;}
}
