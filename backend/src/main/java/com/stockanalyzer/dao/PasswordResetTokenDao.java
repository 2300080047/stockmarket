package com.stockanalyzer.dao;

import com.stockanalyzer.model.PasswordResetToken;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public class PasswordResetTokenDao {

    private final JdbcTemplate jdbcTemplate;

    public PasswordResetTokenDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public PasswordResetToken save(PasswordResetToken token) {
        if (token.getId() == null) {
            return insert(token);
        }
        return update(token);
    }

    private PasswordResetToken insert(PasswordResetToken token) {
        LocalDateTime createdAt = token.getCreatedAt() != null ? token.getCreatedAt() : LocalDateTime.now();
        token.setCreatedAt(createdAt);

        String sql = "INSERT INTO password_reset_tokens (user_id, token, expires_at, used, created_at) VALUES (?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, token.getUserId());
            ps.setString(2, token.getToken());
            ps.setTimestamp(3, Timestamp.valueOf(token.getExpiresAt()));
            ps.setBoolean(4, token.isUsed());
            ps.setTimestamp(5, Timestamp.valueOf(createdAt));
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        if (key != null) {
            token.setId(key.longValue());
        }
        return token;
    }

    private PasswordResetToken update(PasswordResetToken token) {
        String sql = "UPDATE password_reset_tokens SET used = ? WHERE id = ?";
        jdbcTemplate.update(sql, token.isUsed(), token.getId());
        return token;
    }

    public void invalidateAllForUser(Long userId) {
        String sql = "UPDATE password_reset_tokens SET used = TRUE WHERE user_id = ? AND used = FALSE";
        jdbcTemplate.update(sql, userId);
    }

    public Optional<PasswordResetToken> findByToken(String token) {
        String sql = "SELECT * FROM password_reset_tokens WHERE token = ?";
        try {
            return Optional.ofNullable(jdbcTemplate.queryForObject(sql, (rs, rowNum) -> {
                PasswordResetToken resetToken = new PasswordResetToken();
                resetToken.setId(rs.getLong("id"));
                resetToken.setUserId(rs.getLong("user_id"));
                resetToken.setToken(rs.getString("token"));
                Timestamp expiresAt = rs.getTimestamp("expires_at");
                if (expiresAt != null) {
                    resetToken.setExpiresAt(expiresAt.toLocalDateTime());
                }
                resetToken.setUsed(rs.getBoolean("used"));
                Timestamp createdAt = rs.getTimestamp("created_at");
                if (createdAt != null) {
                    resetToken.setCreatedAt(createdAt.toLocalDateTime());
                }
                return resetToken;
            }, token));
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }
}
