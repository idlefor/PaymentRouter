package com.payment.router.controller;

import com.payment.router.model.dto.WebhookEventDto;
import com.payment.router.service.webhook.WebhookHandlerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST Controller for Webhook Management
 * 
 * Endpoints for:
 * - Receiving webhook events from external partners
 * - Webhook signature verification
 * - Webhook acknowledgment
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/webhooks")
public class WebhookController {

    @Autowired
    private WebhookHandlerService webhookHandlerService;

    /**
     * Receive webhook from external partner (generic endpoint)
     */
    @PostMapping("/receive")
    public ResponseEntity<Map<String, String>> receiveWebhook(
            @RequestHeader("X-Partner-Id") String partnerId,
            @RequestHeader Map<String, String> headers,
            @RequestBody Map<String, Object> payload) {
        
        log.info("Webhook received from partner: {}", partnerId);
        
        try {
            WebhookEventDto event = webhookHandlerService.receiveWebhookEvent(
                    partnerId, 
                    payload, 
                    headers
            );
            
            return ResponseEntity.ok(Map.of(
                    "eventId", event.getEventId(),
                    "status", event.isVerified() ? "verified" : "verification_failed"
            ));
            
        } catch (Exception e) {
            log.error("Error processing webhook from partner: {}", partnerId, e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Receive webhook from specific payment provider
     */
    @PostMapping("/payment-provider")
    public ResponseEntity<Map<String, String>> receivePaymentProviderWebhook(
            @RequestHeader Map<String, String> headers,
            @RequestBody Map<String, Object> payload) {
        
        String provider = headers.getOrDefault("X-Provider", "unknown");
        log.info("Payment provider webhook received from: {}", provider);
        
        return receiveWebhook(provider, headers, payload);
    }

    /**
     * Receive webhook from compliance/KYC provider
     */
    @PostMapping("/compliance")
    public ResponseEntity<Map<String, String>> receiveComplianceWebhook(
            @RequestHeader("X-Partner-Id") String partnerId,
            @RequestHeader Map<String, String> headers,
            @RequestBody Map<String, Object> payload) {
        
        log.info("Compliance webhook received from partner: {}", partnerId);
        return receiveWebhook(partnerId, headers, payload);
    }

    /**
     * Receive webhook from operations/settlement provider
     */
    @PostMapping("/operations")
    public ResponseEntity<Map<String, String>> receiveOperationsWebhook(
            @RequestHeader("X-Partner-Id") String partnerId,
            @RequestHeader Map<String, String> headers,
            @RequestBody Map<String, Object> payload) {
        
        log.info("Operations webhook received from partner: {}", partnerId);
        return receiveWebhook(partnerId, headers, payload);
    }

    /**
     * Health check for webhook service
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("{\"status\": \"UP\", \"component\": \"Webhook Handler\"}");
    }
}

