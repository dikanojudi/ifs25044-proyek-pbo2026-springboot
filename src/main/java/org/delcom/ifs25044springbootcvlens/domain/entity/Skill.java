package org.delcom.ifs25044springbootcvlens.domain.entity;

/** Skill yang bisa dimiliki CV dan dibutuhkan lowongan. */
public class Skill {
    private Integer id;
    private final String name;
    private final SkillCategory category;

    public Skill(Integer id, String name, SkillCategory category) {
        this.id = id;
        this.name = name;
        this.category = category;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public SkillCategory getCategory() {
        return category;
    }
}
