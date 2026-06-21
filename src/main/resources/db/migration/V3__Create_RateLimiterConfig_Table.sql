-- Flyway Migration: Create Rate Limiter Configuration Table
-- Version: V3__Create_RateLimiterConfig_Table.sql

CREATE TABLE rate_limiter_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL UNIQUE,
    limit_refresh_period BIGINT NOT NULL,
    limit_for_period INT NOT NULL,
    timeout_duration BIGINT NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_rate_limiter_name (name)
);

-- Initial data: API Integration Rate Limiter
INSERT INTO rate_limiter_config (
    name,
    limit_refresh_period,
    limit_for_period,
    timeout_duration,
    enabled
) VALUES (
    'apiIntegration',
    1000,
    100,
    5000,
    true
);

