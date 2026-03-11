package com.forohub.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReplyResponse {
    
    private Long id;
    private String message;
    private UserResponse author;
    private LocalDateTime createdAt;
    private Boolean solution;
    private Boolean active;
}
