package com.payment.router.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * DTO representing a webhook event from external partners
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WebhookEventDto {
    private String eventId;
    private String eventType;
    private String source; // Partner/Provider that sent the event
    private Map<String, Object> payload;
    private Map<String, String> headers;
    private String signature; // For signature verification
    private LocalDateTime receivedAt;
    private String correlationId;
    private boolean verified;
    private String verificationMethod; // HMAC, RSA, etc.
}
