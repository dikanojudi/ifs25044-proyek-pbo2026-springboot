package org.delcom.ifs25044springbootcvlens.usecase;

import org.delcom.ifs25044springbootcvlens.domain.entity.JobLevel;
import org.delcom.ifs25044springbootcvlens.domain.entity.JobLevelFilter;
import org.delcom.ifs25044springbootcvlens.domain.entity.JobPosting;
import org.delcom.ifs25044springbootcvlens.domain.entity.JobSortOption;
import org.delcom.ifs25044springbootcvlens.domain.exception.DomainException;
import org.delcom.ifs25044springbootcvlens.domain.exception.EntityNotFoundException;
import org.delcom.ifs25044springbootcvlens.domain.exception.ValidationException;
import org.delcom.ifs25044springbootcvlens.domain.repository.IJobRepository;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

/** Proses bisnis lowongan. Pembatasan hanya-admin dilakukan di layer framework (guard rute). */
public class JobUseCase {

    private final IJobRepository repository;
    private final SkillUseCase skillUseCase;

    public JobUseCase(IJobRepository repository, SkillUseCase skillUseCase) {
        this.repository = repository;
        this.skillUseCase = skillUseCase;
    }

    public JobPosting addJob(String title, String company, String field, JobLevel level, String location,
                             String description, Collection<Integer> skillIds) throws DomainException {
        JobPosting job = new JobPosting(null, null, null, null, null, null, null, null, LocalDateTime.now());
        fill(job, title, company, field, level, location, description, skillIds);
        return repository.add(job);
    }

    public JobPosting updateJob(Integer id, String title, String company, String field, JobLevel level,
                                String location, String description, Collection<Integer> skillIds)
            throws DomainException {
        JobPosting job = getJob(id);
        fill(job, title, company, field, level, location, description, skillIds);
        return repository.update(job);
    }

    public JobPosting getJob(Integer id) throws ValidationException, EntityNotFoundException {
        if (id == null || id <= 0) {
            throw new ValidationException("ID tidak valid");
        }
        return repository.findById(id).orElseThrow(() -> new EntityNotFoundException("Lowongan", id));
    }

    public void deleteJob(Integer id) throws ValidationException, EntityNotFoundException {
        repository.deleteById(getJob(id).getId());
    }

    public List<JobPosting> listJobs() {
        return listJobs(null, null, null);
    }

    /** Parameter boleh null: keyword kosong, filter ALL, urutan terbaru. */
    public List<JobPosting> listJobs(String keyword, JobLevelFilter filter, JobSortOption sort) {
        String key = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        JobLevelFilter f = filter == null ? JobLevelFilter.ALL : filter;
        JobSortOption s = sort == null ? JobSortOption.NEWEST_FIRST : sort;
        return repository.findAll().stream()
                .filter(f::matches)
                .filter(j -> (j.getTitle() + " " + j.getCompany() + " " + j.getField() + " "
                        + String.join(" ", j.skillNames())).toLowerCase(Locale.ROOT).contains(key))
                .sorted(s.comparator())
                .toList();
    }

    private void fill(JobPosting job, String title, String company, String field, JobLevel level,
                      String location, String description, Collection<Integer> skillIds)
            throws DomainException {
        job.setTitle(Texts.required(title, "Posisi", 150));
        job.setCompany(Texts.required(company, "Perusahaan", 150));
        job.setField(Texts.required(field, "Bidang", 80));
        if (level == null) {
            throw new ValidationException("Tingkat wajib dipilih");
        }
        job.setLevel(level);
        job.setLocation(Texts.optional(location, "Lokasi", 100));
        job.setDescription(Texts.required(description, "Deskripsi", 5000));
        job.setSkills(skillUseCase.resolveSkills(skillIds, null));
    }
}
