package com.payment.router.service.monitoring;

import io.micrometer.core.instrument.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Service for monitoring and metrics collection
 * 
 * Provides:
 * - API request/response metrics
 * - Circuit breaker status metrics
 * - Rate limiter metrics
 * - Webhook processing metrics
 * - Custom application metrics
 */
@Slf4j
@Service
public class MonitoringService {

    private final MeterRegistry meterRegistry;

    // Counters
    private final AtomicInteger activeRequests;
    private Counter apiRequestCounter;
    private Counter apiSuccessCounter;
    private Counter apiFailureCounter;
    private Counter webhookReceivedCounter;
    private Counter webhookVerifiedCounter;
    private Counter webhookFailedCounter;

    // Timers
    private Timer apiRequestTimer;
    private Timer webhookProcessingTimer;

    // Gauges
    private AtomicInteger circuitBreakerOpenCount;
    private AtomicInteger rateLimiterActiveCount;

    public MonitoringService(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
        this.activeRequests = new AtomicInteger(0);
        this.circuitBreakerOpenCount = new AtomicInteger(0);
        this.rateLimiterActiveCount = new AtomicInteger(0);
        
        initializeMetrics();
    }

    /**
     * Initialize all metrics
     */
    private void initializeMetrics() {
        // Counters
        apiRequestCounter = Counter.builder("api.requests.total")
                .description("Total number of API requests")
                .register(meterRegistry);

        apiSuccessCounter = Counter.builder("api.requests.success")
                .description("Number of successful API requests")
                .register(meterRegistry);

        apiFailureCounter = Counter.builder("api.requests.failure")
                .description("Number of failed API requests")
                .register(meterRegistry);

        webhookReceivedCounter = Counter.builder("webhooks.received")
                .description("Total number of webhooks received")
                .register(meterRegistry);

        webhookVerifiedCounter = Counter.builder("webhooks.verified")
                .description("Number of verified webhooks")
                .register(meterRegistry);

        webhookFailedCounter = Counter.builder("webhooks.failed")
                .description("Number of failed webhook verifications")
                .register(meterRegistry);

        // Timers
        apiRequestTimer = Timer.builder("api.request.duration")
                .description("API request execution time")
                .publishPercentiles(0.5, 0.95, 0.99)
                .register(meterRegistry);

        webhookProcessingTimer = Timer.builder("webhook.processing.duration")
                .description("Webhook processing time")
                .publishPercentiles(0.5, 0.95, 0.99)
                .register(meterRegistry);

        // Gauges
        Gauge.builder("active.requests", activeRequests::get)
                .description("Number of active API requests")
                .register(meterRegistry);

        Gauge.builder("circuit.breaker.open", circuitBreakerOpenCount::get)
                .description("Number of open circuit breakers")
                .register(meterRegistry);

        Gauge.builder("rate.limiter.active", rateLimiterActiveCount::get)
                .description("Number of active rate limiters")
                .register(meterRegistry);
    }

    /**
     * Record API request start
     */
    public void recordApiRequestStart() {
        activeRequests.incrementAndGet();
        apiRequestCounter.increment();
    }

    /**
     * Record API request completion
     */
    public void recordApiRequestEnd(long durationMs, boolean success) {
        activeRequests.decrementAndGet();
        apiRequestTimer.record(durationMs, java.util.concurrent.TimeUnit.MILLISECONDS);
        
        if (success) {
            apiSuccessCounter.increment();
        } else {
            apiFailureCounter.increment();
        }
    }

    /**
     * Record webhook received
     */
    public void recordWebhookReceived(String source) {
        webhookReceivedCounter.increment();
        meterRegistry.counter("webhook.received.by.source", "source", source).increment();
    }

    /**
     * Record webhook verified
     */
    public void recordWebhookVerified(String source) {
        webhookVerifiedCounter.increment();
        meterRegistry.counter("webhook.verified.by.source", "source", source).increment();
    }

    /**
     * Record webhook verification failure
     */
    public void recordWebhookFailed(String source) {
        webhookFailedCounter.increment();
        meterRegistry.counter("webhook.failed.by.source", "source", source).increment();
    }

    /**
     * Record webhook processing
     */
    public void recordWebhookProcessing(long durationMs) {
        webhookProcessingTimer.record(durationMs, java.util.concurrent.TimeUnit.MILLISECONDS);
    }

    /**
     * Record custom metric
     */
    public void recordCustomMetric(String metricName, double value) {
        meterRegistry.gauge(metricName, value);
    }

    /**
     * Update circuit breaker open count
     */
    public void updateCircuitBreakerOpenCount(int count) {
        circuitBreakerOpenCount.set(count);
    }

    /**
     * Update rate limiter active count
     */
    public void updateRateLimiterActiveCount(int count) {
        rateLimiterActiveCount.set(count);
    }

    /**
     * Get current active requests count
     */
    public int getActiveRequestsCount() {
        return activeRequests.get();
    }
}

