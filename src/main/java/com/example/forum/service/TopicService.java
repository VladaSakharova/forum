package com.example.forum.service;

import com.example.forum.config.ActivityTracker;
import com.example.forum.config.ForumSettings;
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
    private ActivityTracker fieldTracker; // ін'єкція у поле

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
    public void save(Topic topic) {
        topicRepository.save(topic);
    }
    public String getForumTitle() {
        return settings.title();
    }

    public void deleteById(Long id) {
        postRepository.deleteByTopicId(id);
        topicRepository.deleteById(id);
    }

    public String getBeansDemo() {
        ActivityTracker newPrototype = context.getBean(ActivityTracker.class);
        return "Singleton Service: " + this.hashCode() +
                " | Field Prototype: " + fieldTracker.getInstanceId() +
                " | New Prototype: " + newPrototype.getInstanceId();
    }
}