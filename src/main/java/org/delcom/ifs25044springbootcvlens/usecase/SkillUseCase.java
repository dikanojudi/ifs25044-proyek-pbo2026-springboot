package org.delcom.ifs25044springbootcvlens.usecase;

import org.delcom.ifs25044springbootcvlens.domain.entity.Skill;
import org.delcom.ifs25044springbootcvlens.domain.entity.SkillCategory;
import org.delcom.ifs25044springbootcvlens.domain.exception.EntityNotFoundException;
import org.delcom.ifs25044springbootcvlens.domain.exception.ValidationException;
import org.delcom.ifs25044springbootcvlens.domain.repository.ISkillRepository;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Katalog skill: daftar, tambah, hapus, dan penyelesaian pilihan skill pada form CV/lowongan. */
public class SkillUseCase {

    private final ISkillRepository repository;

    public SkillUseCase(ISkillRepository repository) {
        this.repository = repository;
    }

    /** Diurutkan per kategori lalu nama. */
    public List<Skill> listSkills() {
        return repository.findAll().stream()
                .sorted(Comparator.comparing(Skill::getCategory)
                        .thenComparing(Skill::getName, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    /** Skill dikelompokkan per kategori (untuk pilihan centang di form). */
    public Map<SkillCategory, List<Skill>> groupedByCategory() {
        Map<SkillCategory, List<Skill>> groups = new EnumMap<>(SkillCategory.class);
        for (Skill skill : listSkills()) {
            groups.computeIfAbsent(skill.getCategory(), k -> new ArrayList<>()).add(skill);
        }
        return groups;
    }

    public Skill addSkill(String name, SkillCategory category) throws ValidationException {
        String text = Texts.required(name, "Nama skill", 80);
        if (category == null) {
            throw new ValidationException("Kategori wajib dipilih");
        }
        if (repository.findByName(text).isPresent()) {
            throw new ValidationException("Skill sudah ada");
        }
        return repository.add(new Skill(null, text, category));
    }

    public void deleteSkill(Integer id) throws EntityNotFoundException, ValidationException {
        Skill skill = repository.findById(id).orElseThrow(() -> new EntityNotFoundException("Skill", id));
        if (repository.usageCount(skill.getId()) > 0) {
            throw new ValidationException("Skill masih dipakai CV atau lowongan");
        }
        repository.deleteById(skill.getId());
    }

    /**
     * Mengubah pilihan skill di form menjadi daftar Skill: id yang dipilih ditambah skill baru
     * (teks dipisah koma; dibuat otomatis bila belum ada). Tanpa duplikat.
     */
    public List<Skill> resolveSkills(Collection<Integer> ids, String newNames)
            throws EntityNotFoundException, ValidationException {
        List<Skill> result = new ArrayList<>();
        if (ids != null) {
            for (Integer id : ids) {
                addIfAbsent(result, repository.findById(id)
                        .orElseThrow(() -> new EntityNotFoundException("Skill", id)));
            }
        }
        if (newNames != null) {
            for (String raw : newNames.split(",")) {
                if (!raw.isBlank()) {
                    addIfAbsent(result, findOrCreate(Texts.required(raw, "Nama skill", 80)));
                }
            }
        }
        return result;
    }

    private Skill findOrCreate(String name) {
        return repository.findByName(name)
                .orElseGet(() -> repository.add(new Skill(null, name, SkillCategory.LAINNYA)));
    }

    private static void addIfAbsent(List<Skill> skills, Skill skill) {
        if (skills.stream().noneMatch(s -> s.getName().equalsIgnoreCase(skill.getName()))) {
            skills.add(skill);
        }
    }
}
