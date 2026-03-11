package com.forohub.controller;

import com.forohub.dto.*;
import com.forohub.service.ReplyService;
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
@RequestMapping("/api/replies")
@RequiredArgsConstructor
@Tag(name = "Respuestas", description = "Gestión de respuestas a tópicos")
@SecurityRequirement(name = "bearerAuth")
public class ReplyController {
    
    private final ReplyService replyService;
    
    @GetMapping("/topic/{topicId}")
    @Operation(summary = "Listar respuestas por tópico", description = "Devuelve las respuestas de un tópico")
    public ResponseEntity<Page<ReplyResponse>> getRepliesByTopic(
            @PathVariable Long topicId,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(replyService.getRepliesByTopic(topicId, pageable));
    }
    
    @GetMapping("/author/{authorId}")
    @Operation(summary = "Listar respuestas por autor")
    public ResponseEntity<Page<ReplyResponse>> getRepliesByAuthor(
            @PathVariable Long authorId,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(replyService.getRepliesByAuthor(authorId, pageable));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Obtener respuesta por ID")
    public ResponseEntity<ReplyResponse> getReplyById(@PathVariable Long id) {
        return ResponseEntity.ok(replyService.getReplyById(id));
    }
    
    @PostMapping
    @Operation(summary = "Crear respuesta", description = "Responde a un tópico")
    public ResponseEntity<ReplyResponse> createReply(
            @Valid @RequestBody ReplyRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(replyService.createReply(request, userDetails.getUsername()));
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Actualizar respuesta", description = "Actualiza una respuesta (autor o moderador)")
    public ResponseEntity<ReplyResponse> updateReply(
            @PathVariable Long id,
            @RequestBody String message,
            @AuthenticationPrincipal UserDetails userDetails) {
        String role = userDetails.getAuthorities().iterator().next().getAuthority();
        return ResponseEntity.ok(replyService.updateReply(id, message, userDetails.getUsername(), role));
    }
    
    @PatchMapping("/{id}/solution")
    @Operation(summary = "Marcar como solución", description = "Marca una respuesta como solución (autor del tópico o moderador)")
    public ResponseEntity<ReplyResponse> markAsSolution(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        String role = userDetails.getAuthorities().iterator().next().getAuthority();
        return ResponseEntity.ok(replyService.markAsSolution(id, userDetails.getUsername(), role));
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar respuesta", description = "Desactiva una respuesta (autor o moderador)")
    public ResponseEntity<Void> deleteReply(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        String role = userDetails.getAuthorities().iterator().next().getAuthority();
        replyService.deleteReply(id, userDetails.getUsername(), role);
        return ResponseEntity.noContent().build();
    }
}
