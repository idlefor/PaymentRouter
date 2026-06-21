package com.payment.router.service.webhook;

import com.payment.router.model.dto.WebhookEventDto;
import com.payment.router.security.auth.AuthenticationService;
import com.payment.router.service.integration.PartnerCredentialService;
import com.payment.router.model.dto.AuthCredentialsDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * Service for handling webhook events from external partners
 * 
 * Responsibilities:
 * - Receive and parse webhook events
 * - Verify webhook signatures (HMAC, RSA)
 * - Route events to appropriate handlers
 * - Track webhook delivery and retries
 * - Support callback processing
 */
@Slf4j
@Service
public class WebhookHandlerService {

    @Autowired
    private AuthenticationService authenticationService;

    @Autowired
    private PartnerCredentialService credentialService;

    /**
     * Receive and process webhook event
     */
    public WebhookEventDto receiveWebhookEvent(String source, Map<String, Object> payload, 
                                                Map<String, String> headers) {
        try {
            String eventId = UUID.randomUUID().toString();
            
            WebhookEventDto event = WebhookEventDto.builder()
                    .eventId(eventId)
                    .source(source)
                    .payload(payload)
                    .headers(headers)
                    .receivedAt(LocalDateTime.now())
                    .signature(headers.get("X-Signature"))
                    .build();
            
            // Verify webhook signature
            boolean isVerified = verifyWebhookSignature(event);
            event.setVerified(isVerified);
            
            if (isVerified) {
                log.info("Webhook event received and verified: {}", eventId);
                // Route to appropriate handler
                routeWebhookEvent(event);
            } else {
                log.warn("Webhook signature verification failed for event: {}", eventId);
            }
            
            return event;
            
        } catch (Exception e) {
            log.error("Error receiving webhook event from source: {}", source, e);
            throw new RuntimeException("Webhook processing failed", e);
        }
    }

    /**
     * Verify webhook signature
     */
    public boolean verifyWebhookSignature(WebhookEventDto event) {
        try {
            AuthCredentialsDto credentials = credentialService.getCredentials(event.getSource());
            
            if (credentials == null || event.getSignature() == null) {
                log.warn("Credentials or signature missing for webhook verification");
                return false;
            }
            
            String signatureMethod = event.getHeaders().getOrDefault("X-Signature-Method", "HMAC");
            event.setVerificationMethod(signatureMethod);
            
            // Create payload string for signature verification
            String payloadString = event.getPayload().toString();
            
            switch (signatureMethod.toUpperCase()) {
                case "HMAC":
                    String hmacAlgorithm = event.getHeaders().getOrDefault("X-Signature-Algorithm", "HMACSHA256");
                    return authenticationService.verifyHmacSignature(
                            payloadString,
                            event.getSignature(),
                            credentials.getHmacSecret(),
                            hmacAlgorithm
                    );
                    
                case "RSA":
                    return authenticationService.verifyRsaSignature(
                            payloadString,
                            event.getSignature(),
                            credentials.getPublicKey()
                    );
                    
                default:
                    log.warn("Unknown signature method: {}", signatureMethod);
                    return false;
            }
            
        } catch (Exception e) {
            log.error("Error verifying webhook signature", e);
            return false;
        }
    }

    /**
     * Route webhook event to appropriate handler based on event type
     */
    private void routeWebhookEvent(WebhookEventDto event) {
        log.info("Routing webhook event: {} of type: {}", event.getEventId(), event.getEventType());
        
        switch (event.getEventType()) {
            case "payment.success":
                handlePaymentSuccess(event);
                break;
            case "payment.failed":
                handlePaymentFailure(event);
                break;
            case "payment.pending":
                handlePaymentPending(event);
                break;
            case "reconciliation":
                handleReconciliation(event);
                break;
            default:
                log.warn("Unknown webhook event type: {}", event.getEventType());
        }
    }

    private void handlePaymentSuccess(WebhookEventDto event) {
        log.info("Handling payment success webhook: {}", event.getEventId());
        // Implement payment success business logic
    }

    private void handlePaymentFailure(WebhookEventDto event) {
        log.info("Handling payment failure webhook: {}", event.getEventId());
        // Implement payment failure business logic
    }

    private void handlePaymentPending(WebhookEventDto event) {
        log.info("Handling payment pending webhook: {}", event.getEventId());
        // Implement payment pending business logic
    }

    private void handleReconciliation(WebhookEventDto event) {
        log.info("Handling reconciliation webhook: {}", event.getEventId());
        // Implement reconciliation business logic
    }

    /**
     * Generate callback payload for external partners
     */
    public Map<String, Object> generateCallbackPayload(WebhookEventDto event) {
        return Map.of(
                "eventId", event.getEventId(),
                "timestamp", LocalDateTime.now(),
                "status", "processed",
                "source", event.getSource()
        );
    }
}

