package com.forohub.repository;

import com.forohub.entity.Course;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {
    
    Optional<Course> findByName(String name);
    
    boolean existsByName(String name);
    
    Page<Course> findByActiveTrue(Pageable pageable);
    
    Page<Course> findByCategory(String category, Pageable pageable);
}
