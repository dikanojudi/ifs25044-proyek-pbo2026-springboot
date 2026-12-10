package org.delcom.ifs25044springbootcvlens.adapter.repository;

import org.delcom.ifs25044springbootcvlens.domain.entity.CvAnalysis;
import org.delcom.ifs25044springbootcvlens.domain.repository.ICvAnalysisRepository;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javax.sql.DataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;

public class JdbcCvAnalysisRepository implements ICvAnalysisRepository {

    private static final String SELECT = "SELECT a.id, a.cv_id, a.summary, a.strengths, a.weaknesses,"
            + " a.suggestions, a.created_at FROM cv_analyses a";
    private static final String ORDER = " ORDER BY a.created_at DESC, a.id DESC";

    private static final RowMapper<CvAnalysis> MAPPER = (rs, rowNum) -> new CvAnalysis(
            rs.getInt("id"),
            rs.getInt("cv_id"),
            rs.getString("summary"),
            TextLines.split(rs.getString("strengths")),
            TextLines.split(rs.getString("weaknesses")),
            TextLines.split(rs.getString("suggestions")),
            rs.getTimestamp("created_at").toLocalDateTime());

    private final JdbcTemplate jdbc;
    private final SimpleJdbcInsert insert;

    public JdbcCvAnalysisRepository(DataSource dataSource) {
        this.jdbc = new JdbcTemplate(dataSource);
        this.insert = new SimpleJdbcInsert(dataSource)
                .withTableName("cv_analyses")
                .usingGeneratedKeyColumns("id");
    }

    @Override
    public CvAnalysis add(CvAnalysis analysis) {
        Map<String, Object> values = new HashMap<>();
        values.put("cv_id", analysis.getCvId());
        values.put("summary", analysis.getSummary());
        values.put("strengths", TextLines.join(analysis.getStrengths()));
        values.put("weaknesses", TextLines.join(analysis.getWeaknesses()));
        values.put("suggestions", TextLines.join(analysis.getSuggestions()));
        values.put("created_at", Timestamp.valueOf(analysis.getCreatedAt()));
        analysis.setId(insert.executeAndReturnKey(values).intValue());
        return analysis;
    }

    @Override
    public Optional<CvAnalysis> findById(Integer id) {
        return jdbc.query(SELECT + " WHERE a.id = ?", MAPPER, id).stream().findFirst();
    }

    @Override
    public List<CvAnalysis> findAll() {
        return jdbc.query(SELECT + ORDER, MAPPER);
    }

    @Override
    public List<CvAnalysis> findByCvId(int cvId) {
        return jdbc.query(SELECT + " WHERE a.cv_id = ?" + ORDER, MAPPER, cvId);
    }

    @Override
    public List<CvAnalysis> findByUserId(int userId) {
        return jdbc.query(SELECT + " JOIN cvs c ON c.id = a.cv_id WHERE c.user_id = ?" + ORDER, MAPPER, userId);
    }

    @Override
    public boolean deleteById(Integer id) {
        return jdbc.update("DELETE FROM cv_analyses WHERE id = ?", id) > 0;
    }
}
