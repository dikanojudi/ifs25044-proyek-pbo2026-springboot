package org.delcom.ifs25044springbootcvlens.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.delcom.ifs25044springbootcvlens.adapter.ai.InMemoryCvLensAiService;
import org.delcom.ifs25044springbootcvlens.adapter.repository.CvAnalysisRepository;
import org.delcom.ifs25044springbootcvlens.adapter.repository.CvRepository;
import org.delcom.ifs25044springbootcvlens.adapter.repository.JobRepository;
import org.delcom.ifs25044springbootcvlens.adapter.repository.MatchResultRepository;
import org.delcom.ifs25044springbootcvlens.adapter.repository.SkillRepository;
import org.delcom.ifs25044springbootcvlens.domain.entity.AiCvReview;
import org.delcom.ifs25044springbootcvlens.domain.entity.AiMatchEvaluation;
import org.delcom.ifs25044springbootcvlens.domain.entity.Cv;
import org.delcom.ifs25044springbootcvlens.domain.entity.CvAnalysis;
import org.delcom.ifs25044springbootcvlens.domain.entity.CvLensSummary;
import org.delcom.ifs25044springbootcvlens.domain.entity.JobLevel;
import org.delcom.ifs25044springbootcvlens.domain.entity.JobPosting;
import org.delcom.ifs25044springbootcvlens.domain.entity.MatchResult;
import org.delcom.ifs25044springbootcvlens.domain.entity.Skill;
import org.delcom.ifs25044springbootcvlens.domain.entity.SkillCategory;
import org.delcom.ifs25044springbootcvlens.domain.exception.EntityNotFoundException;
import org.delcom.ifs25044springbootcvlens.domain.exception.ValidationException;
import org.delcom.ifs25044springbootcvlens.domain.scoring.MatchScorer;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AiAndHistoryUseCaseTest {

    private CvAnalysisRepository analyses;
    private MatchResultRepository matches;
    private CvUseCase cvUseCase;
    private JobUseCase jobUseCase;
    private CvLensAiUseCase ai;
    private HistoryUseCase history;
    private Cv cv;
    private JobPosting job;

    @BeforeEach
    void setUp() throws Exception {
        CvRepository cvs = new CvRepository();
        analyses = new CvAnalysisRepository(cvs);
        matches = new MatchResultRepository(cvs);
        SkillUseCase skills = new SkillUseCase(new SkillRepository());
        cvUseCase = new CvUseCase(cvs, skills);
        jobUseCase = new JobUseCase(new JobRepository(), skills);
        Skill java = skills.addSkill("Java", SkillCategory.BAHASA_PEMROGRAMAN);
        Skill docker = skills.addSkill("Docker", SkillCategory.TOOLS);
        cv = cvUseCase.addCv(1, "CV Backend", "Ringkas", "S1", "Membangun backend", List.of(java.getId()), null, null);
        job = jobUseCase.addJob("Backend Intern", "PT A", "Backend", JobLevel.MAGANG, "Medan",
                "Membangun backend", List.of(java.getId(), docker.getId()));
        ai = new CvLensAiUseCase(new InMemoryCvLensAiService(), cvUseCase, jobUseCase, analyses, matches,
                MatchScorer.defaultScorer());
        history = new HistoryUseCase(cvs, analyses, matches, cvUseCase);
    }

    @Test
    void reviewIsPreviewUntilSaved() throws Exception {
        AiCvReview review = ai.reviewCv(1, cv.getId());
        assertThat(review.summary()).isNotBlank();
        assertThat(analyses.findAll()).isEmpty();

        CvAnalysis saved = ai.saveReview(1, cv.getId(), review);
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCvId()).isEqualTo(cv.getId());
        assertThat(saved.getStrengths()).isEqualTo(review.strengths());
        assertThat(analyses.findAll()).hasSize(1);
    }

    @Test
    void reviewAndSaveRejectInvalidInput() {
        assertThatThrownBy(() -> ai.saveReview(1, cv.getId(), null))
                .isInstanceOf(ValidationException.class).hasMessageContaining("review");
        assertThatThrownBy(() -> ai.reviewCv(2, cv.getId())).isInstanceOf(EntityNotFoundException.class);
        assertThatThrownBy(() -> ai.saveReview(2, cv.getId(), new AiCvReview("s", List.of(), List.of(), List.of())))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void matchCombinesRuleScoreAndAiScore() throws Exception {
        MatchResult preview = ai.evaluateMatch(1, cv.getId(), job.getId());
        assertThat(preview.getId()).isNull();
        assertThat(preview.getJobTitle()).isEqualTo("Backend Intern - PT A");
        assertThat(preview.getMatchedSkills()).containsExactly("Java");
        assertThat(preview.getMissingSkills()).containsExactly("Docker");
        assertThat(preview.getAiScore()).isEqualTo(70);
        assertThat(preview.getFinalScore()).isEqualTo(
                MatchScorer.defaultScorer().finalScore(preview.getRuleScore(), 70));
        assertThat(preview.getAdvice()).isNotBlank();
        assertThat(preview.getLearningSuggestions()).isNotEmpty();
        assertThat(matches.findAll()).isEmpty();

        MatchResult saved = ai.saveMatch(1, preview);
        assertThat(saved.getId()).isNotNull();
        assertThat(matches.findAll()).hasSize(1);
    }

    @Test
    void aiScoreIsClampedAndInputsAreChecked() throws Exception {
        CvLensAiUseCase wild = new CvLensAiUseCase(
                new InMemoryCvLensAiService(new AiCvReview("s", List.of("a"), List.of(), List.of()),
                        new AiMatchEvaluation(500, "x", List.of())),
                cvUseCase, jobUseCase, analyses, matches, MatchScorer.defaultScorer());
        assertThat(wild.evaluateMatch(1, cv.getId(), job.getId()).getAiScore()).isEqualTo(100);

        assertThatThrownBy(() -> ai.evaluateMatch(2, cv.getId(), job.getId()))
                .isInstanceOf(EntityNotFoundException.class);
        assertThatThrownBy(() -> ai.evaluateMatch(1, cv.getId(), 99)).isInstanceOf(EntityNotFoundException.class);
        assertThatThrownBy(() -> ai.saveMatch(1, null)).isInstanceOf(ValidationException.class);
        MatchResult preview = ai.evaluateMatch(1, cv.getId(), job.getId());
        assertThatThrownBy(() -> ai.saveMatch(2, preview)).isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void historyAndSummary() throws Exception {
        assertThat(history.getSummary(1)).isEqualTo(new CvLensSummary(1, 0, 0, 0));

        ai.saveReview(1, cv.getId(), ai.reviewCv(1, cv.getId()));
        MatchResult first = ai.saveMatch(1, ai.evaluateMatch(1, cv.getId(), job.getId()));
        ai.saveMatch(1, ai.evaluateMatch(1, cv.getId(), job.getId()));

        CvLensSummary summary = history.getSummary(1);
        assertThat(summary.cvCount()).isEqualTo(1);
        assertThat(summary.reviewCount()).isEqualTo(1);
        assertThat(summary.matchCount()).isEqualTo(2);
        assertThat(summary.bestScore()).isEqualTo(first.getFinalScore());
        assertThat(history.getSummary(2)).isEqualTo(new CvLensSummary(0, 0, 0, 0));

        assertThat(history.analysesOf(1, cv.getId())).hasSize(1);
        assertThat(history.matchesOf(1, cv.getId())).hasSize(2);
        assertThatThrownBy(() -> history.analysesOf(2, cv.getId())).isInstanceOf(EntityNotFoundException.class);
        assertThatThrownBy(() -> history.matchesOf(2, cv.getId())).isInstanceOf(EntityNotFoundException.class);
    }
}
