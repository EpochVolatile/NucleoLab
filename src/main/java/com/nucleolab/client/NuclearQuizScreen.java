package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.frontier.NuclearQuizBank;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** Interactive Bilingual Nuclear & Particle Physics Exam Terminal Screen (Awards XP & Medallions!). */
final class NuclearQuizScreen extends MachineScreen {
    private final LabButton[] choiceBtns = new LabButton[4];

    NuclearQuizScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "QUIZ");
    }

    @Override protected void init() {
        super.init();
        for (int i = 0; i < 4; i++) {
            choiceBtns[i] = control(10, 75 + i * 27, 131, 25, Component.empty(), i).wrapped();
        }
        control(10, 188, 86, 20, Component.translatable("frontier.nucleolab.quiz.btn_skip"), 4);
    }

    @Override protected void updateControls() {
        var q = NuclearQuizBank.byIndex(v(0));
        for (int i = 0; i < 4; i++) {
            var choice = Component.translatable(q.choiceKey(i));
            if (!choice.equals(choiceBtns[i].getMessage())) {
                choiceBtns[i].setMessage(choice);
            }
        }
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        var q = NuclearQuizBank.byIndex(v(0));
        int streak = v(1);
        int total = v(2);
        int last = v(3);
        int explainedIdx = v(4);

        label(g, Component.translatable("civ22.nucleolab.quiz.header",
                q.id(), NuclearQuizBank.QUESTIONS.size(), streak, total), 10, 28, 130, GOLD);
        paragraph(g, font, Component.translatable(q.promptKey()), 10, 40, 130, 33, PAPER);
        label(g, Component.translatable("ui.nucleolab.quiz_prize"), 99, 211, 34, GOLD);

        int px = 150, py = 29, pw = 158, ph = 93;
        g.fill(px, py, px + pw, py + ph, 0xff06101a);
        g.renderOutline(px, py, pw, ph, LINE);
        label(g, Component.translatable(last == 1 ? "frontier.nucleolab.quiz.correct"
                : last == 2 ? "frontier.nucleolab.quiz.wrong" : "frontier.nucleolab.quiz.ready"),
                px + 4, py + 6, pw - 8, last == 1 ? GREEN : last == 2 ? ALERT : CYAN);
        Component explanation = (last != 0 && explainedIdx >= 0)
                ? Component.translatable(NuclearQuizBank.byIndex(explainedIdx).explainKey())
                : Component.translatable("civ22.nucleolab.quiz.no_spoiler");
        paragraph(g, font, explanation, px + 4, py + 21, pw - 8, 68, PAPER);
        label(g, Component.translatable("frontier.nucleolab.quiz.hint", NuclearQuizBank.QUESTIONS.size()),
                px + 3, 126, pw - 6, MUTED);
    }
}
