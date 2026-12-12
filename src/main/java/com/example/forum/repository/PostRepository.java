package com.example.forum.repository;

import com.example.forum.model.Post;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PostRepository extends CrudRepository<Post, Long> {

    // 5.1.1) JPQL-запит за допомогою анотації @Query
    @Query("SELECT p FROM Post p WHERE p.topic.id = :topicId ORDER BY p.id ASC")
    List<Post> findPostsByTopicIdJpql(@Param("topicId") Long topicId);

    // 5.1.2) JPQL-запит за допомогою анотації @NamedQuery (оголошений у сутності Post)
    List<Post> findByAuthorNamed(@Param("author") String author);

    // 5.2) Автоматично згенеровані методи пошуку Spring Data JPA (Query Methods)
    List<Post> findByTopicIdOrderByIdAsc(Long topicId);

    List<Post> findByAuthorIgnoreCaseOrderByIdAsc(String author);

    void deleteByTopicId(Long topicId);
}