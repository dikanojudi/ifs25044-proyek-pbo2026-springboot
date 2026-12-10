package org.delcom.ifs25044springbootcvlens.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.delcom.ifs25044springbootcvlens.adapter.repository.JobRepository;
import org.delcom.ifs25044springbootcvlens.adapter.repository.SkillRepository;
import org.delcom.ifs25044springbootcvlens.domain.entity.JobLevel;
import org.delcom.ifs25044springbootcvlens.domain.entity.JobLevelFilter;
import org.delcom.ifs25044springbootcvlens.domain.entity.JobPosting;
import org.delcom.ifs25044springbootcvlens.domain.entity.JobSortOption;
import org.delcom.ifs25044springbootcvlens.domain.entity.Skill;
import org.delcom.ifs25044springbootcvlens.domain.entity.SkillCategory;
import org.delcom.ifs25044springbootcvlens.domain.exception.EntityNotFoundException;
import org.delcom.ifs25044springbootcvlens.domain.exception.ValidationException;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JobUseCaseTest {

    private JobRepository repo;
    private JobUseCase useCase;
    private Skill java;

    @BeforeEach
    void setUp() throws Exception {
        repo = new JobRepository();
        SkillUseCase skills = new SkillUseCase(new SkillRepository());
        useCase = new JobUseCase(repo, skills);
        java = skills.addSkill("Java", SkillCategory.BAHASA_PEMROGRAMAN);
    }

    private JobPosting add(String title, String company, JobLevel level) throws Exception {
        return useCase.addJob(title, company, "Backend", level, "Medan", "Deskripsi", List.of(java.getId()));
    }

    @Test
    void addJobValidates() throws Exception {
        JobPosting job = useCase.addJob(" Backend Intern ", " PT A ", " Backend ", JobLevel.MAGANG, null,
                " Desk ", List.of(java.getId()));
        assertThat(job.getId()).isNotNull();
        assertThat(job.getTitle()).isEqualTo("Backend Intern");
        assertThat(job.getCompany()).isEqualTo("PT A");
        assertThat(job.getField()).isEqualTo("Backend");
        assertThat(job.getLocation()).isEmpty();
        assertThat(job.getDescription()).isEqualTo("Desk");
        assertThat(job.skillNames()).containsExactly("Java");

        assertThatThrownBy(() -> useCase.addJob(" ", "c", "f", JobLevel.MAGANG, "", "d", List.of()))
                .hasMessageContaining("Posisi wajib");
        assertThatThrownBy(() -> useCase.addJob("t", " ", "f", JobLevel.MAGANG, "", "d", List.of()))
                .hasMessageContaining("Perusahaan wajib");
        assertThatThrownBy(() -> useCase.addJob("t", "c", " ", JobLevel.MAGANG, "", "d", List.of()))
                .hasMessageContaining("Bidang wajib");
        assertThatThrownBy(() -> useCase.addJob("t", "c", "f", null, "", "d", List.of()))
                .hasMessage("Tingkat wajib dipilih");
        assertThatThrownBy(() -> useCase.addJob("t", "c", "f", JobLevel.MAGANG, "l".repeat(101), "d", List.of()))
                .hasMessageContaining("Lokasi maksimal");
        assertThatThrownBy(() -> useCase.addJob("t", "c", "f", JobLevel.MAGANG, "", " ", List.of()))
                .hasMessageContaining("Deskripsi wajib");
        assertThatThrownBy(() -> useCase.addJob("t", "c", "f", JobLevel.MAGANG, "", "d", List.of(99)))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void updateGetAndDelete() throws Exception {
        JobPosting job = add("Lama", "PT A", JobLevel.MAGANG);
        JobPosting updated = useCase.updateJob(job.getId(), "Baru", "PT B", "Data", JobLevel.JUNIOR, "Jakarta",
                "Desk baru", List.of());
        assertThat(updated.getTitle()).isEqualTo("Baru");
        assertThat(updated.getLevel()).isEqualTo(JobLevel.JUNIOR);
        assertThat(updated.getSkills()).isEmpty();

        assertThat(useCase.getJob(job.getId())).isSameAs(job);
        assertThatThrownBy(() -> useCase.getJob(null)).hasMessage("ID tidak valid");
        assertThatThrownBy(() -> useCase.getJob(-1)).isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> useCase.getJob(99)).isInstanceOf(EntityNotFoundException.class);

        useCase.deleteJob(job.getId());
        assertThat(repo.findAll()).isEmpty();
        assertThatThrownBy(() -> useCase.deleteJob(job.getId())).isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void listJobsFiltersAndSorts() throws Exception {
        JobPosting a = add("Backend Intern", "Zulu Co", JobLevel.MAGANG);
        JobPosting b = add("Data Junior", "Alpha Co", JobLevel.JUNIOR);

        assertThat(useCase.listJobs()).containsExactly(b, a);
        assertThat(useCase.listJobs(null, null, null)).containsExactly(b, a);
        assertThat(useCase.listJobs(" ZULU ", null, null)).containsExactly(a);
        assertThat(useCase.listJobs("java", JobLevelFilter.JUNIOR, JobSortOption.TITLE_AZ)).containsExactly(b);
        assertThat(useCase.listJobs("", JobLevelFilter.ALL, JobSortOption.COMPANY_AZ)).containsExactly(b, a);
        assertThat(useCase.listJobs("", JobLevelFilter.MAGANG, null)).containsExactly(a);
        assertThat(useCase.listJobs("tidak-ada", null, null)).isEmpty();
    }
}
