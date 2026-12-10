package org.delcom.ifs25044springbootcvlens.domain.entity;

import java.util.Comparator;

/** Opsi pengurutan daftar lowongan. Default UI: NEWEST_FIRST. */
public enum JobSortOption {
    NEWEST_FIRST("Terbaru",
            Comparator.comparing(JobPosting::getCreatedAt).thenComparing(JobPosting::getId).reversed()),
    TITLE_AZ("Posisi A-Z",
            Comparator.comparing(JobPosting::getTitle, String.CASE_INSENSITIVE_ORDER)),
    COMPANY_AZ("Perusahaan A-Z",
            Comparator.comparing(JobPosting::getCompany, String.CASE_INSENSITIVE_ORDER));

    private final String label;
    private final Comparator<JobPosting> comparator;

    JobSortOption(String label, Comparator<JobPosting> comparator) {
        this.label = label;
        this.comparator = comparator;
    }

    public String label() {
        return label;
    }

    public Comparator<JobPosting> comparator() {
        return comparator;
    }
}
