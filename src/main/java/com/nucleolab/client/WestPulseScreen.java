package com.nucleolab.client;

import com.nucleolab.fusionlab.WestPulseNet;
import com.nucleolab.physics.fusionlab.WestPulseChallenge;
import com.nucleolab.physics.fusionlab.WestPulseChallenge.Grade;
import com.nucleolab.physics.fusionlab.WestPulseChallenge.Outcome;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

import static com.nucleolab.client.LabUi.*;

/**
 * Interactive 60-second WEST Fusion Challenge UI ("Know When to Stop / 破纪录的那次停机").
 * Supports Solo Split View, Co-op Role Views (Duration Operator vs Cooling Operator), live RF tuning,
 * controlled Active Stop vs Thermal Protection Trip, and Post-Run Dual-Curve Replay comparison.
 */
public final class WestPulseScreen extends Screen {
    private static final int ROLE_SOLO = 0, ROLE_DURATION = 1, ROLE_COOLING = 2;
    private static final int MAGENTA = 0xffef93fa;

    private WestPulseNet.Sync data;
    private int role = ROLE_SOLO;
    private int replayIdx = -1;
    private int left, top, w, h;
    private int plotX, plotY, plotW, plotH;

    private WestPulseScreen(WestPulseNet.Sync data) {
        super(tr("title"));
        this.data = data;
        this.replayIdx = Math.max(0, data.histSec().length - 1);
    }

    public static void bind() {
        WestPulseNet.clientOpener = pkt -> {
            var mc = Minecraft.getInstance();
            if (mc.screen instanceof WestPulseScreen current && current.data.pos().equals(pkt.pos())) {
                boolean finishedNow = current.outcome() == Outcome.RUNNING && outcomeOf(pkt) != Outcome.RUNNING;
                current.data = pkt;
                if (finishedNow || current.outcome() == Outcome.RUNNING) {
                    current.replayIdx = Math.max(0, pkt.histSec().length - 1);
                }
                current.rebuildWidgets();
            } else if (pkt.open()) {
                mc.setScreen(new WestPulseScreen(pkt));
            }
        };
    }

    public static void requestOpen(BlockPos pos) {
        PacketDistributor.sendToServer(new WestPulseNet.Action(pos, WestPulseNet.ACT_OPEN));
    }

    private static Component tr(String key, Object... args) {
        return Component.translatable("westui.nucleolab." + key, args);
    }

    private static Outcome outcomeOf(WestPulseNet.Sync s) {
        var all = Outcome.values();
        return all[Math.clamp(s.outcome(), 0, all.length - 1)];
    }

    private Outcome outcome() { return outcomeOf(data); }

    private Grade grade() {
        var all = Grade.values();
        return all[Math.clamp(data.grade(), 0, all.length - 1)];
    }

    private void send(int action) {
        PacketDistributor.sendToServer(new WestPulseNet.Action(data.pos(), action));
    }

    @Override public boolean isPauseScreen() { return false; }

    @Override public void removed() {
        send(WestPulseNet.ACT_CLOSE);
        super.removed();
    }

    @Override public void renderBackground(GuiGraphics g, int mx, int my, float partial) {
        renderTransparentBackground(g);
    }

    @Override protected void init() {
        w = Math.min(420, Math.max(304, width - 10));
        h = Math.min(256, Math.max(222, height - 10));
        left = (width - w) / 2;
        top = (height - h) / 2;

        addRenderableWidget(new LabButton(left + w - 22, top + 3, 18, 16, Component.literal("×"), false, b -> onClose()));

        Outcome st = outcome();
        if (st == Outcome.IDLE || st == Outcome.RUNNING) {
            // 3 Role view lenses: Solo Split, Duration Watch, Cooling Watch
            int tabW = Math.min(82, (w - 28) / 3);
            int ty = top + 25;
            addRenderableWidget(new LabButton(left + 8, ty, tabW, 17, tr("role.solo"), false, b -> {
                role = ROLE_SOLO; rebuildWidgets();
            }).selected(role == ROLE_SOLO));
            addRenderableWidget(new LabButton(left + 12 + tabW, ty, tabW, 17, tr("role.duration"), false, b -> {
                role = ROLE_DURATION; rebuildWidgets();
            }).selected(role == ROLE_DURATION));
            addRenderableWidget(new LabButton(left + 16 + tabW * 2, ty, tabW, 17, tr("role.cooling"), false, b -> {
                role = ROLE_COOLING; rebuildWidgets();
            }).selected(role == ROLE_COOLING));

            int by = top + h - 28;
            if (st == Outcome.IDLE) {
                addRenderableWidget(new LabButton(left + 12, by, w - 24, 21, tr("btn_start"), false,
                        b -> send(WestPulseNet.ACT_START)).selected(true));
            } else {
                // Live controls: RF Heating -/+ and the shared Active Stop button!
                addRenderableWidget(new LabButton(left + 10, by, 44, 21, Component.literal("−0.5"), false,
                        b -> send(WestPulseNet.ACT_HEAT_DOWN)));
                addRenderableWidget(new LabButton(left + 58, by, 44, 21, Component.literal("+0.5"), false,
                        b -> send(WestPulseNet.ACT_HEAT_UP)));
                boolean warn = data.marginDeci() <= (int) (WestPulseChallenge.WARN_AMBER_PCT * 10);
                addRenderableWidget(new LabButton(left + 108, by, w - 118, 21,
                        tr(warn ? "btn_stop_now" : "btn_stop"), false,
                        b -> send(WestPulseNet.ACT_STOP)).selected(warn));
            }
        } else {
            // Post-Run Settlement & Interactive Replay Controls
            int by = top + h - 26;
            int n = data.histSec().length;
            addRenderableWidget(new LabButton(left + 8, by, 30, 19, Component.literal("−2s"), false, b -> {
                replayIdx = Math.max(0, replayIdx - 2);
            }));
            addRenderableWidget(new LabButton(left + 41, by, 30, 19, Component.literal("+2s"), false, b -> {
                replayIdx = Math.min(Math.max(0, n - 1), replayIdx + 2);
            }));
            var warnBtn = addRenderableWidget(new LabButton(left + 74, by, 86, 19, tr("btn_jump_warn"), false, b -> {
                int target = data.redWarnSec() >= 0 ? data.redWarnSec() : data.amberWarnSec();
                if (target >= 0) replayIdx = findHistoryIndex(target);
            }));
            warnBtn.active = data.amberWarnSec() >= 0 || data.redWarnSec() >= 0;
            addRenderableWidget(new LabButton(left + w - 98, by, 90, 19, tr("btn_retry"), false,
                    b -> send(WestPulseNet.ACT_START)).selected(true));
        }
    }

    private int findHistoryIndex(int second) {
        int[] secs = data.histSec();
        for (int i = 0; i < secs.length; i++) {
            if (secs[i] >= second) return i;
        }
        return Math.max(0, secs.length - 1);
    }

    @Override public void render(GuiGraphics g, int mx, int my, float partial) {
        super.render(g, mx, my, partial);
        panel(g, left, top, w, h);

        fit(g, font, tr("title"), left + 8, top + 7, w - 130, CYAN);
        String bestStr = String.format(Locale.ROOT, "%.1f s", data.bestDeci() / 10.0);
        fit(g, font, tr("best", bestStr), left + w - 118, top + 7, 92, GOLD);

        Outcome st = outcome();
        if (st == Outcome.IDLE || st == Outcome.RUNNING) {
            drawLiveDashboard(g, st);
        } else {
            drawSettlementReplay(g, st);
        }

        for (var widget : renderables) widget.render(g, mx, my, partial);
    }

    private void drawLiveDashboard(GuiGraphics g, Outcome st) {
        int bodyY = top + 46;
        int bodyH = h - 80;
        double steady = data.steadyDeci() / 10.0;
        double westEq = WestPulseChallenge.westEquivalentSeconds(steady);
        double margin = data.marginDeci() / 10.0;
        double tempC = data.tempDeci() / 10.0;
        double heat = data.heatDeci() / 10.0;
        double pfus = data.fusionCenti() / 100.0;
        double pwall = data.wallDeci() / 10.0;
        double pnet = data.netDeci() / 10.0;

        int coolColor = margin <= WestPulseChallenge.WARN_RED_PCT ? ALERT
                : margin <= WestPulseChallenge.WARN_AMBER_PCT ? GOLD : GREEN;

        if (role == ROLE_SOLO) {
            int halfW = (w - 22) / 2;
            drawDurationCard(g, left + 8, bodyY, halfW, bodyH, steady, westEq, heat, pfus, pwall, pnet, st);
            drawCoolingCard(g, left + 14 + halfW, bodyY, w - 22 - halfW, bodyH, margin, tempC, coolColor, st);
        } else if (role == ROLE_DURATION) {
            drawDurationCard(g, left + 8, bodyY, w - 16, bodyH, steady, westEq, heat, pfus, pwall, pnet, st);
        } else {
            drawCoolingCard(g, left + 8, bodyY, w - 16, bodyH, margin, tempC, coolColor, st);
        }
    }

    private void drawDurationCard(GuiGraphics g, int x, int y, int cw, int ch,
                                  double steady, double westEq, double heat,
                                  double pfus, double pwall, double pnet, Outcome st) {
        g.fill(x, y, x + cw, y + ch, INK);
        g.renderOutline(x, y, cw, ch, CYAN);
        fit(g, font, tr("card_duration"), x + 8, y + 7, cw - 16, CYAN);

        fit(g, font, Component.literal(String.format(Locale.ROOT, "%.1f / 60.0 s", steady)), x + 8, y + 22, cw - 16, PAPER);
        bar(g, x + 8, y + 36, cw - 16, steady / WestPulseChallenge.DURATION_S, CYAN);
        fit(g, font, tr("west_eq", String.format(Locale.ROOT, "%.0f", westEq)), x + 8, y + 46, cw - 16, GOLD);

        g.fill(x + 8, y + 60, x + cw - 8, y + 61, LINE);
        boolean steadyOk = heat >= WestPulseChallenge.STEADY_MIN_HEAT_MW;
        fit(g, font, tr("rf_heat", String.format(Locale.ROOT, "%.1f", heat)), x + 8, y + 66, cw - 16, steadyOk ? GOLD : ALERT);
        fit(g, font, tr("pfus_wall", String.format(Locale.ROOT, "%.2f", pfus), String.format(Locale.ROOT, "%.1f", pwall)),
                x + 8, y + 79, cw - 16, MAGENTA);
        fit(g, font, tr("pnet", String.format(Locale.ROOT, "%+.1f", pnet)), x + 8, y + 92, cw - 16, pnet >= 0 ? GREEN : ALERT);

        Component tip = st == Outcome.IDLE ? tr("idle_brief") : (steadyOk ? tr("steady_ok") : tr("steady_paused"));
        paragraph(g, font, tip, x + 8, y + 108, cw - 16, Math.max(20, ch - 114), MUTED);
    }

    private void drawCoolingCard(GuiGraphics g, int x, int y, int cw, int ch,
                                 double margin, double tempC, int coolColor, Outcome st) {
        g.fill(x, y, x + cw, y + ch, INK);
        g.renderOutline(x, y, cw, ch, coolColor);
        fit(g, font, tr("card_cooling"), x + 8, y + 7, cw - 16, coolColor);

        fit(g, font, tr("margin_val", String.format(Locale.ROOT, "%.1f", margin)), x + 8, y + 22, cw - 16, coolColor);
        bar(g, x + 8, y + 36, cw - 16, margin / 100.0, coolColor);
        fit(g, font, tr("divertor_temp", String.format(Locale.ROOT, "%.0f", tempC)), x + 8, y + 46, cw - 16,
                tempC >= 220 ? ALERT : PAPER);

        g.fill(x + 8, y + 60, x + cw - 8, y + 61, LINE);
        Component alarmText;
        int alarmCol;
        if (st == Outcome.IDLE) {
            alarmText = tr("alarm_standby");
            alarmCol = MUTED;
        } else if (margin <= WestPulseChallenge.WARN_RED_PCT) {
            alarmText = tr("alarm_red");
            alarmCol = ALERT;
        } else if (margin <= WestPulseChallenge.WARN_AMBER_PCT) {
            alarmText = tr("alarm_amber");
            alarmCol = GOLD;
        } else {
            alarmText = tr("alarm_nominal");
            alarmCol = GREEN;
        }
        fit(g, font, alarmText, x + 8, y + 66, cw - 16, alarmCol);

        // Mini live cooling sparkline
        int sx = x + 8, sy = y + 82, sw = cw - 16, sh = Math.max(26, ch - 110);
        g.fill(sx, sy, sx + sw, sy + sh, 0xff06101a);
        g.renderOutline(sx, sy, sw, sh, LINE);
        int warnY = sy + (int) Math.round((1.0 - WestPulseChallenge.WARN_RED_PCT / 100.0) * (sh - 2));
        g.fill(sx + 1, warnY, sx + sw - 1, warnY + 1, 0x66ff736b);
        int[] secs = data.histSec();
        int[] margs = data.histMarginDeci();
        for (int i = 1; i < secs.length; i++) {
            double x0 = sx + 2 + (secs[i - 1] / 60.0) * (sw - 4);
            double y0 = sy + 1 + (1.0 - margs[i - 1] / 1000.0) * (sh - 3);
            double x1 = sx + 2 + (secs[i] / 60.0) * (sw - 4);
            double y1 = sy + 1 + (1.0 - margs[i] / 1000.0) * (sh - 3);
            stroke(g, x0, y0, x1, y1, 1.5, margs[i] <= 180 ? ALERT : margs[i] <= 350 ? GOLD : GREEN);
        }
        paragraph(g, font, tr("dilemma"), x + 8, sy + sh + 4, cw - 16, 22, MUTED);
    }

    private void drawSettlementReplay(GuiGraphics g, Outcome st) {
        boolean activeStop = st == Outcome.ACTIVE_STOP;
        int bannerCol = activeStop ? (grade() == Grade.S ? GOLD : GREEN) : ALERT;
        int bx = left + 8, by = top + 24, bw = w - 16;

        // Top Verdict Banner
        g.fill(bx, by, bx + bw, by + 30, INK);
        g.renderOutline(bx, by, bw, 30, bannerCol);
        Component verdict = activeStop
                ? tr("verdict_stop", grade().name(), String.format(Locale.ROOT, "%.1f", data.preservedDeci() / 10.0),
                        String.format(Locale.ROOT, "%.0f", WestPulseChallenge.westEquivalentSeconds(data.preservedDeci() / 10.0)))
                : tr("verdict_trip", String.format(Locale.ROOT, "%.1f", data.steadyDeci() / 10.0));
        fit(g, font, verdict, bx + 8, by + 5, bw - 16, bannerCol);
        fit(g, font, tr("lesson_headline"), bx + 8, by + 17, bw - 16, CYAN);

        // Dual-Curve Comparison & Interactive Replay Plot
        plotX = bx;
        plotY = by + 34;
        plotW = bw;
        plotH = Math.max(76, h - 144);
        g.fill(plotX, plotY, plotX + plotW, plotY + plotH, 0xff06101a);
        g.renderOutline(plotX, plotY, plotW, plotH, LINE);

        // Legend row inside top of plot
        fit(g, font, tr("legend_steady"), plotX + 6, plotY + 4, (plotW - 18) / 3, CYAN);
        fit(g, font, tr("legend_cool"), plotX + 6 + (plotW - 12) / 3, plotY + 4, (plotW - 18) / 3, GOLD);
        fit(g, font, tr("legend_net"), plotX + 6 + ((plotW - 12) * 2) / 3, plotY + 4, (plotW - 18) / 3, MAGENTA);

        int gx = plotX + 12, gy = plotY + 16, gw = plotW - 24, gh = plotH - 24;
        // Horizontal grid & zero-power baseline
        for (int i = 0; i <= 4; i++) {
            int ly = gy + (i * gh) / 4;
            g.fill(gx, ly, gx + gw, ly + 1, 0xff16293b);
        }
        int[] secs = data.histSec();
        int[] hSteady = data.histSteadyDeci();
        int[] hMargin = data.histMarginDeci();
        int[] hNet = data.histNetDeci();
        int n = secs.length;

        // Vertical warning markers (Amber 35% & Red 18%)
        if (data.amberWarnSec() >= 0) {
            int wx = gx + (int) Math.round((data.amberWarnSec() / 60.0) * gw);
            g.fill(wx, gy, wx + 1, gy + gh, 0x99ffc969);
        }
        if (data.redWarnSec() >= 0) {
            int wx = gx + (int) Math.round((data.redWarnSec() / 60.0) * gw);
            g.fill(wx, gy, wx + 1, gy + gh, 0xbbff736b);
        }

        for (int i = 1; i < n; i++) {
            double x0 = gx + (secs[i - 1] / 60.0) * gw;
            double x1 = gx + (secs[i] / 60.0) * gw;
            // Curve 1 (Cyan): Steady duration normalized to 0..60 s
            double sy0 = gy + (1.0 - Math.clamp(hSteady[i - 1] / 600.0, 0, 1)) * gh;
            double sy1 = gy + (1.0 - Math.clamp(hSteady[i] / 600.0, 0, 1)) * gh;
            stroke(g, x0, sy0, x1, sy1, 1.8, CYAN);

            // Curve 2 (Gold -> Alert): Cooling Margin 0..100%
            double my0 = gy + (1.0 - Math.clamp(hMargin[i - 1] / 1000.0, 0, 1)) * gh;
            double my1 = gy + (1.0 - Math.clamp(hMargin[i] / 1000.0, 0, 1)) * gh;
            int mc = hMargin[i] <= 180 ? ALERT : GOLD;
            stroke(g, x0, my0, x1, my1, 1.6, mc);

            // Curve 3 (Magenta): Net Electrical Power (-40 MW .. +10 MW mapped cleanly across bottom half)
            double ny0 = gy + (1.0 - Math.clamp((hNet[i - 1] / 10.0 + 40.0) / 50.0, 0, 1)) * gh;
            double ny1 = gy + (1.0 - Math.clamp((hNet[i] / 10.0 + 40.0) / 50.0, 0, 1)) * gh;
            stroke(g, x0, ny0, x1, ny1, 1.4, MAGENTA);
        }

        // Interactive Replay Cursor
        int idx = Math.clamp(replayIdx, 0, Math.max(0, n - 1));
        int infoY = plotY + plotH + 4;
        int infoH = Math.max(42, (top + h - 30) - infoY);
        g.fill(bx, infoY, bx + bw, infoY + infoH, INK);
        g.renderOutline(bx, infoY, bw, infoH, LINE);

        if (n > 0) {
            int curX = gx + (int) Math.round((secs[idx] / 60.0) * gw);
            g.fill(curX, gy, curX + 1, gy + gh, PAPER);
            double rSteady = hSteady[idx] / 10.0;
            double rMargin = hMargin[idx] / 10.0;
            double rFus = data.histFusCenti()[idx] / 100.0;
            double rNet = hNet[idx] / 10.0;
            fit(g, font, tr("replay_row", secs[idx],
                    String.format(Locale.ROOT, "%.1f", rSteady),
                    String.format(Locale.ROOT, "%.1f", rMargin),
                    String.format(Locale.ROOT, "%.2f", rFus),
                    String.format(Locale.ROOT, "%+.1f", rNet)),
                    bx + 8, infoY + 6, bw - 16, PAPER);
            Component note = !activeStop && data.redWarnSec() >= 0
                    ? tr("missed_warn", data.amberWarnSec(), data.redWarnSec())
                    : tr("lesson_body");
            paragraph(g, font, note, bx + 8, infoY + 18, bw - 16, Math.max(18, infoH - 22),
                    !activeStop ? GOLD : MUTED);
        }
    }

    @Override public boolean mouseClicked(double mx, double my, int button) {
        if (super.mouseClicked(mx, my, button)) return true;
        if (button == 0 && outcome() != Outcome.IDLE && outcome() != Outcome.RUNNING && data.histSec().length > 0) {
            if (mx >= plotX && mx <= plotX + plotW && my >= plotY && my <= plotY + plotH) {
                double frac = Math.clamp((mx - (plotX + 12)) / Math.max(1.0, plotW - 24), 0.0, 1.0);
                replayIdx = findHistoryIndex((int) Math.round(frac * 60.0));
                return true;
            }
        }
        return false;
    }
}
