package com.nucleolab.climate;

import com.nucleolab.NucleoLab;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * Reusable interactive instrument console payload supporting telemetry meters,
 * structured status cards, and clickable server-side action buttons with live refresh.
 */
public final class InfoPanelNet {
    public static final int CYAN = 0, GREEN = 1, GOLD = 2, ALERT = 3;
    public static volatile Consumer<Panel> clientOpener = p -> {};
    private static final Map<String, Handler> HANDLERS = new ConcurrentHashMap<>();

    @FunctionalInterface
    public interface Handler {
        void onAction(ServerPlayer player, BlockPos pos, int buttonId);
    }

    public record Meter(Component label, Component value, float fraction, int accent) {}
    public record ButtonSpec(int id, Component label, boolean active, boolean emergency) {}

    private InfoPanelNet() {}

    public static void registerHandler(String key, Handler handler) {
        HANDLERS.put(key, handler);
    }

    public static void bind(IEventBus bus) {
        bus.addListener(InfoPanelNet::register);
    }

    public static boolean show(ServerPlayer p, Component title, Component subtitle, List<Component> lines,
                               Component footer, int accent) {
        return showInteractive(p, BlockPos.ZERO, "", title, subtitle, List.of(), lines, footer, accent, List.of());
    }

    public static boolean showInteractive(ServerPlayer p, BlockPos pos, String handlerKey,
                                          Component title, Component subtitle,
                                          List<Meter> meters, List<Component> lines,
                                          Component footer, int accent, List<ButtonSpec> buttons) {
        if (!SchoolNet.supportsUi(p)) return false;
        PacketDistributor.sendToPlayer(p, new Panel(pos, handlerKey, title, subtitle,
                List.copyOf(meters), List.copyOf(lines), footer, accent, List.copyOf(buttons)));
        return true;
    }

    private static void register(RegisterPayloadHandlersEvent event) {
        var reg = event.registrar("2");
        reg.playToClient(Panel.TYPE, Panel.CODEC, (pkt, ctx) -> clientOpener.accept(pkt));
        reg.playToServer(Action.TYPE, Action.CODEC, (pkt, ctx) -> {
            if (ctx.player() instanceof ServerPlayer p) {
                var h = HANDLERS.get(pkt.handlerKey());
                if (h != null) h.onAction(p, pkt.pos(), pkt.buttonId());
            }
        });
    }

    public record Panel(BlockPos pos, String handlerKey, Component title, Component subtitle,
                        List<Meter> meters, List<Component> lines, Component footer, int accent,
                        List<ButtonSpec> buttons) implements CustomPacketPayload {
        public static final Type<Panel> TYPE = new Type<>(NucleoLab.id("info_panel"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Panel> CODEC = StreamCodec.of(
                (buf, m) -> {
                    buf.writeBlockPos(m.pos);
                    buf.writeUtf(m.handlerKey, 48);
                    ComponentSerialization.TRUSTED_STREAM_CODEC.encode(buf, m.title);
                    ComponentSerialization.TRUSTED_STREAM_CODEC.encode(buf, m.subtitle);
                    buf.writeVarInt(m.meters.size());
                    for (var mt : m.meters) {
                        ComponentSerialization.TRUSTED_STREAM_CODEC.encode(buf, mt.label);
                        ComponentSerialization.TRUSTED_STREAM_CODEC.encode(buf, mt.value);
                        buf.writeFloat(mt.fraction);
                        buf.writeVarInt(mt.accent);
                    }
                    buf.writeVarInt(m.lines.size());
                    for (var c : m.lines) ComponentSerialization.TRUSTED_STREAM_CODEC.encode(buf, c);
                    ComponentSerialization.TRUSTED_STREAM_CODEC.encode(buf, m.footer);
                    buf.writeVarInt(m.accent);
                    buf.writeVarInt(m.buttons.size());
                    for (var b : m.buttons) {
                        buf.writeVarInt(b.id);
                        ComponentSerialization.TRUSTED_STREAM_CODEC.encode(buf, b.label);
                        buf.writeBoolean(b.active);
                        buf.writeBoolean(b.emergency);
                    }
                },
                buf -> {
                    BlockPos pos = buf.readBlockPos();
                    String key = buf.readUtf(48);
                    Component title = ComponentSerialization.TRUSTED_STREAM_CODEC.decode(buf);
                    Component subtitle = ComponentSerialization.TRUSTED_STREAM_CODEC.decode(buf);
                    int mn = Math.clamp(buf.readVarInt(), 0, 6);
                    List<Meter> meters = new ArrayList<>(mn);
                    for (int i = 0; i < mn; i++) {
                        meters.add(new Meter(
                                ComponentSerialization.TRUSTED_STREAM_CODEC.decode(buf),
                                ComponentSerialization.TRUSTED_STREAM_CODEC.decode(buf),
                                buf.readFloat(), buf.readVarInt()));
                    }
                    int ln = Math.clamp(buf.readVarInt(), 0, 10);
                    List<Component> lines = new ArrayList<>(ln);
                    for (int i = 0; i < ln; i++) lines.add(ComponentSerialization.TRUSTED_STREAM_CODEC.decode(buf));
                    Component footer = ComponentSerialization.TRUSTED_STREAM_CODEC.decode(buf);
                    int accent = buf.readVarInt();
                    int bn = Math.clamp(buf.readVarInt(), 0, 4);
                    List<ButtonSpec> buttons = new ArrayList<>(bn);
                    for (int i = 0; i < bn; i++) {
                        buttons.add(new ButtonSpec(buf.readVarInt(),
                                ComponentSerialization.TRUSTED_STREAM_CODEC.decode(buf),
                                buf.readBoolean(), buf.readBoolean()));
                    }
                    return new Panel(pos, key, title, subtitle, meters, lines, footer, accent, buttons);
                }
        );
        @Override public Type<Panel> type() { return TYPE; }
    }

    public record Action(BlockPos pos, String handlerKey, int buttonId) implements CustomPacketPayload {
        public static final Type<Action> TYPE = new Type<>(NucleoLab.id("info_act"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Action> CODEC = StreamCodec.of(
                (buf, m) -> {
                    buf.writeBlockPos(m.pos);
                    buf.writeUtf(m.handlerKey, 48);
                    buf.writeVarInt(m.buttonId);
                },
                buf -> new Action(buf.readBlockPos(), buf.readUtf(48), buf.readVarInt())
        );
        @Override public Type<Action> type() { return TYPE; }
    }
}
