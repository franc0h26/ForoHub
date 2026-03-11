package com.forohub.service;

import com.forohub.dto.*;
import com.forohub.entity.Course;
import com.forohub.exception.BadRequestException;
import com.forohub.exception.ResourceNotFoundException;
import com.forohub.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CourseService {
    
    private final CourseRepository courseRepository;
    
    public Page<CourseResponse> getAllCourses(Pageable pageable) {
        return courseRepository.findByActiveTrue(pageable).map(this::toCourseResponse);
    }
    
    public CourseResponse getCourseById(Long id) {
        Course course = courseRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Curso no encontrado con id: " + id));
        return toCourseResponse(course);
    }
    
    public Page<CourseResponse> getCoursesByCategory(String category, Pageable pageable) {
        return courseRepository.findByCategory(category, pageable).map(this::toCourseResponse);
    }
    
    @Transactional
    public CourseResponse createCourse(CourseRequest request) {
        if (courseRepository.existsByName(request.getName())) {
            throw new BadRequestException("El nombre del curso ya está en uso");
        }
        
        Course course = Course.builder()
            .name(request.getName())
            .description(request.getDescription())
            .category(request.getCategory())
            .active(true)
            .build();
        
        courseRepository.save(course);
        return toCourseResponse(course);
    }
    
    @Transactional
    public CourseResponse updateCourse(Long id, CourseRequest request) {
        Course course = courseRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Curso no encontrado con id: " + id));
        
        if (!course.getName().equals(request.getName()) && courseRepository.existsByName(request.getName())) {
            throw new BadRequestException("El nombre del curso ya está en uso");
        }
        
        course.setName(request.getName());
        course.setDescription(request.getDescription());
        course.setCategory(request.getCategory());
        
        courseRepository.save(course);
        return toCourseResponse(course);
    }
    
    @Transactional
    public void deleteCourse(Long id) {
        Course course = courseRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Curso no encontrado con id: " + id));
        
        course.setActive(false);
        courseRepository.save(course);
    }
    
    public CourseResponse toCourseResponse(Course course) {
        return CourseResponse.builder()
            .id(course.getId())
            .name(course.getName())
            .description(course.getDescription())
            .category(course.getCategory())
            .createdAt(course.getCreatedAt())
            .active(course.getActive())
            .build();
    }
}
