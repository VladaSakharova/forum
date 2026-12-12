package com.example.forum.repository;

import com.example.forum.model.Topic;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcTemplateTopicRepository implements TopicRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Topic> topicRowMapper = (rs, rowNum) -> {
        Topic topic = new Topic();
        topic.setId(rs.getLong("id"));
        topic.setTitle(rs.getString("title"));
        topic.setContent(rs.getString("content"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) {
            topic.setCreatedAt(ts.toLocalDateTime());
        }
        return topic;
    };

    public JdbcTemplateTopicRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Long create(Topic topic) {
        String sql = "INSERT INTO topics (title, content, created_at) VALUES (?, ?, ?)";
        LocalDateTime createdAt = topic.getCreatedAt() != null ? topic.getCreatedAt() : LocalDateTime.now();
        topic.setCreatedAt(createdAt);

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setString(1, topic.getTitle());
            ps.setString(2, topic.getContent());
            ps.setTimestamp(3, Timestamp.valueOf(createdAt));
            return ps;
        }, keyHolder);

        Number generatedId = keyHolder.getKey();
        if (generatedId != null) {
            topic.setId(generatedId.longValue());
            return generatedId.longValue();
        }
        throw new IllegalStateException("Не вдалося отримати згенерований ID для теми");
    }

    @Override
    public Optional<Topic> findById(Long id) {
        String sql = "SELECT id, title, content, created_at FROM topics WHERE id = ?";
        List<Topic> results = jdbcTemplate.query(sql, topicRowMapper, id);
        return results.stream().findFirst();
    }

    @Override
    public List<Topic> findAll() {
        String sql = "SELECT id, title, content, created_at FROM topics ORDER BY id ASC";
        return jdbcTemplate.query(sql, topicRowMapper);
    }

    @Override
    public boolean update(Topic topic) {
        String sql = "UPDATE topics SET title = ?, content = ? WHERE id = ?";
        int rowsAffected = jdbcTemplate.update(sql, topic.getTitle(), topic.getContent(), topic.getId());
        return rowsAffected > 0;
    }

    @Override
    public boolean deleteById(Long id) {
        String sql = "DELETE FROM topics WHERE id = ?";
        int rowsAffected = jdbcTemplate.update(sql, id);
        return rowsAffected > 0;
    }

    @Override
    public List<Topic> findByTitleContainingIgnoreCase(String keyword) {
        String sql = "SELECT id, title, content, created_at FROM topics WHERE LOWER(title) LIKE LOWER(?) ORDER BY id ASC";
        return jdbcTemplate.query(sql, topicRowMapper, "%" + keyword + "%");
    }

    @Override
    public List<Topic> findAllPaged(String search, int limit, int offset) {
        if (search == null || search.isBlank()) {
            String sql = "SELECT id, title, content, created_at FROM topics ORDER BY id ASC LIMIT ? OFFSET ?";
            return jdbcTemplate.query(sql, topicRowMapper, limit, offset);
        }
        String pattern = "%" + search.trim() + "%";
        String sql = "SELECT id, title, content, created_at FROM topics " +
                "WHERE LOWER(title) LIKE LOWER(?) OR LOWER(content) LIKE LOWER(?) " +
                "ORDER BY id ASC LIMIT ? OFFSET ?";
        return jdbcTemplate.query(sql, topicRowMapper, pattern, pattern, limit, offset);
    }

    @Override
    public long countAll(String search) {
        if (search == null || search.isBlank()) {
            Long count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM topics", Long.class);
            return count != null ? count : 0L;
        }
        String pattern = "%" + search.trim() + "%";
        Long count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM topics WHERE LOWER(title) LIKE LOWER(?) OR LOWER(content) LIKE LOWER(?)",
                Long.class, pattern, pattern);
        return count != null ? count : 0L;
    }
}