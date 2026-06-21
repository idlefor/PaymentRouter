package com.payment.router.service.webhook;

import com.payment.router.model.dto.WebhookEventDto;
import com.payment.router.model.dto.AuthCredentialsDto;
import com.payment.router.service.integration.PartnerCredentialService;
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
 * Unit tests for Webhook Handler Service
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class WebhookHandlerServiceTest {

    @Autowired
    private WebhookHandlerService webhookHandlerService;

    @Autowired
    private PartnerCredentialService credentialService;

    @BeforeEach
    public void setUp() {
        // Setup test credentials with HMAC
        AuthCredentialsDto credentials = AuthCredentialsDto.builder()
                .partnerId("webhook-provider")
                .authType("HMAC")
                .hmacSecret("test-secret-key")
                .hmacAlgorithm("HMACSHA256")
                .active(true)
                .build();
        credentialService.storeCredentials("webhook-provider", credentials);
    }

    @Test
    public void testReceiveWebhookEvent() {
        Map<String, Object> payload = new HashMap<>();
        payload.put("eventType", "payment.success");
        payload.put("transactionId", "txn-12345");
        payload.put("amount", 100.00);

        Map<String, String> headers = new HashMap<>();
        headers.put("X-Signature", "test-signature");
        headers.put("X-Signature-Method", "HMAC");
        headers.put("X-Signature-Algorithm", "HMACSHA256");

        WebhookEventDto event = webhookHandlerService.receiveWebhookEvent(
                "webhook-provider",
                payload,
                headers
        );

        assertNotNull(event);
        assertNotNull(event.getEventId());
        assertEquals("webhook-provider", event.getSource());
    }

    @Test
    public void testGenerateCallbackPayload() {
        WebhookEventDto event = WebhookEventDto.builder()
                .eventId("evt-001")
                .source("webhook-provider")
                .build();

        Map<String, Object> callback = webhookHandlerService.generateCallbackPayload(event);
        
        assertNotNull(callback);
        assertEquals("evt-001", callback.get("eventId"));
        assertEquals("processed", callback.get("status"));
    }
}

