package com.payment.router.config;

import com.payment.router.model.entity.*;
import com.payment.router.service.config.ResilienceConfigurationService;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterConfig;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import io.github.resilience4j.retry.RetryRegistry;
import io.github.resilience4j.timelimiter.TimeLimiter;
import io.github.resilience4j.timelimiter.TimeLimiterConfig;
import io.github.resilience4j.timelimiter.TimeLimiterRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * Configuration for Resilience4j patterns
 * * Configures:
 * - Circuit Breaker: Prevents cascading failures
 * - Retry: Handles transient failures
 * - Rate Limiter: Controls API consumption
 * - Time Limiter: Prevents hanging requests
 * * Configurations are loaded from H2 database for dynamic management
 */
@Slf4j
@Configuration
public class Resilience4jConfig {

    private final ResilienceConfigurationService resilienceConfigService;

    public Resilience4jConfig(ResilienceConfigurationService resilienceConfigService) {
        this.resilienceConfigService = resilienceConfigService;
    }

    /**
     * Circuit Breaker Configuration
     * Loads from database and creates registry
     */
    @Bean
    public CircuitBreakerRegistry circuitBreakerRegistry() {
        try {
            CircuitBreakerConfigEntity dbConfig = resilienceConfigService.getCircuitBreakerConfig("apiIntegration");

            CircuitBreakerConfig config = CircuitBreakerConfig.custom()
                    .failureRateThreshold(dbConfig.getFailureRateThreshold())
                    .slowCallRateThreshold(dbConfig.getSlowCallRateThreshold())
                    .slowCallDurationThreshold(Duration.ofMillis(dbConfig.getSlowCallDurationThreshold()))
                    .permittedNumberOfCallsInHalfOpenState(dbConfig.getPermittedNumberOfCallsInHalfOpenState())
                    .automaticTransitionFromOpenToHalfOpenEnabled(dbConfig.getAutomaticTransitionFromOpenToHalfOpenEnabled())
                    .waitDurationInOpenState(Duration.ofMillis(dbConfig.getWaitDurationInOpenState()))
                    .recordExceptions(Exception.class)
                    .ignoreExceptions(IllegalArgumentException.class)
                    .build();

            log.info("CircuitBreaker config loaded from database: {}", dbConfig.getName());

            CircuitBreakerRegistry registry = CircuitBreakerRegistry.of(config);
            registry.getEventPublisher()
                    .onEntryAdded(event -> log.info("Circuit Breaker added: {}", event.getAddedEntry().getName()))
                    .onEntryRemoved(event -> log.info("Circuit Breaker removed: {}", event.getRemovedEntry().getName()));

            return registry;
        } catch (Exception e) {
            log.warn("Failed to load CircuitBreaker config from database, using defaults", e);
            return createDefaultCircuitBreakerRegistry();
        }
    }

    /**
     * Retry Configuration
     * Loads from database and creates registry
     */
    @Bean
    public RetryRegistry retryRegistry() {
        try {
            RetryConfigEntity dbConfig = resilienceConfigService.getRetryConfig("apiIntegration");

            // FIX: Removed .waitDuration() as it conflicts with .intervalFunction()
            RetryConfig config = RetryConfig.custom()
                    .maxAttempts(dbConfig.getMaxAttempts())
                    .intervalFunction(io.github.resilience4j.core.IntervalFunction.ofExponentialBackoff(
                            dbConfig.getWaitDuration(),
                            dbConfig.getIntervalMultiplier()))
                    .retryOnException(e -> !(e instanceof IllegalArgumentException))
                    .build();

            log.info("Retry config loaded from database: {}", dbConfig.getName());

            RetryRegistry registry = RetryRegistry.of(config);
            registry.getEventPublisher()
                    .onEntryAdded(event -> log.info("Retry policy added: {}", event.getAddedEntry().getName()));

            return registry;
        } catch (Exception e) {
            log.warn("Failed to load Retry config from database, using defaults", e);
            return createDefaultRetryRegistry();
        }
    }

    /**
     * Rate Limiter Configuration
     * Loads from database and creates registry
     */
    @Bean
    public RateLimiterRegistry rateLimiterRegistry() {
        try {
            RateLimiterConfigEntity dbConfig = resilienceConfigService.getRateLimiterConfig("apiIntegration");

            RateLimiterConfig config = RateLimiterConfig.custom()
                    .limitRefreshPeriod(Duration.ofMillis(dbConfig.getLimitRefreshPeriod()))
                    .limitForPeriod(dbConfig.getLimitForPeriod())
                    .timeoutDuration(Duration.ofMillis(dbConfig.getTimeoutDuration()))
                    .build();

            log.info("RateLimiter config loaded from database: {}", dbConfig.getName());

            RateLimiterRegistry registry = RateLimiterRegistry.of(config);
            registry.getEventPublisher()
                    .onEntryAdded(event -> log.info("Rate Limiter added: {}", event.getAddedEntry().getName()));

            return registry;
        } catch (Exception e) {
            log.warn("Failed to load RateLimiter config from database, using defaults", e);
            return createDefaultRateLimiterRegistry();
        }
    }

    /**
     * Time Limiter Configuration
     * Loads from database and creates registry
     */
    @Bean
    public TimeLimiterRegistry timeLimiterRegistry() {
        try {
            TimeLimiterConfigEntity dbConfig = resilienceConfigService.getTimeLimiterConfig("apiIntegration");

            TimeLimiterConfig config = TimeLimiterConfig.custom()
                    .cancelRunningFuture(dbConfig.getCancelRunningFuture())
                    .timeoutDuration(Duration.ofMillis(dbConfig.getTimeoutDuration()))
                    .build();

            log.info("TimeLimiter config loaded from database: {}", dbConfig.getName());

            TimeLimiterRegistry registry = TimeLimiterRegistry.of(config);
            registry.getEventPublisher()
                    .onEntryAdded(event -> log.info("Time Limiter added: {}", event.getAddedEntry().getName()));

            return registry;
        } catch (Exception e) {
            log.warn("Failed to load TimeLimiter config from database, using defaults", e);
            return createDefaultTimeLimiterRegistry();
        }
    }

    // Default configuration methods for fallback

    private CircuitBreakerRegistry createDefaultCircuitBreakerRegistry() {
        CircuitBreakerConfig config = CircuitBreakerConfig.custom()
                .failureRateThreshold(50.0f)
                .slowCallRateThreshold(50.0f)
                .slowCallDurationThreshold(Duration.ofSeconds(5))
                .permittedNumberOfCallsInHalfOpenState(5)
                .automaticTransitionFromOpenToHalfOpenEnabled(true)
                .waitDurationInOpenState(Duration.ofSeconds(30))
                .recordExceptions(Exception.class)
                .ignoreExceptions(IllegalArgumentException.class)
                .build();

        CircuitBreakerRegistry registry = CircuitBreakerRegistry.of(config);
        registry.getEventPublisher()
                .onEntryAdded(event -> log.info("Circuit Breaker added: {}", event.getAddedEntry().getName()))
                .onEntryRemoved(event -> log.info("Circuit Breaker removed: {}", event.getRemovedEntry().getName()));

        return registry;
    }

    private RetryRegistry createDefaultRetryRegistry() {
        // FIX: Removed .waitDuration() as it conflicts with .intervalFunction()
        RetryConfig config = RetryConfig.custom()
                .maxAttempts(3)
                .intervalFunction(io.github.resilience4j.core.IntervalFunction.ofExponentialBackoff(500, 2))
                .retryOnException(e -> !(e instanceof IllegalArgumentException))
                .build();

        RetryRegistry registry = RetryRegistry.of(config);
        registry.getEventPublisher()
                .onEntryAdded(event -> log.info("Retry policy added: {}", event.getAddedEntry().getName()));

        return registry;
    }

    private RateLimiterRegistry createDefaultRateLimiterRegistry() {
        RateLimiterConfig config = RateLimiterConfig.custom()
                .limitRefreshPeriod(Duration.ofSeconds(1))
                .limitForPeriod(100)
                .timeoutDuration(Duration.ofSeconds(5))
                .build();

        RateLimiterRegistry registry = RateLimiterRegistry.of(config);
        registry.getEventPublisher()
                .onEntryAdded(event -> log.info("Rate Limiter added: {}", event.getAddedEntry().getName()));

        return registry;
    }

    private TimeLimiterRegistry createDefaultTimeLimiterRegistry() {
        TimeLimiterConfig config = TimeLimiterConfig.custom()
                .cancelRunningFuture(true)
                .timeoutDuration(Duration.ofSeconds(10))
                .build();

        TimeLimiterRegistry registry = TimeLimiterRegistry.of(config);
        registry.getEventPublisher()
                .onEntryAdded(event -> log.info("Time Limiter added: {}", event.getAddedEntry().getName()));

        return registry;
    }

    /**
     * Create named CircuitBreaker instance for API integration
     */
    @Bean
    public CircuitBreaker apiIntegrationCircuitBreaker(CircuitBreakerRegistry registry) {
        return registry.circuitBreaker("apiIntegration");
    }

    /**
     * Create named Retry instance for API integration
     */
    @Bean
    public Retry apiIntegrationRetry(RetryRegistry registry) {
        return registry.retry("apiIntegration");
    }

    /**
     * Create named RateLimiter instance for API integration
     */
    @Bean
    public RateLimiter apiIntegrationRateLimiter(RateLimiterRegistry registry) {
        return registry.rateLimiter("apiIntegration");
    }

    /**
     * Create named TimeLimiter instance for API integration
     */
    @Bean
    public TimeLimiter apiIntegrationTimeLimiter(TimeLimiterRegistry registry) {
        return registry.timeLimiter("apiIntegration");
    }
}