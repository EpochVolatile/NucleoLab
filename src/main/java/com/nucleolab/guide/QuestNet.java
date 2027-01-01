package com.nucleolab.guide;

import com.mojang.serialization.Codec;
import com.nucleolab.NucleoLab;
import com.nucleolab.climate.SchoolNet;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Server-authoritative Quest Book state & reward sync, with zero client imports in common code. */
public final class QuestNet {
    public static final int ACT_OPEN = 0, ACT_SCAN = 1, ACT_CLAIM = 2;
    public static volatile Consumer<Sync> clientOpener = s -> {};

    public static final Supplier<AttachmentType<Long>> STATE = NucleoLab.ATTACHMENTS.register("quest_state", () ->
            AttachmentType.builder(() -> 0L).serialize(Codec.LONG).copyOnDeath().build());

    public static final Supplier<AttachmentType<Boolean>> BOOK_ISSUED = NucleoLab.ATTACHMENTS.register("quest_book_issued", () ->
            AttachmentType.builder(() -> false).serialize(Codec.BOOL).copyOnDeath().build());

    private QuestNet() {}

    public static void bind(IEventBus bus) {
        bus.addListener(QuestNet::register);
    }

    public static int completed(ServerPlayer p) {
        return (int) (p.getData(STATE) & 0xFFFFFFFFL);
    }

    public static int claimed(ServerPlayer p) {
        return (int) ((p.getData(STATE) >>> 32) & 0xFFFFFFFFL);
    }

    private static void save(ServerPlayer p, int completedMask, int claimedMask) {
        long packed = (((long) claimedMask) << 32) | (completedMask & 0xFFFFFFFFL);
        p.setData(STATE, packed);
    }

    public static void grantStarterBook(ServerPlayer p) {
        if (!SchoolNet.supportsUi(p)) return;
        if (Boolean.TRUE.equals(p.getData(BOOK_ISSUED))) return;
        p.setData(BOOK_ISSUED, true);
        if (p.getInventory().countItem(GuideContent.QUEST_BOOK.get()) == 0) {
            ItemHandlerHelper.giveItemToPlayer(p, GuideContent.QUEST_BOOK.toStack());
        }
    }

    public static void open(ServerPlayer p) {
        if (!SchoolNet.supportsUi(p)) return;
        int done = QuestCatalog.evaluate(p, completed(p));
        int got = claimed(p);
        save(p, done, got);
        PacketDistributor.sendToPlayer(p, new Sync(done, got, true));
    }

    private static void register(RegisterPayloadHandlersEvent event) {
        var reg = event.registrar("1");
        reg.playToClient(Sync.TYPE, Sync.CODEC, (pkt, ctx) -> clientOpener.accept(pkt));
        reg.playToServer(Action.TYPE, Action.CODEC, (pkt, ctx) -> {
            if (ctx.player() instanceof ServerPlayer p) handle(p, pkt);
        });
    }

    private static void handle(ServerPlayer p, Action pkt) {
        int done = QuestCatalog.evaluate(p, completed(p));
        int got = claimed(p);
        if (pkt.action() == ACT_CLAIM && pkt.questIndex() >= 0 && pkt.questIndex() < QuestCatalog.QUESTS.size()) {
            int bit = 1 << pkt.questIndex();
            if ((done & bit) != 0 && (got & bit) == 0) {
                got |= bit;
                ItemHandlerHelper.giveItemToPlayer(p, QuestCatalog.QUESTS.get(pkt.questIndex()).rewardStack());
                p.giveExperiencePoints(25);
            }
        }
        save(p, done, got);
        PacketDistributor.sendToPlayer(p, new Sync(done, got, pkt.action() == ACT_OPEN));
    }

    public record Sync(int completedMask, int claimedMask, boolean open) implements CustomPacketPayload {
        public static final Type<Sync> TYPE = new Type<>(NucleoLab.id("quest_sync"));
        public static final StreamCodec<FriendlyByteBuf, Sync> CODEC = StreamCodec.of(
                (buf, m) -> { buf.writeInt(m.completedMask); buf.writeInt(m.claimedMask); buf.writeBoolean(m.open); },
                buf -> new Sync(buf.readInt(), buf.readInt(), buf.readBoolean())
        );
        @Override public Type<Sync> type() { return TYPE; }
    }

    public record Action(int action, int questIndex) implements CustomPacketPayload {
        public static final Type<Action> TYPE = new Type<>(NucleoLab.id("quest_act"));
        public static final StreamCodec<FriendlyByteBuf, Action> CODEC = StreamCodec.of(
                (buf, m) -> { buf.writeVarInt(m.action); buf.writeVarInt(m.questIndex); },
                buf -> new Action(buf.readVarInt(), buf.readVarInt())
        );
        @Override public Type<Action> type() { return TYPE; }
    }
}
