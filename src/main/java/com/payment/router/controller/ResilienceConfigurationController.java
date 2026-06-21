package com.payment.router.controller;

import com.payment.router.model.entity.*;
import com.payment.router.repository.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * REST Controller for managing Resilience4j configurations
 * Provides CRUD operations for Circuit Breaker, Retry, Rate Limiter, and Time Limiter configurations
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/resilience")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ResilienceConfigurationController {

    private final CircuitBreakerConfigRepository circuitBreakerConfigRepository;
    private final RetryConfigRepository retryConfigRepository;
    private final RateLimiterConfigRepository rateLimiterConfigRepository;
    private final TimeLimiterConfigRepository timeLimiterConfigRepository;

    public ResilienceConfigurationController(
            CircuitBreakerConfigRepository circuitBreakerConfigRepository,
            RetryConfigRepository retryConfigRepository,
            RateLimiterConfigRepository rateLimiterConfigRepository,
            TimeLimiterConfigRepository timeLimiterConfigRepository) {
        this.circuitBreakerConfigRepository = circuitBreakerConfigRepository;
        this.retryConfigRepository = retryConfigRepository;
        this.rateLimiterConfigRepository = rateLimiterConfigRepository;
        this.timeLimiterConfigRepository = timeLimiterConfigRepository;
    }

    // ==================== Circuit Breaker Configuration Endpoints ====================

    @GetMapping("/circuit-breaker")
    public ResponseEntity<List<CircuitBreakerConfigEntity>> getAllCircuitBreakerConfigs() {
        List<CircuitBreakerConfigEntity> configs = circuitBreakerConfigRepository.findAll();
        return ResponseEntity.ok(configs);
    }

    @GetMapping("/circuit-breaker/{id}")
    public ResponseEntity<CircuitBreakerConfigEntity> getCircuitBreakerConfigById(@PathVariable Long id) {
        return circuitBreakerConfigRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/circuit-breaker/name/{name}")
    public ResponseEntity<CircuitBreakerConfigEntity> getCircuitBreakerConfigByName(@PathVariable String name) {
        return circuitBreakerConfigRepository.findByName(name)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/circuit-breaker")
    public ResponseEntity<CircuitBreakerConfigEntity> createCircuitBreakerConfig(
            @RequestBody CircuitBreakerConfigEntity config) {
        log.info("Creating new CircuitBreaker config: {}", config.getName());
        CircuitBreakerConfigEntity saved = circuitBreakerConfigRepository.save(config);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/circuit-breaker/{id}")
    public ResponseEntity<CircuitBreakerConfigEntity> updateCircuitBreakerConfig(
            @PathVariable Long id,
            @RequestBody CircuitBreakerConfigEntity config) {
        return circuitBreakerConfigRepository.findById(id)
                .map(existing -> {
                    config.setId(existing.getId());
                    log.info("Updating CircuitBreaker config: {}", config.getName());
                    return ResponseEntity.ok(circuitBreakerConfigRepository.save(config));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/circuit-breaker/{id}")
    public ResponseEntity<Void> deleteCircuitBreakerConfig(@PathVariable Long id) {
        if (circuitBreakerConfigRepository.existsById(id)) {
            log.info("Deleting CircuitBreaker config with id: {}", id);
            circuitBreakerConfigRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    // ==================== Retry Configuration Endpoints ====================

    @GetMapping("/retry")
    public ResponseEntity<List<RetryConfigEntity>> getAllRetryConfigs() {
        List<RetryConfigEntity> configs = retryConfigRepository.findAll();
        return ResponseEntity.ok(configs);
    }

    @GetMapping("/retry/{id}")
    public ResponseEntity<RetryConfigEntity> getRetryConfigById(@PathVariable Long id) {
        return retryConfigRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/retry/name/{name}")
    public ResponseEntity<RetryConfigEntity> getRetryConfigByName(@PathVariable String name) {
        return retryConfigRepository.findByName(name)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/retry")
    public ResponseEntity<RetryConfigEntity> createRetryConfig(@RequestBody RetryConfigEntity config) {
        log.info("Creating new Retry config: {}", config.getName());
        RetryConfigEntity saved = retryConfigRepository.save(config);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/retry/{id}")
    public ResponseEntity<RetryConfigEntity> updateRetryConfig(
            @PathVariable Long id,
            @RequestBody RetryConfigEntity config) {
        return retryConfigRepository.findById(id)
                .map(existing -> {
                    config.setId(existing.getId());
                    log.info("Updating Retry config: {}", config.getName());
                    return ResponseEntity.ok(retryConfigRepository.save(config));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/retry/{id}")
    public ResponseEntity<Void> deleteRetryConfig(@PathVariable Long id) {
        if (retryConfigRepository.existsById(id)) {
            log.info("Deleting Retry config with id: {}", id);
            retryConfigRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    // ==================== Rate Limiter Configuration Endpoints ====================

    @GetMapping("/rate-limiter")
    public ResponseEntity<List<RateLimiterConfigEntity>> getAllRateLimiterConfigs() {
        List<RateLimiterConfigEntity> configs = rateLimiterConfigRepository.findAll();
        return ResponseEntity.ok(configs);
    }

    @GetMapping("/rate-limiter/{id}")
    public ResponseEntity<RateLimiterConfigEntity> getRateLimiterConfigById(@PathVariable Long id) {
        return rateLimiterConfigRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/rate-limiter/name/{name}")
    public ResponseEntity<RateLimiterConfigEntity> getRateLimiterConfigByName(@PathVariable String name) {
        return rateLimiterConfigRepository.findByName(name)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/rate-limiter")
    public ResponseEntity<RateLimiterConfigEntity> createRateLimiterConfig(
            @RequestBody RateLimiterConfigEntity config) {
        log.info("Creating new RateLimiter config: {}", config.getName());
        RateLimiterConfigEntity saved = rateLimiterConfigRepository.save(config);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/rate-limiter/{id}")
    public ResponseEntity<RateLimiterConfigEntity> updateRateLimiterConfig(
            @PathVariable Long id,
            @RequestBody RateLimiterConfigEntity config) {
        return rateLimiterConfigRepository.findById(id)
                .map(existing -> {
                    config.setId(existing.getId());
                    log.info("Updating RateLimiter config: {}", config.getName());
                    return ResponseEntity.ok(rateLimiterConfigRepository.save(config));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/rate-limiter/{id}")
    public ResponseEntity<Void> deleteRateLimiterConfig(@PathVariable Long id) {
        if (rateLimiterConfigRepository.existsById(id)) {
            log.info("Deleting RateLimiter config with id: {}", id);
            rateLimiterConfigRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    // ==================== Time Limiter Configuration Endpoints ====================

    @GetMapping("/time-limiter")
    public ResponseEntity<List<TimeLimiterConfigEntity>> getAllTimeLimiterConfigs() {
        List<TimeLimiterConfigEntity> configs = timeLimiterConfigRepository.findAll();
        return ResponseEntity.ok(configs);
    }

    @GetMapping("/time-limiter/{id}")
    public ResponseEntity<TimeLimiterConfigEntity> getTimeLimiterConfigById(@PathVariable Long id) {
        return timeLimiterConfigRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/time-limiter/name/{name}")
    public ResponseEntity<TimeLimiterConfigEntity> getTimeLimiterConfigByName(@PathVariable String name) {
        return timeLimiterConfigRepository.findByName(name)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/time-limiter")
    public ResponseEntity<TimeLimiterConfigEntity> createTimeLimiterConfig(
            @RequestBody TimeLimiterConfigEntity config) {
        log.info("Creating new TimeLimiter config: {}", config.getName());
        TimeLimiterConfigEntity saved = timeLimiterConfigRepository.save(config);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/time-limiter/{id}")
    public ResponseEntity<TimeLimiterConfigEntity> updateTimeLimiterConfig(
            @PathVariable Long id,
            @RequestBody TimeLimiterConfigEntity config) {
        return timeLimiterConfigRepository.findById(id)
                .map(existing -> {
                    config.setId(existing.getId());
                    log.info("Updating TimeLimiter config: {}", config.getName());
                    return ResponseEntity.ok(timeLimiterConfigRepository.save(config));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/time-limiter/{id}")
    public ResponseEntity<Void> deleteTimeLimiterConfig(@PathVariable Long id) {
        if (timeLimiterConfigRepository.existsById(id)) {
            log.info("Deleting TimeLimiter config with id: {}", id);
            timeLimiterConfigRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    // ==================== Health/Status Endpoint ====================

    @GetMapping("/status")
    public ResponseEntity<String> getResilienceConfigStatus() {
        long cbCount = circuitBreakerConfigRepository.count();
        long retryCount = retryConfigRepository.count();
        long rlCount = rateLimiterConfigRepository.count();
        long tlCount = timeLimiterConfigRepository.count();

        String status = String.format(
                "Resilience Configuration Status: CircuitBreakers=%d, Retries=%d, RateLimiters=%d, TimeLimiters=%d",
                cbCount, retryCount, rlCount, tlCount);

        return ResponseEntity.ok(status);
    }
}

