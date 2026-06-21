package com.payment.router.controller;

import com.payment.router.model.dto.ApiRequestDto;
import com.payment.router.model.dto.ApiResponseDto;
import com.payment.router.service.integration.ApiIntegrationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * REST Controller for API Integration
 * 
 * Endpoints for:
 * - Executing external API calls
 * - Tracking API requests and responses
 * - Managing API integrations
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/integration")
@Validated
public class ApiIntegrationController {

    @Autowired
    private ApiIntegrationService apiIntegrationService;

    /**
     * Execute synchronous API request
     */
    @PostMapping("/execute")
    public ResponseEntity<ApiResponseDto> executeApi(@Valid @RequestBody ApiRequestDto request) {
        log.info("API request received for endpoint: {}", request.getApiEndpoint());
        
        // Generate request ID if not provided
        if (request.getRequestId() == null) {
            request.setRequestId(UUID.randomUUID().toString());
        }
        
        ApiResponseDto response = apiIntegrationService.executeApiRequest(request);
        
        HttpStatus status = response.isSuccess() ? 
                HttpStatus.OK : 
                HttpStatus.valueOf(response.getStatusCode());
        
        return new ResponseEntity<>(response, status);
    }

    /**
     * Execute asynchronous API request
     */
    @PostMapping("/execute-async")
    public ResponseEntity<String> executeApiAsync(@Valid @RequestBody ApiRequestDto request) {
        log.info("Async API request received for endpoint: {}", request.getApiEndpoint());
        
        // Generate request ID if not provided
        if (request.getRequestId() == null) {
            request.setRequestId(UUID.randomUUID().toString());
        }
        
        String requestId = request.getRequestId();
        
        // Execute async and return request ID
        CompletableFuture.supplyAsync(() -> 
            apiIntegrationService.executeApiRequest(request)
        ).thenAccept(response -> {
            log.info("Async API request completed: {} - Status: {}", 
                    requestId, response.getStatusCode());
        }).exceptionally(ex -> {
            log.error("Async API request failed: {}", requestId, ex);
            return null;
        });
        
        return ResponseEntity.accepted()
                .body("{\"requestId\": \"" + requestId + "\", \"status\": \"processing\"}");
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("{\"status\": \"UP\", \"component\": \"API Integration\"}");
    }
}

