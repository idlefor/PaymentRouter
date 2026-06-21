# Quick Start Guide

## Development Environment Setup

### Prerequisites Installation

#### 1. Install Java 21 JDK
```bash
# Windows - Using Chocolatey
choco install temurin21

# Windows - Manual
# Download from: https://adoptium.net/
# Or: https://www.oracle.com/java/technologies/downloads/

# Verify installation
java -version
```

#### 2. Install Maven 3.8+
```bash
# Windows - Using Chocolatey
choco install maven

# Windows - Manual
# Download from: https://maven.apache.org/download.cgi
# Add MAVEN_HOME to PATH

# Verify installation
mvn -version
```

#### 3. Install Git
```bash
# Windows - Using Chocolatey
choco install git

# Verify installation
git --version
```

### IDE Setup

#### IntelliJ IDEA
1. Open PaymentRouter project
2. Configure JDK 21:
   - File → Project Structure → Project
   - Set SDK to JDK 21
3. Configure Maven:
   - File → Settings → Build Tools → Maven
   - Set Maven home to your Maven installation
4. Enable Lombok:
   - File → Settings → Plugins
   - Install Lombok plugin
   - Enable annotation processing: Build → Compiler → Annotation Processors

#### Visual Studio Code
1. Install Extensions:
   - Extension Pack for Java
   - Spring Boot Extension Pack
   - Lombok Annotations Support

### Project Setup

```bash
# Clone the repository (if applicable)
git clone <repository-url>
cd PaymentRouter

# Build the project
mvn clean install

# Run the application
mvn spring-boot:run

# Run tests
mvn test

# Build JAR
mvn clean package

# Run JAR
java -jar target/PaymentRouter-1.0-SNAPSHOT.jar
```

## Configuration Files Guide

### application.properties
Main configuration file with:
- Server port and context path
- Logging configuration
- Resilience4j patterns
- Security settings
- API gateway configuration

**Customize for your environment**:
```properties
# Change JWT secret
jwt.secret=your-production-secret-key

# Configure OAuth2
oauth2.client-id=your-actual-client-id
oauth2.client-secret=your-actual-secret

# Set allowed CORS origins
security.cors.allowed-origins=https://your-domain.com

# Adjust rate limiting
resilience4j.ratelimiter.configs.default.limitForPeriod=200
```

### application-dev.properties
Development-specific configuration (optional)
```properties
spring.profiles.active=dev
logging.level.com.payment.router=DEBUG
security.cors.allowed-origins=http://localhost:3000
```

### application-prod.properties
Production-specific configuration (optional)
```properties
spring.profiles.active=prod
logging.level.root=WARN
security.cors.allowed-origins=https://yourdomain.com
```

## Project Structure

```
PaymentRouter/
├── src/
│   ├── main/
│   │   ├── java/com/payment/router/
│   │   │   ├── PaymentRouterApplication.java      # Main entry point
│   │   │   ├── config/                            # Configuration classes
│   │   │   │   ├── SecurityConfig.java
│   │   │   │   ├── Resilience4jConfig.java
│   │   │   │   └── RestTemplateConfig.java
│   │   │   ├── controller/                        # REST Controllers
│   │   │   │   ├── ApiIntegrationController.java
│   │   │   │   ├── WebhookController.java
│   │   │   │   └── MonitoringController.java
│   │   │   ├── service/                           # Business Logic
│   │   │   │   ├── integration/
│   │   │   │   │   ├── ApiIntegrationService.java
│   │   │   │   │   └── PartnerCredentialService.java
│   │   │   │   ├── webhook/
│   │   │   │   │   └── WebhookHandlerService.java
│   │   │   │   └── monitoring/
│   │   │   │       └── MonitoringService.java
│   │   │   ├── security/                          # Security Components
│   │   │   │   └── auth/
│   │   │   │       └── AuthenticationService.java
│   │   │   ├── model/                             # DTOs and Entities
│   │   │   │   └── dto/
│   │   │   │       ├── ApiRequestDto.java
│   │   │   │       ├── ApiResponseDto.java
│   │   │   │       ├── WebhookEventDto.java
│   │   │   │       └── AuthCredentialsDto.java
│   │   │   └── exception/                         # Exception Handling
│   │   │       ├── ApiErrorResponse.java
│   │   │       └── GlobalExceptionHandler.java
│   │   └── resources/
│   │       └── application.properties             # Configuration
│   └── test/
│       ├── java/com/payment/router/
│       │   ├── service/
│       │   │   ├── integration/
│       │   │   │   └── ApiIntegrationServiceTest.java
│       │   │   └── webhook/
│       │   │       └── WebhookHandlerServiceTest.java
│       └── resources/
│           └── application-test.properties
├── pom.xml                                        # Maven dependencies
├── README.md                                      # Project overview
├── ARCHITECTURE.md                                # Architecture details
└── QUICKSTART.md                                  # This file
```

## Running the Application

### Development Mode
```bash
# Using Maven
mvn spring-boot:run

# Using IDE
# Right-click on PaymentRouterApplication.java → Run
```

### Production Mode
```bash
# Build JAR
mvn clean package -DskipTests

# Run JAR with custom config
java -jar target/PaymentRouter-1.0-SNAPSHOT.jar \
  --spring.config.location=classpath:/application-prod.properties \
  --server.port=8080 \
  --jwt.secret=your-production-secret
```

## API Examples

### Test API Integration Endpoint

```bash
# Synchronous call
curl -X POST http://localhost:8080/api/v1/integration/execute \
  -H "Content-Type: application/json" \
  -d '{
    "apiEndpoint": "https://jsonplaceholder.typicode.com/posts/1",
    "method": "GET",
    "authType": "API_KEY",
    "partnerId": "test-partner",
    "headers": {},
    "pathParameters": {}
  }'

# Asynchronous call
curl -X POST http://localhost:8080/api/v1/integration/execute-async \
  -H "Content-Type: application/json" \
  -d '{
    "apiEndpoint": "https://jsonplaceholder.typicode.com/posts",
    "method": "GET",
    "authType": "API_KEY",
    "partnerId": "test-partner"
  }'

# Check health
curl http://localhost:8080/api/v1/integration/health
```

### Test Webhook Endpoint

```bash
# Send webhook
curl -X POST http://localhost:8080/api/v1/webhooks/receive \
  -H "Content-Type: application/json" \
  -H "X-Partner-Id: test-provider" \
  -H "X-Signature: test-signature" \
  -H "X-Signature-Method: HMAC" \
  -H "X-Signature-Algorithm: HMACSHA256" \
  -d '{
    "eventType": "payment.success",
    "transactionId": "txn-12345",
    "amount": 100.00,
    "currency": "USD"
  }'
```

### Check Metrics

```bash
# Get application metrics
curl http://localhost:8080/api/v1/monitoring/metrics

# Get health status
curl http://localhost:8080/actuator/health

# Get Prometheus metrics
curl http://localhost:8080/actuator/prometheus

# Get operational dashboard
curl http://localhost:8080/api/v1/monitoring/dashboard
```

## Debugging

### Enable Debug Logging
Edit `application.properties`:
```properties
logging.level.com.payment.router=DEBUG
logging.level.org.springframework=DEBUG
```

### Debug in IDE
1. Set breakpoint in code
2. Right-click PaymentRouterApplication.java
3. Select "Debug"
4. Use debugger controls to step through

### View Application Logs
```bash
# View logs
tail -f logs/payment-router.log

# Filter logs
grep ERROR logs/payment-router.log
grep "circuit breaker" logs/payment-router.log
```

## Troubleshooting

### Maven Build Failures

**Problem**: "Cannot find maven"
```bash
# Solution: Install Maven or add to PATH
export PATH=$PATH:/path/to/maven/bin
```

**Problem**: "Compilation errors"
```bash
# Clean and rebuild
mvn clean compile

# Check for missing dependencies
mvn dependency:tree
```

### Runtime Issues

**Problem**: "Connection refused to external API"
- Check external API URL is correct
- Verify network connectivity
- Check if credentials are valid
- Review firewall rules

**Problem**: "Circuit breaker is open"
- Wait 30 seconds for automatic recovery
- Check logs for recent failures
- Verify external service is running
- Check configuration thresholds

**Problem**: "Webhook signature verification failed"
- Verify HMAC secret matches partner configuration
- Check signature algorithm setting
- Verify request payload hasn't been modified
- Check timestamp if applicable

## Performance Optimization

### Increase Thread Pool Size
```properties
server.tomcat.threads.max=200
```

### Adjust Resilience Thresholds
```properties
# Increase rate limit
resilience4j.ratelimiter.configs.default.limitForPeriod=500

# Decrease circuit breaker threshold
resilience4j.circuitbreaker.configs.default.failureRateThreshold=30
```

### Enable Caching
```properties
# Add to application.properties
spring.cache.type=redis
```

## Testing

### Run Unit Tests
```bash
mvn test
```

### Run Integration Tests
```bash
mvn verify
```

### Run Specific Test
```bash
mvn test -Dtest=ApiIntegrationServiceTest
```

### Generate Coverage Report
```bash
mvn clean test jacoco:report
# Report available at: target/site/jacoco/index.html
```

## Deployment

### Docker Build
```dockerfile
FROM openjdk:21-slim
COPY target/PaymentRouter-1.0-SNAPSHOT.jar app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

### Kubernetes Deployment
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: payment-router
spec:
  replicas: 3
  selector:
    matchLabels:
      app: payment-router
  template:
    metadata:
      labels:
        app: payment-router
    spec:
      containers:
      - name: payment-router
        image: payment-router:1.0
        ports:
        - containerPort: 8080
        env:
        - name: JWT_SECRET
          valueFrom:
            secretKeyRef:
              name: payment-secrets
              key: jwt-secret
```

## Monitoring & Alerting

### Setup Prometheus
1. Create `prometheus.yml`:
```yaml
global:
  scrape_interval: 15s
scrape_configs:
  - job_name: 'payment-router'
    static_configs:
      - targets: ['localhost:8080']
    metrics_path: '/actuator/prometheus'
```

2. Run Prometheus:
```bash
./prometheus --config.file=prometheus.yml
```

### Setup Grafana Dashboards
1. Add Prometheus data source
2. Import dashboard JSON or create custom dashboards
3. Key metrics to track:
   - HTTP request latency (p50, p95, p99)
   - Circuit breaker state
   - Error rates
   - Webhook verification success rate

## Support & Resources

- **Spring Boot Docs**: https://spring.io/projects/spring-boot
- **Resilience4j Docs**: https://resilience4j.readme.io/
- **JWT**: https://tools.ietf.org/html/rfc7519
- **OAuth2**: https://tools.ietf.org/html/rfc6749
- **OWASP API Security**: https://cheatsheetseries.owasp.org/

## Next Steps

1. ✅ Set up development environment
2. ✅ Configure your credentials/secrets
3. ✅ Customize authentication strategies
4. ✅ Register external partners
5. ✅ Create webhook handlers for your event types
6. ✅ Setup monitoring and alerts
7. ✅ Deploy to staging environment
8. ✅ Performance testing and optimization
9. ✅ Production deployment
10. ✅ Ongoing maintenance and monitoring

