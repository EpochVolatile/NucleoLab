package com.nucleolab.fusionlab;

import com.nucleolab.NucleoLab;
import com.nucleolab.climate.SchoolNet;
import com.nucleolab.physics.fusionlab.WestPulseChallenge;
import com.nucleolab.physics.fusionlab.WestPulseChallenge.Grade;
import com.nucleolab.physics.fusionlab.WestPulseChallenge.Outcome;
import com.nucleolab.physics.fusionlab.WestPulseChallenge.Sample;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * Server-authoritative multiplayer sync for the WEST 60-second "Know When to Stop" fusion challenge.
 * Multiple players opening the same fusion console share one live discharge tick-for-tick:
 * one can monitor steady pulse duration while a partner watches cooling margin, and either can
 * trigger the controlled stop (including via the console's existing Stop button).
 */
public final class WestPulseNet {
    public static final int ACT_OPEN = 0, ACT_START = 1, ACT_STOP = 2, ACT_HEAT_DOWN = 3, ACT_HEAT_UP = 4, ACT_CLOSE = 5;
    public static volatile Consumer<Sync> clientOpener = s -> {};

    private record SiteKey(ResourceKey<Level> dim, BlockPos pos) {}

    private static final class SharedRun {
        final WestPulseChallenge.Session session = new WestPulseChallenge.Session();
        final Set<UUID> viewers = ConcurrentHashMap.newKeySet();
        boolean xpAwarded;
        int tickCounter;
    }

    private static final Map<SiteKey, SharedRun> RUNS = new ConcurrentHashMap<>();

    private WestPulseNet() {}

    public static void bind(IEventBus modBus) {
        modBus.addListener(WestPulseNet::register);
        NeoForge.EVENT_BUS.addListener(WestPulseNet::onServerTick);
    }

    public static void openFor(ServerPlayer player, BlockPos pos) {
        if (!SchoolNet.supportsUi(player)) return;
        var key = new SiteKey(player.serverLevel().dimension(), pos);
        var run = RUNS.computeIfAbsent(key, k -> new SharedRun());
        run.viewers.add(player.getUUID());
        send(player, pos, run.session, true);
    }

    /** Called by existing fusion console Stop buttons so stopping the hall preserves an active WEST run. */
    public static boolean activeStopFromConsole(ServerLevel level, BlockPos pos, ServerPlayer player) {
        var run = RUNS.get(new SiteKey(level.dimension(), pos));
        if (run == null || run.session.outcome() != Outcome.RUNNING) return false;
        boolean stopped = run.session.activeStop();
        if (stopped) {
            grantRunReward(level.getServer(), run, player);
            broadcast(level.getServer(), pos, run);
        }
        return stopped;
    }

    private static void register(RegisterPayloadHandlersEvent event) {
        var reg = event.registrar("1");
        reg.playToClient(Sync.TYPE, Sync.CODEC, (pkt, ctx) -> clientOpener.accept(pkt));
        reg.playToServer(Action.TYPE, Action.CODEC, (pkt, ctx) -> {
            if (ctx.player() instanceof ServerPlayer p) handle(p, pkt);
        });
    }

    private static void handle(ServerPlayer p, Action pkt) {
        var level = p.serverLevel();
        BlockPos pos = pkt.pos();
        if (!pos.equals(BlockPos.ZERO) && p.distanceToSqr(Vec3.atCenterOf(pos)) > 400) return;
        var key = new SiteKey(level.dimension(), pos);
        var run = RUNS.computeIfAbsent(key, k -> new SharedRun());
        if (pkt.action() == ACT_CLOSE) {
            run.viewers.remove(p.getUUID());
            return;
        }
        run.viewers.add(p.getUUID());
        switch (pkt.action()) {
            case ACT_OPEN -> send(p, pos, run.session, true);
            case ACT_START -> {
                run.session.start(level.getGameTime() ^ pos.asLong());
                run.xpAwarded = false;
                run.tickCounter = 0;
                broadcast(level.getServer(), pos, run);
            }
            case ACT_STOP -> {
                if (run.session.activeStop()) {
                    grantRunReward(level.getServer(), run, p);
                    broadcast(level.getServer(), pos, run);
                }
            }
            case ACT_HEAT_DOWN -> {
                run.session.adjustHeating(-0.5);
                broadcast(level.getServer(), pos, run);
            }
            case ACT_HEAT_UP -> {
                run.session.adjustHeating(0.5);
                broadcast(level.getServer(), pos, run);
            }
            default -> {}
        }
    }

    private static void onServerTick(ServerTickEvent.Post event) {
        if (RUNS.isEmpty()) return;
        var server = event.getServer();
        var it = RUNS.entrySet().iterator();
        while (it.hasNext()) {
            var entry = it.next();
            var key = entry.getKey();
            var run = entry.getValue();
            if (run.session.outcome() != Outcome.RUNNING) continue;
            run.tickCounter++;
            if (run.tickCounter % 5 != 0) continue; // 4 Hz smooth live telemetry (0.25 s step)
            Outcome before = run.session.outcome();
            run.session.step(0.25);
            if (before == Outcome.RUNNING && run.session.outcome() == Outcome.ACTIVE_STOP) {
                grantRunReward(server, run, null);
            }
            broadcast(server, key.pos(), run);
        }
    }

    private static void grantRunReward(MinecraftServer server, SharedRun run, ServerPlayer actor) {
        if (run.xpAwarded) return;
        Grade g = run.session.grade();
        if (g != Grade.S && g != Grade.A) return;
        run.xpAwarded = true;
        int xp = g == Grade.S ? 40 : 20;
        if (server != null) {
            for (UUID id : run.viewers) {
                var viewer = server.getPlayerList().getPlayer(id);
                if (viewer != null) viewer.giveExperiencePoints(xp);
            }
            if (actor != null && !run.viewers.contains(actor.getUUID())) {
                actor.giveExperiencePoints(xp);
            }
        }
    }

    private static void broadcast(MinecraftServer server, BlockPos pos, SharedRun run) {
        if (server == null) return;
        run.viewers.removeIf(id -> {
            var p = server.getPlayerList().getPlayer(id);
            if (p == null || !SchoolNet.supportsUi(p)) return true;
            if (!pos.equals(BlockPos.ZERO) && p.distanceToSqr(Vec3.atCenterOf(pos)) > 625) return true;
            send(p, pos, run.session, false);
            return false;
        });
    }

    private static void send(ServerPlayer p, BlockPos pos, WestPulseChallenge.Session s, boolean open) {
        List<Sample> hist = s.history();
        int n = hist.size();
        int[] sec = new int[n];
        int[] steady = new int[n];
        int[] margin = new int[n];
        int[] pfus = new int[n];
        int[] pnet = new int[n];
        for (int i = 0; i < n; i++) {
            var pt = hist.get(i);
            sec[i] = pt.second();
            steady[i] = (int) Math.round(pt.steadySeconds() * 10.0);
            margin[i] = (int) Math.round(pt.coolingMarginPct() * 10.0);
            pfus[i] = (int) Math.round(pt.fusionPowerMW() * 100.0);
            pnet[i] = (int) Math.round(pt.netPowerMW() * 10.0);
        }
        PacketDistributor.sendToPlayer(p, new Sync(
                pos, open, s.outcome().ordinal(), s.grade().ordinal(),
                (int) Math.round(s.elapsedSeconds() * 10.0),
                (int) Math.round(s.steadySeconds() * 10.0),
                (int) Math.round(s.preservedSeconds() * 10.0),
                (int) Math.round(s.bestSeconds() * 10.0),
                (int) Math.round(s.heatingMW() * 10.0),
                (int) Math.round(s.coolingMarginPct() * 10.0),
                (int) Math.round(s.divertorTempC() * 10.0),
                (int) Math.round(s.fusionPowerMW() * 100.0),
                (int) Math.round(s.wallPlugMW() * 10.0),
                (int) Math.round(s.netPowerMW() * 10.0),
                s.amberWarnSecond(), s.redWarnSecond(),
                sec, steady, margin, pfus, pnet
        ));
    }

    public record Sync(
            BlockPos pos, boolean open, int outcome, int grade,
            int elapsedDeci, int steadyDeci, int preservedDeci, int bestDeci,
            int heatDeci, int marginDeci, int tempDeci,
            int fusionCenti, int wallDeci, int netDeci,
            int amberWarnSec, int redWarnSec,
            int[] histSec, int[] histSteadyDeci, int[] histMarginDeci, int[] histFusCenti, int[] histNetDeci
    ) implements CustomPacketPayload {
        public static final Type<Sync> TYPE = new Type<>(NucleoLab.id("west_pulse_sync"));
        public static final StreamCodec<FriendlyByteBuf, Sync> CODEC = StreamCodec.of(
                (buf, m) -> {
                    buf.writeBlockPos(m.pos);
                    buf.writeBoolean(m.open);
                    buf.writeVarInt(m.outcome);
                    buf.writeVarInt(m.grade);
                    buf.writeVarInt(m.elapsedDeci);
                    buf.writeVarInt(m.steadyDeci);
                    buf.writeVarInt(m.preservedDeci);
                    buf.writeVarInt(m.bestDeci);
                    buf.writeVarInt(m.heatDeci);
                    buf.writeVarInt(m.marginDeci);
                    buf.writeVarInt(m.tempDeci);
                    buf.writeVarInt(m.fusionCenti);
                    buf.writeVarInt(m.wallDeci);
                    buf.writeVarInt(m.netDeci);
                    buf.writeVarInt(m.amberWarnSec);
                    buf.writeVarInt(m.redWarnSec);
                    int n = Math.min(64, m.histSec.length);
                    buf.writeVarInt(n);
                    for (int i = 0; i < n; i++) {
                        buf.writeVarInt(m.histSec[i]);
                        buf.writeVarInt(m.histSteadyDeci[i]);
                        buf.writeVarInt(m.histMarginDeci[i]);
                        buf.writeVarInt(m.histFusCenti[i]);
                        buf.writeVarInt(m.histNetDeci[i]);
                    }
                },
                buf -> {
                    BlockPos pos = buf.readBlockPos();
                    boolean open = buf.readBoolean();
                    int outcome = buf.readVarInt(), grade = buf.readVarInt();
                    int elapsed = buf.readVarInt(), steady = buf.readVarInt(), preserved = buf.readVarInt(), best = buf.readVarInt();
                    int heat = buf.readVarInt(), margin = buf.readVarInt(), temp = buf.readVarInt();
                    int fus = buf.readVarInt(), wall = buf.readVarInt(), net = buf.readVarInt();
                    int amber = buf.readVarInt(), red = buf.readVarInt();
                    int n = Math.clamp(buf.readVarInt(), 0, 64);
                    int[] hs = new int[n], hst = new int[n], hm = new int[n], hf = new int[n], hn = new int[n];
                    for (int i = 0; i < n; i++) {
                        hs[i] = buf.readVarInt();
                        hst[i] = buf.readVarInt();
                        hm[i] = buf.readVarInt();
                        hf[i] = buf.readVarInt();
                        hn[i] = buf.readVarInt();
                    }
                    return new Sync(pos, open, outcome, grade, elapsed, steady, preserved, best,
                            heat, margin, temp, fus, wall, net, amber, red, hs, hst, hm, hf, hn);
                }
        );
        @Override public Type<Sync> type() { return TYPE; }
    }

    public record Action(BlockPos pos, int action) implements CustomPacketPayload {
        public static final Type<Action> TYPE = new Type<>(NucleoLab.id("west_pulse_act"));
        public static final StreamCodec<FriendlyByteBuf, Action> CODEC = StreamCodec.of(
                (buf, m) -> { buf.writeBlockPos(m.pos); buf.writeVarInt(m.action); },
                buf -> new Action(buf.readBlockPos(), buf.readVarInt())
        );
        @Override public Type<Action> type() { return TYPE; }
    }
}
