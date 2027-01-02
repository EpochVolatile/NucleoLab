package com.nucleolab.climate;

import com.nucleolab.NucleoLab;
import com.nucleolab.physics.climate.Atmosphere;
import com.nucleolab.radiation.RadiationContent;
import com.nucleolab.team.Collective;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.Level;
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
    public static final int ACT_CHAL_OPEN = 22, ACT_CHAL_EXIT = 23, ACT_CHAL_SOLO = 24;
    public static final int ACT_CHAL_SET_LEAD = 25, ACT_CHAL_SET_SOURCE = 26;
    public static final int ACT_CHAL_RETEST = 27, ACT_CHAL_GUESS_LEAD = 28, ACT_CHAL_GUESS_SOURCE = 29;
    public static final int ACT_BOARD_ROD = 30, ACT_BOARD_MOD = 31, ACT_BOARD_SCREEN = 32;

    public static final int STUDY_METER_RAW = 1024;
    public static final int STUDY_METER_TOOL = 2048;
    public static final int STUDY_METER_LEAD = 8192;

    public static final int CHAL_OFF = 0, CHAL_IDLE = 1, CHAL_ARMED = 2, CHAL_RETEST_100 = 3, CHAL_RETEST_7 = 4;
    public static final int CHAL_WIN_LEAD = 5, CHAL_WIN_SOURCE = 6, CHAL_MISS_LEAD = 7, CHAL_MISS_SOURCE = 8;

    private record DeskKey(ResourceKey<Level> dim, BlockPos pos) {}
    private static final class LeadChallenge {
        int phase; // 0=idle, 1=armed, 2=retested, 3=revealed
        boolean wasLead;
        boolean lastWin;
        UUID setterId;
        int viewCode() {
            return switch (phase) {
                case 1 -> CHAL_ARMED;
                case 2 -> wasLead ? CHAL_RETEST_100 : CHAL_RETEST_7;
                case 3 -> lastWin ? (wasLead ? CHAL_WIN_LEAD : CHAL_WIN_SOURCE) : (wasLead ? CHAL_MISS_LEAD : CHAL_MISS_SOURCE);
                default -> CHAL_IDLE;
            };
        }
    }
    private static final Map<DeskKey, LeadChallenge> CHALLENGES = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> CHAL_WINS = new ConcurrentHashMap<>();

    /** Pure-Java readout & button view state for the Geiger Desk, strictly decoupled from permanent credits. */
    public record MeterFace(int reading, boolean leadWall, boolean rawSelected, boolean leadSelected) {
        public static MeterFace of(String feedback, int shieldReading) {
            boolean isRaw = "unshielded".equals(feedback) || "unshielded_credited".equals(feedback);
            boolean isLead = "shielded".equals(feedback) || "shielded_first".equals(feedback);
            int reading = isLead ? shieldReading : isRaw ? 100 : -1;
            return new MeterFace(reading, isLead, isRaw, isLead);
        }
    }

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
        sendOpen(p, mode, pos, mentorId, villageGrade, feedback, CHAL_OFF);
    }

    public static void sendOpen(ServerPlayer p, int mode, BlockPos pos, int mentorId, int villageGrade, String feedback, int chalView) {
        if (!supportsUi(p)) return;
        var data = ClimateData.get(p.serverLevel());
        int lessons = Collective.refresh(p).lessons();
        int study = data.study(p.getUUID());
        int shield = (int) Atmosphere.shieldReading();
        String team = teamSummary(p);
        String screen = mode == MODE_BOARD || mode == MODE_MENTOR ? screeningSummary(p) : "";
        int wins = CHAL_WINS.getOrDefault(p.getUUID(), 0);
        boolean armed = mode == MODE_METER && isChallengeArmed(p.serverLevel().dimension(), pos);
        int effectiveChal = chalView == CHAL_OFF && armed ? -1 : chalView;
        PacketDistributor.sendToPlayer(p, new Open(mode, pos, mentorId, lessons, study, villageGrade, shield, feedback, team, screen, effectiveChal, wins));
    }

    private static boolean isChallengeArmed(ResourceKey<Level> dim, BlockPos pos) {
        var c = CHALLENGES.get(new DeskKey(dim, pos));
        return c != null && c.phase == 1;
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
                d.study(p.getUUID(), STUDY_METER_RAW);
                if ((d.study(p.getUUID()) & STUDY_METER_TOOL) == 0) {
                    d.study(p.getUUID(), STUDY_METER_TOOL);
                    ItemHandlerHelper.giveItemToPlayer(p, RadiationContent.GEIGER.toStack());
                }
                boolean awarded = false;
                if ((d.study(p.getUUID()) & STUDY_METER_LEAD) != 0) {
                    awarded = School.learnQuiet(p, 2);
                }
                sendOpen(p, MODE_METER, pkt.pos(), -1, 0, awarded ? "unshielded_credited" : "unshielded", CHAL_OFF);
            }
            case ACT_METER_LEAD -> {
                if (u.kind != ClimateContent.Kind.METER) return;
                d.study(p.getUUID(), STUDY_METER_LEAD);
                if ((d.study(p.getUUID()) & STUDY_METER_TOOL) == 0) {
                    d.study(p.getUUID(), STUDY_METER_TOOL);
                    ItemHandlerHelper.giveItemToPlayer(p, RadiationContent.GEIGER.toStack());
                }
                if ((d.study(p.getUUID()) & STUDY_METER_RAW) != 0) {
                    School.learnQuiet(p, 2);
                    sendOpen(p, MODE_METER, pkt.pos(), -1, 0, "shielded", CHAL_OFF);
                } else {
                    sendOpen(p, MODE_METER, pkt.pos(), -1, 0, "shielded_first", CHAL_OFF);
                }
            }
            case ACT_CHAL_OPEN -> {
                if (u.kind != ClimateContent.Kind.METER) return;
                var ch = CHALLENGES.computeIfAbsent(new DeskKey(l.dimension(), pkt.pos()), k -> new LeadChallenge());
                sendOpen(p, MODE_METER, pkt.pos(), -1, 0, ch.phase == 1 ? "chal_armed" : "chal_ready", ch.viewCode());
            }
            case ACT_CHAL_EXIT -> {
                if (u.kind != ClimateContent.Kind.METER) return;
                sendOpen(p, MODE_METER, pkt.pos(), -1, 0, "", CHAL_OFF);
            }
            case ACT_CHAL_SOLO, ACT_CHAL_SET_LEAD, ACT_CHAL_SET_SOURCE -> {
                if (u.kind != ClimateContent.Kind.METER) return;
                var ch = CHALLENGES.computeIfAbsent(new DeskKey(l.dimension(), pkt.pos()), k -> new LeadChallenge());
                ch.phase = 1;
                ch.lastWin = false;
                if (pkt.action() == ACT_CHAL_SOLO) {
                    ch.wasLead = ThreadLocalRandom.current().nextBoolean();
                    ch.setterId = null;
                    sendOpen(p, MODE_METER, pkt.pos(), -1, 0, "chal_armed", ch.viewCode());
                } else {
                    ch.wasLead = pkt.action() == ACT_CHAL_SET_LEAD;
                    ch.setterId = p.getUUID();
                    sendOpen(p, MODE_METER, pkt.pos(), -1, 0, "chal_coop_set", ch.viewCode());
                }
            }
            case ACT_CHAL_RETEST -> {
                if (u.kind != ClimateContent.Kind.METER) return;
                var ch = CHALLENGES.get(new DeskKey(l.dimension(), pkt.pos()));
                if (ch == null || ch.phase != 1) return;
                ch.phase = 2;
                sendOpen(p, MODE_METER, pkt.pos(), -1, 0, ch.wasLead ? "chal_retest_high" : "chal_retest_low", ch.viewCode());
            }
            case ACT_CHAL_GUESS_LEAD, ACT_CHAL_GUESS_SOURCE -> {
                if (u.kind != ClimateContent.Kind.METER) return;
                var ch = CHALLENGES.get(new DeskKey(l.dimension(), pkt.pos()));
                if (ch == null || (ch.phase != 1 && ch.phase != 2)) return;
                boolean guessLead = pkt.action() == ACT_CHAL_GUESS_LEAD;
                ch.lastWin = (guessLead == ch.wasLead);
                ch.phase = 3;
                if (ch.lastWin && !p.getUUID().equals(ch.setterId)) {
                    CHAL_WINS.merge(p.getUUID(), 1, Integer::sum);
                    p.giveExperiencePoints(15);
                }
                sendOpen(p, MODE_METER, pkt.pos(), -1, 0,
                        ch.lastWin ? (ch.wasLead ? "chal_win_lead" : "chal_win_source")
                                : (ch.wasLead ? "chal_miss_lead" : "chal_miss_source"),
                        ch.viewCode());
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
                       int shieldReading, String feedback, String teamName, String screenInfo,
                       int chalView, int chalWins) implements CustomPacketPayload {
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
                    buf.writeVarInt(m.chalView);
                    buf.writeVarInt(m.chalWins);
                },
                buf -> new Open(buf.readVarInt(), buf.readBlockPos(), buf.readVarInt(), buf.readVarInt(),
                        buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                        buf.readUtf(64), buf.readUtf(64), buf.readUtf(64),
                        buf.readVarInt(), buf.readVarInt())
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
