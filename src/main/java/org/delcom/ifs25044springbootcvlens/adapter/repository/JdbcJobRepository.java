package org.delcom.ifs25044springbootcvlens.adapter.repository;

import org.delcom.ifs25044springbootcvlens.domain.entity.JobLevel;
import org.delcom.ifs25044springbootcvlens.domain.entity.JobPosting;
import org.delcom.ifs25044springbootcvlens.domain.entity.Skill;
import org.delcom.ifs25044springbootcvlens.domain.repository.IJobRepository;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javax.sql.DataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;

/** Implementasi JDBC lowongan. Skill disimpan di tabel job_skills. */
public class JdbcJobRepository implements IJobRepository {

    private static final String SELECT =
            "SELECT id, title, company, field, level, location, description, created_at FROM jobs";
    private static final String ORDER = " ORDER BY created_at DESC, id DESC";

    private static final RowMapper<JobPosting> MAPPER = (rs, rowNum) -> new JobPosting(
            rs.getInt("id"),
            rs.getString("title"),
            rs.getString("company"),
            rs.getString("field"),
            JobLevel.valueOf(rs.getString("level")),
            rs.getString("location"),
            rs.getString("description"),
            List.of(),
            rs.getTimestamp("created_at").toLocalDateTime());

    private final JdbcTemplate jdbc;
    private final SimpleJdbcInsert insert;

    public JdbcJobRepository(DataSource dataSource) {
        this.jdbc = new JdbcTemplate(dataSource);
        this.insert = new SimpleJdbcInsert(dataSource)
                .withTableName("jobs")
                .usingGeneratedKeyColumns("id");
    }

    @Override
    public JobPosting add(JobPosting job) {
        Map<String, Object> values = new HashMap<>();
        values.put("title", job.getTitle());
        values.put("company", job.getCompany());
        values.put("field", job.getField());
        values.put("level", job.getLevel().name());
        values.put("location", job.getLocation());
        values.put("description", job.getDescription());
        values.put("created_at", Timestamp.valueOf(job.getCreatedAt()));
        job.setId(insert.executeAndReturnKey(values).intValue());
        saveSkills(job);
        return job;
    }

    @Override
    public JobPosting update(JobPosting job) {
        jdbc.update("UPDATE jobs SET title = ?, company = ?, field = ?, level = ?, location = ?, description = ?"
                        + " WHERE id = ?",
                job.getTitle(), job.getCompany(), job.getField(), job.getLevel().name(), job.getLocation(),
                job.getDescription(), job.getId());
        jdbc.update("DELETE FROM job_skills WHERE job_id = ?", job.getId());
        saveSkills(job);
        return job;
    }

    @Override
    public Optional<JobPosting> findById(Integer id) {
        return withSkills(jdbc.query(SELECT + " WHERE id = ?", MAPPER, id)).stream().findFirst();
    }

    @Override
    public List<JobPosting> findAll() {
        return withSkills(jdbc.query(SELECT + ORDER, MAPPER));
    }

    /** Baris job_skills dan hasil pencocokan ikut terhapus (ON DELETE CASCADE). */
    @Override
    public boolean deleteById(Integer id) {
        return jdbc.update("DELETE FROM jobs WHERE id = ?", id) > 0;
    }

    private void saveSkills(JobPosting job) {
        for (Skill skill : job.getSkills()) {
            jdbc.update("INSERT INTO job_skills (job_id, skill_id) VALUES (?, ?)", job.getId(), skill.getId());
        }
    }

    private List<JobPosting> withSkills(List<JobPosting> jobs) {
        for (JobPosting job : jobs) {
            job.setSkills(jdbc.query("SELECT s.id, s.name, s.category FROM skills s"
                    + " JOIN job_skills js ON js.skill_id = s.id WHERE js.job_id = ? ORDER BY s.name",
                    JdbcSkillRepository.MAPPER, job.getId()));
        }
        return jobs;
    }
}
