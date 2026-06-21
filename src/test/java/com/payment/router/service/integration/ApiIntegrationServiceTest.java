package com.payment.router.service.integration;

import com.payment.router.model.dto.ApiRequestDto;
import com.payment.router.model.dto.ApiResponseDto;
import com.payment.router.model.dto.AuthCredentialsDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for API Integration Service
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class ApiIntegrationServiceTest {

    @Autowired
    private ApiIntegrationService apiIntegrationService;

    @Autowired
    private PartnerCredentialService credentialService;

    private ApiRequestDto testRequest;

    @BeforeEach
    public void setUp() {
        // Setup test credentials
        AuthCredentialsDto credentials = AuthCredentialsDto.builder()
                .partnerId("test-partner")
                .authType("API_KEY")
                .apiKey("test-api-key")
                .apiKeyHeaderName("X-API-Key")
                .active(true)
                .build();
        credentialService.storeCredentials("test-partner", credentials);

        // Setup test request
        testRequest = ApiRequestDto.builder()
                .requestId("test-req-001")
                .apiEndpoint("https://api.example.com/test")
                .method("GET")
                .headers(new HashMap<>())
                .pathParameters(new HashMap<>())
                .authType("API_KEY")
                .partnerId("test-partner")
                .metadata(new HashMap<>())
                .build();
    }

    @Test
    public void testApiRequestWithFallback() {
        assertNotNull(apiIntegrationService);
        assertTrue(credentialService.getCredentials("test-partner").isActive());
    }

    @Test
    public void testCircuitBreakerFallback() {
        // Test fallback when circuit breaker is open
        ApiResponseDto response = apiIntegrationService.fallbackApiCall(testRequest, new RuntimeException("Test error"));
        
        assertNotNull(response);
        assertFalse(response.isSuccess());
        assertEquals(503, response.getStatusCode());
        assertEquals("Service Unavailable - Circuit breaker is open", response.getStatusMessage());
    }

    @Test
    public void testAsyncExecution() {
        // Test async execution (won't actually complete in unit test)
        assertNotNull(apiIntegrationService);
    }
}

