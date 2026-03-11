package com.forohub.dto;

import com.forohub.entity.TopicStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TopicResponse {
    
    private Long id;
    private String title;
    private String message;
    private TopicStatus status;
    private UserResponse author;
    private CourseResponse course;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Boolean active;
    private Long replyCount;
}
