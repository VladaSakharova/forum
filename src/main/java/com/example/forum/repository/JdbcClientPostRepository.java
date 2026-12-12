package com.example.forum.repository;

import com.example.forum.model.Post;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcClientPostRepository implements PostRepository {

    private final JdbcClient jdbcClient;

    private final RowMapper<Post> postRowMapper = (rs, rowNum) -> {
        Post post = new Post();
        post.setId(rs.getLong("id"));
        post.setTopicId(rs.getLong("topic_id"));
        post.setAuthor(rs.getString("author"));
        post.setMessage(rs.getString("message"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) {
            post.setCreatedAt(ts.toLocalDateTime());
        }
        return post;
    };

    public JdbcClientPostRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public Long create(Post post) {
        LocalDateTime createdAt = post.getCreatedAt() != null ? post.getCreatedAt() : LocalDateTime.now();
        post.setCreatedAt(createdAt);

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcClient.sql("INSERT INTO posts (topic_id, author, message, created_at) VALUES (:topicId, :author, :message, :createdAt)")
                .param("topicId", post.getTopicId())
                .param("author", post.getAuthor())
                .param("message", post.getMessage())
                .param("createdAt", Timestamp.valueOf(createdAt))
                .update(keyHolder, "id");

        Number generatedId = keyHolder.getKey();
        if (generatedId != null) {
            post.setId(generatedId.longValue());
            return generatedId.longValue();
        }
        throw new IllegalStateException("Не вдалося отримати згенерований ID для допису");
    }

    @Override
    public Optional<Post> findById(Long id) {
        return jdbcClient.sql("SELECT id, topic_id, author, message, created_at FROM posts WHERE id = :id")
                .param("id", id)
                .query(postRowMapper)
                .optional();
    }

    @Override
    public List<Post> findAll() {
        return jdbcClient.sql("SELECT id, topic_id, author, message, created_at FROM posts ORDER BY id ASC")
                .query(postRowMapper)
                .list();
    }

    @Override
    public boolean update(Post post) {
        int updated = jdbcClient.sql("UPDATE posts SET author = :author, message = :message WHERE id = :id")
                .param("author", post.getAuthor())
                .param("message", post.getMessage())
                .param("id", post.getId())
                .update();
        return updated > 0;
    }

    @Override
    public boolean deleteById(Long id) {
        int deleted = jdbcClient.sql("DELETE FROM posts WHERE id = :id")
                .param("id", id)
                .update();
        return deleted > 0;
    }

    @Override
    public List<Post> findByTopicId(Long topicId) {
        return jdbcClient.sql("SELECT id, topic_id, author, message, created_at FROM posts WHERE topic_id = :topicId ORDER BY id ASC")
                .param("topicId", topicId)
                .query(postRowMapper)
                .list();
    }

    @Override
    public List<Post> findByAuthorIgnoreCase(String author) {
        return jdbcClient.sql("SELECT id, topic_id, author, message, created_at FROM posts WHERE LOWER(author) = LOWER(:author) ORDER BY id ASC")
                .param("author", author)
                .query(postRowMapper)
                .list();
    }

    @Override
    public int deleteByTopicId(Long topicId) {
        return jdbcClient.sql("DELETE FROM posts WHERE topic_id = :topicId")
                .param("topicId", topicId)
                .update();
    }
}