# H2 Database Configuration for Resilience4j

## Overview

The Payment Router application now supports storing Resilience4j configurations (Circuit Breaker, Retry, Rate Limiter, and Time Limiter) in an H2 database instead of hardcoding them. This allows for dynamic configuration management without code changes.

## Database Setup

### Technologies Used

- **H2 Database**: In-memory relational database (embedded)
- **Flyway**: Database migration tool for schema management
- **Spring Data JPA**: ORM for database operations
- **Spring Boot**: Framework integration

### Database Initialization

Flyway automatically runs migration scripts on application startup:

- **V1__Create_CircuitBreakerConfig_Table.sql**: Creates circuit_breaker_config table
- **V2__Create_RetryConfig_Table.sql**: Creates retry_config table
- **V3__Create_RateLimiterConfig_Table.sql**: Creates rate_limiter_config table
- **V4__Create_TimeLimiterConfig_Table.sql**: Creates time_limiter_config table

Each migration includes initial data for the "apiIntegration" configuration.

### H2 Console

You can access the H2 Console at: `http://localhost:8080/h2-console`

- **JDBC URL**: `jdbc:h2:mem:paymentrouter;MODE=MySQL`
- **Username**: `sa`
- **Password**: (leave blank)

## Configuration Tables

### 1. Circuit Breaker Configuration

```sql
circuit_breaker_config (
  id BIGINT PRIMARY KEY,
  name VARCHAR(255) NOT NULL UNIQUE,
  failure_rate_threshold REAL,
  slow_call_rate_threshold REAL,
  slow_call_duration_threshold BIGINT,
  permitted_number_of_calls_in_half_open_state INT,
  automatic_transition_from_open_to_half_open_enabled BOOLEAN,
  wait_duration_in_open_state BIGINT,
  enabled BOOLEAN,
  created_at TIMESTAMP,
  updated_at TIMESTAMP
)
```

**Default Values** (for "apiIntegration"):
- Failure Rate Threshold: 50%
- Slow Call Rate Threshold: 50%
- Slow Call Duration Threshold: 5000ms
- Permitted Calls in Half-Open State: 5
- Automatic Transition: Enabled
- Wait Duration in Open State: 30000ms (30s)

### 2. Retry Configuration

```sql
retry_config (
  id BIGINT PRIMARY KEY,
  name VARCHAR(255) NOT NULL UNIQUE,
  max_attempts INT,
  wait_duration BIGINT,
  interval_multiplier BIGINT,
  enabled BOOLEAN,
  created_at TIMESTAMP,
  updated_at TIMESTAMP
)
```

**Default Values** (for "apiIntegration"):
- Max Attempts: 3
- Wait Duration: 500ms
- Interval Multiplier: 2 (exponential backoff)

### 3. Rate Limiter Configuration

```sql
rate_limiter_config (
  id BIGINT PRIMARY KEY,
  name VARCHAR(255) NOT NULL UNIQUE,
  limit_refresh_period BIGINT,
  limit_for_period INT,
  timeout_duration BIGINT,
  enabled BOOLEAN,
  created_at TIMESTAMP,
  updated_at TIMESTAMP
)
```

**Default Values** (for "apiIntegration"):
- Limit Refresh Period: 1000ms (1s)
- Limit for Period: 100 requests
- Timeout Duration: 5000ms (5s)

### 4. Time Limiter Configuration

```sql
time_limiter_config (
  id BIGINT PRIMARY KEY,
  name VARCHAR(255) NOT NULL UNIQUE,
  cancel_running_future BOOLEAN,
  timeout_duration BIGINT,
  enabled BOOLEAN,
  created_at TIMESTAMP,
  updated_at TIMESTAMP
)
```

**Default Values** (for "apiIntegration"):
- Cancel Running Future: true
- Timeout Duration: 10000ms (10s)

## REST API Endpoints

### Circuit Breaker Configuration

```
GET    /api/v1/resilience/circuit-breaker              - Get all configs
GET    /api/v1/resilience/circuit-breaker/{id}         - Get by ID
GET    /api/v1/resilience/circuit-breaker/name/{name}  - Get by name
POST   /api/v1/resilience/circuit-breaker              - Create config
PUT    /api/v1/resilience/circuit-breaker/{id}         - Update config
DELETE /api/v1/resilience/circuit-breaker/{id}         - Delete config
```

### Retry Configuration

```
GET    /api/v1/resilience/retry                  - Get all configs
GET    /api/v1/resilience/retry/{id}             - Get by ID
GET    /api/v1/resilience/retry/name/{name}      - Get by name
POST   /api/v1/resilience/retry                  - Create config
PUT    /api/v1/resilience/retry/{id}             - Update config
DELETE /api/v1/resilience/retry/{id}             - Delete config
```

### Rate Limiter Configuration

```
GET    /api/v1/resilience/rate-limiter                 - Get all configs
GET    /api/v1/resilience/rate-limiter/{id}            - Get by ID
GET    /api/v1/resilience/rate-limiter/name/{name}     - Get by name
POST   /api/v1/resilience/rate-limiter                 - Create config
PUT    /api/v1/resilience/rate-limiter/{id}            - Update config
DELETE /api/v1/resilience/rate-limiter/{id}            - Delete config
```

### Time Limiter Configuration

```
GET    /api/v1/resilience/time-limiter                 - Get all configs
GET    /api/v1/resilience/time-limiter/{id}            - Get by ID
GET    /api/v1/resilience/time-limiter/name/{name}     - Get by name
POST   /api/v1/resilience/time-limiter                 - Create config
PUT    /api/v1/resilience/time-limiter/{id}            - Update config
DELETE /api/v1/resilience/time-limiter/{id}            - Delete config
```

### Status Endpoint

```
GET    /api/v1/resilience/status                       - Get configuration status
```

## Configuration Loading Flow

1. **Application Startup**
   - Spring Boot initializes beans
   - Flyway runs migration scripts
   - Database tables created with initial data

2. **Resilience4jConfig Bean Creation**
   - ResilienceConfigurationService is injected
   - Each registry bean attempts to load config from database
   - If database config not found, falls back to hardcoded defaults
   - Logs indicate whether database or default configs are being used

3. **Runtime**
   - Resilience4j policies use loaded configurations
   - API endpoints allow real-time configuration updates
   - Changes persist in database

## Example API Requests

### Get Circuit Breaker Configuration

```bash
curl -X GET http://localhost:8080/api/v1/resilience/circuit-breaker/name/apiIntegration
```

### Update Circuit Breaker Configuration

```bash
curl -X PUT http://localhost:8080/api/v1/resilience/circuit-breaker/1 \
  -H "Content-Type: application/json" \
  -d '{
    "id": 1,
    "name": "apiIntegration",
    "failureRateThreshold": 60.0,
    "slowCallRateThreshold": 50.0,
    "slowCallDurationThreshold": 5000,
    "permittedNumberOfCallsInHalfOpenState": 5,
    "automaticTransitionFromOpenToHalfOpenEnabled": true,
    "waitDurationInOpenState": 30000,
    "enabled": true
  }'
```

### Create New Retry Configuration

```bash
curl -X POST http://localhost:8080/api/v1/resilience/retry \
  -H "Content-Type: application/json" \
  -d '{
    "name": "customService",
    "maxAttempts": 5,
    "waitDuration": 1000,
    "intervalMultiplier": 2,
    "enabled": true
  }'
```

## Properties Configuration

In `application.properties`:

```properties
# H2 Database Configuration
spring.datasource.url=jdbc:h2:mem:paymentrouter;MODE=MySQL
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

# H2 Console
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console

# JPA Configuration
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=false

# Flyway Configuration
spring.flyway.enabled=true
spring.flyway.locations=classpath:db/migration
spring.flyway.baseline-on-migrate=true
spring.flyway.validate-on-migrate=true
```

## Key Benefits

1. **Dynamic Configuration**: Update resilience patterns without restarting
2. **Audit Trail**: All changes are timestamped with created_at and updated_at
3. **Centralized Management**: All configurations in one place
4. **Fallback Support**: Defaults used if database configs missing
5. **Easy Integration**: REST APIs for CRUD operations
6. **Database Flexibility**: Can switch to MySQL, PostgreSQL, etc. by changing datasource

## Migration to Production Database

To use a different database (PostgreSQL, MySQL, etc.):

1. Update `application.properties` datasource URL
2. Update Flyway migration scripts if needed (SQL dialect changes)
3. Update Hibernate dialect in `spring.jpa.database-platform`
4. Add database driver to `pom.xml`

Example for PostgreSQL:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/paymentrouter
spring.datasource.driverClassName=org.postgresql.Driver
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQL15Dialect
```

## Troubleshooting

**Issue**: "Config not found" error
- **Solution**: Check database tables using H2 Console
- Verify migration scripts ran successfully
- Check application logs for migration errors

**Issue**: Configurations not updating
- **Solution**: Verify REST API request format
- Check database constraints (unique name, etc.)
- Review application logs

**Issue**: Database not initializing
- **Solution**: Check `flyway.validate-on-migrate=true` setting
- Review migration script syntax
- Check datasource configuration

## File Structure

```
src/main/
├── java/com/payment/router/
│   ├── config/
│   │   └── Resilience4jConfig.java          (Updated to load from DB)
│   ├── controller/
│   │   └── ResilienceConfigurationController.java  (New: REST APIs)
│   ├── model/entity/
│   │   ├── CircuitBreakerConfigEntity.java  (New)
│   │   ├── RetryConfigEntity.java           (New)
│   │   ├── RateLimiterConfigEntity.java     (New)
│   │   └── TimeLimiterConfigEntity.java     (New)
│   ├── repository/
│   │   ├── CircuitBreakerConfigRepository.java  (New)
│   │   ├── RetryConfigRepository.java           (New)
│   │   ├── RateLimiterConfigRepository.java     (New)
│   │   └── TimeLimiterConfigRepository.java     (New)
│   └── service/config/
│       └── ResilienceConfigurationService.java  (New)
└── resources/
    ├── application.properties                (Updated)
    └── db/migration/
        ├── V1__Create_CircuitBreakerConfig_Table.sql    (New)
        ├── V2__Create_RetryConfig_Table.sql             (New)
        ├── V3__Create_RateLimiterConfig_Table.sql       (New)
        └── V4__Create_TimeLimiterConfig_Table.sql       (New)
```

