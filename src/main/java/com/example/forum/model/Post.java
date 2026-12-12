package com.example.forum.model;

import java.time.LocalDateTime;

public class Post {
    private Long id;
    private Long topicId;
    private String author;
    private String message;
    private LocalDateTime createdAt;

    public Post() {}

    public Post(Long id, Long topicId, String author, String message) {
        this.id = id;
        this.topicId = topicId;
        this.author = author;
        this.message = message;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getTopicId() { return topicId; }
    public void setTopicId(Long topicId) { this.topicId = topicId; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}