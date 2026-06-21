package com.payment.router.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * Entity for Rate Limiter Configuration
 * Stores rate limiter settings in the database
 */
@Entity
@Table(name = "rate_limiter_config")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RateLimiterConfigEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String name;
    
    @Column(nullable = false)
    private Long limitRefreshPeriod;
    
    @Column(nullable = false)
    private Integer limitForPeriod;
    
    @Column(nullable = false)
    private Long timeoutDuration;
    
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

