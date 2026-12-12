package com.example.forum.repository;

import com.example.forum.model.Post;
import java.util.List;
import java.util.Optional;

public interface PostRepository {
    Long create(Post post);
    Optional<Post> findById(Long id);
    List<Post> findAll();
    boolean update(Post post);
    boolean deleteById(Long id);

    List<Post> findByTopicId(Long topicId);
    List<Post> findByAuthorIgnoreCase(String author);
    int deleteByTopicId(Long topicId);
}