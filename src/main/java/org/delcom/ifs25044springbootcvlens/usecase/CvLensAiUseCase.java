package org.delcom.ifs25044springbootcvlens.usecase;

import org.delcom.ifs25044springbootcvlens.domain.entity.AiCvReview;
import org.delcom.ifs25044springbootcvlens.domain.entity.AiMatchEvaluation;
import org.delcom.ifs25044springbootcvlens.domain.entity.Cv;
import org.delcom.ifs25044springbootcvlens.domain.entity.CvAnalysis;
import org.delcom.ifs25044springbootcvlens.domain.entity.JobPosting;
import org.delcom.ifs25044springbootcvlens.domain.entity.MatchResult;
import org.delcom.ifs25044springbootcvlens.domain.entity.SkillGap;
import org.delcom.ifs25044springbootcvlens.domain.exception.DomainException;
import org.delcom.ifs25044springbootcvlens.domain.exception.ValidationException;
import org.delcom.ifs25044springbootcvlens.domain.repository.ICvAnalysisRepository;
import org.delcom.ifs25044springbootcvlens.domain.repository.ICvLensAiService;
import org.delcom.ifs25044springbootcvlens.domain.repository.IMatchResultRepository;
import org.delcom.ifs25044springbootcvlens.domain.scoring.MatchScorer;
import java.time.LocalDateTime;

/**
 * Review CV dan pencocokan lowongan lewat port AI. Alurnya selalu: proses (preview) lalu simpan.
 * Metode "review/evaluate" tidak menyimpan apa pun; hanya "save..." yang menulis ke repository.
 */
public class CvLensAiUseCase {

    private final ICvLensAiService aiService;
    private final CvUseCase cvUseCase;
    private final JobUseCase jobUseCase;
    private final ICvAnalysisRepository analyses;
    private final IMatchResultRepository matches;
    private final MatchScorer scorer;

    public CvLensAiUseCase(ICvLensAiService aiService, CvUseCase cvUseCase, JobUseCase jobUseCase,
                           ICvAnalysisRepository analyses, IMatchResultRepository matches,
                           MatchScorer scorer) {
        this.aiService = aiService;
        this.cvUseCase = cvUseCase;
        this.jobUseCase = jobUseCase;
        this.analyses = analyses;
        this.matches = matches;
        this.scorer = scorer;
    }

    /** Preview review CV dari AI (belum disimpan). */
    public AiCvReview reviewCv(int userId, Integer cvId) throws DomainException {
        return aiService.reviewCv(cvUseCase.getOwnedCv(userId, cvId));
    }

    public CvAnalysis saveReview(int userId, Integer cvId, AiCvReview review) throws DomainException {
        if (review == null) {
            throw new ValidationException("Tidak ada hasil review untuk disimpan");
        }
        Cv cv = cvUseCase.getOwnedCv(userId, cvId);
        return analyses.add(new CvAnalysis(null, cv.getId(), review.summary(), review.strengths(),
                review.weaknesses(), review.suggestions(), LocalDateTime.now()));
    }

    /** Preview pencocokan: skor aturan (Java) + penilaian AI. Hasilnya belum disimpan (id = null). */
    public MatchResult evaluateMatch(int userId, Integer cvId, Integer jobId) throws DomainException {
        Cv cv = cvUseCase.getOwnedCv(userId, cvId);
        JobPosting job = jobUseCase.getJob(jobId);
        SkillGap gap = SkillGap.of(cv, job);
        int ruleScore = scorer.ruleScore(cv, job);
        AiMatchEvaluation ai = aiService.evaluateMatch(cv, job, gap);
        int aiScore = MatchScorer.clamp(ai.score());
        return new MatchResult(null, cv.getId(), job.getId(), job.getTitle() + " - " + job.getCompany(),
                ruleScore, aiScore, scorer.finalScore(ruleScore, aiScore), gap.matched(), gap.missing(),
                ai.advice(), ai.learningSuggestions(), LocalDateTime.now());
    }

    public MatchResult saveMatch(int userId, MatchResult result) throws DomainException {
        if (result == null) {
            throw new ValidationException("Tidak ada hasil pencocokan untuk disimpan");
        }
        cvUseCase.getOwnedCv(userId, result.getCvId());
        return matches.add(result);
    }
}
