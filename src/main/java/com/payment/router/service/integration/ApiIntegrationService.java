package com.payment.router.service.integration;

import com.payment.router.model.dto.ApiRequestDto;
import com.payment.router.model.dto.ApiResponseDto;
import com.payment.router.model.dto.AuthCredentialsDto;
import com.payment.router.security.auth.AuthenticationService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * API Integration Service with Resilience Patterns
 * 
 * Provides:
 * - RESTful API invocation to external partners
 * - Automatic retry on transient failures
 * - Circuit breaker pattern for fault isolation
 * - Rate limiting for API consumption
 * - Time limiting for API requests
 * - Request/Response logging and tracking
 * - Multiple authentication mechanisms
 */
@Slf4j
@Service
public class ApiIntegrationService {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private AuthenticationService authenticationService;

    @Autowired
    private PartnerCredentialService credentialService;

    /**
     * Execute API request with full resilience support
     * 
     * Decorators applied:
     * @CircuitBreaker - Prevents cascading failures
     * @Retry - Handles transient failures
     * @RateLimiter - Controls API consumption rate
     * @TimeLimiter - Prevents hanging requests
     */
    @CircuitBreaker(name = "apiIntegration", fallbackMethod = "fallbackApiCall")
    @Retry(name = "apiIntegration")
    @RateLimiter(name = "apiIntegration")
    @TimeLimiter(name = "apiIntegration")
    public ApiResponseDto executeApiRequest(ApiRequestDto request) {
        long startTime = System.currentTimeMillis();
        
        try {
            log.info("Executing API request: {} to endpoint: {}", request.getRequestId(), request.getApiEndpoint());
            
            // Get partner credentials
            AuthCredentialsDto credentials = credentialService.getCredentials(request.getPartnerId());
            
            // Build URL with path parameters
            URI uri = buildUri(request.getApiEndpoint(), request.getPathParameters());
            
            // Build headers with authentication
            HttpHeaders headers = buildHeaders(request, credentials);
            
            // Create HTTP entity
            HttpEntity<?> entity = new HttpEntity<>(request.getRequestBody(), headers);
            
            // Execute request
            ResponseEntity<?> response = restTemplate.exchange(
                    uri,
                    HttpMethod.valueOf(request.getMethod().toUpperCase()),
                    entity,
                    Object.class
            );
            
            long executionTime = System.currentTimeMillis() - startTime;
            
            // Build and return response DTO
            return ApiResponseDto.builder()
                    .requestId(request.getRequestId())
                    .responseId(UUID.randomUUID().toString())
                    .statusCode(response.getStatusCode().value())
                    .statusMessage(getStatusMessage(response.getStatusCode().value()))
                    .responseBody(response.getBody())
                    .headers(convertHeaders(response.getHeaders()))
                    .responseTime(LocalDateTime.now())
                    .executionTimeMs(executionTime)
                    .source(request.getApiEndpoint())
                    .apiProvider(request.getPartnerId())
                    .success(response.getStatusCode().is2xxSuccessful())
                    .build();
                    
        } catch (Exception e) {
            log.error("Error executing API request: {}", request.getRequestId(), e);
            long executionTime = System.currentTimeMillis() - startTime;
            
            return ApiResponseDto.builder()
                    .requestId(request.getRequestId())
                    .responseId(UUID.randomUUID().toString())
                    .statusCode(500)
                    .statusMessage("Internal Server Error: " + e.getMessage())
                    .responseTime(LocalDateTime.now())
                    .executionTimeMs(executionTime)
                    .source(request.getApiEndpoint())
                    .apiProvider(request.getPartnerId())
                    .success(false)
                    .build();
        }
    }

    /**
     * Async execution with CompletableFuture
     */
    public CompletableFuture<ApiResponseDto> executeApiRequestAsync(ApiRequestDto request) {
        return CompletableFuture.supplyAsync(() -> executeApiRequest(request));
    }

    /**
     * Fallback method when circuit breaker is open
     */
    public ApiResponseDto fallbackApiCall(ApiRequestDto request, Exception e) {
        log.warn("Circuit breaker fallback triggered for request: {}", request.getRequestId(), e);
        
        return ApiResponseDto.builder()
                .requestId(request.getRequestId())
                .responseId(UUID.randomUUID().toString())
                .statusCode(503)
                .statusMessage("Service Unavailable - Circuit breaker is open")
                .responseTime(LocalDateTime.now())
                .source(request.getApiEndpoint())
                .apiProvider(request.getPartnerId())
                .success(false)
                .build();
    }

    /**
     * Build URI with path parameters
     */
    private URI buildUri(String endpoint, Map<String, Object> pathParameters) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(endpoint);
        
        if (pathParameters != null) {
            pathParameters.forEach((key, value) -> {
                if (value != null) {
                    builder.queryParam(key, value.toString());
                }
            });
        }
        
        return builder.build().toUri();
    }

    /**
     * Build HTTP headers with authentication
     */
    private HttpHeaders buildHeaders(ApiRequestDto request, AuthCredentialsDto credentials) {
        HttpHeaders headers = new HttpHeaders();
        
        // Add custom headers
        if (request.getHeaders() != null) {
            request.getHeaders().forEach(headers::set);
        }
        
        // Add authentication
        addAuthenticationHeader(headers, credentials);
        
        // Add standard headers
        headers.setContentType(org.springframework.http.MediaType.APPLICATION_JSON);
        headers.set("X-Request-Id", request.getRequestId());
        headers.set("X-Partner-Id", request.getPartnerId());
        headers.set("User-Agent", "PaymentRouter/1.0");
        
        return headers;
    }

    /**
     * Add authentication header based on auth type
     */
    private void addAuthenticationHeader(HttpHeaders headers, AuthCredentialsDto credentials) {
        if (credentials == null || credentials.getAuthType() == null) {
            return;
        }
        
        try {
            switch (credentials.getAuthType().toUpperCase()) {
                case "OAUTH2":
                    // Token should be obtained from OAuth2 provider
                    headers.setBearerAuth(getOAuth2Token(credentials));
                    break;
                    
                case "JWT":
                    String jwtToken = authenticationService.generateJwtToken(credentials, new HashMap<>());
                    headers.setBearerAuth(jwtToken);
                    break;
                    
                case "BASIC":
                    String basicAuth = authenticationService.generateBasicAuthHeader(
                            credentials.getUsername(), 
                            credentials.getPassword()
                    );
                    headers.set("Authorization", basicAuth);
                    break;
                    
                case "API_KEY":
                    headers.set(credentials.getApiKeyHeaderName(), credentials.getApiKey());
                    break;
                    
                case "HMAC":
                    // HMAC will be added to request signature
                    headers.set("X-Signature-Algorithm", "HMAC");
                    break;
                    
                case "RSA":
                    // RSA signature will be added to request
                    headers.set("X-Signature-Algorithm", "RSA");
                    break;
            }
        } catch (Exception e) {
            log.error("Error adding authentication header", e);
        }
    }

    /**
     * Get OAuth2 token (placeholder - would integrate with OAuth2 provider)
     */
    private String getOAuth2Token(AuthCredentialsDto credentials) {
        // This would make a call to the OAuth2 token endpoint
        // and cache the token with appropriate TTL
        return "mock-oauth2-token";
    }

    /**
     * Convert Spring ResponseEntity headers to Map
     */
    private Map<String, String> convertHeaders(org.springframework.http.HttpHeaders httpHeaders) {
        Map<String, String> headerMap = new HashMap<>();
        httpHeaders.forEach((key, values) -> {
            if (!values.isEmpty()) {
                headerMap.put(key, values.get(0));
            }
        });
        return headerMap;
    }

    /**
     * Get readable status message from HTTP status code
     * Replaces deprecated getReasonPhrase() with modern approach
     */
    private String getStatusMessage(int statusCode) {
        return switch (statusCode) {
            case 200 -> "OK";
            case 201 -> "Created";
            case 202 -> "Accepted";
            case 204 -> "No Content";
            case 301 -> "Moved Permanently";
            case 302 -> "Found";
            case 304 -> "Not Modified";
            case 400 -> "Bad Request";
            case 401 -> "Unauthorized";
            case 403 -> "Forbidden";
            case 404 -> "Not Found";
            case 405 -> "Method Not Allowed";
            case 409 -> "Conflict";
            case 429 -> "Too Many Requests";
            case 500 -> "Internal Server Error";
            case 501 -> "Not Implemented";
            case 502 -> "Bad Gateway";
            case 503 -> "Service Unavailable";
            case 504 -> "Gateway Timeout";
            default -> "HTTP Status " + statusCode;
        };
    }
}

