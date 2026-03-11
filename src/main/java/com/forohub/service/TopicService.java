package com.forohub.service;

import com.forohub.dto.*;
import com.forohub.entity.*;
import com.forohub.exception.BadRequestException;
import com.forohub.exception.ForbiddenException;
import com.forohub.exception.ResourceNotFoundException;
import com.forohub.repository.CourseRepository;
import com.forohub.repository.ReplyRepository;
import com.forohub.repository.TopicRepository;
import com.forohub.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TopicService {
    
    private final TopicRepository topicRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final ReplyRepository replyRepository;
    private final UserService userService;
    private final CourseService courseService;
    
    public Page<TopicResponse> getAllTopics(Pageable pageable) {
        return topicRepository.findByActiveTrue(pageable).map(this::toTopicResponse);
    }
    
    public TopicResponse getTopicById(Long id) {
        Topic topic = topicRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Tópico no encontrado con id: " + id));
        return toTopicResponse(topic);
    }
    
    public Page<TopicResponse> getTopicsByCourse(Long courseId, Pageable pageable) {
        return topicRepository.findByCourseId(courseId, pageable).map(this::toTopicResponse);
    }
    
    public Page<TopicResponse> getTopicsByAuthor(Long authorId, Pageable pageable) {
        return topicRepository.findByAuthorId(authorId, pageable).map(this::toTopicResponse);
    }
    
    public Page<TopicResponse> getTopicsByStatus(TopicStatus status, Pageable pageable) {
        return topicRepository.findByStatus(status, pageable).map(this::toTopicResponse);
    }
    
    public Page<TopicResponse> searchTopics(String query, Pageable pageable) {
        return topicRepository.searchByTitleOrMessage(query, pageable).map(this::toTopicResponse);
    }
    
    @Transactional
    public TopicResponse createTopic(TopicRequest request, String username) {
        User author = userRepository.findByUsername(username)
            .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
        
        Course course = courseRepository.findById(request.getCourseId())
            .orElseThrow(() -> new ResourceNotFoundException("Curso no encontrado"));
        
        if (!course.getActive()) {
            throw new BadRequestException("No se puede crear un tópico en un curso inactivo");
        }
        
        Topic topic = Topic.builder()
            .title(request.getTitle())
            .message(request.getMessage())
            .status(TopicStatus.ABIERTO)
            .author(author)
            .course(course)
            .active(true)
            .build();
        
        topicRepository.save(topic);
        return toTopicResponse(topic);
    }
    
    @Transactional
    public TopicResponse updateTopic(Long id, TopicRequest request, String username, String role) {
        Topic topic = topicRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Tópico no encontrado con id: " + id));
        
        boolean isOwner = topic.getAuthor().getUsername().equals(username);
        boolean isModerator = "ROLE_MODERATOR".equals(role) || "ROLE_ADMIN".equals(role);
        
        if (!isOwner && !isModerator) {
            throw new ForbiddenException("No tienes permiso para modificar este tópico");
        }
        
        if (request.getTitle() != null) {
            topic.setTitle(request.getTitle());
        }
        if (request.getMessage() != null) {
            topic.setMessage(request.getMessage());
        }
        
        topicRepository.save(topic);
        return toTopicResponse(topic);
    }
    
    @Transactional
    public TopicResponse updateTopicStatus(Long id, TopicStatus status, String username, String role) {
        Topic topic = topicRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Tópico no encontrado con id: " + id));
        
        boolean isOwner = topic.getAuthor().getUsername().equals(username);
        boolean isModerator = "ROLE_MODERATOR".equals(role) || "ROLE_ADMIN".equals(role);
        
        if (!isOwner && !isModerator) {
            throw new ForbiddenException("No tienes permiso para cambiar el estado de este tópico");
        }
        
        topic.setStatus(status);
        topicRepository.save(topic);
        return toTopicResponse(topic);
    }
    
    @Transactional
    public void deleteTopic(Long id, String username, String role) {
        Topic topic = topicRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Tópico no encontrado con id: " + id));
        
        boolean isOwner = topic.getAuthor().getUsername().equals(username);
        boolean isModerator = "ROLE_MODERATOR".equals(role) || "ROLE_ADMIN".equals(role);
        
        if (!isOwner && !isModerator) {
            throw new ForbiddenException("No tienes permiso para eliminar este tópico");
        }
        
        topic.setActive(false);
        topicRepository.save(topic);
    }
    
    public TopicResponse toTopicResponse(Topic topic) {
        long replyCount = replyRepository.countByTopicId(topic.getId());
        
        return TopicResponse.builder()
            .id(topic.getId())
            .title(topic.getTitle())
            .message(topic.getMessage())
            .status(topic.getStatus())
            .author(userService.toUserResponse(topic.getAuthor()))
            .course(courseService.toCourseResponse(topic.getCourse()))
            .createdAt(topic.getCreatedAt())
            .updatedAt(topic.getUpdatedAt())
            .active(topic.getActive())
            .replyCount(replyCount)
            .build();
    }
}
