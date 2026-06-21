package com.payment.router.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * Entity for Retry Configuration
 * Stores retry settings in the database
 */
@Entity
@Table(name = "retry_config")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RetryConfigEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String name;
    
    @Column(nullable = false)
    private Integer maxAttempts;
    
    @Column(nullable = false)
    private Long waitDuration;
    
    @Column(nullable = false)
    private Long intervalMultiplier;
    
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

