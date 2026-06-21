package com.payment.router.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * DTO representing an external API request to be routed
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiRequestDto {
    private String requestId;
    private String apiEndpoint;
    private String method; // GET, POST, PUT, DELETE, etc.
    private Map<String, String> headers;
    private Map<String, Object> pathParameters;
    private Object requestBody;
    private String authType; // OAUTH2, JWT, HMAC, RSA, BASIC
    private String partnerId;
    private LocalDateTime createdAt;
    private Map<String, String> metadata;
}
