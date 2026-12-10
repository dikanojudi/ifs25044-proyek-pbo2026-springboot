package org.delcom.ifs25044springbootcvlens.usecase;

import org.delcom.ifs25044springbootcvlens.domain.entity.Cv;
import org.delcom.ifs25044springbootcvlens.domain.entity.CvSortOption;
import org.delcom.ifs25044springbootcvlens.domain.exception.DomainException;
import org.delcom.ifs25044springbootcvlens.domain.exception.EntityNotFoundException;
import org.delcom.ifs25044springbootcvlens.domain.exception.ValidationException;
import org.delcom.ifs25044springbootcvlens.domain.repository.ICvRepository;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

/** Proses bisnis CV. Tidak ada komponen Vaadin / System.out di sini. */
public class CvUseCase {

    private final ICvRepository repository;
    private final SkillUseCase skillUseCase;

    public CvUseCase(ICvRepository repository, SkillUseCase skillUseCase) {
        this.repository = repository;
        this.skillUseCase = skillUseCase;
    }

    public Cv addCv(int userId, String title, String summary, String education, String experience,
                    Collection<Integer> skillIds, String newSkills, String photoPath) throws DomainException {
        Cv cv = new Cv(null, userId, Texts.required(title, "Judul CV", 150),
                Texts.required(summary, "Ringkasan", 3000),
                Texts.optional(education, "Pendidikan", 3000),
                Texts.optional(experience, "Pengalaman", 5000),
                photoPath, skillUseCase.resolveSkills(skillIds, newSkills), LocalDateTime.now());
        return repository.add(cv);
    }

    /** photoPath null = foto lama dipertahankan. */
    public Cv updateCv(int userId, Integer id, String title, String summary, String education,
                       String experience, Collection<Integer> skillIds, String newSkills,
                       String photoPath) throws DomainException {
        Cv cv = getOwnedCv(userId, id);
        cv.setTitle(Texts.required(title, "Judul CV", 150));
        cv.setSummary(Texts.required(summary, "Ringkasan", 3000));
        cv.setEducation(Texts.optional(education, "Pendidikan", 3000));
        cv.setExperience(Texts.optional(experience, "Pengalaman", 5000));
        cv.setSkills(skillUseCase.resolveSkills(skillIds, newSkills));
        cv.setPhotoPath(photoPath == null ? cv.getPhotoPath() : photoPath);
        return repository.update(cv);
    }

    public Cv getCv(Integer id) throws ValidationException, EntityNotFoundException {
        if (id == null || id <= 0) {
            throw new ValidationException("ID tidak valid");
        }
        return repository.findById(id).orElseThrow(() -> new EntityNotFoundException("CV", id));
    }

    /** Ambil CV hanya jika milik userId (kalau bukan, dianggap tidak ditemukan). */
    public Cv getOwnedCv(int userId, Integer id) throws ValidationException, EntityNotFoundException {
        Cv cv = getCv(id);
        if (cv.getUserId() != userId) {
            throw new EntityNotFoundException("CV", id);
        }
        return cv;
    }

    public void deleteCv(int userId, Integer id) throws ValidationException, EntityNotFoundException {
        repository.deleteById(getOwnedCv(userId, id).getId());
    }

    public List<Cv> listCvs(int userId) {
        return listCvs(userId, null, null);
    }

    /** Parameter boleh null: keyword kosong, urutan terbaru. Keyword mencari judul, ringkasan, dan skill. */
    public List<Cv> listCvs(int userId, String keyword, CvSortOption sort) {
        String key = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        CvSortOption s = sort == null ? CvSortOption.NEWEST_FIRST : sort;
        return repository.findByUserId(userId).stream()
                .filter(cv -> (cv.getTitle() + " " + cv.getSummary() + " " + String.join(" ", cv.skillNames()))
                        .toLowerCase(Locale.ROOT).contains(key))
                .sorted(s.comparator())
                .toList();
    }
}
