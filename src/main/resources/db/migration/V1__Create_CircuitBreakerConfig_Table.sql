-- Flyway Migration: Create Circuit Breaker Configuration Table
-- Version: V1__Create_CircuitBreakerConfig_Table.sql

CREATE TABLE circuit_breaker_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL UNIQUE,
    failure_rate_threshold REAL NOT NULL,
    slow_call_rate_threshold REAL NOT NULL,
    slow_call_duration_threshold BIGINT NOT NULL,
    permitted_number_of_calls_in_half_open_state INT NOT NULL,
    automatic_transition_from_open_to_half_open_enabled BOOLEAN NOT NULL,
    wait_duration_in_open_state BIGINT NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_circuit_breaker_name (name)
);

-- Initial data: API Integration Circuit Breaker
INSERT INTO circuit_breaker_config (
    name,
    failure_rate_threshold,
    slow_call_rate_threshold,
    slow_call_duration_threshold,
    permitted_number_of_calls_in_half_open_state,
    automatic_transition_from_open_to_half_open_enabled,
    wait_duration_in_open_state,
    enabled
) VALUES (
    'apiIntegration',
    50.0,
    50.0,
    5000,
    5,
    true,
    30000,
    true
);

