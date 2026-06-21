package com.payment.router.service.config;

import com.payment.router.model.entity.*;
import com.payment.router.repository.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;

/**
 * Service for managing Resilience4j configurations from database
 */
@Slf4j
@Service
public class ResilienceConfigurationService {
    
    private final CircuitBreakerConfigRepository circuitBreakerConfigRepository;
    private final RetryConfigRepository retryConfigRepository;
    private final RateLimiterConfigRepository rateLimiterConfigRepository;
    private final TimeLimiterConfigRepository timeLimiterConfigRepository;
    
    public ResilienceConfigurationService(
            CircuitBreakerConfigRepository circuitBreakerConfigRepository,
            RetryConfigRepository retryConfigRepository,
            RateLimiterConfigRepository rateLimiterConfigRepository,
            TimeLimiterConfigRepository timeLimiterConfigRepository) {
        this.circuitBreakerConfigRepository = circuitBreakerConfigRepository;
        this.retryConfigRepository = retryConfigRepository;
        this.rateLimiterConfigRepository = rateLimiterConfigRepository;
        this.timeLimiterConfigRepository = timeLimiterConfigRepository;
    }
    
    /**
     * Get Circuit Breaker configuration by name
     */
    public CircuitBreakerConfigEntity getCircuitBreakerConfig(String name) {
        return circuitBreakerConfigRepository.findByName(name)
                .orElseThrow(() -> new IllegalArgumentException("CircuitBreaker config not found: " + name));
    }
    
    /**
     * Get Retry configuration by name
     */
    public RetryConfigEntity getRetryConfig(String name) {
        return retryConfigRepository.findByName(name)
                .orElseThrow(() -> new IllegalArgumentException("Retry config not found: " + name));
    }
    
    /**
     * Get Rate Limiter configuration by name
     */
    public RateLimiterConfigEntity getRateLimiterConfig(String name) {
        return rateLimiterConfigRepository.findByName(name)
                .orElseThrow(() -> new IllegalArgumentException("RateLimiter config not found: " + name));
    }
    
    /**
     * Get Time Limiter configuration by name
     */
    public TimeLimiterConfigEntity getTimeLimiterConfig(String name) {
        return timeLimiterConfigRepository.findByName(name)
                .orElseThrow(() -> new IllegalArgumentException("TimeLimiter config not found: " + name));
    }
    
    /**
     * Convert database entity to Duration (from milliseconds)
     */
    public static Duration toDuration(Long milliseconds) {
        return Duration.ofMillis(milliseconds);
    }
}

