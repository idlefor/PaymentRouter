package com.payment.router.repository;

import com.payment.router.model.entity.TimeLimiterConfigEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for TimeLimiterConfigEntity
 */
@Repository
public interface TimeLimiterConfigRepository extends JpaRepository<TimeLimiterConfigEntity, Long> {
    Optional<TimeLimiterConfigEntity> findByName(String name);
}

