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

    public TopicService(TopicRepository topicRepository, PostRepository postRepository, ForumSettings settings) {
        this.topicRepository = topicRepository;
        this.postRepository = postRepository;
        this.settings = settings;
    }

    public List<Topic> getAll() {
        return topicRepository.findAllByOrderByIdAsc();
    }

    public PageResponse<Topic> getAllPaged(String search, int page, int size) {
        if (page < 0 || size <= 0) {
            throw new IllegalArgumentException("Номер сторінки має бути >= 0, а розмір > 0");
        }
        List<Topic> filtered = (search == null || search.isBlank())
                ? topicRepository.findAllByOrderByIdAsc()
                : topicRepository.searchByKeywordJpql(search.trim());

        long totalElements = filtered.size();
        int totalPages = (int) Math.ceil((double) totalElements / size);
        int fromIndex = Math.min(page * size, filtered.size());
        int toIndex = Math.min(fromIndex + size, filtered.size());
        List<Topic> content = filtered.subList(fromIndex, toIndex);

        return new PageResponse<>(content, page, size, totalElements, totalPages);
    }

    public PageResponse<Topic> findFilteredAndPaged(String search, int page, int size) {
        return getAllPaged(search, page, size);
    }

    public Topic getByIdOrThrow(Long id) {
        return topicRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Тему з ID " + id + " не знайдено"));
    }

    public Optional<Topic> findById(Long id) {
        return topicRepository.findById(id);
    }

    public List<Topic> searchByTitle(String keyword) {
        return topicRepository.findByTitleContainingIgnoreCaseOrderByIdAsc(keyword);
    }

    public List<Topic> getTopicsWithPosts() {
        return topicRepository.findTopicsWithPostsNamed();
    }

    @Transactional
    public Topic create(String title, String content) {
        Topic topic = new Topic();
        topic.setTitle(title);
        topic.setContent(content);
        topic.setCreatedAt(LocalDateTime.now());
        return topicRepository.save(topic);
    }

    @Transactional
    public Topic createTopic(String title, String content) {
        return create(title, content);
    }

    @Transactional
    public Topic save(Topic topic) {
        return topicRepository.save(topic);
    }

    /**
     * Транзакційне створення теми разом зі стартовим дописом у зв'язку @OneToMany / @ManyToOne.
     * При simulateError = true генерується виняток після збереження теми, що викликає ROLLBACK.
     */
    @Transactional
    public Topic createTopicWithInitialPost(TopicWithPostRequestDto dto, boolean simulateError) {
        Topic topic = new Topic();
        topic.setTitle(dto.getTitle());
        topic.setContent(dto.getContent());
        topic.setCreatedAt(LocalDateTime.now());
        Topic savedTopic = topicRepository.save(topic);

        if (simulateError) {
            throw new IllegalArgumentException("Імітація помилки після збереження теми: транзакція відкочена!");
        }

        Post post = new Post();
        post.setTopic(savedTopic);
        post.setAuthor(dto.getAuthor());
        post.setMessage(dto.getInitialMessage());
        post.setCreatedAt(LocalDateTime.now());
        postRepository.save(post);

        return savedTopic;
    }

    @Transactional
    public Topic updateFull(Long id, String title, String content) {
        Topic existing = getByIdOrThrow(id);
        existing.setTitle(title);
        existing.setContent(content);
        return topicRepository.save(existing);
    }

    @Transactional
    public Topic updateTopic(Long id, String title, String content) {
        return updateFull(id, title, content);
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
        return topicRepository.save(existing);
    }

    @Transactional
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
        return topicRepository.save(existing);
    }

    @Transactional
    public void deleteById(Long id) {
        Topic existing = getByIdOrThrow(id);
        topicRepository.delete(existing);
    }

    public String getForumTitle() {
        return settings.title();
    }

    public List<String> getBeansDemo() {
        return List.of("TopicRepository (Spring Data CrudRepository)", "PostRepository (Spring Data CrudRepository)", "TopicService", "PostService");
    }
}