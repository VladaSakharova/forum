package com.example.forum.service;

import com.example.forum.config.ForumSettings;
import com.example.forum.dto.JsonPatchOperationDto;
import com.example.forum.dto.PageResponse;
import com.example.forum.dto.TopicPatchDto;
import com.example.forum.dto.TopicWithPostRequestDto;
import com.example.forum.exception.ResourceNotFoundException;
import com.example.forum.model.Post;
import com.example.forum.model.Topic;
import com.example.forum.repository.PostRepository;
import com.example.forum.repository.TopicRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class TopicService {

    private final TopicRepository topicRepository;
    private final PostRepository postRepository;
    private final ForumSettings settings;

    public TopicService(
            TopicRepository topicRepository,
            PostRepository postRepository,
            ForumSettings settings
    ) {
        this.topicRepository = topicRepository;
        this.postRepository = postRepository;
        this.settings = settings;
    }

    public List<Topic> getAll() {
        return topicRepository.findAll();
    }

    public PageResponse<Topic> getAllPaged(String search, int page, int size) {
        if (page < 0 || size <= 0) {
            throw new IllegalArgumentException("Номер сторінки має бути >= 0, а розмір > 0");
        }
        int offset = page * size;
        List<Topic> content = topicRepository.findAllPaged(search, size, offset);
        long totalElements = topicRepository.countAll(search);
        return new PageResponse<>(content, page, size, totalElements);
    }

    public Optional<Topic> findById(Long id) {
        return topicRepository.findById(id);
    }

    public Topic getByIdOrThrow(Long id) {
        return topicRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Тему з ID " + id + " не знайдено"));
    }

    public List<Topic> searchByTitle(String keyword) {
        return topicRepository.findByTitleContainingIgnoreCase(keyword);
    }

    @Transactional
    public Topic create(String title, String content) {
        Topic topic = new Topic();
        topic.setTitle(title);
        topic.setContent(content);
        topic.setCreatedAt(LocalDateTime.now());
        Long generatedId = topicRepository.create(topic);
        if (topic.getId() == null && generatedId != null) {
            topic.setId(generatedId);
        }
        return topic;
    }

    @Transactional
    public Topic createTopicWithInitialPost(TopicWithPostRequestDto dto, boolean simulateError) {
        Topic topic = new Topic();
        topic.setTitle(dto.getTitle());
        topic.setContent(dto.getContent());
        topic.setCreatedAt(LocalDateTime.now());

        Long generatedTopicId = topicRepository.create(topic);
        if (topic.getId() == null && generatedTopicId != null) {
            topic.setId(generatedTopicId);
        }

        if (simulateError) {
            throw new IllegalArgumentException("Імітація помилки після вставки теми: транзакція відкочена!");
        }

        Post post = new Post();
        post.setTopicId(topic.getId());
        post.setAuthor(dto.getAuthor());
        post.setMessage(dto.getInitialMessage());
        post.setCreatedAt(LocalDateTime.now());
        postRepository.create(post);

        return topic;
    }

    @Transactional
    public Topic save(Topic topic) {
        if (topic.getId() == null) {
            if (topic.getCreatedAt() == null) {
                topic.setCreatedAt(LocalDateTime.now());
            }
            Long generatedId = topicRepository.create(topic);
            if (topic.getId() == null && generatedId != null) {
                topic.setId(generatedId);
            }
        } else {
            topicRepository.update(topic);
        }
        return topic;
    }

    @Transactional
    public Topic updateFull(Long id, String title, String content) {
        Topic existing = getByIdOrThrow(id);
        existing.setTitle(title);
        existing.setContent(content);
        topicRepository.update(existing);
        return existing;
    }

    @Transactional
    public Topic patchMerge(Long id, TopicPatchDto patchDto) {
        Topic existing = getByIdOrThrow(id);
        if (patchDto.getTitle() != null) {
            if (patchDto.getTitle().isBlank()) {
                throw new IllegalArgumentException("Назва теми не може бути порожньою");
            }
            existing.setTitle(patchDto.getTitle());
        }
        if (patchDto.getContent() != null) {
            existing.setContent(patchDto.getContent());
        }
        topicRepository.update(existing);
        return existing;
    }

    @Transactional
    public Topic patchJson(Long id, List<JsonPatchOperationDto> operations) {
        Topic existing = getByIdOrThrow(id);
        for (JsonPatchOperationDto operation : operations) {
            if (operation.getOp() == null) {
                throw new IllegalArgumentException("Операція JSON Patch не може бути порожньою");
            }
            String op = operation.getOp().toLowerCase();
            String path = operation.getPath();

            switch (op) {
                case "replace" -> {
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
                }
                case "remove" -> {
                    if ("/content".equals(path)) {
                        existing.setContent(null);
                    } else {
                        throw new IllegalArgumentException("Поле " + path + " не можна видалити");
                    }
                }
                default -> throw new IllegalArgumentException("Непідтримувана операція JSON Patch: " + op);
            }
        }
        topicRepository.update(existing);
        return existing;
    }

    @Transactional
    public void deleteById(Long id) {
        getByIdOrThrow(id);
        postRepository.deleteByTopicId(id);
        topicRepository.deleteById(id);
    }

    public String getForumTitle() {
        return settings.title();
    }

    public List<String> getBeansDemo() {
        return List.of(
                "JdbcTemplateTopicRepository",
                "JdbcClientPostRepository",
                "TopicService",
                "PostService"
        );
    }
}

