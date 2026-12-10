package org.delcom.ifs25044springbootcvlens.adapter.repository;

import org.delcom.ifs25044springbootcvlens.domain.entity.MatchResult;
import org.delcom.ifs25044springbootcvlens.domain.repository.IMatchResultRepository;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javax.sql.DataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;

public class JdbcMatchResultRepository implements IMatchResultRepository {

    private static final String SELECT = "SELECT m.id, m.cv_id, m.job_id, m.job_title, m.rule_score,"
            + " m.ai_score, m.final_score, m.matched_skills, m.missing_skills, m.advice, m.learning,"
            + " m.created_at FROM match_results m";
    private static final String ORDER = " ORDER BY m.created_at DESC, m.id DESC";

    private static final RowMapper<MatchResult> MAPPER = (rs, rowNum) -> new MatchResult(
            rs.getInt("id"),
            rs.getInt("cv_id"),
            rs.getInt("job_id"),
            rs.getString("job_title"),
            rs.getInt("rule_score"),
            rs.getInt("ai_score"),
            rs.getInt("final_score"),
            TextLines.split(rs.getString("matched_skills")),
            TextLines.split(rs.getString("missing_skills")),
            rs.getString("advice"),
            TextLines.split(rs.getString("learning")),
            rs.getTimestamp("created_at").toLocalDateTime());

    private final JdbcTemplate jdbc;
    private final SimpleJdbcInsert insert;

    public JdbcMatchResultRepository(DataSource dataSource) {
        this.jdbc = new JdbcTemplate(dataSource);
        this.insert = new SimpleJdbcInsert(dataSource)
                .withTableName("match_results")
                .usingGeneratedKeyColumns("id");
    }

    @Override
    public MatchResult add(MatchResult result) {
        Map<String, Object> values = new HashMap<>();
        values.put("cv_id", result.getCvId());
        values.put("job_id", result.getJobId());
        values.put("job_title", result.getJobTitle());
        values.put("rule_score", result.getRuleScore());
        values.put("ai_score", result.getAiScore());
        values.put("final_score", result.getFinalScore());
        values.put("matched_skills", TextLines.join(result.getMatchedSkills()));
        values.put("missing_skills", TextLines.join(result.getMissingSkills()));
        values.put("advice", result.getAdvice());
        values.put("learning", TextLines.join(result.getLearningSuggestions()));
        values.put("created_at", Timestamp.valueOf(result.getCreatedAt()));
        result.setId(insert.executeAndReturnKey(values).intValue());
        return result;
    }

    @Override
    public Optional<MatchResult> findById(Integer id) {
        return jdbc.query(SELECT + " WHERE m.id = ?", MAPPER, id).stream().findFirst();
    }

    @Override
    public List<MatchResult> findAll() {
        return jdbc.query(SELECT + ORDER, MAPPER);
    }

    @Override
    public List<MatchResult> findByCvId(int cvId) {
        return jdbc.query(SELECT + " WHERE m.cv_id = ?" + ORDER, MAPPER, cvId);
    }

    @Override
    public List<MatchResult> findByUserId(int userId) {
        return jdbc.query(SELECT + " JOIN cvs c ON c.id = m.cv_id WHERE c.user_id = ?" + ORDER, MAPPER, userId);
    }

    @Override
    public boolean deleteById(Integer id) {
        return jdbc.update("DELETE FROM match_results WHERE id = ?", id) > 0;
    }
}
