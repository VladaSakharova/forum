package com.example.forum.repository;

import com.example.forum.model.Topic;
import java.util.List;
import java.util.Optional;

public interface TopicRepository {
    Long create(Topic topic);
    Optional<Topic> findById(Long id);
    List<Topic> findAll();
    boolean update(Topic topic);
    boolean deleteById(Long id);

    List<Topic> findByTitleContainingIgnoreCase(String keyword);
    List<Topic> findAllPaged(String search, int limit, int offset);
    long countAll(String search);
}