package com.example.forum.repository;

import com.example.forum.model.Topic;
import org.springframework.stereotype.Repository;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class TopicRepository {
    private final Map<Long, Topic> storage = new LinkedHashMap<>();
    private final AtomicLong idSeq = new AtomicLong(1);

    public TopicRepository() {
        save(new Topic(null, "Обговорення Spring Framework", "Ділимося досвідом роботи з IoC та DI."));
        save(new Topic(null, "Лабораторна робота №2", "Питання щодо бінів singleton та prototype."));
    }

    public List<Topic> findAll() {
        return new ArrayList<>(storage.values());
    }
    public Optional<Topic> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    public void save(Topic topic) {
        if (topic.getId() == null) topic.setId(idSeq.getAndIncrement());
        storage.put(topic.getId(), topic);
    }

    public void deleteById(Long id) {
        storage.remove(id);
    }
}