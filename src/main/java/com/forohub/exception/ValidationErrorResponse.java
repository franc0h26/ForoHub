package com.forohub.exception;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.Map;

@Data
@AllArgsConstructor
public class ValidationErrorResponse {
    private int status;
    String message;
    Map<String, String> errors;
    private LocalDateTime timestamp;
}
