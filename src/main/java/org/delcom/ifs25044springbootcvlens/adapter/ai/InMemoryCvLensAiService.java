package org.delcom.ifs25044springbootcvlens.adapter.ai;

import org.delcom.ifs25044springbootcvlens.domain.entity.AiCvReview;
import org.delcom.ifs25044springbootcvlens.domain.entity.AiMatchEvaluation;
import org.delcom.ifs25044springbootcvlens.domain.entity.Cv;
import org.delcom.ifs25044springbootcvlens.domain.entity.JobPosting;
import org.delcom.ifs25044springbootcvlens.domain.entity.SkillGap;
import org.delcom.ifs25044springbootcvlens.domain.repository.ICvLensAiService;
import java.util.List;

/** Stub AI deterministik untuk unit test dan CI (tanpa jaringan). */
public class InMemoryCvLensAiService implements ICvLensAiService {

    private final AiCvReview review;
    private final AiMatchEvaluation evaluation;

    public InMemoryCvLensAiService() {
        this(new AiCvReview("CV cukup baik namun perlu bukti hasil kerja.",
                        List.of("Skill teknis jelas"), List.of("Belum ada tautan portofolio"),
                        List.of("Tambahkan tautan GitHub")),
                new AiMatchEvaluation(70, "Profil cukup relevan dengan lowongan.",
                        List.of("Pelajari skill yang masih kurang")));
    }

    public InMemoryCvLensAiService(AiCvReview review, AiMatchEvaluation evaluation) {
        this.review = review;
        this.evaluation = evaluation;
    }

    @Override
    public AiCvReview reviewCv(Cv cv) {
        return review;
    }

    @Override
    public AiMatchEvaluation evaluateMatch(Cv cv, JobPosting job, SkillGap gap) {
        return evaluation;
    }
}
