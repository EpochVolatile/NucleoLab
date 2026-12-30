package com.nucleolab.guide;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.nucleolab.physics.frontier.NuclearQuizBank;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Personal exam record. Stable question IDs, rather than indices or attempts, count for milestones. */
public record QuizProgress(int question, int streak, Set<Integer> solved, int result, int explained) {
    private static final Set<Integer> VALID_IDS = NuclearQuizBank.QUESTIONS.stream()
            .map(NuclearQuizBank.Question::id).collect(java.util.stream.Collectors.toUnmodifiableSet());
    public static final Codec<QuizProgress> CODEC = RecordCodecBuilder.create(b -> b.group(
            Codec.INT.fieldOf("question").forGetter(QuizProgress::question),
            Codec.INT.fieldOf("streak").forGetter(QuizProgress::streak),
            Codec.INT.listOf().xmap(Set::copyOf, List::copyOf).fieldOf("solved").forGetter(QuizProgress::solved),
            Codec.INT.fieldOf("result").forGetter(QuizProgress::result),
            Codec.INT.fieldOf("explained").forGetter(QuizProgress::explained)
    ).apply(b, QuizProgress::new));

    public QuizProgress {
        int size = NuclearQuizBank.QUESTIONS.size();
        question = Math.floorMod(question, size);
        solved = solved.stream().filter(VALID_IDS::contains).collect(java.util.stream.Collectors.toUnmodifiableSet());
        streak = Math.clamp(streak, 0, size);
        if (explained < 0 || explained >= size || (result != 1 && result != 2)) {
            result = 0;
            explained = -1;
        }
    }

    public static QuizProgress empty() { return new QuizProgress(0, 0, Set.of(), 0, -1); }

    /** Choose the next unclaimed question at an explicit navigation boundary.
     * Leave an already displayed question alone if another student answers it. */
    public QuizProgress preferUnsolved(com.nucleolab.physics.progression.Honours record){
        if(record.count("quiz")==0||record.count("quiz")>=VALID_IDS.size())return this;
        for(int i=0;i<VALID_IDS.size();i++){
            int index=(question+i)%VALID_IDS.size();
            if(!record.has("quiz/"+NuclearQuizBank.byIndex(index).id()))
                return i==0?this:new QuizProgress(index,streak,solved,result,explained);
        }
        return this;
    }

    public QuizProgress skip() { return new QuizProgress(question + 1, streak, solved, 0, -1); }

    public QuizProgress answered(NuclearQuizBank.QuizGrade grade) {
        if (!grade.correct()) return new QuizProgress(question, 0, solved, 2, question);
        var ids = new HashSet<>(solved);
        ids.add(NuclearQuizBank.byIndex(question).id());
        return new QuizProgress(question + 1, grade.nextStreak(), ids, 1, question);
    }
}
