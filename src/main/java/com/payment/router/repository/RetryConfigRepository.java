package com.payment.router.repository;

import com.payment.router.model.entity.RetryConfigEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for RetryConfigEntity
 */
@Repository
public interface RetryConfigRepository extends JpaRepository<RetryConfigEntity, Long> {
    Optional<RetryConfigEntity> findByName(String name);
}

