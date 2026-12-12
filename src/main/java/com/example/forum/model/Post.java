package com.example.forum.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "posts")
@NamedQuery(
        name = "Post.findByAuthorNamed",
        query = "SELECT p FROM Post p WHERE LOWER(p.author) = LOWER(:author) ORDER BY p.id ASC"
)
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "topic_id", nullable = false)
    private Topic topic;

    @Column(name = "author", nullable = false, length = 100)
    private String author;

    @Column(name = "message", nullable = false, length = 2000)
    private String message;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public Post() {}

    public Post(Long id, Topic topic, String author, String message) {
        this.id = id;
        this.topic = topic;
        this.author = author;
        this.message = message;
        this.createdAt = LocalDateTime.now();
    }

    @PrePersist
    public void prePersist() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Topic getTopic() { return topic; }
    public void setTopic(Topic topic) { this.topic = topic; }

    @JsonProperty("topicId")
    public Long getTopicId() {
        return topic != null ? topic.getId() : null;
    }

    public void setTopicId(Long topicId) {
        if (topicId == null) {
            this.topic = null;
        } else {
            Topic t = new Topic();
            t.setId(topicId);
            this.topic = t;
        }
    }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}