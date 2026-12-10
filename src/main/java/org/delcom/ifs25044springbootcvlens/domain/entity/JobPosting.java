package org.delcom.ifs25044springbootcvlens.domain.entity;

import java.time.LocalDateTime;
import java.util.List;

/** Lowongan magang/junior yang dikelola admin. */
public class JobPosting {
    private Integer id;
    private String title;
    private String company;
    private String field;
    private JobLevel level;
    private String location;
    private String description;
    private List<Skill> skills;
    private final LocalDateTime createdAt;

    public JobPosting(Integer id, String title, String company, String field, JobLevel level,
                      String location, String description, List<Skill> skills, LocalDateTime createdAt) {
        this.id = id;
        this.title = title;
        this.company = company;
        this.field = field;
        this.level = level;
        this.location = location;
        this.description = description;
        this.skills = skills;
        this.createdAt = createdAt;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getField() {
        return field;
    }

    public void setField(String field) {
        this.field = field;
    }

    public JobLevel getLevel() {
        return level;
    }

    public void setLevel(JobLevel level) {
        this.level = level;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<Skill> getSkills() {
        return skills;
    }

    public void setSkills(List<Skill> skills) {
        this.skills = skills;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<String> skillNames() {
        return skills.stream().map(Skill::getName).sorted(String.CASE_INSENSITIVE_ORDER).toList();
    }
}
