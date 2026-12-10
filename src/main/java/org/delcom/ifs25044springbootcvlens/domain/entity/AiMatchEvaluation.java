package org.delcom.ifs25044springbootcvlens.domain.entity;

import java.util.List;

/** Penilaian kecocokan CV dengan lowongan dari AI. */
public record AiMatchEvaluation(int score, String advice, List<String> learningSuggestions) {
}
