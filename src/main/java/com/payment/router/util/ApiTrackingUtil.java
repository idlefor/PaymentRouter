package com.payment.router.util;

import com.payment.router.model.dto.ApiRequestDto;
import com.payment.router.model.dto.ApiResponseDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Utility class for API Request/Response tracking and auditing
 * 
 * Provides:
 * - Request ID generation and management
 * - Audit trail logging
 * - Correlation ID support
 * - Performance metrics tracking
 */
@Slf4j
@Component
public class ApiTrackingUtil {

    private static final ThreadLocal<String> correlationIdHolder = new ThreadLocal<>();
    private static final Map<String, ApiRequestDto> requestCache = new HashMap<>();
    private static final Map<String, ApiResponseDto> responseCache = new HashMap<>();

    /**
     * Generate new request ID
     */
    public String generateRequestId() {
        return UUID.randomUUID().toString();
    }

    /**
     * Generate new correlation ID
     */
    public String generateCorrelationId() {
        String correlationId = UUID.randomUUID().toString();
        correlationIdHolder.set(correlationId);
        return correlationId;
    }

    /**
     * Get current correlation ID
     */
    public String getCorrelationId() {
        String id = correlationIdHolder.get();
        if (id == null) {
            id = generateCorrelationId();
        }
        return id;
    }

    /**
     * Clear correlation ID
     */
    public void clearCorrelationId() {
        correlationIdHolder.remove();
    }

    /**
     * Log API request audit
     */
    public void auditApiRequest(ApiRequestDto request) {
        try {
            StringBuilder auditLog = new StringBuilder();
            auditLog.append("\n[API REQUEST AUDIT]\n");
            auditLog.append("RequestId: ").append(request.getRequestId()).append("\n");
            auditLog.append("CorrelationId: ").append(getCorrelationId()).append("\n");
            auditLog.append("PartnerId: ").append(request.getPartnerId()).append("\n");
            auditLog.append("Endpoint: ").append(request.getApiEndpoint()).append("\n");
            auditLog.append("Method: ").append(request.getMethod()).append("\n");
            auditLog.append("AuthType: ").append(request.getAuthType()).append("\n");
            auditLog.append("Timestamp: ").append(LocalDateTime.now()).append("\n");
            
            log.info(auditLog.toString());
            
            // Cache request for correlation
            requestCache.put(request.getRequestId(), request);
        } catch (Exception e) {
            log.error("Error auditing API request", e);
        }
    }

    /**
     * Log API response audit
     */
    public void auditApiResponse(ApiResponseDto response) {
        try {
            StringBuilder auditLog = new StringBuilder();
            auditLog.append("\n[API RESPONSE AUDIT]\n");
            auditLog.append("RequestId: ").append(response.getRequestId()).append("\n");
            auditLog.append("ResponseId: ").append(response.getResponseId()).append("\n");
            auditLog.append("CorrelationId: ").append(getCorrelationId()).append("\n");
            auditLog.append("StatusCode: ").append(response.getStatusCode()).append("\n");
            auditLog.append("Success: ").append(response.isSuccess()).append("\n");
            auditLog.append("ExecutionTime: ").append(response.getExecutionTimeMs()).append("ms\n");
            auditLog.append("Source: ").append(response.getSource()).append("\n");
            auditLog.append("Timestamp: ").append(response.getResponseTime()).append("\n");
            
            log.info(auditLog.toString());
            
            // Cache response for correlation
            responseCache.put(response.getRequestId(), response);
        } catch (Exception e) {
            log.error("Error auditing API response", e);
        }
    }

    /**
     * Get cached request
     */
    public ApiRequestDto getCachedRequest(String requestId) {
        return requestCache.get(requestId);
    }

    /**
     * Get cached response
     */
    public ApiResponseDto getCachedResponse(String requestId) {
        return responseCache.get(requestId);
    }

    /**
     * Get correlation context
     */
    public Map<String, String> getCorrelationContext() {
        Map<String, String> context = new HashMap<>();
        context.put("correlationId", getCorrelationId());
        context.put("timestamp", LocalDateTime.now().toString());
        context.put("userId", getUserId());
        context.put("environment", getEnvironment());
        return context;
    }

    /**
     * Get user ID from security context (placeholder)
     */
    private String getUserId() {
        try {
            // In real scenario, would get from Spring Security context
            return "SYSTEM";
        } catch (Exception e) {
            return "UNKNOWN";
        }
    }

    /**
     * Get current environment
     */
    private String getEnvironment() {
        return System.getProperty("spring.profiles.active", "default");
    }

    /**
     * Clear caches (for memory management in long-running processes)
     */
    public void clearCaches() {
        if (requestCache.size() > 10000) {
            // Keep only recent 1000 entries
            requestCache.entrySet().stream()
                    .sorted((a, b) -> b.getValue().getCreatedAt().compareTo(a.getValue().getCreatedAt()))
                    .skip(1000)
                    .forEach(entry -> requestCache.remove(entry.getKey()));
        }
        
        if (responseCache.size() > 10000) {
            // Keep only recent 1000 entries
            responseCache.entrySet().stream()
                    .sorted((a, b) -> b.getValue().getResponseTime().compareTo(a.getValue().getResponseTime()))
                    .skip(1000)
                    .forEach(entry -> responseCache.remove(entry.getKey()));
        }
    }

    /**
     * Get cache statistics
     */
    public Map<String, Object> getCacheStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("cachedRequests", requestCache.size());
        stats.put("cachedResponses", responseCache.size());
        stats.put("currentCorrelationId", getCorrelationId());
        return stats;
    }
}

