package com.forohub.service;

import com.forohub.dto.*;
import com.forohub.entity.*;
import com.forohub.exception.ForbiddenException;
import com.forohub.exception.ResourceNotFoundException;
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
public class ReplyService {
    
    private final ReplyRepository replyRepository;
    private final TopicRepository topicRepository;
    private final UserRepository userRepository;
    private final UserService userService;
    private final TopicService topicService;
    
    public Page<ReplyResponse> getRepliesByTopic(Long topicId, Pageable pageable) {
        return replyRepository.findByTopicId(topicId, pageable).map(this::toReplyResponse);
    }
    
    public Page<ReplyResponse> getRepliesByAuthor(Long authorId, Pageable pageable) {
        return replyRepository.findByAuthorId(authorId, pageable).map(this::toReplyResponse);
    }
    
    public ReplyResponse getReplyById(Long id) {
        Reply reply = replyRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Respuesta no encontrada con id: " + id));
        return toReplyResponse(reply);
    }
    
    @Transactional
    public ReplyResponse createReply(ReplyRequest request, String username) {
        Topic topic = topicRepository.findById(request.getTopicId())
            .orElseThrow(() -> new ResourceNotFoundException("Tópico no encontrado"));
        
        if (!topic.getActive()) {
            throw new ForbiddenException("No se puede responder a un tópico inactivo");
        }
        
        User author = userRepository.findByUsername(username)
            .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
        
        Reply reply = Reply.builder()
            .message(request.getMessage())
            .topic(topic)
            .author(author)
            .solution(false)
            .active(true)
            .build();
        
        replyRepository.save(reply);
        return toReplyResponse(reply);
    }
    
    @Transactional
    public ReplyResponse updateReply(Long id, String message, String username, String role) {
        Reply reply = replyRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Respuesta no encontrada con id: " + id));
        
        boolean isOwner = reply.getAuthor().getUsername().equals(username);
        boolean isModerator = "ROLE_MODERATOR".equals(role) || "ROLE_ADMIN".equals(role);
        
        if (!isOwner && !isModerator) {
            throw new ForbiddenException("No tienes permiso para modificar esta respuesta");
        }
        
        reply.setMessage(message);
        replyRepository.save(reply);
        return toReplyResponse(reply);
    }
    
    @Transactional
    public ReplyResponse markAsSolution(Long id, String username, String role) {
        Reply reply = replyRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Respuesta no encontrada con id: " + id));
        
        Topic topic = reply.getTopic();
        boolean isTopicOwner = topic.getAuthor().getUsername().equals(username);
        boolean isModerator = "ROLE_MODERATOR".equals(role) || "ROLE_ADMIN".equals(role);
        
        if (!isTopicOwner && !isModerator) {
            throw new ForbiddenException("No tienes permiso para marcar esta respuesta como solución");
        }
        
        replyRepository.clearSolutionsForTopic(topic.getId());
        
        reply.setSolution(true);
        replyRepository.save(reply);
        return toReplyResponse(reply);
    }
    
    @Transactional
    public void deleteReply(Long id, String username, String role) {
        Reply reply = replyRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Respuesta no encontrada con id: " + id));
        
        boolean isOwner = reply.getAuthor().getUsername().equals(username);
        boolean isModerator = "ROLE_MODERATOR".equals(role) || "ROLE_ADMIN".equals(role);
        
        if (!isOwner && !isModerator) {
            throw new ForbiddenException("No tienes permiso para eliminar esta respuesta");
        }
        
        reply.setActive(false);
        replyRepository.save(reply);
    }
    
    public ReplyResponse toReplyResponse(Reply reply) {
        return ReplyResponse.builder()
            .id(reply.getId())
            .message(reply.getMessage())
            .author(userService.toUserResponse(reply.getAuthor()))
            .createdAt(reply.getCreatedAt())
            .solution(reply.getSolution())
            .active(reply.getActive())
            .build();
    }
}
