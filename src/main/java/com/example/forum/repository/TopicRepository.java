package com.example.forum.repository;

import com.example.forum.model.Topic;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TopicRepository extends CrudRepository<Topic, Long> {

    // 5.1.1) JPQL-запит за допомогою анотації @Query
    @Query("SELECT t FROM Topic t WHERE LOWER(t.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(t.content) LIKE LOWER(CONCAT('%', :keyword, '%')) ORDER BY t.id ASC")
    List<Topic> searchByKeywordJpql(@Param("keyword") String keyword);

    // 5.1.2) JPQL-запит за допомогою анотації @NamedQuery (оголошений у сутності Topic)
    List<Topic> findTopicsWithPostsNamed();

    // 5.2) Автоматично згенеровані методи пошуку Spring Data JPA (Query Methods)
    List<Topic> findAllByOrderByIdAsc();

    List<Topic> findByTitleContainingIgnoreCaseOrderByIdAsc(String keyword);
}