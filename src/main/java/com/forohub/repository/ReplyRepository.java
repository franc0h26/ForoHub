package com.forohub.repository;

import com.forohub.entity.Reply;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ReplyRepository extends JpaRepository<Reply, Long> {
    
    Page<Reply> findByTopicId(Long topicId, Pageable pageable);
    
    Page<Reply> findByAuthorId(Long authorId, Pageable pageable);
    
    @Query("SELECT r FROM Reply r WHERE r.topic.id = :topicId AND r.solution = true")
    Page<Reply> findSolutionsByTopicId(@Param("topicId") Long topicId, Pageable pageable);
    
    @Modifying
    @Query("UPDATE Reply r SET r.solution = false WHERE r.topic.id = :topicId")
    void clearSolutionsForTopic(@Param("topicId") Long topicId);
    
    long countByTopicId(Long topicId);
}
