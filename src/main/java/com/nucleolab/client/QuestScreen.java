package com.nucleolab.client;

import com.nucleolab.guide.QuestCatalog;
import com.nucleolab.guide.QuestNet;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

import static com.nucleolab.client.LabUi.*;

/**
 * Interactive FTB-Quests-style Guided Progression Screen showing 7 chapters, connected quest nodes,
 * clear "What to do now" instructions, one-click 3x3 Recipe Viewer jump, and milestone rewards.
 */
public final class QuestScreen extends Screen {
    static final KeyMapping OPEN_KEY = new KeyMapping("quest.nucleolab.key", GLFW.GLFW_KEY_J, "key.categories.inventory");
    private int completedMask, claimedMask;
    private int chapter, selectedQuest;
    private int left, top, w, h;
    private ItemStack hoveredStack;

    private QuestScreen(int completedMask, int claimedMask) {
        super(tr("title"));
        this.completedMask = completedMask;
        this.claimedMask = claimedMask;
        this.selectedQuest = QuestCatalog.nextRecommended(completedMask);
        this.chapter = QuestCatalog.QUESTS.get(selectedQuest).chapter();
    }

    public static void bind() {
        QuestNet.clientOpener = pkt -> {
            var mc = Minecraft.getInstance();
            if (mc.screen instanceof QuestScreen current) {
                current.completedMask = pkt.completedMask();
                current.claimedMask = pkt.claimedMask();
                current.rebuildWidgets();
            } else if (pkt.open()) {
                mc.setScreen(new QuestScreen(pkt.completedMask(), pkt.claimedMask()));
            }
        };
    }

    public static void requestOpen() {
        PacketDistributor.sendToServer(new QuestNet.Action(QuestNet.ACT_OPEN, -1));
    }

    static void hotkey(ClientTickEvent.Post ignored) {
        var mc = Minecraft.getInstance();
        while (OPEN_KEY.consumeClick()) {
            if (mc.player != null && mc.screen == null) requestOpen();
        }
    }

    private static Component tr(String key, Object... args) {
        return Component.translatable("quest.nucleolab." + key, args);
    }

    @Override public boolean isPauseScreen() { return false; }

    @Override public void renderBackground(GuiGraphics g, int mx, int my, float partial) {
        renderTransparentBackground(g);
    }

    private List<QuestCatalog.Quest> chapterQuests(int ch) {
        return QuestCatalog.QUESTS.stream().filter(q -> q.chapter() == ch).toList();
    }

    private int chapterDone(int ch) {
        int n = 0;
        for (var q : chapterQuests(ch)) if ((completedMask & (1 << q.index())) != 0) n++;
        return n;
    }

    @Override protected void init() {
        w = Math.min(466, width - 12);
        h = Math.min(266, height - 12);
        left = (width - w) / 2;
        top = (height - h) / 2;

        // Top action bar: Recipe Browser, Scan Inventory, Close
        addRenderableWidget(new LabButton(left + w - 188, top + 3, 76, 17, tr("btn_recipes"), false, b -> {
            var q = QuestCatalog.QUESTS.get(selectedQuest);
            RecipeGuideScreen.openFor(new ItemStack(q.targetItem()));
        }));
        addRenderableWidget(new LabButton(left + w - 108, top + 3, 76, 17, tr("btn_scan"), false, b ->
                PacketDistributor.sendToServer(new QuestNet.Action(QuestNet.ACT_SCAN, selectedQuest))));
        addRenderableWidget(new LabButton(left + w - 28, top + 3, 20, 17, Component.literal("×"), false, b -> onClose()));

        // Left sidebar: 7 chapters
        int chW = 114;
        for (int i = 0; i < QuestCatalog.CHAPTERS.size(); i++) {
            int chIdx = i;
            var ch = QuestCatalog.CHAPTERS.get(i);
            int done = chapterDone(i);
            int total = chapterQuests(i).size();
            var label = Component.literal((i + 1) + ". ").append(tr("ch." + ch.id()))
                    .append(Component.literal(" " + done + "/" + total));
            addRenderableWidget(new LabButton(left + 8, top + 40 + i * 30, chW, 26, label, false, b -> {
                chapter = chIdx;
                var list = chapterQuests(chIdx);
                if (!list.isEmpty()) selectedQuest = list.getFirst().index();
                rebuildWidgets();
            }).selected(chapter == i));
        }

        // Right panel bottom buttons for selected quest
        var q = QuestCatalog.QUESTS.get(selectedQuest);
        boolean done = (completedMask & (1 << q.index())) != 0;
        boolean claimed = (claimedMask & (1 << q.index())) != 0;
        int rx = left + 258, rw = w - 266;
        addRenderableWidget(new LabButton(rx + 6, top + h - 54, rw - 12, 20, tr("btn_view_craft"), false, b ->
                RecipeGuideScreen.openFor(new ItemStack(q.targetItem()))));

        Component claimLabel = claimed ? tr("btn_claimed") : done ? tr("btn_claim") : tr("btn_check");
        var claimBtn = addRenderableWidget(new LabButton(rx + 6, top + h - 30, rw - 12, 20, claimLabel, false, b -> {
            if (done && !claimed) PacketDistributor.sendToServer(new QuestNet.Action(QuestNet.ACT_CLAIM, q.index()));
            else PacketDistributor.sendToServer(new QuestNet.Action(QuestNet.ACT_SCAN, q.index()));
        }));
        claimBtn.active = !claimed;
        claimBtn.selected(done && !claimed);
    }

    @Override public void render(GuiGraphics g, int mx, int my, float partial) {
        super.render(g, mx, my, partial);
        hoveredStack = null;

        panel(g, left, top, w, h);
        int totalDone = Integer.bitCount(completedMask & ((1 << QuestCatalog.QUESTS.size()) - 1));
        fit(g, font, tr("title"), left + 10, top + 7, 130, CYAN);
        fit(g, font, tr("overall", totalDone, QuestCatalog.QUESTS.size()), left + 144, top + 7, 120,
                totalDone == QuestCatalog.QUESTS.size() ? GREEN : GOLD);
        bar(g, left + 10, top + 26, w - 20, totalDone / (double) QuestCatalog.QUESTS.size(),
                totalDone == QuestCatalog.QUESTS.size() ? GREEN : CYAN);

        // Center connected quest node tree
        int cx = left + 128, cy = top + 40, cw = 124, ch = h - 48;
        g.fill(cx, cy, cx + cw, cy + ch, INK);
        g.renderOutline(cx, cy, cw, ch, LINE);

        var list = chapterQuests(chapter);
        int recommended = QuestCatalog.nextRecommended(completedMask);
        fit(g, font, tr("ch." + QuestCatalog.CHAPTERS.get(chapter).id()), cx + 8, cy + 7, cw - 16, GOLD);

        int nodeX = cx + 12;
        for (int i = 0; i < list.size(); i++) {
            var q = list.get(i);
            int ny = cy + 26 + i * 48;
            if (i + 1 < list.size()) {
                int lineColor = (completedMask & (1 << q.index())) != 0 ? GREEN : LINE;
                g.fill(nodeX + 12, ny + 34, nodeX + 14, ny + 48, lineColor);
            }
            boolean done = (completedMask & (1 << q.index())) != 0;
            boolean claimed = (claimedMask & (1 << q.index())) != 0;
            boolean isRec = q.index() == recommended;
            boolean isSel = q.index() == selectedQuest;
            int border = isSel ? CYAN : done ? (claimed ? GREEN : CYAN) : isRec ? GOLD : LINE;
            int bg = isSel ? 0xff1e4359 : done ? 0xff112e2a : isRec ? 0xff292313 : 0xff0d1d2b;
            g.fill(nodeX, ny, nodeX + cw - 24, ny + 34, bg);
            g.renderOutline(nodeX, ny, cw - 24, 34, border);
            ItemStack icon = new ItemStack(q.targetItem());
            g.renderItem(icon, nodeX + 5, ny + 9);
            if (mx >= nodeX + 5 && mx < nodeX + 21 && my >= ny + 9 && my < ny + 25) hoveredStack = icon;
            fit(g, font, tr(q.id() + ".title"), nodeX + 26, ny + 6, cw - 54, isSel ? CYAN : PAPER);
            Component tag = claimed ? tr("state.done") : done ? tr("state.claim") : isRec ? tr("state.next") : tr("state.todo");
            int tagColor = claimed ? GREEN : done ? CYAN : isRec ? GOLD : MUTED;
            fit(g, font, tag, nodeX + 26, ny + 19, cw - 54, tagColor);
        }

        // Right detail panel
        int rx = left + 258, ry = top + 40, rw = w - 266, rh = h - 48;
        g.fill(rx, ry, rx + rw, ry + rh, INK);
        g.renderOutline(rx, ry, rw, rh, LINE);

        var sel = QuestCatalog.QUESTS.get(selectedQuest);
        boolean selDone = (completedMask & (1 << sel.index())) != 0;
        boolean selClaimed = (claimedMask & (1 << sel.index())) != 0;
        ItemStack target = new ItemStack(sel.targetItem());
        g.fill(rx + 8, ry + 8, rx + 30, ry + 30, 0xff081420);
        g.renderOutline(rx + 8, ry + 8, 22, 22, selDone ? GREEN : GOLD);
        g.renderItem(target, rx + 11, ry + 11);
        if (mx >= rx + 8 && mx < rx + 30 && my >= ry + 8 && my < ry + 30) hoveredStack = target;

        fit(g, font, tr(sel.id() + ".title"), rx + 36, ry + 8, rw - 44, PAPER);
        fit(g, font, target.getHoverName(), rx + 36, ry + 20, rw - 44, CYAN);
        g.fill(rx + 8, ry + 35, rx + rw - 8, ry + 36, LINE);

        fit(g, font, tr("sec_do"), rx + 10, ry + 41, rw - 20, GOLD);
        paragraph(g, font, tr(sel.id() + ".do"), rx + 10, ry + 53, rw - 20, 44, PAPER);

        fit(g, font, tr("sec_why"), rx + 10, ry + 101, rw - 20, CYAN);
        paragraph(g, font, tr(sel.id() + ".why"), rx + 10, ry + 113, rw - 20, 34, MUTED);

        // Reward row
        ItemStack reward = sel.rewardStack();
        g.fill(rx + 8, ry + 150, rx + rw - 8, ry + 174, 0xff0c1d2b);
        g.renderOutline(rx + 8, ry + 150, rw - 16, 24, selClaimed ? GREEN : LINE);
        fit(g, font, tr("sec_reward"), rx + 14, ry + 158, 56, GOLD);
        g.renderItem(reward, rx + 72, ry + 154);
        g.renderItemDecorations(font, reward, rx + 72, ry + 154);
        if (mx >= rx + 72 && mx < rx + 88 && my >= ry + 154 && my < ry + 170) hoveredStack = reward;
        fit(g, font, reward.getHoverName().copy().append(" ×" + reward.getCount()), rx + 94, ry + 158, rw - 108,
                selClaimed ? GREEN : PAPER);

        for (var widget : renderables) widget.render(g, mx, my, partial);
        if (hoveredStack != null && !hoveredStack.isEmpty()) {
            g.renderTooltip(font, hoveredStack, mx, my);
        }
    }

    @Override public boolean mouseClicked(double mx, double my, int button) {
        if (super.mouseClicked(mx, my, button)) return true;
        if (button == 0) {
            int cx = left + 128, cy = top + 40, cw = 124, nodeX = cx + 12;
            var list = chapterQuests(chapter);
            for (int i = 0; i < list.size(); i++) {
                int ny = cy + 26 + i * 48;
                if (mx >= nodeX && mx < nodeX + cw - 24 && my >= ny && my < ny + 34) {
                    selectedQuest = list.get(i).index();
                    rebuildWidgets();
                    return true;
                }
            }
            // Clicking the target item icon on the right panel jumps straight to its 3x3 recipe
            int rx = left + 258, ry = top + 40;
            if (mx >= rx + 8 && mx < rx + 30 && my >= ry + 8 && my < ry + 30) {
                RecipeGuideScreen.openFor(new ItemStack(QuestCatalog.QUESTS.get(selectedQuest).targetItem()));
                return true;
            }
        }
        return false;
    }
}
