package org.delcom.ifs25044springbootcvlens.domain.scoring;

import org.delcom.ifs25044springbootcvlens.domain.entity.Cv;
import org.delcom.ifs25044springbootcvlens.domain.entity.JobPosting;
import java.util.List;

/** Skor akhir = 70% skor aturan (strategi) + 30% skor penilaian AI. */
public class MatchScorer {

    static final double RULE_WEIGHT = 0.7;
    static final double AI_WEIGHT = 0.3;

    private final List<ScoringStrategy> strategies;

    public MatchScorer(List<ScoringStrategy> strategies) {
        if (strategies.isEmpty()) {
            throw new IllegalArgumentException("Minimal satu strategi penilaian");
        }
        this.strategies = List.copyOf(strategies);
    }

    public static MatchScorer defaultScorer() {
        return new MatchScorer(List.of(new SkillMatchStrategy(), new KeywordMatchStrategy()));
    }

    /** Rata-rata berbobot seluruh strategi. */
    public int ruleScore(Cv cv, JobPosting job) {
        double totalWeight = 0;
        double weighted = 0;
        for (ScoringStrategy strategy : strategies) {
            weighted += strategy.score(cv, job) * strategy.weight();
            totalWeight += strategy.weight();
        }
        if (totalWeight <= 0) {
            return 0;
        }
        return (int) Math.round(weighted / totalWeight);
    }

    public int finalScore(int ruleScore, int aiScore) {
        return (int) Math.round(ruleScore * RULE_WEIGHT + clamp(aiScore) * AI_WEIGHT);
    }

    public static int clamp(int score) {
        return Math.max(0, Math.min(100, score));
    }
}
