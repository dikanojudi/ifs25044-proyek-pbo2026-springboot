package org.delcom.ifs25044springbootcvlens.adapter.repository;

import org.delcom.ifs25044springbootcvlens.domain.entity.Skill;
import org.delcom.ifs25044springbootcvlens.domain.entity.SkillCategory;
import org.delcom.ifs25044springbootcvlens.domain.repository.ISkillRepository;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import javax.sql.DataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;

public class JdbcSkillRepository implements ISkillRepository {

    private static final String SELECT = "SELECT id, name, category FROM skills";

    static final RowMapper<Skill> MAPPER = (rs, rowNum) -> new Skill(
            rs.getInt("id"),
            rs.getString("name"),
            SkillCategory.valueOf(rs.getString("category")));

    private final JdbcTemplate jdbc;
    private final SimpleJdbcInsert insert;

    public JdbcSkillRepository(DataSource dataSource) {
        this.jdbc = new JdbcTemplate(dataSource);
        this.insert = new SimpleJdbcInsert(dataSource)
                .withTableName("skills")
                .usingGeneratedKeyColumns("id");
    }

    @Override
    public Skill add(Skill skill) {
        Map<String, Object> values = new HashMap<>();
        values.put("name", skill.getName());
        values.put("category", skill.getCategory().name());
        skill.setId(insert.executeAndReturnKey(values).intValue());
        return skill;
    }

    @Override
    public Optional<Skill> findById(Integer id) {
        return jdbc.query(SELECT + " WHERE id = ?", MAPPER, id).stream().findFirst();
    }

    @Override
    public List<Skill> findAll() {
        return jdbc.query(SELECT + " ORDER BY id", MAPPER);
    }

    @Override
    public Optional<Skill> findByName(String name) {
        return jdbc.query(SELECT + " WHERE LOWER(name) = LOWER(?)", MAPPER, name).stream().findFirst();
    }

        @Override
    public int usageCount(int skillId) {
        // queryForObject bertanda "bisa null" di Spring; requireNonNullElse menjamin hasil int yang aman.
        return Objects.requireNonNullElse(jdbc.queryForObject(
                "SELECT (SELECT COUNT(*) FROM cv_skills WHERE skill_id = ?)"
                        + " + (SELECT COUNT(*) FROM job_skills WHERE skill_id = ?)",
                Integer.class, skillId, skillId), 0);
    }

    @Override
    public boolean deleteById(Integer id) {
        return jdbc.update("DELETE FROM skills WHERE id = ?", id) > 0;
    }
}
