package com.payment.router.repository;

import com.payment.router.model.entity.CircuitBreakerConfigEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for CircuitBreakerConfigEntity
 */
@Repository
public interface CircuitBreakerConfigRepository extends JpaRepository<CircuitBreakerConfigEntity, Long> {
    Optional<CircuitBreakerConfigEntity> findByName(String name);
}

