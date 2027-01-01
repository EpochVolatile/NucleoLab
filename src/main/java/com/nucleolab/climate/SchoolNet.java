package com.nucleolab.climate;

import com.nucleolab.NucleoLab;
import com.nucleolab.physics.climate.Atmosphere;
import com.nucleolab.radiation.RadiationContent;
import com.nucleolab.team.Collective;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Interactive classroom and mentor GUI payloads, with zero client imports in common code. */
public final class SchoolNet {
    public static final int MODE_MENTOR = 0, MODE_PODIUM = 1, MODE_TRACK = 2, MODE_METER = 3, MODE_BOARD = 4;
    public static final int ACT_CLAIM = 1, ACT_TRADE = 2;
    public static final int ACT_TRACK_ALPHA = 10, ACT_TRACK_BETA = 11, ACT_TRACK_GAMMA = 12;
    public static final int ACT_METER_RAW = 20, ACT_METER_LEAD = 21;
    public static final int ACT_BOARD_ROD = 30, ACT_BOARD_MOD = 31, ACT_BOARD_SCREEN = 32;

    public static volatile Consumer<Open> clientOpener = open -> {};

    private SchoolNet() {}

    public static void bind(IEventBus bus) {
        bus.addListener(SchoolNet::register);
    }

    public static boolean supportsUi(ServerPlayer p) {
        if (p == null || p.connection == null) return false;
        if (p instanceof net.neoforged.neoforge.common.util.FakePlayer) return false;
        if (p.server != null && "GameTestServer".equals(p.server.getClass().getSimpleName())) return false;
        return p.connection.getConnection().isConnected() && p.connection.hasChannel(Open.TYPE);
    }

    public static void sendOpen(ServerPlayer p, int mode, BlockPos pos, int mentorId, int villageGrade, String feedback) {
        if (!supportsUi(p)) return;
        var data = ClimateData.get(p.serverLevel());
        int lessons = Collective.refresh(p).lessons();
        int study = data.study(p.getUUID());
        int shield = (int) Atmosphere.shieldReading();
        String team = teamSummary(p);
        String screen = mode == MODE_BOARD || mode == MODE_MENTOR ? screeningSummary(p) : "";
        PacketDistributor.sendToPlayer(p, new Open(mode, pos, mentorId, lessons, study, villageGrade, shield, feedback, team, screen));
    }

    private static String teamSummary(ServerPlayer p) {
        var team = com.nucleolab.team.ResearchData.get(p.serverLevel()).roster.team(p.getUUID());
        return team == null ? "" : team.name();
    }

    private static String screeningSummary(ServerPlayer p) {
        var v = p.getData(com.nucleolab.oncology.Vitals.LAST);
        return Math.round(v.risk()) + "/100";
    }

    private static void register(RegisterPayloadHandlersEvent event) {
        var reg = event.registrar("1");
        reg.playToClient(Open.TYPE, Open.CODEC, (pkt, ctx) -> clientOpener.accept(pkt));
        reg.playToServer(Action.TYPE, Action.CODEC, (pkt, ctx) -> {
            if (ctx.player() instanceof ServerPlayer p) handle(p, pkt);
        });
    }

    private static void handle(ServerPlayer p, Action pkt) {
        var l = p.serverLevel();
        if (pkt.mode() == MODE_MENTOR) {
            if (!(l.getEntity(pkt.mentorId()) instanceof Villager v) || !School.mentor(v) || p.distanceToSqr(v) > 100) return;
            if (pkt.action() == ACT_CLAIM) {
                boolean claimed = School.claimRewards(p);
                sendOpen(p, MODE_MENTOR, v.blockPosition(), v.getId(), 0, claimed ? "claimed" : "nothing_new");
            } else if (pkt.action() == ACT_TRADE) {
                v.setTradingPlayer(p);
                v.openTradingScreen(p, v.getDisplayName(), v.getVillagerData().getLevel());
            }
            return;
        }
        if (p.distanceToSqr(Vec3.atCenterOf(pkt.pos())) > 100) return;
        if (!(l.getBlockEntity(pkt.pos()) instanceof ClimateUnit u)) return;
        var d = ClimateData.get(l);
        switch (pkt.action()) {
            case ACT_TRACK_ALPHA -> {
                if (u.kind != ClimateContent.Kind.TRACK) return;
                for (int i = 0; i < 11; i++)
                    l.sendParticles(ParticleTypes.CLOUD, pkt.pos().getX() + .1 + i * .08, pkt.pos().getY() + .8, pkt.pos().getZ() + .5, 2, .01, .01, .01, 0);
                d.study(p.getUUID(), 512);
                School.learnQuiet(p, 1);
                sendOpen(p, MODE_TRACK, pkt.pos(), -1, 0, "track_ok");
            }
            case ACT_TRACK_BETA, ACT_TRACK_GAMMA -> {
                if (u.kind != ClimateContent.Kind.TRACK) return;
                d.study(p.getUUID(), 512);
                sendOpen(p, MODE_TRACK, pkt.pos(), -1, 0, "track_wrong");
            }
            case ACT_METER_RAW -> {
                if (u.kind != ClimateContent.Kind.METER) return;
                d.study(p.getUUID(), 1024);
                if ((d.study(p.getUUID()) & 2048) == 0) {
                    d.study(p.getUUID(), 2048);
                    ItemHandlerHelper.giveItemToPlayer(p, RadiationContent.GEIGER.toStack());
                }
                sendOpen(p, MODE_METER, pkt.pos(), -1, 0, "unshielded");
            }
            case ACT_METER_LEAD -> {
                if (u.kind != ClimateContent.Kind.METER) return;
                d.study(p.getUUID(), 1024);
                if ((d.study(p.getUUID()) & 2048) == 0) {
                    d.study(p.getUUID(), 2048);
                    ItemHandlerHelper.giveItemToPlayer(p, RadiationContent.GEIGER.toStack());
                }
                School.learnQuiet(p, 2);
                sendOpen(p, MODE_METER, pkt.pos(), -1, 0, "shielded");
            }
            case ACT_BOARD_ROD -> {
                if (u.kind != ClimateContent.Kind.BOARD) return;
                d.study(p.getUUID(), 4096);
                sendOpen(p, MODE_BOARD, pkt.pos(), -1, 0, "quiz_wrong");
            }
            case ACT_BOARD_MOD -> {
                if (u.kind != ClimateContent.Kind.BOARD) return;
                d.study(p.getUUID(), 4096);
                School.learnQuiet(p, 4);
                sendOpen(p, MODE_BOARD, pkt.pos(), -1, 0, "quiz_ok");
            }
            case ACT_BOARD_SCREEN -> {
                if (u.kind != ClimateContent.Kind.BOARD) return;
                com.nucleolab.oncology.Screening.board(p, pkt.pos());
                sendOpen(p, MODE_BOARD, pkt.pos(), -1, 0, "screened");
            }
            default -> {}
        }
    }

    public record Open(int mode, BlockPos pos, int mentorId, int lessons, int study, int villageGrade,
                       int shieldReading, String feedback, String teamName, String screenInfo) implements CustomPacketPayload {
        public static final Type<Open> TYPE = new Type<>(NucleoLab.id("school_ui"));
        public static final StreamCodec<FriendlyByteBuf, Open> CODEC = StreamCodec.of(
                (buf, m) -> {
                    buf.writeVarInt(m.mode);
                    buf.writeBlockPos(m.pos);
                    buf.writeVarInt(m.mentorId);
                    buf.writeVarInt(m.lessons);
                    buf.writeVarInt(m.study);
                    buf.writeVarInt(m.villageGrade);
                    buf.writeVarInt(m.shieldReading);
                    buf.writeUtf(m.feedback, 64);
                    buf.writeUtf(m.teamName, 64);
                    buf.writeUtf(m.screenInfo, 64);
                },
                buf -> new Open(buf.readVarInt(), buf.readBlockPos(), buf.readVarInt(), buf.readVarInt(),
                        buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                        buf.readUtf(64), buf.readUtf(64), buf.readUtf(64))
        );
        @Override public Type<Open> type() { return TYPE; }
    }

    public record Action(int mode, BlockPos pos, int mentorId, int action) implements CustomPacketPayload {
        public static final Type<Action> TYPE = new Type<>(NucleoLab.id("school_act"));
        public static final StreamCodec<FriendlyByteBuf, Action> CODEC = StreamCodec.of(
                (buf, m) -> {
                    buf.writeVarInt(m.mode);
                    buf.writeBlockPos(m.pos);
                    buf.writeVarInt(m.mentorId);
                    buf.writeVarInt(m.action);
                },
                buf -> new Action(buf.readVarInt(), buf.readBlockPos(), buf.readVarInt(), buf.readVarInt())
        );
        @Override public Type<Action> type() { return TYPE; }
    }
}
