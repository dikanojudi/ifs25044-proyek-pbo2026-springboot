package org.delcom.ifs25044springbootcvlens.domain.entity;

/** Kategori skill, dipakai untuk mengelompokkan pilihan skill di form. */
public enum SkillCategory {
    BAHASA_PEMROGRAMAN("Bahasa Pemrograman"),
    FRAMEWORK("Framework & Library"),
    DATABASE("Database"),
    TOOLS("Tools & Praktik"),
    SOFT_SKILL("Soft Skill"),
    LAINNYA("Lainnya");

    private final String label;

    SkillCategory(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
