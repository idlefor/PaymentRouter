package com.payment.router.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * DTO representing an API response from external partners
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponseDto {
    private String requestId;
    private String responseId;
    private int statusCode;
    private String statusMessage;
    private Object responseBody;
    private Map<String, String> headers;
    private LocalDateTime responseTime;
    private long executionTimeMs;
    private String source; // API endpoint that was called
    private String apiProvider; // External partner name
    private boolean success;
    private Map<String, Object> metadata;
}
