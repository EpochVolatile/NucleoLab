package com.nucleolab.reactor;

import com.nucleolab.team.Access;

import com.nucleolab.NucleoLab;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

/** Only bounded actions cross the network. All model state belongs to the server. */
public record ReactorControlActionPayload(BlockPos pos, int menuId, Action action) implements CustomPacketPayload {
    public enum Action { INSERT, WITHDRAW, SCRAM, RESET, TOGGLE_INTERLOCK, TOGGLE_XENON, EXCHANGE }

    public static final Type<ReactorControlActionPayload> TYPE = new Type<>(NucleoLab.id("reactor_action"));
    public static final StreamCodec<FriendlyByteBuf, ReactorControlActionPayload> CODEC = StreamCodec.of(
            (buf, p) -> buf.writeBlockPos(p.pos).writeVarInt(p.menuId).writeEnum(p.action),
            buf -> new ReactorControlActionPayload(buf.readBlockPos(), buf.readVarInt(), buf.readEnum(Action.class)));

    @Override public Type<ReactorControlActionPayload> type() { return TYPE; }

    public boolean apply(ServerPlayer player) {
        if (!player.isAlive() || !(player.containerMenu instanceof PoolReactorMenu menu) || menu.containerId != menuId
                || !menu.pos().equals(pos) || player.isSpectator() || !player.serverLevel().isLoaded(pos)
                || !menu.stillValid(player) || player.serverLevel().getBlockEntity(pos) != menu.reactor()
                || !Access.write(player,pos) || !player.mayBuild() || !player.serverLevel().mayInteract(player, pos)) return false;
        var reactor = menu.reactor();
        int step = (int) Math.round(reactor.insertion() * 20);
        return switch (action) {
            case WITHDRAW -> step > 0 && reactor.setInsertion((step - 1) / 20.0);
            case INSERT -> step < 20 && reactor.setInsertion((step + 1) / 20.0);
            case SCRAM -> {
                reactor.scram();
                yield true;
            }
            case RESET -> reactor.reset();
            case TOGGLE_XENON -> reactor.toggleXenon();
            case EXCHANGE -> reactor.exchange(player);
            case TOGGLE_INTERLOCK -> {
                if (!reactor.inspect().valid()) yield false;
                reactor.setInterlock(!reactor.interlock());
                yield true;
            }
        };
    }
}
