package com.forohub.repository;

import com.forohub.entity.Topic;
import com.forohub.entity.TopicStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TopicRepository extends JpaRepository<Topic, Long> {
    
    Page<Topic> findByActiveTrue(Pageable pageable);
    
    Page<Topic> findByCourseId(Long courseId, Pageable pageable);
    
    Page<Topic> findByAuthorId(Long authorId, Pageable pageable);
    
    Page<Topic> findByStatus(TopicStatus status, Pageable pageable);
    
    @Query("SELECT t FROM Topic t WHERE t.active = true AND " +
           "(LOWER(t.title) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(t.message) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Topic> searchByTitleOrMessage(@Param("search") String search, Pageable pageable);
    
    List<Topic> findByCourseIdAndActiveTrue(Long courseId);
}
