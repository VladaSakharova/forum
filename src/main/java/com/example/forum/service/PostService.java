package com.example.forum.service;

import com.example.forum.model.Post;
import com.example.forum.repository.PostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class PostService {

    private PostRepository postRepository;

    @Autowired
    public void setPostRepository(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    public List<Post> findByTopicId(Long topicId) {
        return postRepository.findByTopicId(topicId);
    }

    public void addPost(Long topicId, String content, String author) {
        postRepository.save(new Post(null, topicId, content, author));
    }
}