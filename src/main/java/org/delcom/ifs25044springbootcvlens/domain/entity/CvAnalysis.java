package org.delcom.ifs25044springbootcvlens.domain.entity;

import java.time.LocalDateTime;
import java.util.List;

/** Review CV oleh AI yang sudah disimpan. */
public class CvAnalysis {
    private Integer id;
    private final int cvId;
    private final String summary;
    private final List<String> strengths;
    private final List<String> weaknesses;
    private final List<String> suggestions;
    private final LocalDateTime createdAt;

    public CvAnalysis(Integer id, int cvId, String summary, List<String> strengths,
                      List<String> weaknesses, List<String> suggestions, LocalDateTime createdAt) {
        this.id = id;
        this.cvId = cvId;
        this.summary = summary;
        this.strengths = strengths;
        this.weaknesses = weaknesses;
        this.suggestions = suggestions;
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

    public String getSummary() {
        return summary;
    }

    public List<String> getStrengths() {
        return strengths;
    }

    public List<String> getWeaknesses() {
        return weaknesses;
    }

    public List<String> getSuggestions() {
        return suggestions;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
