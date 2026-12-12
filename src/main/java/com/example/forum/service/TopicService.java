package com.example.forum.service;

import com.example.forum.config.ActivityTracker;
import com.example.forum.config.ForumSettings;
import com.example.forum.dto.JsonPatchOperationDto;
import com.example.forum.dto.PageResponse;
import com.example.forum.dto.TopicPatchDto;
import com.example.forum.dto.TopicRequestDto;
import com.example.forum.exception.ResourceNotFoundException;
import com.example.forum.model.Topic;
import com.example.forum.repository.PostRepository;
import com.example.forum.repository.TopicRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TopicService {

    private final TopicRepository topicRepository;
    private final PostRepository postRepository;
    private final ForumSettings settings;

    @Autowired
    private ActivityTracker fieldTracker;

    @Autowired
    private ApplicationContext context;

    @Autowired
    public TopicService(TopicRepository topicRepository,
                        PostRepository postRepository,
                        ForumSettings settings) {
        this.topicRepository = topicRepository;
        this.postRepository = postRepository;
        this.settings = settings;
    }

    public List<Topic> getAll() {
        return topicRepository.findAll();
    }

    public Optional<Topic> findById(Long id) {
        return topicRepository.findById(id);
    }

    public Topic getByIdOrThrow(Long id) {
        return topicRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Тему з ID " + id + " не знайдено"));
    }

    public void save(Topic topic) {
        topicRepository.save(topic);
    }

    // Фільтрація + пагінація для REST API
    public PageResponse<Topic> findFilteredAndPaged(String search, int page, int size) {
        if (page < 0 || size <= 0) {
            throw new IllegalArgumentException("Номер сторінки має бути >= 0, а розмір сторінки > 0");
        }

        List<Topic> filtered = topicRepository.findAll().stream()
                .filter(topic -> {
                    if (search == null || search.isBlank()) {
                        return true;
                    }
                    String query = search.toLowerCase();
                    boolean inTitle = topic.getTitle() != null && topic.getTitle().toLowerCase().contains(query);
                    boolean inContent = topic.getContent() != null && topic.getContent().toLowerCase().contains(query);
                    return inTitle || inContent;
                })
                .toList();

        long total = filtered.size();
        int fromIndex = Math.min(page * size, filtered.size());
        int toIndex = Math.min(fromIndex + size, filtered.size());
        List<Topic> pageContent = filtered.subList(fromIndex, toIndex);

        return new PageResponse<>(pageContent, page, size, total);
    }

    public Topic createTopic(TopicRequestDto dto) {
        Topic topic = new Topic(null, dto.getTitle(), dto.getContent());
        topicRepository.save(topic);
        return topic;
    }

    public Topic updateTopic(Long id, TopicRequestDto dto) {
        Topic existing = getByIdOrThrow(id);
        existing.setTitle(dto.getTitle());
        existing.setContent(dto.getContent());
        topicRepository.save(existing);
        return existing;
    }

    // Часткове оновлення RFC 7386 (JSON Merge Patch)
    public Topic patchMerge(Long id, TopicPatchDto patchDto) {
        Topic existing = getByIdOrThrow(id);
        if (patchDto.getTitle() != null) {
            existing.setTitle(patchDto.getTitle());
        }
        if (patchDto.getContent() != null) {
            existing.setContent(patchDto.getContent());
        }
        topicRepository.save(existing);
        return existing;
    }

    // Часткове оновлення RFC 6902 (JSON Patch)
    public Topic patchJson(Long id, List<JsonPatchOperationDto> operations) {
        Topic existing = getByIdOrThrow(id);
        for (JsonPatchOperationDto operation : operations) {
            String op = operation.getOp().toLowerCase();
            String path = operation.getPath();

            if ("replace".equals(op)) {
                if ("/title".equals(path)) {
                    if (operation.getValue() == null || operation.getValue().isBlank()) {
                        throw new IllegalArgumentException("Назва теми не може бути порожньою");
                    }
                    existing.setTitle(operation.getValue());
                } else if ("/content".equals(path)) {
                    existing.setContent(operation.getValue());
                } else {
                    throw new IllegalArgumentException("Невідомий шлях поля: " + path);
                }
            } else if ("remove".equals(op)) {
                if ("/content".equals(path)) {
                    existing.setContent(null);
                } else {
                    throw new IllegalArgumentException("Поле " + path + " не можна видалити");
                }
            } else {
                throw new IllegalArgumentException("Непідтримувана операція JSON Patch: " + op);
            }
        }
        topicRepository.save(existing);
        return existing;
    }

    public void deleteById(Long id) {
        getByIdOrThrow(id);
        postRepository.deleteByTopicId(id);
        topicRepository.deleteById(id);
    }

    public String getForumTitle() {
        return settings.title();
    }

    public String getBeansDemo() {
        ActivityTracker newPrototype = context.getBean(ActivityTracker.class);
        return "Singleton Service: " + this.hashCode() +
                " | Field Prototype: " + fieldTracker.getInstanceId() +
                " | New Prototype: " + newPrototype.getInstanceId();
    }
}