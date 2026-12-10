package org.delcom.ifs25044springbootcvlens.domain.entity;

import java.util.List;

/** Hasil review CV dari AI sebelum disimpan (preview). */
public record AiCvReview(String summary, List<String> strengths, List<String> weaknesses,
                         List<String> suggestions) {
}
