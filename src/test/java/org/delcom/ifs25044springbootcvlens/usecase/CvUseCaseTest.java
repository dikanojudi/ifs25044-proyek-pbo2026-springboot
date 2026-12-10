package org.delcom.ifs25044springbootcvlens.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.delcom.ifs25044springbootcvlens.adapter.repository.CvRepository;
import org.delcom.ifs25044springbootcvlens.adapter.repository.SkillRepository;
import org.delcom.ifs25044springbootcvlens.domain.entity.Cv;
import org.delcom.ifs25044springbootcvlens.domain.entity.CvSortOption;
import org.delcom.ifs25044springbootcvlens.domain.entity.Skill;
import org.delcom.ifs25044springbootcvlens.domain.entity.SkillCategory;
import org.delcom.ifs25044springbootcvlens.domain.exception.EntityNotFoundException;
import org.delcom.ifs25044springbootcvlens.domain.exception.ValidationException;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CvUseCaseTest {

    private CvRepository repo;
    private SkillUseCase skills;
    private CvUseCase useCase;
    private Skill java;

    @BeforeEach
    void setUp() throws Exception {
        repo = new CvRepository();
        skills = new SkillUseCase(new SkillRepository());
        useCase = new CvUseCase(repo, skills);
        java = skills.addSkill("Java", SkillCategory.BAHASA_PEMROGRAMAN);
    }

    private Cv add(int userId, String title, String summary) throws Exception {
        return useCase.addCv(userId, title, summary, "S1", "Proyek web", List.of(java.getId()), null, null);
    }

    @Test
    void addCvValidatesAndStores() throws Exception {
        Cv cv = useCase.addCv(1, " CV Backend ", " Ringkas ", null, " ", List.of(java.getId()), "Git", "f.png");
        assertThat(cv.getId()).isNotNull();
        assertThat(cv.getTitle()).isEqualTo("CV Backend");
        assertThat(cv.getSummary()).isEqualTo("Ringkas");
        assertThat(cv.getEducation()).isEmpty();
        assertThat(cv.getExperience()).isEmpty();
        assertThat(cv.getPhotoPath()).isEqualTo("f.png");
        assertThat(cv.skillNames()).containsExactly("Git", "Java");

        assertThatThrownBy(() -> add(1, " ", "x")).hasMessageContaining("Judul CV wajib");
        assertThatThrownBy(() -> add(1, "t", " ")).hasMessageContaining("Ringkasan wajib");
        assertThatThrownBy(() -> useCase.addCv(1, "t", "s", "e".repeat(3001), "", List.of(), null, null))
                .hasMessageContaining("Pendidikan maksimal");
        assertThatThrownBy(() -> useCase.addCv(1, "t", "s", "", "x".repeat(5001), List.of(), null, null))
                .hasMessageContaining("Pengalaman maksimal");
        assertThatThrownBy(() -> useCase.addCv(1, "t", "s", "", "", List.of(99), null, null))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void updateCvKeepsOrReplacesPhoto() throws Exception {
        Cv cv = useCase.addCv(1, "Lama", "Ringkas", "", "", List.of(), null, "lama.png");
        Cv updated = useCase.updateCv(1, cv.getId(), "Baru", "R2", "E2", "X2", List.of(java.getId()), null, null);
        assertThat(updated.getTitle()).isEqualTo("Baru");
        assertThat(updated.getSummary()).isEqualTo("R2");
        assertThat(updated.getEducation()).isEqualTo("E2");
        assertThat(updated.getExperience()).isEqualTo("X2");
        assertThat(updated.skillNames()).containsExactly("Java");
        assertThat(updated.getPhotoPath()).isEqualTo("lama.png");

        assertThat(useCase.updateCv(1, cv.getId(), "Baru", "R2", "", "", List.of(), null, "baru.png")
                .getPhotoPath()).isEqualTo("baru.png");
        assertThatThrownBy(() -> useCase.updateCv(2, cv.getId(), "t", "s", "", "", List.of(), null, null))
                .isInstanceOf(EntityNotFoundException.class);
        assertThatThrownBy(() -> useCase.updateCv(1, cv.getId(), " ", "s", "", "", List.of(), null, null))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void getAndDeleteRespectOwnership() throws Exception {
        Cv cv = add(1, "CV", "R");
        assertThat(useCase.getCv(cv.getId())).isSameAs(cv);
        assertThat(useCase.getOwnedCv(1, cv.getId())).isSameAs(cv);
        assertThatThrownBy(() -> useCase.getCv(null)).hasMessage("ID tidak valid");
        assertThatThrownBy(() -> useCase.getCv(0)).isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> useCase.getCv(99)).isInstanceOf(EntityNotFoundException.class);
        assertThatThrownBy(() -> useCase.getOwnedCv(2, cv.getId())).isInstanceOf(EntityNotFoundException.class);

        assertThatThrownBy(() -> useCase.deleteCv(2, cv.getId())).isInstanceOf(EntityNotFoundException.class);
        useCase.deleteCv(1, cv.getId());
        assertThat(repo.findAll()).isEmpty();
    }

    @Test
    void listCvsFiltersByKeywordAndSorts() throws Exception {
        Cv a = add(1, "Backend Engineer", "Suka API");
        Cv b = add(1, "Data Analyst", "Suka angka");
        add(2, "Milik Orang Lain", "x");

        assertThat(useCase.listCvs(1)).containsExactly(b, a); // terbaru di atas
        assertThat(useCase.listCvs(1, null, null)).containsExactly(b, a);
        assertThat(useCase.listCvs(1, " backend ", null)).containsExactly(a);
        assertThat(useCase.listCvs(1, "ANGKA", CvSortOption.TITLE_AZ)).containsExactly(b);
        assertThat(useCase.listCvs(1, "java", CvSortOption.OLDEST_FIRST)).containsExactly(a, b);
        assertThat(useCase.listCvs(1, "tidak-ada", null)).isEmpty();
    }
}
