package org.delcom.ifs25044springbootcvlens.domain.entity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/** Satu CV milik seorang pengguna. */
public class Cv {
    private Integer id;
    private final int userId;
    private String title;
    private String summary;
    private String education;
    private String experience;
    private String photoPath;
    private List<Skill> skills;
    private final LocalDateTime createdAt;

    public Cv(Integer id, int userId, String title, String summary, String education,
              String experience, String photoPath, List<Skill> skills, LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.title = title;
        this.summary = summary;
        this.education = education;
        this.experience = experience;
        this.photoPath = photoPath;
        this.skills = skills;
        this.createdAt = createdAt;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getEducation() {
        return education;
    }

    public void setEducation(String education) {
        this.education = education;
    }

    public String getExperience() {
        return experience;
    }

    public void setExperience(String experience) {
        this.experience = experience;
    }

    public String getPhotoPath() {
        return photoPath;
    }

    public void setPhotoPath(String photoPath) {
        this.photoPath = photoPath;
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

    /** Nama skill, diurutkan A-Z tanpa membedakan huruf besar/kecil. */
    public List<String> skillNames() {
        return skills.stream().map(Skill::getName).sorted(String.CASE_INSENSITIVE_ORDER).toList();
    }

    /** Seluruh isi CV dalam satu teks (untuk pencocokan kata kunci). */
    public String fullText() {
        return title + " " + summary + " " + education + " " + experience + " "
                + skills.stream().map(Skill::getName).collect(Collectors.joining(" "));
    }
}
