package com.payment.router.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * Entity for Circuit Breaker Configuration
 * Stores circuit breaker settings in the database
 */
@Entity
@Table(name = "circuit_breaker_config")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CircuitBreakerConfigEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String name;
    
    @Column(nullable = false)
    private Float failureRateThreshold;
    
    @Column(nullable = false)
    private Float slowCallRateThreshold;
    
    @Column(nullable = false)
    private Long slowCallDurationThreshold;
    
    @Column(nullable = false)
    private Integer permittedNumberOfCallsInHalfOpenState;
    
    @Column(nullable = false)
    private Boolean automaticTransitionFromOpenToHalfOpenEnabled;
    
    @Column(nullable = false)
    private Long waitDurationInOpenState;
    
    @Column(nullable = false)
    private Boolean enabled;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

