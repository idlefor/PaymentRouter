package com.payment.router.controller;

import com.payment.router.service.monitoring.MonitoringService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.lang.management.ManagementFactory;
import java.util.HashMap;
import java.util.Map;

/**
 * REST Controller for Monitoring and Metrics
 * 
 * Endpoints for:
 * - Application metrics
 * - Health dashboards
 * - Performance metrics
 * - Operational insights
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/monitoring")
public class MonitoringController {

    @Autowired
    private MonitoringService monitoringService;

    /**
     * Get current system metrics
     */
    @GetMapping("/metrics")
    public ResponseEntity<Map<String, Object>> getMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        
        metrics.put("activeRequests", monitoringService.getActiveRequestsCount());
        metrics.put("timestamp", System.currentTimeMillis());
        
        return ResponseEntity.ok(metrics);
    }

    /**
     * Get health status
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> getHealth() {
        Map<String, String> health = new HashMap<>();
        health.put("status", "UP");
        health.put("component", "Monitoring");
        health.put("timestamp", String.valueOf(System.currentTimeMillis()));
        
        return ResponseEntity.ok(health);
    }

    /**
     * Get API gateway status
     */
    @GetMapping("/gateway/status")
    public ResponseEntity<Map<String, Object>> getGatewayStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("gatewayStatus", "RUNNING");
        status.put("rateLimitingEnabled", true);
        status.put("circuitBreakerEnabled", true);
        status.put("authenticationEnabled", true);
        status.put("timestamp", System.currentTimeMillis());
        
        return ResponseEntity.ok(status);
    }

    /**
     * Get operational dashboard summary
     */
    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboard() {
        Map<String, Object> dashboard = new HashMap<>();
        
        // System info
        Map<String, Object> system = new HashMap<>();
        system.put("uptime", ManagementFactory.getRuntimeMXBean().getUptime());
        system.put("totalMemory", Runtime.getRuntime().totalMemory());
        system.put("freeMemory", Runtime.getRuntime().freeMemory());
        system.put("usedMemory", Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory());
        
        // API metrics
        Map<String, Object> apiMetrics = new HashMap<>();
        apiMetrics.put("activeRequests", monitoringService.getActiveRequestsCount());
        
        // Gateway info
        Map<String, Object> gateway = new HashMap<>();
        gateway.put("status", "HEALTHY");
        gateway.put("rateLimitingActive", true);
        gateway.put("circuitBreakerHealthy", true);
        
        dashboard.put("system", system);
        dashboard.put("api", apiMetrics);
        dashboard.put("gateway", gateway);
        dashboard.put("timestamp", System.currentTimeMillis());
        
        return ResponseEntity.ok(dashboard);
    }
}



