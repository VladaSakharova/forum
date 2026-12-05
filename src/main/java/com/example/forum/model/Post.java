package com.example.forum.model;

public class Post {
    private Long id;
    private Long topicId;
    private String content;
    private String author;

    public Post() {}
    public Post(Long id, Long topicId, String content, String author) {
        this.id = id;
        this.topicId = topicId;
        this.content = content;
        this.author = author;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getTopicId() { return topicId; }
    public void setTopicId(Long topicId) { this.topicId = topicId; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
}