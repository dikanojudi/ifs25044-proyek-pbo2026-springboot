package org.delcom.ifs25044springbootcvlens.domain.entity;

/** Tingkat posisi pada lowongan. */
public enum JobLevel {
    MAGANG("Magang"),
    JUNIOR("Junior");

    private final String label;

    JobLevel(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
