package com.nucleolab.client;

import com.nucleolab.guide.QuestCatalog;
import com.nucleolab.guide.QuestNet;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

import static com.nucleolab.client.LabUi.*;

/**
 * Interactive FTB-Quests-style Guided Progression Screen showing 7 chapters, connected quest nodes,
 * clear "What to do now" instructions, one-click 3x3 Recipe Viewer jump, and milestone rewards.
 * Adapts cleanly down to compact 320x240 viewports with zero overlapping or clipped widgets.
 */
public final class QuestScreen extends Screen {
    static final KeyMapping OPEN_KEY = new KeyMapping("quest.nucleolab.key", GLFW.GLFW_KEY_J, "key.categories.inventory");
    private int completedMask, claimedMask;
    private int chapter, selectedQuest;
    private boolean compactDetail;
    private Layout layout;
    private ItemStack hoveredStack;

    public record Layout(int left, int top, int w, int h, boolean compact,
                         int chX, int chW, int chStep, int chBtnH,
                         int cx, int cy, int cw, int ch,
                         int rx, int ry, int rw, int rh,
                         int rewardX, int rewardY, int rewardIconX, int rewardIconY, int rewardLabelW,
                         int craftBtnX, int craftBtnY, int craftBtnW, int craftBtnH,
                         int claimBtnX, int claimBtnY, int claimBtnW, int claimBtnH) {}

    /** Pure layout calculation shared by runtime UI and automated viewport geometry regression tests. */
    public static Layout computeLayout(int width, int height) {
        int w = Math.min(466, Math.max(240, width - 8));
        int h = Math.min(266, Math.max(216, height - 8));
        int left = (width - w) / 2;
        int top = (height - h) / 2;
        boolean compact = w < 412;

        int contentTop = top + 36;
        int contentH = h - 42;
        int chStep = Math.max(20, Math.min(29, contentH / QuestCatalog.CHAPTERS.size()));
        int chBtnH = Math.max(17, chStep - 3);

        int chX = left + 6;
        int chW = compact ? Math.max(106, (w - 18) / 2 - 4) : 104;
        int cx = chX + chW + 6;
        int cw = compact ? (left + w - 6 - cx) : 114;

        int rx = compact ? left + 8 : cx + cw + 6;
        int rw = compact ? w - 16 : (left + w - 6 - rx);
        int ry = contentTop;
        int rh = contentH;

        int btnH = 18;
        int claimBtnY = top + h - 24;
        int craftBtnY = claimBtnY - btnH - 3;
        int rewardY = craftBtnY - 24;
        int rewardIconX = rx + 62;
        int rewardIconY = rewardY + 3;
        int rewardLabelW = Math.max(24, rw - 88);

        return new Layout(left, top, w, h, compact,
                chX, chW, chStep, chBtnH,
                cx, ry, cw, rh,
                rx, ry, rw, rh,
                rx + 6, rewardY, rewardIconX, rewardIconY, rewardLabelW,
                rx + 6, craftBtnY, rw - 12, btnH,
                rx + 6, claimBtnY, rw - 12, btnH);
    }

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
        layout = computeLayout(width, height);
        int left = layout.left(), top = layout.top(), w = layout.w();

        // Top action bar: compact-aware button sizing
        int closeW = 18;
        int scanW = layout.compact() ? 54 : 68;
        int recW = layout.compact() ? 58 : 72;
        int closeX = left + w - closeW - 4;
        int scanX = closeX - scanW - 3;
        int recX = scanX - recW - 3;

        if (layout.compact()) {
            int toggleW = 48;
            addRenderableWidget(new LabButton(recX - toggleW - 3, top + 3, toggleW, 16,
                    tr(compactDetail ? "btn_list" : "btn_detail"), false, b -> {
                compactDetail = !compactDetail;
                rebuildWidgets();
            }).selected(compactDetail));
        }

        addRenderableWidget(new LabButton(recX, top + 3, recW, 16, tr("btn_recipes"), false, b -> {
            var q = QuestCatalog.QUESTS.get(selectedQuest);
            RecipeGuideScreen.openFor(new ItemStack(q.targetItem()));
        }));
        addRenderableWidget(new LabButton(scanX, top + 3, scanW, 16, tr("btn_scan"), false, b ->
                PacketDistributor.sendToServer(new QuestNet.Action(QuestNet.ACT_SCAN, selectedQuest))));
        addRenderableWidget(new LabButton(closeX, top + 3, closeW, 16, Component.literal("×"), false, b -> onClose()));

        boolean showList = !layout.compact() || !compactDetail;
        boolean showDetail = !layout.compact() || compactDetail;

        if (showList) {
            for (int i = 0; i < QuestCatalog.CHAPTERS.size(); i++) {
                int chIdx = i;
                var ch = QuestCatalog.CHAPTERS.get(i);
                int done = chapterDone(i);
                int total = chapterQuests(i).size();
                var label = Component.literal((i + 1) + ". ").append(tr("ch." + ch.id()))
                        .append(Component.literal(" " + done + "/" + total));
                addRenderableWidget(new LabButton(layout.chX(), layout.ry() + i * layout.chStep(),
                        layout.chW(), layout.chBtnH(), label, false, b -> {
                    chapter = chIdx;
                    var list = chapterQuests(chIdx);
                    if (!list.isEmpty()) selectedQuest = list.getFirst().index();
                    rebuildWidgets();
                }).selected(chapter == i));
            }
        }

        if (showDetail) {
            var q = QuestCatalog.QUESTS.get(selectedQuest);
            boolean done = (completedMask & (1 << q.index())) != 0;
            boolean claimed = (claimedMask & (1 << q.index())) != 0;
            addRenderableWidget(new LabButton(layout.craftBtnX(), layout.craftBtnY(), layout.craftBtnW(), layout.craftBtnH(),
                    tr("btn_view_craft"), false, b -> RecipeGuideScreen.openFor(new ItemStack(q.targetItem()))));

            Component claimLabel = claimed ? tr("btn_claimed") : done ? tr("btn_claim") : tr("btn_check");
            var claimBtn = addRenderableWidget(new LabButton(layout.claimBtnX(), layout.claimBtnY(),
                    layout.claimBtnW(), layout.claimBtnH(), claimLabel, false, b -> {
                if (done && !claimed) PacketDistributor.sendToServer(new QuestNet.Action(QuestNet.ACT_CLAIM, q.index()));
                else PacketDistributor.sendToServer(new QuestNet.Action(QuestNet.ACT_SCAN, q.index()));
            }));
            claimBtn.active = !claimed;
            claimBtn.selected(done && !claimed);
        }
    }

    private int nodeStep(int count) {
        return Math.max(30, Math.min(44, (layout.ch() - 24) / Math.max(1, count)));
    }

    @Override public void render(GuiGraphics g, int mx, int my, float partial) {
        super.render(g, mx, my, partial);
        hoveredStack = null;
        if (layout == null) layout = computeLayout(width, height);
        int left = layout.left(), top = layout.top(), w = layout.w(), h = layout.h();

        panel(g, left, top, w, h);
        int totalDone = Integer.bitCount(completedMask & ((1 << QuestCatalog.QUESTS.size()) - 1));
        int titleMaxW = layout.compact() ? 66 : 124;
        fit(g, font, tr("title"), left + 8, top + 7, titleMaxW, CYAN);
        fit(g, font, tr("overall", totalDone, QuestCatalog.QUESTS.size()), left + 8 + titleMaxW + 4, top + 7,
                layout.compact() ? 58 : 112, totalDone == QuestCatalog.QUESTS.size() ? GREEN : GOLD);
        bar(g, left + 8, top + 25, w - 16, totalDone / (double) QuestCatalog.QUESTS.size(),
                totalDone == QuestCatalog.QUESTS.size() ? GREEN : CYAN);

        boolean showList = !layout.compact() || !compactDetail;
        boolean showDetail = !layout.compact() || compactDetail;

        if (showList) {
            int cx = layout.cx(), cy = layout.cy(), cw = layout.cw(), ch = layout.ch();
            g.fill(cx, cy, cx + cw, cy + ch, INK);
            g.renderOutline(cx, cy, cw, ch, LINE);

            var list = chapterQuests(chapter);
            int recommended = QuestCatalog.nextRecommended(completedMask);
            fit(g, font, tr("ch." + QuestCatalog.CHAPTERS.get(chapter).id()), cx + 6, cy + 6, cw - 12, GOLD);

            int nodeX = cx + 6;
            int nodeW = cw - 12;
            int step = nodeStep(list.size());
            int nodeH = Math.max(26, step - 6);
            for (int i = 0; i < list.size(); i++) {
                var q = list.get(i);
                int ny = cy + 21 + i * step;
                if (i + 1 < list.size()) {
                    int lineColor = (completedMask & (1 << q.index())) != 0 ? GREEN : LINE;
                    g.fill(nodeX + 12, ny + nodeH, nodeX + 14, ny + step, lineColor);
                }
                boolean done = (completedMask & (1 << q.index())) != 0;
                boolean claimed = (claimedMask & (1 << q.index())) != 0;
                boolean isRec = q.index() == recommended;
                boolean isSel = q.index() == selectedQuest;
                int border = isSel ? CYAN : done ? (claimed ? GREEN : CYAN) : isRec ? GOLD : LINE;
                int bg = isSel ? 0xff1e4359 : done ? 0xff112e2a : isRec ? 0xff292313 : 0xff0d1d2b;
                g.fill(nodeX, ny, nodeX + nodeW, ny + nodeH, bg);
                g.renderOutline(nodeX, ny, nodeW, nodeH, border);
                ItemStack icon = new ItemStack(q.targetItem());
                int iy = ny + Math.max(2, (nodeH - 16) / 2);
                g.renderItem(icon, nodeX + 4, iy);
                if (mx >= nodeX + 4 && mx < nodeX + 20 && my >= iy && my < iy + 16) hoveredStack = icon;
                fit(g, font, tr(q.id() + ".title"), nodeX + 24, ny + 4, nodeW - 28, isSel ? CYAN : PAPER);
                Component tag = claimed ? tr("state.done") : done ? tr("state.claim") : isRec ? tr("state.next") : tr("state.todo");
                int tagColor = claimed ? GREEN : done ? CYAN : isRec ? GOLD : MUTED;
                fit(g, font, tag, nodeX + 24, ny + nodeH - 12, nodeW - 28, tagColor);
            }
        }

        if (showDetail) {
            int rx = layout.rx(), ry = layout.ry(), rw = layout.rw(), rh = layout.rh();
            g.fill(rx, ry, rx + rw, ry + rh, INK);
            g.renderOutline(rx, ry, rw, rh, LINE);

            var sel = QuestCatalog.QUESTS.get(selectedQuest);
            boolean selDone = (completedMask & (1 << sel.index())) != 0;
            boolean selClaimed = (claimedMask & (1 << sel.index())) != 0;
            ItemStack target = new ItemStack(sel.targetItem());
            g.fill(rx + 6, ry + 6, rx + 28, ry + 28, 0xff081420);
            g.renderOutline(rx + 6, ry + 6, 22, 22, selDone ? GREEN : GOLD);
            g.renderItem(target, rx + 9, ry + 9);
            if (mx >= rx + 6 && mx < rx + 28 && my >= ry + 6 && my < ry + 28) hoveredStack = target;

            fit(g, font, tr(sel.id() + ".title"), rx + 34, ry + 6, rw - 40, PAPER);
            fit(g, font, target.getHoverName(), rx + 34, ry + 18, rw - 40, CYAN);
            g.fill(rx + 6, ry + 32, rx + rw - 6, ry + 33, LINE);

            int textTop = ry + 37;
            int availH = Math.max(36, layout.rewardY() - textTop - 4);
            int doBlockH = Math.max(18, (availH * 56) / 100);
            int whyTop = textTop + doBlockH;
            int whyBlockH = Math.max(14, layout.rewardY() - whyTop - 3);

            fit(g, font, tr("sec_do"), rx + 8, textTop, rw - 16, GOLD);
            paragraph(g, font, tr(sel.id() + ".do"), rx + 8, textTop + 11, rw - 16, Math.max(12, doBlockH - 13), PAPER);

            fit(g, font, tr("sec_why"), rx + 8, whyTop, rw - 16, CYAN);
            paragraph(g, font, tr(sel.id() + ".why"), rx + 8, whyTop + 11, rw - 16, Math.max(10, whyBlockH - 12), MUTED);

            // Reward row strictly anchored above the craft & claim buttons with zero overlap at any height
            ItemStack reward = sel.rewardStack();
            int rwY = layout.rewardY();
            g.fill(rx + 6, rwY, rx + rw - 6, rwY + 22, 0xff0c1d2b);
            g.renderOutline(rx + 6, rwY, rw - 12, 22, selClaimed ? GREEN : LINE);
            fit(g, font, tr("sec_reward"), rx + 11, rwY + 7, 46, GOLD);
            g.renderItem(reward, layout.rewardIconX(), layout.rewardIconY());
            g.renderItemDecorations(font, reward, layout.rewardIconX(), layout.rewardIconY());
            if (mx >= layout.rewardIconX() && mx < layout.rewardIconX() + 16
                    && my >= layout.rewardIconY() && my < layout.rewardIconY() + 16) hoveredStack = reward;
            fit(g, font, reward.getHoverName().copy().append(" ×" + reward.getCount()),
                    layout.rewardIconX() + 20, rwY + 7, layout.rewardLabelW(), selClaimed ? GREEN : PAPER);
        }

        for (var widget : renderables) widget.render(g, mx, my, partial);
        if (hoveredStack != null && !hoveredStack.isEmpty()) {
            g.renderTooltip(font, hoveredStack, mx, my);
        }
    }

    @Override public boolean mouseClicked(double mx, double my, int button) {
        if (super.mouseClicked(mx, my, button)) return true;
        if (button == 0 && layout != null) {
            boolean showList = !layout.compact() || !compactDetail;
            if (showList) {
                int cx = layout.cx(), cy = layout.cy(), cw = layout.cw();
                int nodeX = cx + 6, nodeW = cw - 12;
                var list = chapterQuests(chapter);
                int step = nodeStep(list.size());
                int nodeH = Math.max(26, step - 6);
                for (int i = 0; i < list.size(); i++) {
                    int ny = cy + 21 + i * step;
                    if (mx >= nodeX && mx < nodeX + nodeW && my >= ny && my < ny + nodeH) {
                        selectedQuest = list.get(i).index();
                        if (layout.compact()) compactDetail = true;
                        rebuildWidgets();
                        return true;
                    }
                }
            }
            boolean showDetail = !layout.compact() || compactDetail;
            if (showDetail) {
                int rx = layout.rx(), ry = layout.ry();
                if (mx >= rx + 6 && mx < rx + 28 && my >= ry + 6 && my < ry + 28) {
                    RecipeGuideScreen.openFor(new ItemStack(QuestCatalog.QUESTS.get(selectedQuest).targetItem()));
                    return true;
                }
            }
        }
        return false;
    }
}
