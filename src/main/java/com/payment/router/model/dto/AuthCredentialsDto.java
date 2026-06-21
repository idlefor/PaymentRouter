package com.payment.router.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * DTO for authentication credentials configuration
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthCredentialsDto {
    private String authType; // OAUTH2, JWT, HMAC, RSA, BASIC, API_KEY
    private String partnerId;
    
    // OAuth2
    private String clientId;
    private String clientSecret;
    private String tokenUrl;
    private String grantType;
    private String scope;
    
    // JWT
    private String jwtSecret;
    private String jwtAlgorithm;
    private long jwtExpirationMs;
    private String issuer;
    private String subject;
    
    // HMAC
    private String hmacSecret;
    private String hmacAlgorithm; // HmacSHA256, HmacSHA512
    
    // RSA
    private String publicKey;
    private String privateKey;
    private String rsaAlgorithm;
    
    // Basic Auth
    private String username;
    private String password;
    
    // API Key
    private String apiKey;
    private String apiKeyHeaderName;
    
    // Additional
    private Map<String, String> additionalProperties;
    private boolean active;
}
