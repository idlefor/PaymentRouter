package com.payment.router;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Main entry point for Payment Router - Resilient API Consumption & Orchestration Platform
 * * This application provides:
 * - API Integration & Connectivity with external financial and operational platforms
 * - RESTful APIs, webhook handlers, and callback processing
 * - Secure authentication mechanisms (OAuth2, JWT, HMAC, RSA)
 * - API Gateway capabilities with rate limiting, access control, and monitoring
 * - Resilience patterns with circuit breakers and retry logic
 */
@SpringBootApplication
@EnableScheduling
@EnableJpaRepositories(basePackages = "com.payment.router.repository")
@ComponentScan(basePackages = "com.payment.router")
public class PaymentRouterApplication {

    public static void main(String[] args) {
        SpringApplication.run(PaymentRouterApplication.class, args);
    }
}