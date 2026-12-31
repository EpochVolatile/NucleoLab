package com.nucleolab.gametest;

import com.mojang.authlib.GameProfile;
import com.nucleolab.guide.SyncDiscoveryPayload;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.machine.MachineMenu;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.UUID;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateAdvancementsPacket;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

/** NeoForge declines advancement awards for FakePlayer. Exercise real player state over an in-memory connection. */
final class LabTestPlayer extends ServerPlayer implements AutoCloseable {
    private final EmbeddedChannel channel;

    LabTestPlayer(ServerLevel level) {
        super(level.getServer(), level, new GameProfile(UUID.randomUUID(), "LabObserver"), ClientInformation.createDefault());
        var link = new Connection(PacketFlow.SERVERBOUND);
        channel = new EmbeddedChannel(link);
        NetworkRegistry.configureMockConnection(link);
        connection = new ServerGamePacketListenerImpl(server, link, this, CommonListenerCookie.createInitial(getGameProfile(), false));
    }

    MachineMenu inspect(LabMachine machine) {
        setPos(machine.getBlockPos().getCenter().add(0, 0, -1.5));
        var menu = machine.createMenu(1, getInventory(), this);
        containerMenu = menu;
        menu.broadcastChanges();
        return menu;
    }

    int[] vitalTraffic() {
        channel.runPendingTasks();
        int count=0,bytes=0;
        var buffer=new net.minecraft.network.FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
        try{
            for(var message:channel.outboundMessages()){
                if(message instanceof ClientboundCustomPayloadPacket packet
                        && packet.payload() instanceof com.nucleolab.oncology.Vitals v){
                    com.nucleolab.oncology.Vitals.CODEC.encode(buffer,v);
                    count++;
                    bytes+=buffer.readableBytes();
                    buffer.clear();
                }
            }
        }finally{buffer.release();}
        return new int[]{count,bytes};
    }

    int tabletMachines() {
        channel.runPendingTasks();
        int machines=-1;
        for(var message:channel.outboundMessages()){
            if(message instanceof net.minecraft.network.protocol.game.ClientboundSystemChatPacket packet
                    && packet.content().getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents tr
                    && tr.getKey().equals("g20.nucleolab.tablet.read"))machines=(Integer)tr.getArgs()[1];
        }
        return machines;
    }

    SyncDiscoveryPayload lastDiscoveryPacket() {
        channel.runPendingTasks();
        SyncDiscoveryPayload last = null;
        for (var message : channel.outboundMessages()) {
            if (message instanceof ClientboundCustomPayloadPacket packet
                    && packet.payload() instanceof SyncDiscoveryPayload discovery) last = discovery;
        }
        return last;
    }

    ClientboundUpdateAdvancementsPacket flushAdvancements() {
        getAdvancements().flushDirty(this);
        channel.runPendingTasks();
        ClientboundUpdateAdvancementsPacket last = null;
        for (var message : channel.outboundMessages()) {
            if (message instanceof ClientboundUpdateAdvancementsPacket packet) last = packet;
        }
        return last;
    }

    @Override public void close() {
        channel.finishAndReleaseAll();
    }
}
