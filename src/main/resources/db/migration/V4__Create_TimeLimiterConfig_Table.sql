-- Flyway Migration: Create Time Limiter Configuration Table
-- Version: V4__Create_TimeLimiterConfig_Table.sql

CREATE TABLE time_limiter_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL UNIQUE,
    cancel_running_future BOOLEAN NOT NULL,
    timeout_duration BIGINT NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_time_limiter_name (name)
);

-- Initial data: API Integration Time Limiter
INSERT INTO time_limiter_config (
    name,
    cancel_running_future,
    timeout_duration,
    enabled
) VALUES (
    'apiIntegration',
    true,
    10000,
    true
);

