package com.payment.router.service.integration;

import com.payment.router.model.dto.AuthCredentialsDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * Service for managing partner credentials and configurations
 * In a real scenario, this would connect to a secure credential store (Vault, AWS Secrets Manager, etc.)
 */
@Slf4j
@Service
public class PartnerCredentialService {

    private final Map<String, AuthCredentialsDto> credentialCache = new HashMap<>();

    /**
     * Get credentials for a specific partner
     */
    public AuthCredentialsDto getCredentials(String partnerId) {
        return credentialCache.computeIfAbsent(partnerId, key -> {
            log.warn("Credentials not found in cache for partner: {}", key);
            // In production, this would fetch from secure storage
            return buildDefaultCredentials(key);
        });
    }

    /**
     * Store credentials for a partner
     */
    public void storeCredentials(String partnerId, AuthCredentialsDto credentials) {
        log.info("Storing credentials for partner: {}", partnerId);
        credentialCache.put(partnerId, credentials);
    }

    /**
     * Update credentials
     */
    public void updateCredentials(String partnerId, AuthCredentialsDto credentials) {
        log.info("Updating credentials for partner: {}", partnerId);
        credentialCache.put(partnerId, credentials);
    }

    /**
     * Delete credentials
     */
    public void deleteCredentials(String partnerId) {
        log.info("Deleting credentials for partner: {}", partnerId);
        credentialCache.remove(partnerId);
    }

    /**
     * Build default credentials (placeholder)
     */
    private AuthCredentialsDto buildDefaultCredentials(String partnerId) {
        return AuthCredentialsDto.builder()
                .partnerId(partnerId)
                .authType("API_KEY")
                .apiKey("default-api-key")
                .apiKeyHeaderName("X-API-Key")
                .active(true)
                .build();
    }
}

