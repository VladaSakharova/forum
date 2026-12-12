package com.example.forum.service;

import com.example.forum.exception.ResourceNotFoundException;
import com.example.forum.model.Post;
import com.example.forum.model.Topic;
import com.example.forum.repository.PostRepository;
import com.example.forum.repository.TopicRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PostService {

    private final PostRepository postRepository;
    private final TopicRepository topicRepository;

    public PostService(PostRepository postRepository, TopicRepository topicRepository) {
        this.postRepository = postRepository;
        this.topicRepository = topicRepository;
    }

    public List<Post> getByTopicId(Long topicId) {
        if (!topicRepository.existsById(topicId)) {
            throw new ResourceNotFoundException("Тему з ID " + topicId + " не знайдено");
        }
        return postRepository.findPostsByTopicIdJpql(topicId);
    }

    public List<Post> findByTopicId(Long topicId) {
        return getByTopicId(topicId);
    }

    public List<Post> getByAuthor(String author) {
        return postRepository.findByAuthorNamed(author);
    }

    @Transactional
    public Post addPost(Long topicId, String author, String message) {
        Topic topic = topicRepository.findById(topicId)
                .orElseThrow(() -> new ResourceNotFoundException("Тему з ID " + topicId + " не знайдено"));
        Post post = new Post();
        post.setTopic(topic);
        post.setAuthor(author);
        post.setMessage(message);
        post.setCreatedAt(LocalDateTime.now());
        return postRepository.save(post);
    }
}