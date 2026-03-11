package com.forohub.controller;

import com.forohub.dto.*;
import com.forohub.entity.TopicStatus;
import com.forohub.service.TopicService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/topics")
@RequiredArgsConstructor
@Tag(name = "Tópicos", description = "Gestión de tópicos de discusión")
@SecurityRequirement(name = "bearerAuth")
public class TopicController {
    
    private final TopicService topicService;
    
    @GetMapping
    @Operation(summary = "Listar tópicos", description = "Devuelve una lista paginada de tópicos activos")
    public ResponseEntity<Page<TopicResponse>> getAllTopics(@PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(topicService.getAllTopics(pageable));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Obtener tópico por ID")
    public ResponseEntity<TopicResponse> getTopicById(@PathVariable Long id) {
        return ResponseEntity.ok(topicService.getTopicById(id));
    }
    
    @GetMapping("/course/{courseId}")
    @Operation(summary = "Listar tópicos por curso")
    public ResponseEntity<Page<TopicResponse>> getTopicsByCourse(
            @PathVariable Long courseId,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(topicService.getTopicsByCourse(courseId, pageable));
    }
    
    @GetMapping("/author/{authorId}")
    @Operation(summary = "Listar tópicos por autor")
    public ResponseEntity<Page<TopicResponse>> getTopicsByAuthor(
            @PathVariable Long authorId,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(topicService.getTopicsByAuthor(authorId, pageable));
    }
    
    @GetMapping("/status/{status}")
    @Operation(summary = "Listar tópicos por estado")
    public ResponseEntity<Page<TopicResponse>> getTopicsByStatus(
            @PathVariable TopicStatus status,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(topicService.getTopicsByStatus(status, pageable));
    }
    
    @GetMapping("/search")
    @Operation(summary = "Buscar tópicos", description = "Busca tópicos por título o mensaje")
    public ResponseEntity<Page<TopicResponse>> searchTopics(
            @RequestParam String query,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(topicService.searchTopics(query, pageable));
    }
    
    @PostMapping
    @Operation(summary = "Crear tópico", description = "Crea un nuevo tópico de discusión")
    public ResponseEntity<TopicResponse> createTopic(
            @Valid @RequestBody TopicRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(topicService.createTopic(request, userDetails.getUsername()));
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Actualizar tópico", description = "Actualiza un tópico (autor o moderador)")
    public ResponseEntity<TopicResponse> updateTopic(
            @PathVariable Long id,
            @Valid @RequestBody TopicRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        String role = userDetails.getAuthorities().iterator().next().getAuthority();
        return ResponseEntity.ok(topicService.updateTopic(id, request, userDetails.getUsername(), role));
    }
    
    @PatchMapping("/{id}/status")
    @Operation(summary = "Cambiar estado del tópico", description = "Cambia el estado (ABIERTO/CERRADO)")
    public ResponseEntity<TopicResponse> updateTopicStatus(
            @PathVariable Long id,
            @RequestParam TopicStatus status,
            @AuthenticationPrincipal UserDetails userDetails) {
        String role = userDetails.getAuthorities().iterator().next().getAuthority();
        return ResponseEntity.ok(topicService.updateTopicStatus(id, status, userDetails.getUsername(), role));
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar tópico", description = "Desactiva un tópico (autor o moderador)")
    public ResponseEntity<Void> deleteTopic(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        String role = userDetails.getAuthorities().iterator().next().getAuthority();
        topicService.deleteTopic(id, userDetails.getUsername(), role);
        return ResponseEntity.noContent().build();
    }
}
