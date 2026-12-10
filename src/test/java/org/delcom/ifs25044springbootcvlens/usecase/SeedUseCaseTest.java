package org.delcom.ifs25044springbootcvlens.usecase;

import static org.assertj.core.api.Assertions.assertThat;

import org.delcom.ifs25044springbootcvlens.adapter.repository.JobRepository;
import org.delcom.ifs25044springbootcvlens.adapter.repository.SkillRepository;
import org.delcom.ifs25044springbootcvlens.domain.entity.JobPosting;
import org.junit.jupiter.api.Test;

class SeedUseCaseTest {

    @Test
    void seedsCatalogOnceAndKeepsExistingData() {
        SkillRepository skills = new SkillRepository();
        JobRepository jobs = new JobRepository();
        SeedUseCase seed = new SeedUseCase(skills, jobs);

        seed.seedIfEmpty();
        int skillCount = skills.findAll().size();
        int jobCount = jobs.findAll().size();
        assertThat(skillCount).isGreaterThan(40);
        assertThat(jobCount).isEqualTo(10);
        assertThat(jobs.findAll()).allSatisfy(j -> assertThat(j.getSkills()).isNotEmpty());
        assertThat(jobs.findAll()).extracting(JobPosting::getTitle).contains("Backend Developer Intern");

        seed.seedIfEmpty(); // idempoten
        assertThat(skills.findAll()).hasSize(skillCount);
        assertThat(jobs.findAll()).hasSize(jobCount);
    }
}
