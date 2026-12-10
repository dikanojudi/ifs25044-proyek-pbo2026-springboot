package org.delcom.ifs25044springbootcvlens.adapter.repository;

import org.delcom.ifs25044springbootcvlens.domain.entity.Role;
import org.delcom.ifs25044springbootcvlens.domain.entity.User;
import org.delcom.ifs25044springbootcvlens.domain.repository.IUserRepository;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javax.sql.DataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;

public class JdbcUserRepository implements IUserRepository {

    private static final String SELECT = "SELECT id, username, password_hash, full_name, role, photo_path FROM users";

    private static final RowMapper<User> MAPPER = (rs, rowNum) -> new User(
            rs.getInt("id"),
            rs.getString("username"),
            rs.getString("password_hash"),
            rs.getString("full_name"),
            Role.valueOf(rs.getString("role")),
            rs.getString("photo_path"));

    private final JdbcTemplate jdbc;
    private final SimpleJdbcInsert insert;

    public JdbcUserRepository(DataSource dataSource) {
        this.jdbc = new JdbcTemplate(dataSource);
        this.insert = new SimpleJdbcInsert(dataSource)
                .withTableName("users")
                .usingGeneratedKeyColumns("id");
    }

    @Override
    public User add(User user) {
        Map<String, Object> values = new HashMap<>();
        values.put("username", user.getUsername());
        values.put("password_hash", user.getPasswordHash());
        values.put("full_name", user.getFullName());
        values.put("role", user.getRole().name());
        values.put("photo_path", user.getPhotoPath());
        user.setId(insert.executeAndReturnKey(values).intValue());
        return user;
    }

    @Override
    public Optional<User> findById(Integer id) {
        return jdbc.query(SELECT + " WHERE id = ?", MAPPER, id).stream().findFirst();
    }

    @Override
    public List<User> findAll() {
        return jdbc.query(SELECT + " ORDER BY id", MAPPER);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return jdbc.query(SELECT + " WHERE LOWER(username) = LOWER(?)", MAPPER, username).stream().findFirst();
    }

    @Override
    public User update(User user) {
        jdbc.update("UPDATE users SET password_hash = ?, full_name = ?, photo_path = ? WHERE id = ?",
                user.getPasswordHash(), user.getFullName(), user.getPhotoPath(), user.getId());
        return user;
    }

    @Override
    public boolean deleteById(Integer id) {
        return jdbc.update("DELETE FROM users WHERE id = ?", id) > 0;
    }
}
