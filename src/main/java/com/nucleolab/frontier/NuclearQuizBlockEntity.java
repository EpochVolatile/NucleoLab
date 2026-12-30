package com.nucleolab.frontier;

import com.nucleolab.guide.GuideContent;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.guide.QuizProgress;
import net.minecraft.world.entity.player.Player;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.physics.frontier.NuclearQuizBank;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.frontier.FrontierContent.*;

/** The terminal owns the reward slot. Each viewer owns their questions, feedback and score. */
public final class NuclearQuizBlockEntity extends LabMachine {
    // Old machines did not record a player UUID. Retain their data without crediting it to a stranger.
    private final CompoundTag legacy = new CompoundTag();

    NuclearQuizBlockEntity(BlockPos pos, BlockState state) {
        super(QUIZ_ENTITY.get(), pos, state, QUIZ_MENU);
    }

    private QuizProgress progress(Player player) {
        if (!player.hasData(GuideContent.QUIZ) && legacy.contains("Q")) {
            player.setData(GuideContent.QUIZ, new QuizProgress(legacy.getInt("Q"), 0, java.util.Set.of(), 0, -1));
        }
        if(!player.hasData(GuideContent.QUIZ)&&player instanceof ServerPlayer server)
            player.setData(GuideContent.QUIZ,preferTeam(server,QuizProgress.empty()));
        return player.getData(GuideContent.QUIZ);
    }

    private QuizProgress preferTeam(ServerPlayer p,QuizProgress state){
        if(!com.nucleolab.team.Progression.share.getAsBoolean()||
            com.nucleolab.team.ResearchData.get(p.serverLevel()).roster.team(p.getUUID())==null)return state;
        return state.preferUnsolved(com.nucleolab.team.Collective.ledger(p.serverLevel(),p.getUUID()));
    }

    public int currentQuestionIndex(Player player) { return progress(player).question(); }
    public int lastExplainedIndex(Player player) { return progress(player).explained(); }

    public boolean answer(ServerPlayer player, int option) {
        if (player == null || player.isSpectator() || option < 0 || option > 3) return false;
        var previous = progress(player);
        var grade = NuclearQuizBank.grade(previous.question(), option, previous.streak(), previous.solved().size());
        var next = previous.answered(grade);
        player.setData(GuideContent.QUIZ, next);
        if (grade.correct()) {
            com.nucleolab.team.Collective.refresh(player);
            player.setData(GuideContent.QUIZ,preferTeam(player,next));
            if (next.solved().size() > previous.solved().size())
                player.giveExperiencePoints(grade.xpAwarded());
            if (next.solved().size() >= 3) GuideProgress.observeQuizExam(player);
            if (next.streak() >= 5 && next.solved().size() >= 5 && stack(0).isEmpty()
                    && !player.getData(GuideContent.MEDAL_ISSUED)) {
                player.setData(GuideContent.MEDAL_ISSUED, true);
                inventory().setStackInSlot(0, new ItemStack(ACADEMICIAN_MEDALLION.get()));
            }
        }
        return grade.correct();
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        if (button >= 0 && button <= 3) {
            answer(player, button);
            return true;
        }
        if (button != 4) return false;
        player.setData(GuideContent.QUIZ, preferTeam(player,progress(player).skip()));
        return true;
    }

    @Override protected int reading(int index) { return index == 4 ? -1 : 0; }

    @Override protected int reading(Player viewer, int index) {
        var state = progress(viewer);
        return switch (index) {
            case 0 -> state.question();
            case 1 -> state.streak();
            case 2 -> viewer instanceof ServerPlayer sp?Math.max(state.solved().size(),com.nucleolab.team.Collective.ledger(sp.serverLevel(),sp.getUUID()).count("quiz")):state.solved().size();
            case 3 -> state.result();
            case 4 -> state.explained();
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.saveAdditional(tag, r);
        tag.merge(legacy);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider r) {
        super.loadAdditional(tag, r);
        for (String key : new String[]{"Q", "Str", "Tot", "Res", "Exp"}) {
            if (tag.contains(key)) legacy.putInt(key, tag.getInt(key));
            else legacy.remove(key);
        }
    }
}
