package org.delcom.ifs25044springbootcvlens.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.delcom.ifs25044springbootcvlens.adapter.repository.SkillRepository;
import org.delcom.ifs25044springbootcvlens.domain.entity.Skill;
import org.delcom.ifs25044springbootcvlens.domain.entity.SkillCategory;
import org.delcom.ifs25044springbootcvlens.domain.exception.EntityNotFoundException;
import org.delcom.ifs25044springbootcvlens.domain.exception.ValidationException;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SkillUseCaseTest {

    private SkillRepository repo;
    private SkillUseCase useCase;

    @BeforeEach
    void setUp() {
        repo = new SkillRepository();
        useCase = new SkillUseCase(repo);
    }

    @Test
    void addSkillValidatesAndSaves() throws Exception {
        Skill java = useCase.addSkill(" Java ", SkillCategory.BAHASA_PEMROGRAMAN);
        assertThat(java.getId()).isNotNull();
        assertThat(java.getName()).isEqualTo("Java");
        assertThatThrownBy(() -> useCase.addSkill(" ", SkillCategory.TOOLS)).hasMessageContaining("wajib diisi");
        assertThatThrownBy(() -> useCase.addSkill("Go", null)).hasMessage("Kategori wajib dipilih");
        assertThatThrownBy(() -> useCase.addSkill("JAVA", SkillCategory.TOOLS)).hasMessage("Skill sudah ada");
    }

    @Test
    void listAndGroupSkillsByCategoryThenName() throws Exception {
        useCase.addSkill("Git", SkillCategory.TOOLS);
        useCase.addSkill("docker", SkillCategory.TOOLS);
        useCase.addSkill("Java", SkillCategory.BAHASA_PEMROGRAMAN);
        assertThat(useCase.listSkills()).extracting(Skill::getName).containsExactly("Java", "docker", "Git");
        Map<SkillCategory, List<Skill>> groups = useCase.groupedByCategory();
        assertThat(groups.keySet()).containsExactly(SkillCategory.BAHASA_PEMROGRAMAN, SkillCategory.TOOLS);
        assertThat(groups.get(SkillCategory.TOOLS)).hasSize(2);
    }

    @Test
    void deleteSkillChecksExistenceAndUsage() throws Exception {
        Skill free = useCase.addSkill("Free", SkillCategory.LAINNYA);
        Skill used = useCase.addSkill("Used", SkillCategory.LAINNYA);
        repo.setUsage(used.getId(), 2);

        assertThatThrownBy(() -> useCase.deleteSkill(99)).isInstanceOf(EntityNotFoundException.class);
        assertThatThrownBy(() -> useCase.deleteSkill(used.getId()))
                .isInstanceOf(ValidationException.class).hasMessageContaining("masih dipakai");
        useCase.deleteSkill(free.getId());
        assertThat(repo.findAll()).containsExactly(used);
    }

    @Test
    void resolveSkillsCombinesIdsAndNewNamesWithoutDuplicates() throws Exception {
        Skill java = useCase.addSkill("Java", SkillCategory.BAHASA_PEMROGRAMAN);

        assertThat(useCase.resolveSkills(null, null)).isEmpty();
        assertThat(useCase.resolveSkills(List.of(java.getId(), java.getId()), null)).containsExactly(java);

        List<Skill> result = useCase.resolveSkills(List.of(java.getId()), " java, Kafka ,, kafka , ");
        assertThat(result).extracting(Skill::getName).containsExactly("Java", "Kafka");
        assertThat(repo.findByName("Kafka").orElseThrow().getCategory()).isEqualTo(SkillCategory.LAINNYA);
        assertThat(repo.findAll()).hasSize(2); // Kafka dibuat sekali saja

        assertThatThrownBy(() -> useCase.resolveSkills(List.of(99), null))
                .isInstanceOf(EntityNotFoundException.class);
        assertThatThrownBy(() -> useCase.resolveSkills(List.of(), "x".repeat(81)))
                .isInstanceOf(ValidationException.class).hasMessageContaining("maksimal 80");
    }
}
