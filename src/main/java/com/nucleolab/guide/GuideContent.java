package com.nucleolab.guide;

import com.nucleolab.NucleoLab;
import java.util.function.Supplier;
import java.util.Set;
import java.util.List;
import com.mojang.serialization.Codec;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredItem;

public final class GuideContent {
    public static final ResourceLocation FIELD_NOTES = NucleoLab.id("field_notes");
    public static final DeferredItem<LabNotebookItem> NOTEBOOK =
            NucleoLab.ITEMS.register("lab_notebook", LabNotebookItem::new);
    public static final DeferredItem<QuestBookItem> QUEST_BOOK =
            NucleoLab.ITEMS.register("quest_book", QuestBookItem::new);
    public static final Supplier<AttachmentType<PlayerDiscoveryData>> DISCOVERY =
            NucleoLab.ATTACHMENTS.register("discovery", () -> AttachmentType.builder(PlayerDiscoveryData::empty)
                    .serialize(PlayerDiscoveryData.CODEC).copyOnDeath().build());

    public static final Supplier<AttachmentType<QuizProgress>> QUIZ =
            NucleoLab.ATTACHMENTS.register("quiz", () -> AttachmentType.builder(QuizProgress::empty)
                    .serialize(QuizProgress.CODEC).copyOnDeath().build());

    public static final Supplier<AttachmentType<Set<String>>> INSPECTED =
            NucleoLab.ATTACHMENTS.register("inspected", () -> AttachmentType.<Set<String>>builder(() -> Set.of())
                    .serialize(Codec.STRING.listOf().xmap(Set::copyOf, List::copyOf)).copyOnDeath().build());

    public static final Supplier<AttachmentType<DrillProgress>> DRILL =
            NucleoLab.ATTACHMENTS.register("drill", () -> AttachmentType.builder(DrillProgress::empty)
                    .serialize(DrillProgress.CODEC).copyOnDeath().build());
    public static final Supplier<AttachmentType<Boolean>> MEDAL_ISSUED =
            NucleoLab.ATTACHMENTS.register("medal_issued", () -> AttachmentType.builder(() -> false)
                    .serialize(Codec.BOOL).copyOnDeath().build());

    private GuideContent() {}

    public static void register(IEventBus bus) {
        bus.addListener(GuideContent::payloads);
        QuestNet.bind(bus);
        NeoForge.EVENT_BUS.addListener(GuideProgress::changed);
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent event) -> {
            GuideProgress.joined(event.getEntity());
            if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer sp) QuestNet.grantStarterBook(sp);
        });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerRespawnEvent event) -> GuideProgress.joined(event.getEntity()));
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerChangedDimensionEvent event) -> GuideProgress.joined(event.getEntity()));
    }

    private static void payloads(RegisterPayloadHandlersEvent event) {
        event.registrar("4").playToClient(SyncDiscoveryPayload.TYPE, SyncDiscoveryPayload.CODEC, (packet, context) -> {
            context.player().setData(DISCOVERY, packet.data());
            NeoForge.EVENT_BUS.post(new SyncDiscoveryPayload.Received(packet));
        });
    }
}
