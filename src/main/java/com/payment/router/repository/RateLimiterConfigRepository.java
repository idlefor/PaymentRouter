package com.payment.router.repository;

import com.payment.router.model.entity.RateLimiterConfigEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for RateLimiterConfigEntity
 */
@Repository
public interface RateLimiterConfigRepository extends JpaRepository<RateLimiterConfigEntity, Long> {
    Optional<RateLimiterConfigEntity> findByName(String name);
}

