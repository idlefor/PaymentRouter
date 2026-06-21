# H2 Database Setup - Quick Start Guide

## What Was Added

You now have a complete H2 database setup for managing Resilience4j configurations. Here's what was implemented:

### 1. **Dependencies Added to pom.xml**
- `org.flywaydb:flyway-core` - Database migration management
- `org.springframework.boot:spring-boot-starter-data-rest` - REST endpoints support

### 2. **Database Entities Created**
- `CircuitBreakerConfigEntity.java` - Stores circuit breaker configurations
- `RetryConfigEntity.java` - Stores retry configurations  
- `RateLimiterConfigEntity.java` - Stores rate limiter configurations
- `TimeLimiterConfigEntity.java` - Stores time limiter configurations

### 3. **Repositories Created**
- `CircuitBreakerConfigRepository.java`
- `RetryConfigRepository.java`
- `RateLimiterConfigRepository.java`
- `TimeLimiterConfigRepository.java`

### 4. **Services Created**
- `ResilienceConfigurationService.java` - Loads configurations from database

### 5. **REST Controller Created**
- `ResilienceConfigurationController.java` - Provides CRUD APIs for all configurations

### 6. **Database Migrations**
- `V1__Create_CircuitBreakerConfig_Table.sql`
- `V2__Create_RetryConfig_Table.sql`
- `V3__Create_RateLimiterConfig_Table.sql`
- `V4__Create_TimeLimiterConfig_Table.sql`

### 7. **Configuration Updated**
- `application.properties` - H2 database and Flyway configuration
- `Resilience4jConfig.java` - Updated to load configurations from database with fallback

### 8. **Documentation**
- `DATABASE_CONFIGURATION.md` - Comprehensive documentation

## Getting Started

### Step 1: Build the Project
```bash
cd C:\Users\User\IdeaProjects\PaymentRouter
mvn clean install
```

### Step 2: Run the Application
```bash
mvn spring-boot:run
```

### Step 3: Access H2 Console
Open browser and go to: **http://localhost:8080/h2-console**
- JDBC URL: `jdbc:h2:mem:paymentrouter;MODE=MySQL`
- Username: `sa`
- Password: (leave blank)

### Step 4: Check Database Tables
```sql
SELECT * FROM circuit_breaker_config;
SELECT * FROM retry_config;
SELECT * FROM rate_limiter_config;
SELECT * FROM time_limiter_config;
```

## API Examples

### 1. Get All Circuit Breaker Configs
```bash
curl http://localhost:8080/api/v1/resilience/circuit-breaker
```

### 2. Get Circuit Breaker by Name
```bash
curl http://localhost:8080/api/v1/resilience/circuit-breaker/name/apiIntegration
```

### 3. Update Circuit Breaker Config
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

### 4. Get Resilience Configuration Status
```bash
curl http://localhost:8080/api/v1/resilience/status
```

## Key Features

✅ **Dynamic Configuration** - Change Resilience4j settings without restarting
✅ **Database Persistence** - Configurations stored in H2 (easily switchable to MySQL/PostgreSQL)
✅ **Fallback Mechanism** - Uses hardcoded defaults if database configs missing
✅ **Audit Trail** - All configs have created_at and updated_at timestamps
✅ **REST APIs** - Full CRUD operations via REST endpoints
✅ **H2 Console** - Web UI for direct database access
✅ **Flyway Migrations** - Automatic schema setup on startup

## Default Configurations

All configurations are automatically initialized for "apiIntegration":

**Circuit Breaker:**
- Failure Rate Threshold: 50%
- Slow Call Rate Threshold: 50%
- Wait Duration: 30 seconds
- Permitted Half-Open Calls: 5

**Retry:**
- Max Attempts: 3
- Wait Duration: 500ms
- Exponential Backoff Multiplier: 2

**Rate Limiter:**
- Limit: 100 requests per second
- Timeout: 5 seconds

**Time Limiter:**
- Timeout: 10 seconds
- Cancel Running Futures: true

## Switching to Production Database

### For PostgreSQL:

1. Update `pom.xml`:
```xml
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <version>42.6.0</version>
</dependency>
```

2. Update `application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/paymentrouter
spring.datasource.driverClassName=org.postgresql.Driver
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQL15Dialect
```

### For MySQL:

1. Update `pom.xml`:
```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <version>8.0.33</version>
</dependency>
```

2. Update `application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/paymentrouter
spring.datasource.driverClassName=com.mysql.cj.jdbc.Driver
spring.jpa.database-platform=org.hibernate.dialect.MySQL8Dialect
```

## Important Notes

⚠️ **H2 is In-Memory**: By default, data is lost when application restarts
- To persist data, change URL to: `jdbc:h2:file:~/paymentrouter`

⚠️ **Enable H2 Console Only for Development**: 
- Set `spring.h2.console.enabled=false` in production

⚠️ **Credentials**: 
- Change default datasource credentials in production

## Troubleshooting

**Q: I see "CircuitBreaker config not found" error**
- A: The database migration may have failed. Check logs and H2 console to verify tables exist.

**Q: Changes via API don't persist**
- A: Verify Spring Data JPA is properly configured. Check for transaction issues.

**Q: H2 Console returns 403 Forbidden**
- A: Add `/h2-console` to CSRF exceptions in SecurityConfig if using custom security.

## Next Steps

1. Review `DATABASE_CONFIGURATION.md` for detailed documentation
2. Test API endpoints using curl or Postman
3. Monitor logs for any issues during startup
4. Plan migration to production database when ready

## Need Help?

- Review the detailed `DATABASE_CONFIGURATION.md` file
- Check application logs for migration/startup issues
- Verify database connection using H2 Console
- Check REST API responses for validation errors

