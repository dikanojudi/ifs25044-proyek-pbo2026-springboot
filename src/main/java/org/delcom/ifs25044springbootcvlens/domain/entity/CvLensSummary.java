package org.delcom.ifs25044springbootcvlens.domain.entity;

/** Ringkasan dashboard seorang pengguna. */
public record CvLensSummary(int cvCount, int reviewCount, int matchCount, int bestScore) {
}
