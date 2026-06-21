-- Flyway Migration: Create Retry Configuration Table
-- Version: V2__Create_RetryConfig_Table.sql

CREATE TABLE retry_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL UNIQUE,
    max_attempts INT NOT NULL,
    wait_duration BIGINT NOT NULL,
    interval_multiplier BIGINT NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_retry_name (name)
);

-- Initial data: API Integration Retry
INSERT INTO retry_config (
    name,
    max_attempts,
    wait_duration,
    interval_multiplier,
    enabled
) VALUES (
    'apiIntegration',
    3,
    500,
    2,
    true
);

