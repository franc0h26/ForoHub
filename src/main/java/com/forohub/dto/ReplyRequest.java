package com.forohub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReplyRequest {
    
    @NotBlank(message = "El mensaje es obligatorio")
    private String message;
    
    @NotNull(message = "El tópico es obligatorio")
    private Long topicId;
}
