package com.stockanalyzer.dao;

import com.stockanalyzer.model.*;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class StockUploadDao {

    private final JdbcTemplate jdbcTemplate;
    private final UserDao userDao;

    public StockUploadDao(JdbcTemplate jdbcTemplate, UserDao userDao) {
        this.jdbcTemplate = jdbcTemplate;
        this.userDao = userDao;
    }

    public StockUpload save(StockUpload upload) {
        if (upload.getId() == null) {
            insertUpload(upload);
            insertTicks(upload);
            insertAnalysisResult(upload);
        }
        return upload;
    }

    private void insertUpload(StockUpload upload) {
        LocalDateTime uploadedAt = upload.getUploadedAt() != null ? upload.getUploadedAt() : LocalDateTime.now();
        upload.setUploadedAt(uploadedAt);

        String sql = "INSERT INTO stock_uploads (user_id, file_name, upload_source, uploaded_at) VALUES (?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, upload.getUser().getId());
            ps.setString(2, upload.getFileName());
            ps.setString(3, upload.getUploadSource());
            ps.setTimestamp(4, Timestamp.valueOf(uploadedAt));
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        if (key != null) {
            upload.setId(key.longValue());
        }
    }

    private void insertTicks(StockUpload upload) {
        String sql = "INSERT INTO stock_ticks (upload_id, tick_index, time_label, price) VALUES (?, ?, ?, ?)";
        for (StockTick tick : upload.getTicks()) {
            tick.setUploadId(upload.getId());
            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcTemplate.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                ps.setLong(1, upload.getId());
                ps.setInt(2, tick.getTickIndex());
                ps.setString(3, tick.getTimeLabel());
                ps.setBigDecimal(4, tick.getPrice());
                return ps;
            }, keyHolder);
            Number key = keyHolder.getKey();
            if (key != null) {
                tick.setId(key.longValue());
            }
        }
    }

    private void insertAnalysisResult(StockUpload upload) {
        AnalysisResult result = upload.getAnalysisResult();
        result.setUploadId(upload.getId());

        String sql = """
                INSERT INTO analysis_results
                (upload_id, highest_price, lowest_price, average_price, largest_swing,
                 high_price_index, low_price_index, high_price_time, low_price_time, feed_status)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, upload.getId());
            ps.setBigDecimal(2, result.getHighestPrice());
            ps.setBigDecimal(3, result.getLowestPrice());
            ps.setBigDecimal(4, result.getAveragePrice());
            ps.setBigDecimal(5, result.getLargestSwing());
            ps.setInt(6, result.getHighPriceIndex());
            ps.setInt(7, result.getLowPriceIndex());
            ps.setString(8, result.getHighPriceTime());
            ps.setString(9, result.getLowPriceTime());
            ps.setString(10, result.getFeedStatus());
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKey();
        if (key != null) {
            result.setId(key.longValue());
        }
    }

    public Optional<StockUpload> findByIdWithDetails(Long id) {
        String uploadSql = "SELECT * FROM stock_uploads WHERE id = ?";
        try {
            StockUpload upload = jdbcTemplate.queryForObject(uploadSql, uploadRowMapper(), id);
            if (upload == null) {
                return Optional.empty();
            }
            loadUser(upload);
            upload.setTicks(findTicksByUploadId(id));
            upload.setAnalysisResult(findAnalysisByUploadId(id));
            return Optional.of(upload);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    public List<StockUpload> findByUserIdWithDetails(Long userId) {
        String sql = "SELECT * FROM stock_uploads WHERE user_id = ? ORDER BY uploaded_at DESC";
        List<StockUpload> uploads = jdbcTemplate.query(sql, uploadRowMapper(), userId);
        for (StockUpload upload : uploads) {
            loadUser(upload);
            upload.setTicks(findTicksByUploadId(upload.getId()));
            upload.setAnalysisResult(findAnalysisByUploadId(upload.getId()));
        }
        return uploads;
    }

    public List<StockUpload> findAllWithDetails() {
        String sql = "SELECT * FROM stock_uploads ORDER BY uploaded_at DESC";
        List<StockUpload> uploads = jdbcTemplate.query(sql, uploadRowMapper());
        for (StockUpload upload : uploads) {
            loadUser(upload);
            upload.setTicks(findTicksByUploadId(upload.getId()));
            upload.setAnalysisResult(findAnalysisByUploadId(upload.getId()));
        }
        return uploads;
    }

    private RowMapper<StockUpload> uploadRowMapper() {
        return (rs, rowNum) -> {
            StockUpload upload = new StockUpload();
            upload.setId(rs.getLong("id"));
            upload.setFileName(rs.getString("file_name"));
            upload.setUploadSource(rs.getString("upload_source"));
            Timestamp uploadedAt = rs.getTimestamp("uploaded_at");
            if (uploadedAt != null) {
                upload.setUploadedAt(uploadedAt.toLocalDateTime());
            }
            User user = new User();
            user.setId(rs.getLong("user_id"));
            upload.setUser(user);
            return upload;
        };
    }

    private void loadUser(StockUpload upload) {
        if (upload.getUser() != null && upload.getUser().getId() != null) {
            userDao.findById(upload.getUser().getId()).ifPresent(upload::setUser);
        }
    }

    private List<StockTick> findTicksByUploadId(Long uploadId) {
        String sql = "SELECT * FROM stock_ticks WHERE upload_id = ? ORDER BY tick_index ASC";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            StockTick tick = new StockTick();
            tick.setId(rs.getLong("id"));
            tick.setUploadId(rs.getLong("upload_id"));
            tick.setTickIndex(rs.getInt("tick_index"));
            tick.setTimeLabel(rs.getString("time_label"));
            tick.setPrice(rs.getBigDecimal("price"));
            return tick;
        }, uploadId);
    }

    private AnalysisResult findAnalysisByUploadId(Long uploadId) {
        String sql = "SELECT * FROM analysis_results WHERE upload_id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, (rs, rowNum) -> {
                AnalysisResult result = new AnalysisResult();
                result.setId(rs.getLong("id"));
                result.setUploadId(rs.getLong("upload_id"));
                result.setHighestPrice(rs.getBigDecimal("highest_price"));
                result.setLowestPrice(rs.getBigDecimal("lowest_price"));
                result.setAveragePrice(rs.getBigDecimal("average_price"));
                result.setLargestSwing(rs.getBigDecimal("largest_swing"));
                result.setHighPriceIndex(rs.getInt("high_price_index"));
                result.setLowPriceIndex(rs.getInt("low_price_index"));
                result.setHighPriceTime(rs.getString("high_price_time"));
                result.setLowPriceTime(rs.getString("low_price_time"));
                result.setFeedStatus(rs.getString("feed_status"));
                return result;
            }, uploadId);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }
}
