package org.delcom.ifs25044springbootcvlens.domain.entity;

public enum JobLevelFilter {
    ALL("Semua"),
    MAGANG("Magang"),
    JUNIOR("Junior");

    private final String label;

    JobLevelFilter(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public boolean matches(JobPosting job) {
        return this == ALL || name().equals(job.getLevel().name());
    }
}
