package com.example.forum.repository;

import com.example.forum.model.Post;
import org.springframework.stereotype.Repository;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class PostRepository {
    private final List<Post> storage = new ArrayList<>();
    private final AtomicLong idSeq = new AtomicLong(1);

    public PostRepository() {
        save(new Post(null, 1L, "Ін'єкція через конструктор", "Студент"));
    }

    public List<Post> findByTopicId(Long topicId) {
        return storage.stream()
                .filter(p -> Objects.equals(p.getTopicId(), topicId))
                .toList();
    }

    public void save(Post post) {
        if (post.getId() == null) post.setId(idSeq.getAndIncrement());
        storage.add(post);
    }

    public void deleteByTopicId(Long topicId) {

        storage.removeIf(p -> Objects.equals(p.getTopicId(), topicId));
    }
}