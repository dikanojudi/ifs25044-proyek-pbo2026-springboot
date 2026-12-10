package org.delcom.ifs25044springbootcvlens.domain.entity;

import java.time.LocalDateTime;
import java.util.List;

/** Hasil pencocokan satu CV dengan satu lowongan. id = null berarti masih preview (belum disimpan). */
public class MatchResult {
    private Integer id;
    private final int cvId;
    private final int jobId;
    private final String jobTitle;
    private final int ruleScore;
    private final int aiScore;
    private final int finalScore;
    private final List<String> matchedSkills;
    private final List<String> missingSkills;
    private final String advice;
    private final List<String> learningSuggestions;
    private final LocalDateTime createdAt;

    public MatchResult(Integer id, int cvId, int jobId, String jobTitle, int ruleScore, int aiScore,
                       int finalScore, List<String> matchedSkills, List<String> missingSkills,
                       String advice, List<String> learningSuggestions, LocalDateTime createdAt) {
        this.id = id;
        this.cvId = cvId;
        this.jobId = jobId;
        this.jobTitle = jobTitle;
        this.ruleScore = ruleScore;
        this.aiScore = aiScore;
        this.finalScore = finalScore;
        this.matchedSkills = matchedSkills;
        this.missingSkills = missingSkills;
        this.advice = advice;
        this.learningSuggestions = learningSuggestions;
        this.createdAt = createdAt;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public int getCvId() {
        return cvId;
    }

    public int getJobId() {
        return jobId;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public int getRuleScore() {
        return ruleScore;
    }

    public int getAiScore() {
        return aiScore;
    }

    public int getFinalScore() {
        return finalScore;
    }

    public List<String> getMatchedSkills() {
        return matchedSkills;
    }

    public List<String> getMissingSkills() {
        return missingSkills;
    }

    public String getAdvice() {
        return advice;
    }

    public List<String> getLearningSuggestions() {
        return learningSuggestions;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
