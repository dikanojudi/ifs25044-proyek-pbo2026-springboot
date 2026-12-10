package org.delcom.ifs25044springbootcvlens.domain.entity;

import java.util.Comparator;

/** Opsi pengurutan daftar CV. Default UI: NEWEST_FIRST. */
public enum CvSortOption {
    NEWEST_FIRST("Terbaru",
            Comparator.comparing(Cv::getCreatedAt).thenComparing(Cv::getId).reversed()),
    OLDEST_FIRST("Terlama",
            Comparator.comparing(Cv::getCreatedAt).thenComparing(Cv::getId)),
    TITLE_AZ("Judul A-Z",
            Comparator.comparing(Cv::getTitle, String.CASE_INSENSITIVE_ORDER)),
    MOST_SKILLS("Skill terbanyak",
            Comparator.comparingInt((Cv cv) -> cv.getSkills().size()).reversed());

    private final String label;
    private final Comparator<Cv> comparator;

    CvSortOption(String label, Comparator<Cv> comparator) {
        this.label = label;
        this.comparator = comparator;
    }

    public String label() {
        return label;
    }

    public Comparator<Cv> comparator() {
        return comparator;
    }
}
