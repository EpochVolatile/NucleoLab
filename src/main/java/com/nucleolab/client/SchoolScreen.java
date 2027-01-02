package com.nucleolab.client;

import com.nucleolab.climate.SchoolNet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

import static com.nucleolab.client.LabUi.*;

/** Interactive GUI for the Nuclear Science Mentor villager and Village School learning stations. */
public final class SchoolScreen extends Screen {
    private static final int W = 312, H = 216;
    private SchoolNet.Open data;
    private int left, top;

    private SchoolScreen(SchoolNet.Open data) {
        super(titleFor(data.mode()));
        this.data = data;
    }

    public static void bind() {
        SchoolNet.clientOpener = pkt -> {
            var mc = Minecraft.getInstance();
            if (mc.screen instanceof SchoolScreen current && current.data.mode() == pkt.mode()) {
                current.data = pkt;
                current.rebuildWidgets();
            } else {
                mc.setScreen(new SchoolScreen(pkt));
            }
        };
    }

    private static Component tr(String key, Object... args) {
        return Component.translatable("schoolui.nucleolab." + key, args);
    }

    private static Component titleFor(int mode) {
        return switch (mode) {
            case SchoolNet.MODE_MENTOR -> tr("mentor.title");
            case SchoolNet.MODE_PODIUM -> tr("podium.title");
            case SchoolNet.MODE_TRACK -> tr("track.title");
            case SchoolNet.MODE_METER -> tr("meter.title");
            case SchoolNet.MODE_BOARD -> tr("board.title");
            default -> tr("mentor.title");
        };
    }

    private void send(int action) {
        PacketDistributor.sendToServer(new SchoolNet.Action(data.mode(), data.pos(), data.mentorId(), action));
    }

    @Override public boolean isPauseScreen() { return false; }

    @Override public void renderBackground(GuiGraphics g, int mx, int my, float partial) {
        renderTransparentBackground(g);
    }

    @Override protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
        switch (data.mode()) {
            case SchoolNet.MODE_MENTOR -> {
                addRenderableWidget(new LabButton(left + 168, top + 148, 132, 22, tr("mentor.claim"), false,
                        b -> send(SchoolNet.ACT_CLAIM)));
                addRenderableWidget(new LabButton(left + 168, top + 176, 132, 22, tr("mentor.trade"), false,
                        b -> send(SchoolNet.ACT_TRADE)));
            }
            case SchoolNet.MODE_PODIUM -> {
                addRenderableWidget(new LabButton(left + 112, top + 182, 88, 20, tr("close"), false,
                        b -> onClose()));
            }
            case SchoolNet.MODE_TRACK -> {
                addRenderableWidget(new LabButton(left + 166, top + 98, 134, 22, tr("track.opt_alpha"), false,
                        b -> send(SchoolNet.ACT_TRACK_ALPHA)).selected((data.lessons() & 1) != 0));
                addRenderableWidget(new LabButton(left + 166, top + 125, 134, 22, tr("track.opt_beta"), false,
                        b -> send(SchoolNet.ACT_TRACK_BETA)));
                addRenderableWidget(new LabButton(left + 166, top + 152, 134, 22, tr("track.opt_gamma"), false,
                        b -> send(SchoolNet.ACT_TRACK_GAMMA)));
            }
            case SchoolNet.MODE_METER -> {
                int cv = data.chalView();
                boolean inChallenge = cv > 0;
                // Mode tabs at top of right column
                addRenderableWidget(new LabButton(left + 166, top + 28, 64, 18, tr("meter.tab_std"), false,
                        b -> send(SchoolNet.ACT_CHAL_EXIT)).selected(!inChallenge));
                Component chalLabel = cv == -1 ? tr("meter.tab_chal_armed") : tr("meter.tab_chal");
                addRenderableWidget(new LabButton(left + 234, top + 28, 66, 18, chalLabel, false,
                        b -> send(SchoolNet.ACT_CHAL_OPEN)).selected(inChallenge));
                if (!inChallenge) {
                    var face = SchoolNet.MeterFace.of(data.feedback(), data.shieldReading());
                    addRenderableWidget(new LabButton(left + 166, top + 114, 134, 23, tr("meter.btn_raw"), false,
                            b -> send(SchoolNet.ACT_METER_RAW)).selected(face.rawSelected()));
                    addRenderableWidget(new LabButton(left + 166, top + 141, 134, 23, tr("meter.btn_lead"), false,
                            b -> send(SchoolNet.ACT_METER_LEAD)).selected(face.leadSelected()));
                } else if (cv == SchoolNet.CHAL_IDLE || cv >= SchoolNet.CHAL_WIN_LEAD) {
                    addRenderableWidget(new LabButton(left + 166, top + 98, 134, 20, tr("chal.btn_solo"), false,
                            b -> send(SchoolNet.ACT_CHAL_SOLO)));
                    addRenderableWidget(new LabButton(left + 166, top + 122, 65, 20, tr("chal.btn_set_lead"), false,
                            b -> send(SchoolNet.ACT_CHAL_SET_LEAD)));
                    addRenderableWidget(new LabButton(left + 235, top + 122, 65, 20, tr("chal.btn_set_src"), false,
                            b -> send(SchoolNet.ACT_CHAL_SET_SOURCE)));
                } else if (cv == SchoolNet.CHAL_ARMED) {
                    addRenderableWidget(new LabButton(left + 166, top + 98, 134, 22, tr("chal.btn_retest"), false,
                            b -> send(SchoolNet.ACT_CHAL_RETEST)));
                    addRenderableWidget(new LabButton(left + 166, top + 124, 65, 20, tr("chal.btn_guess_lead"), false,
                            b -> send(SchoolNet.ACT_CHAL_GUESS_LEAD)));
                    addRenderableWidget(new LabButton(left + 235, top + 124, 65, 20, tr("chal.btn_guess_src"), false,
                            b -> send(SchoolNet.ACT_CHAL_GUESS_SOURCE)));
                } else {
                    // Retested (CHAL_RETEST_100 or CHAL_RETEST_7): time to make the call!
                    addRenderableWidget(new LabButton(left + 166, top + 98, 134, 21, tr("chal.btn_guess_lead"), false,
                            b -> send(SchoolNet.ACT_CHAL_GUESS_LEAD)));
                    addRenderableWidget(new LabButton(left + 166, top + 123, 134, 21, tr("chal.btn_guess_src"), false,
                            b -> send(SchoolNet.ACT_CHAL_GUESS_SOURCE)));
                }
            }
            case SchoolNet.MODE_BOARD -> {
                addRenderableWidget(new LabButton(left + 14, top + 144, 90, 22, tr("board.opt_rod"), false,
                        b -> send(SchoolNet.ACT_BOARD_ROD)));
                addRenderableWidget(new LabButton(left + 110, top + 144, 90, 22, tr("board.opt_mod"), false,
                        b -> send(SchoolNet.ACT_BOARD_MOD)).selected((data.lessons() & 4) != 0));
                addRenderableWidget(new LabButton(left + 206, top + 144, 92, 22, tr("board.btn_screen"), false,
                        b -> send(SchoolNet.ACT_BOARD_SCREEN)));
            }
            default -> {}
        }
    }

    @Override public void render(GuiGraphics g, int mx, int my, float partial) {
        super.render(g, mx, my, partial);
        int x = left, y = top;
        panel(g, x, y, W, H);
        int credits = Integer.bitCount(data.lessons() & 15);
        Component rank = Component.translatable("climate.nucleolab.rank" + (credits < 2 ? 0 : credits < 4 ? 1 : 2));
        fit(g, font, titleFor(data.mode()), x + 10, y + 7, 175, PAPER);
        fit(g, font, Component.translatable("climate.nucleolab.credits", rank, credits), x + 190, y + 7, 112,
                credits == 4 ? GREEN : CYAN);

        switch (data.mode()) {
            case SchoolNet.MODE_MENTOR -> drawMentor(g, x, y, credits);
            case SchoolNet.MODE_PODIUM -> drawPodium(g, x, y, credits);
            case SchoolNet.MODE_TRACK -> drawTrack(g, x, y);
            case SchoolNet.MODE_METER -> drawMeter(g, x, y);
            case SchoolNet.MODE_BOARD -> drawBoard(g, x, y);
            default -> {}
        }

        // Draw widgets on top of our panel background
        for (var widget : renderables) widget.render(g, mx, my, partial);
    }

    private void drawChecklist(GuiGraphics g, int x, int y, int w) {
        String[] keys = {"task.track", "task.meter", "task.board", "task.boiler"};
        for (int i = 0; i < 4; i++) {
            boolean done = (data.lessons() & (1 << i)) != 0;
            int ry = y + i * 24;
            g.fill(x, ry, x + w, ry + 20, 0xff0d1e2c);
            g.renderOutline(x, ry, w, 20, done ? GREEN : LINE);
            g.fill(x + 5, ry + 6, x + 13, ry + 14, done ? GREEN : 0xff22384a);
            if (done) g.fill(x + 7, ry + 8, x + 11, ry + 12, INK);
            fit(g, font, tr(keys[i]), x + 18, ry + 6, w - 24, done ? GREEN : PAPER);
        }
    }

    private void drawMentor(GuiGraphics g, int x, int y, int credits) {
        g.fill(x + 10, y + 26, x + 158, y + 204, INK);
        g.fill(x + 164, y + 26, x + 302, y + 142, INK);
        fit(g, font, tr("mentor.syllabus"), x + 16, y + 32, 136, GOLD);
        bar(g, x + 16, y + 46, 136, credits / 4.0, credits == 4 ? GREEN : CYAN);
        drawChecklist(g, x + 16, y + 58, 136);
        if (!data.teamName().isEmpty()) {
            fit(g, font, tr("team_tag", data.teamName()), x + 16, y + 162, 136, CYAN);
        }
        fit(g, font, tr("mentor.guide_head"), x + 170, y + 32, 126, CYAN);
        paragraph(g, font, tr("mentor.guide_body"), x + 170, y + 46, 126, 62, PAPER);
        drawFeedback(g, x + 170, y + 112, 126, 26);
    }

    private void drawPodium(GuiGraphics g, int x, int y, int credits) {
        g.fill(x + 10, y + 26, x + 302, y + 174, INK);
        fit(g, font, tr("podium.overview"), x + 18, y + 33, 276, GOLD);
        bar(g, x + 18, y + 46, 276, credits / 4.0, credits == 4 ? GREEN : CYAN);
        drawChecklist(g, x + 18, y + 58, 136);
        if (data.villageGrade() > 0) {
            fit(g, font, com.nucleolab.town.Town.text("grade." + data.villageGrade()), x + 164, y + 60, 130, GREEN);
        }
        if (!data.teamName().isEmpty()) {
            fit(g, font, tr("team_tag", data.teamName()), x + 164, y + 76, 130, CYAN);
        }
        paragraph(g, font, tr("podium.hint"), x + 164, y + 94, 130, 72, PAPER);
    }

    private void drawTrack(GuiGraphics g, int x, int y) {
        // Left viewport: cloud chamber track schematic
        g.fill(x + 10, y + 26, x + 158, y + 204, INK);
        g.renderOutline(x + 16, y + 34, 136, 114, LINE);
        g.fill(x + 17, y + 35, x + 151, y + 147, 0xff040c16);
        // Alpha: short thick straight gold track
        stroke(g, x + 32, y + 62, x + 86, y + 62, 4, GOLD);
        fit(g, font, Component.literal("α"), x + 94, y + 58, 20, GOLD);
        // Beta: thin curved cyan track
        stroke(g, x + 32, y + 94, x + 68, y + 90, 1.5, CYAN);
        stroke(g, x + 68, y + 90, x + 104, y + 104, 1.5, CYAN);
        stroke(g, x + 104, y + 104, x + 132, y + 126, 1.5, CYAN);
        fit(g, font, Component.literal("β"), x + 134, y + 120, 16, CYAN);
        // Gamma: faint dashed line
        for (int i = 0; i < 6; i++) g.fill(x + 32 + i * 16, y + 132, x + 40 + i * 16, y + 133, MUTED);
        fit(g, font, Component.literal("γ"), x + 134, y + 129, 16, MUTED);
        paragraph(g, font, tr("track.legend"), x + 16, y + 154, 136, 44, MUTED);

        // Right panel: question & feedback
        g.fill(x + 164, y + 26, x + 302, y + 92, INK);
        fit(g, font, tr("track.question_head"), x + 170, y + 32, 126, GOLD);
        paragraph(g, font, tr("track.question_body"), x + 170, y + 46, 126, 42, PAPER);
        g.fill(x + 164, y + 178, x + 302, y + 204, INK);
        drawFeedback(g, x + 168, y + 181, 130, 22);
    }

    private void drawMeter(GuiGraphics g, int x, int y) {
        int cv = data.chalView();
        if (cv > 0) {
            drawLeadChallenge(g, x, y, cv);
            return;
        }
        var face = SchoolNet.MeterFace.of(data.feedback(), data.shieldReading());
        boolean lead = face.leadWall();
        int reading = face.reading();

        g.fill(x + 10, y + 26, x + 158, y + 204, INK);
        g.renderOutline(x + 16, y + 34, 136, 84, LINE);
        g.fill(x + 17, y + 35, x + 151, y + 117, 0xff05101b);
        // Gamma source on left, detector on right, optional lead wall in middle
        g.fill(x + 24, y + 66, x + 40, y + 84, GOLD);
        fit(g, font, Component.literal("γ"), x + 29, y + 71, 12, INK);
        g.fill(x + 126, y + 64, x + 144, y + 86, CYAN);
        if (reading >= 0) {
            for (int i = 0; i < 4; i++) {
                int ry = y + 68 + i * 4;
                g.fill(x + 42, ry, x + (lead ? 76 : 124), ry + 1, 0xff6ee7fc);
                if (lead && i == 1) g.fill(x + 88, ry, x + 124, ry + 1, 0x666ee7fc);
            }
        }
        if (lead) {
            g.fill(x + 76, y + 48, x + 88, y + 104, 0xff708496);
            g.renderOutline(x + 76, y + 48, 12, 56, PAPER);
            fit(g, font, Component.literal("Pb"), x + 76, y + 37, 16, PAPER);
        }
        if (reading < 0) {
            fit(g, font, tr("meter.standby"), x + 18, y + 126, 132, MUTED);
            bar(g, x + 18, y + 140, 132, 0.0, LINE);
        } else {
            fit(g, font, tr("meter.reading", reading), x + 18, y + 126, 132, lead ? GREEN : GOLD);
            bar(g, x + 18, y + 140, 132, reading / 100.0, lead ? GREEN : ALERT);
        }
        paragraph(g, font, tr("meter.note"), x + 18, y + 154, 132, 44, MUTED);

        g.fill(x + 164, y + 50, x + 302, y + 110, INK);
        fit(g, font, tr("meter.step_head"), x + 170, y + 54, 126, CYAN);
        paragraph(g, font, tr("meter.step_body"), x + 170, y + 67, 126, 40, PAPER);
        g.fill(x + 164, y + 168, x + 302, y + 204, INK);
        drawFeedback(g, x + 168, y + 172, 130, 30);
    }

    private void drawLeadChallenge(GuiGraphics g, int x, int y, int cv) {
        g.fill(x + 10, y + 26, x + 158, y + 204, INK);
        g.renderOutline(x + 16, y + 34, 136, 84, cv == SchoolNet.CHAL_ARMED ? GOLD : LINE);
        g.fill(x + 17, y + 35, x + 151, y + 117, 0xff05101b);

        boolean revealed = cv >= SchoolNet.CHAL_WIN_LEAD;
        boolean wasLead = cv == SchoolNet.CHAL_WIN_LEAD || cv == SchoolNet.CHAL_MISS_LEAD;
        int reading = switch (cv) {
            case SchoolNet.CHAL_ARMED, SchoolNet.CHAL_RETEST_7 -> data.shieldReading();
            case SchoolNet.CHAL_RETEST_100 -> 100;
            case SchoolNet.CHAL_WIN_LEAD, SchoolNet.CHAL_MISS_LEAD,
                 SchoolNet.CHAL_WIN_SOURCE, SchoolNet.CHAL_MISS_SOURCE -> data.shieldReading();
            default -> -1;
        };

        // Detector on right
        g.fill(x + 126, y + 64, x + 144, y + 86, CYAN);
        if (cv == SchoolNet.CHAL_ARMED) {
            // Covered mystery shroud over source + slot
            g.fill(x + 22, y + 44, x + 118, y + 108, 0xff162738);
            g.renderOutline(x + 22, y + 44, 96, 64, GOLD);
            fit(g, font, tr("chal.shroud"), x + 30, y + 69, 80, GOLD);
            g.fill(x + 118, y + 74, x + 126, y + 76, 0x776ee7fc);
        } else if (cv == SchoolNet.CHAL_RETEST_100 || cv == SchoolNet.CHAL_RETEST_7) {
            // Slot cleared; source still veiled; beam reflects retest reading
            g.fill(x + 22, y + 54, x + 46, y + 96, 0xff162738);
            g.renderOutline(x + 22, y + 54, 24, 42, CYAN);
            fit(g, font, Component.literal("?"), x + 31, y + 71, 10, GOLD);
            g.renderOutline(x + 76, y + 48, 12, 56, 0xff28465e);
            fit(g, font, tr("chal.slot_empty"), x + 66, y + 37, 36, MUTED);
            int beams = cv == SchoolNet.CHAL_RETEST_100 ? 4 : 1;
            int col = cv == SchoolNet.CHAL_RETEST_100 ? 0xff6ee7fc : 0x666ee7fc;
            for (int i = 0; i < beams; i++) g.fill(x + 48, y + 68 + i * 4, x + 124, y + 69 + i * 4, col);
        } else if (revealed) {
            // Full ground-truth reveal!
            g.fill(x + 24, y + 66, x + 40, y + 84, wasLead ? GOLD : 0xff6b5730);
            fit(g, font, Component.literal(wasLead ? "γ" : "γ↓"), x + 26, y + 71, 14, wasLead ? INK : PAPER);
            if (wasLead) {
                for (int i = 0; i < 4; i++) g.fill(x + 42, y + 68 + i * 4, x + 76, y + 69 + i * 4, 0xff6ee7fc);
                g.fill(x + 76, y + 48, x + 88, y + 104, 0xff708496);
                g.renderOutline(x + 76, y + 48, 12, 56, PAPER);
                fit(g, font, Component.literal("Pb"), x + 76, y + 37, 16, PAPER);
                g.fill(x + 88, y + 74, x + 124, y + 75, 0x666ee7fc);
            } else {
                g.fill(x + 42, y + 74, x + 124, y + 75, 0x666ee7fc);
                fit(g, font, tr("chal.low_src"), x + 22, y + 90, 88, GOLD);
            }
        } else {
            g.fill(x + 24, y + 66, x + 40, y + 84, GOLD);
            fit(g, font, Component.literal("γ"), x + 29, y + 71, 12, INK);
            g.renderOutline(x + 76, y + 48, 12, 56, 0xff28465e);
        }

        if (reading < 0) {
            fit(g, font, tr("meter.standby"), x + 18, y + 126, 132, MUTED);
            bar(g, x + 18, y + 140, 132, 0.0, LINE);
        } else {
            fit(g, font, tr("meter.reading", reading), x + 18, y + 126, 132, reading == 100 ? GOLD : CYAN);
            bar(g, x + 18, y + 140, 132, reading / 100.0, reading == 100 ? ALERT : GREEN);
        }
        fit(g, font, tr("chal.wins", data.chalWins()), x + 18, y + 153, 132, GREEN);
        paragraph(g, font, tr("chal.rule"), x + 18, y + 165, 132, 34, MUTED);

        g.fill(x + 164, y + 49, x + 302, y + 95, INK);
        fit(g, font, tr("chal.title"), x + 170, y + 53, 126, GOLD);
        paragraph(g, font, tr("chal.desc"), x + 170, y + 65, 126, 28, PAPER);
        g.fill(x + 164, y + 150, x + 302, y + 204, INK);
        drawFeedback(g, x + 168, y + 154, 130, 48);
    }

    private void drawBoard(GuiGraphics g, int x, int y) {
        g.fill(x + 10, y + 26, x + 302, y + 84, 0xff0d2926);
        g.renderOutline(x + 10, y + 26, 292, 58, 0xff3b6e67);
        fit(g, font, Component.literal("核理启蒙  /  NUCLEAR LAB"), x + 20, y + 33, 272, GOLD);
        fit(g, font, Component.literal("α · β · γ · n    |    CO₂ → ΔF → ΔT"), x + 20, y + 48, 272, PAPER);
        fit(g, font, tr("board.screening", data.screenInfo().isEmpty() ? "0/100" : data.screenInfo()),
                x + 20, y + 64, 272, CYAN);

        g.fill(x + 10, y + 90, x + 302, y + 138, INK);
        fit(g, font, tr("board.quiz_head"), x + 18, y + 96, 276, GOLD);
        paragraph(g, font, tr("board.quiz_body"), x + 18, y + 110, 276, 24, PAPER);

        g.fill(x + 10, y + 172, x + 302, y + 204, INK);
        drawFeedback(g, x + 18, y + 176, 276, 24);
    }

    private void drawFeedback(GuiGraphics g, int x, int y, int w, int h) {
        if (data.feedback().isEmpty()) {
            paragraph(g, font, tr("fb.ready"), x, y, w, h, MUTED);
            return;
        }
        int color = switch (data.feedback()) {
            case "track_ok", "shielded", "unshielded_credited", "quiz_ok", "claimed", "screened",
                 "chal_win_lead", "chal_win_source" -> GREEN;
            case "track_wrong", "quiz_wrong", "chal_miss_lead", "chal_miss_source" -> ALERT;
            case "shielded_first", "chal_armed", "chal_coop_set" -> GOLD;
            default -> CYAN;
        };
        Component msg = switch (data.feedback()) {
            case "track_ok" -> Component.translatable("climate.nucleolab.track_ok");
            case "shielded" -> Component.translatable("climate.nucleolab.shielded", data.shieldReading());
            case "shielded_first" -> tr("fb.shielded_first", data.shieldReading());
            case "chal_retest_low" -> tr("fb.chal_retest_low", data.shieldReading());
            case "quiz_ok" -> Component.translatable("climate.nucleolab.quiz_ok");
            default -> tr("fb." + data.feedback());
        };
        paragraph(g, font, msg, x, y, w, h, color);
    }
}
