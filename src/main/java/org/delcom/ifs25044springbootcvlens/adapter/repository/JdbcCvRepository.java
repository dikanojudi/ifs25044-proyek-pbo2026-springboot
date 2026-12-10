package org.delcom.ifs25044springbootcvlens.adapter.repository;

import org.delcom.ifs25044springbootcvlens.domain.entity.Cv;
import org.delcom.ifs25044springbootcvlens.domain.entity.Skill;
import org.delcom.ifs25044springbootcvlens.domain.repository.ICvRepository;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javax.sql.DataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;

/** Implementasi JDBC (PostgreSQL saat runtime, H2 saat tes). Skill disimpan di tabel cv_skills. */
public class JdbcCvRepository implements ICvRepository {

    private static final String SELECT =
            "SELECT id, user_id, title, summary, education, experience, photo_path, created_at FROM cvs";
    private static final String ORDER = " ORDER BY created_at DESC, id DESC";

    private static final RowMapper<Cv> MAPPER = (rs, rowNum) -> new Cv(
            rs.getInt("id"),
            rs.getInt("user_id"),
            rs.getString("title"),
            rs.getString("summary"),
            rs.getString("education"),
            rs.getString("experience"),
            rs.getString("photo_path"),
            List.of(),
            rs.getTimestamp("created_at").toLocalDateTime());

    private final JdbcTemplate jdbc;
    private final SimpleJdbcInsert insert;

    public JdbcCvRepository(DataSource dataSource) {
        this.jdbc = new JdbcTemplate(dataSource);
        this.insert = new SimpleJdbcInsert(dataSource)
                .withTableName("cvs")
                .usingGeneratedKeyColumns("id");
    }

    @Override
    public Cv add(Cv cv) {
        Map<String, Object> values = new HashMap<>();
        values.put("user_id", cv.getUserId());
        values.put("title", cv.getTitle());
        values.put("summary", cv.getSummary());
        values.put("education", cv.getEducation());
        values.put("experience", cv.getExperience());
        values.put("photo_path", cv.getPhotoPath());
        values.put("created_at", Timestamp.valueOf(cv.getCreatedAt()));
        cv.setId(insert.executeAndReturnKey(values).intValue());
        saveSkills(cv);
        return cv;
    }

    @Override
    public Cv update(Cv cv) {
        jdbc.update("UPDATE cvs SET title = ?, summary = ?, education = ?, experience = ?, photo_path = ? WHERE id = ?",
                cv.getTitle(), cv.getSummary(), cv.getEducation(), cv.getExperience(), cv.getPhotoPath(), cv.getId());
        jdbc.update("DELETE FROM cv_skills WHERE cv_id = ?", cv.getId());
        saveSkills(cv);
        return cv;
    }

    @Override
    public Optional<Cv> findById(Integer id) {
        return withSkills(jdbc.query(SELECT + " WHERE id = ?", MAPPER, id)).stream().findFirst();
    }

    @Override
    public List<Cv> findAll() {
        return withSkills(jdbc.query(SELECT + ORDER, MAPPER));
    }

    @Override
    public List<Cv> findByUserId(int userId) {
        return withSkills(jdbc.query(SELECT + " WHERE user_id = ?" + ORDER, MAPPER, userId));
    }

    /** Baris cv_skills ikut terhapus (ON DELETE CASCADE), begitu juga review dan hasil pencocokan. */
    @Override
    public boolean deleteById(Integer id) {
        return jdbc.update("DELETE FROM cvs WHERE id = ?", id) > 0;
    }

    private void saveSkills(Cv cv) {
        for (Skill skill : cv.getSkills()) {
            jdbc.update("INSERT INTO cv_skills (cv_id, skill_id) VALUES (?, ?)", cv.getId(), skill.getId());
        }
    }

    private List<Cv> withSkills(List<Cv> cvs) {
        for (Cv cv : cvs) {
            cv.setSkills(jdbc.query("SELECT s.id, s.name, s.category FROM skills s"
                    + " JOIN cv_skills cs ON cs.skill_id = s.id WHERE cs.cv_id = ? ORDER BY s.name",
                    JdbcSkillRepository.MAPPER, cv.getId()));
        }
        return cvs;
    }
}
