# Developer Reference Guide

## Common Development Tasks

### 1. Adding a New External Partner Integration

**Step 1**: Create Partner Configuration
```java
// In your application initialization or management endpoint
AuthCredentialsDto credentials = AuthCredentialsDto.builder()
    .partnerId("new-partner-id")
    .authType("JWT")
    .jwtSecret("partner-secret-key")
    .jwtAlgorithm("HS512")
    .jwtExpirationMs(86400000)  // 24 hours
    .issuer("PaymentRouter")
    .subject("new-partner-id")
    .active(true)
    .build();

credentialService.storeCredentials("new-partner-id", credentials);
```

**Step 2**: Create API Request
```java
ApiRequestDto request = ApiRequestDto.builder()
    .requestId(UUID.randomUUID().toString())
    .apiEndpoint("https://api.partner.com/endpoint")
    .method("POST")
    .authType("JWT")
    .partnerId("new-partner-id")
    .requestBody(Map.of("field", "value"))
    .build();
```

**Step 3**: Execute via Integration Controller
```bash
curl -X POST http://localhost:8080/api/v1/integration/execute \
  -H "Content-Type: application/json" \
  -d '{
    "apiEndpoint": "https://api.partner.com/endpoint",
    "method": "POST",
    "authType": "JWT",
    "partnerId": "new-partner-id",
    "requestBody": {"field": "value"}
  }'
```

### 2. Configuring OAuth2 for a Partner

**Step 1**: Set Credentials
```java
AuthCredentialsDto credentials = AuthCredentialsDto.builder()
    .partnerId("oauth2-partner")
    .authType("OAUTH2")
    .clientId("your-client-id")
    .clientSecret("your-client-secret")
    .tokenUrl("https://provider.com/oauth/token")
    .grantType("client_credentials")
    .scope("payments read write")
    .active(true)
    .build();

credentialService.storeCredentials("oauth2-partner", credentials);
```

**Step 2**: The service automatically handles token exchange
- Token retrieved before each request
- Attached as Bearer token in Authorization header
- Token caching can be implemented in `getOAuth2Token()` method

### 3. Handling a New Webhook Event Type

**Step 1**: Update WebhookHandlerService.routeWebhookEvent()
```java
private void routeWebhookEvent(WebhookEventDto event) {
    switch (event.getEventType()) {
        // ... existing cases ...
        case "refund.initiated":
            handleRefundInitiated(event);
            break;
        case "dispute.opened":
            handleDisputeOpened(event);
            break;
    }
}

private void handleRefundInitiated(WebhookEventDto event) {
    log.info("Handling refund initiated webhook: {}", event.getEventId());
    // Implement refund business logic
}

private void handleDisputeOpened(WebhookEventDto event) {
    log.info("Handling dispute opened webhook: {}", event.getEventId());
    // Implement dispute business logic
}
```

**Step 2**: Partner sends webhook
```bash
curl -X POST http://localhost:8080/api/v1/webhooks/receive \
  -H "X-Partner-Id: payment-provider" \
  -H "X-Signature: <hmac-signature>" \
  -H "X-Signature-Method: HMAC" \
  -H "X-Signature-Algorithm: HMACSHA256" \
  -H "Content-Type: application/json" \
  -d '{
    "eventType": "refund.initiated",
    "refundId": "ref-12345",
    "amount": 50.00,
    "reason": "customer_request"
  }'
```

### 4. Implementing Custom Metrics

**Step 1**: Inject MonitoringService
```java
@Service
public class PaymentService {
    @Autowired
    private MonitoringService monitoringService;
    
    public void processPayment(Payment payment) {
        monitoringService.recordApiRequestStart();
        try {
            // Payment processing logic
            long duration = calculateDuration();
            monitoringService.recordApiRequestEnd(duration, true);
        } catch (Exception e) {
            monitoringService.recordApiRequestEnd(0, false);
        }
    }
}
```

**Step 2**: Record Custom Metrics
```java
// Counter for payment types
meterRegistry.counter("payments.by.type", "type", "credit_card").increment();
meterRegistry.counter("payments.by.type", "type", "bank_transfer").increment();

// Gauge for pending payments
meterRegistry.gauge("payments.pending", () -> getPendingPaymentCount());

// Timer for payment settlement
Timer.Sample sample = Timer.start();
performSettlement();
sample.stop(settlementTimer);
```

### 5. Implementing Custom Rate Limiting per Partner

**Step 1**: Create Partner-Specific Rate Limiter
```java
@Configuration
public class PartnerRateLimiterConfig {
    
    private final RateLimiterRegistry registry;
    
    public RateLimiterConfig getPartnerConfig(String partnerId) {
        if (partnerId.equals("high-volume-partner")) {
            return RateLimiterConfig.custom()
                    .limitForPeriod(500)  // 500 req/sec
                    .limitRefreshPeriod(Duration.ofSeconds(1))
                    .build();
        } else {
            return RateLimiterConfig.custom()
                    .limitForPeriod(100)  // 100 req/sec (default)
                    .limitRefreshPeriod(Duration.ofSeconds(1))
                    .build();
        }
    }
}
```

**Step 2**: Apply to API Service
```java
@Service
public class ApiIntegrationService {
    
    public ApiResponseDto executeApiRequest(ApiRequestDto request) {
        RateLimiter rateLimiter = rateLimiterRegistry.rateLimiter(
            "api-" + request.getPartnerId()
        );
        
        return RateLimiter.decorateFunction(rateLimiter, (req) -> {
            // Execute request
        }).apply(request);
    }
}
```

### 6. Debugging Circuit Breaker Issues

**Problem**: Circuit breaker keeps opening

**Solution**:
```bash
# Check recent errors
grep "ERROR" logs/payment-router.log | tail -20

# Check circuit breaker status
curl http://localhost:8080/actuator/metrics/resilience4j.circuitbreaker.state

# Check failure metrics
curl http://localhost:8080/actuator/metrics/resilience4j.circuitbreaker.failures

# Lower failure threshold temporarily
# Edit application.properties:
# resilience4j.circuitbreaker.configs.default.failureRateThreshold=30

# Monitor half-open state
curl http://localhost:8080/actuator/metrics/resilience4j.circuitbreaker.calls
```

**Monitoring Circuit Breaker in Code**:
```java
@Service
public class CircuitBreakerMonitor {
    
    @Scheduled(fixedRate = 10000)
    public void monitorCircuitBreaker() {
        CircuitBreaker cb = circuitBreakerRegistry.circuitBreaker("apiIntegration");
        log.info("Circuit Breaker State: {}", cb.getState());
        log.info("Failed Calls: {}", cb.getMetrics().getNumberOfFailedCalls());
        log.info("Successful Calls: {}", cb.getMetrics().getNumberOfSuccessfulCalls());
    }
}
```

### 7. Implementing Request Correlation Tracking

**Step 1**: Inject ApiTrackingUtil
```java
@RestController
@RequestMapping("/api/v1/integration")
public class ApiIntegrationController {
    
    @Autowired
    private ApiTrackingUtil trackingUtil;
    
    @PostMapping("/execute")
    public ResponseEntity<ApiResponseDto> executeApi(@RequestBody ApiRequestDto request) {
        String correlationId = trackingUtil.generateCorrelationId();
        
        trackingUtil.auditApiRequest(request);
        ApiResponseDto response = apiIntegrationService.executeApiRequest(request);
        trackingUtil.auditApiResponse(response);
        
        return ResponseEntity.ok(response);
    }
}
```

**Step 2**: Track in Logs
```
[REQUEST AUDIT]
RequestId: abc-123-def
CorrelationId: xyz-789-uvw
PartnerId: partner-001
Endpoint: https://api.partner.com/payment
Method: POST
AuthType: JWT
Timestamp: 2026-06-20T10:30:00

[RESPONSE AUDIT]
RequestId: abc-123-def
ResponseId: resp-456-ghi
CorrelationId: xyz-789-uvw
StatusCode: 200
Success: true
ExecutionTime: 150ms
Timestamp: 2026-06-20T10:30:01
```

## Troubleshooting Common Issues

### Issue 1: "Connection refused" to External API

**Diagnosis**:
```bash
# Check logs
tail -f logs/payment-router.log | grep "Connection refused"

# Test connectivity
curl -v https://api.partner.com/endpoint

# Check if partner API is up
curl -I https://api.partner.com/health
```

**Solution**:
1. Verify API endpoint URL is correct
2. Check network connectivity (firewall, VPN, proxy)
3. Verify credentials are still valid
4. Check if partner API is experiencing outage
5. Review retry logs to see how many times it attempted

### Issue 2: Webhook Signature Verification Failed

**Diagnosis**:
```bash
# Check logs
grep "signature verification failed" logs/payment-router.log

# Verify HMAC secret
echo -n "test-payload" | openssl dgst -sha256 -hmac "secret-key" -hex

# Manually verify signature
```

**Solution**:
1. Verify HMAC secret matches partner configuration
2. Check signature algorithm (SHA256 vs SHA512)
3. Ensure payload isn't modified between signing and verification
4. Check if partner rotated keys recently
5. Verify X-Signature header format (should be base64 encoded)

**Testing Signature**:
```java
@Test
public void testWebhookSignatureVerification() {
    String payload = "{\"eventType\":\"payment.success\",\"txnId\":\"123\"}";
    String secret = "your-hmac-secret";
    String expectedSignature = authenticationService
        .generateHmacSignature(payload, secret, "HMACSHA256");
    
    assertTrue(authenticationService.verifyHmacSignature(
        payload,
        expectedSignature,
        secret,
        "HMACSHA256"
    ));
}
```

### Issue 3: Rate Limit Exceeded

**Diagnosis**:
```bash
# Check rate limiter status
curl http://localhost:8080/actuator/metrics/resilience4j.ratelimiter.available.permits

# Check how many requests permitted
curl http://localhost:8080/actuator/metrics | grep ratelimiter

# Check logs for rate limit rejections
grep "rate limit" logs/payment-router.log
```

**Solution Options**:
1. **Increase Rate Limit**:
```properties
resilience4j.ratelimiter.configs.default.limitForPeriod=200
```

2. **Implement Partner-Specific Limits**: See task #5 above

3. **Add Backoff/Retry Logic**:
```java
@Retry(name = "apiIntegration", fallbackMethod = "fallbackRetry")
public ApiResponseDto executeWithRetry(ApiRequestDto request) {
    // Will retry automatically with backoff
}
```

4. **Use Async Execution**:
```bash
curl -X POST http://localhost:8080/api/v1/integration/execute-async
```

### Issue 4: JWT Token Expired

**Diagnosis**:
```bash
# Check JWT expiration in logs
grep "JWT" logs/payment-router.log | grep -i "expir"

# Decode JWT to see expiration
# Use https://jwt.io/ to decode token
```

**Solution**:
```properties
# Increase JWT expiration time
jwt.expiration=172800000  # 48 hours instead of 24
```

### Issue 5: High Memory Usage

**Diagnosis**:
```bash
# Check memory metrics
curl http://localhost:8080/actuator/metrics/jvm.memory.used

# Check cache size
curl http://localhost:8080/api/v1/monitoring/metrics

# Check active requests
curl http://localhost:8080/actuator/metrics/http.server.requests.active
```

**Solution**:
```java
// Clear caches periodically
@Scheduled(fixedRate = 3600000)  // Every hour
public void cleanupCaches() {
    trackingUtil.clearCaches();
    credentialService.clearOldEntries();
}

// Implement cache size limits
if (requestCache.size() > 10000) {
    // Keep only recent entries
}
```

### Issue 6: Spring Security Authentication Error

**Diagnosis**:
```bash
# Check security logs
grep "Authorization" logs/payment-router.log

# Check if endpoints are protected
curl -X POST http://localhost:8080/api/v1/integration/execute
# Should return 401 if not authenticated
```

**Solution**:
1. Endpoints require authentication (except webhooks & health)
2. For manual testing, disable auth temporarily:
```java
// In SecurityConfig - DEVELOPMENT ONLY
.authorizeRequests()
    .antMatchers("/api/**").permitAll()  // Allow all during dev
```

3. Add authentication header:
```bash
curl -X POST http://localhost:8080/api/v1/integration/execute \
  -H "Authorization: Bearer your-jwt-token"
```

## Performance Optimization Tips

### 1. Enable Caching
```properties
spring.cache.type=redis
spring.redis.host=localhost
spring.redis.port=6379
```

### 2. Optimize Thread Pools
```properties
server.tomcat.threads.max=200
server.tomcat.threads.min-spare=10
server.tomcat.accept-count=100
```

### 3. Connection Pool Tuning
```java
// In RestTemplateConfig
factory.setConnectTimeout(5000);  // Reduce if many connections
factory.setReadTimeout(15000);    // Reduce slow responses
```

### 4. Disable Unnecessary Actuator Endpoints
```properties
management.endpoints.web.exposure.include=health,metrics,prometheus
```

### 5. Use Compression
```properties
server.compression.enabled=true
server.compression.min-response-size=1024
```

### 6. Enable HTTP2
```properties
server.http2.enabled=true
```

## Testing Checklist

- [ ] Unit tests pass: `mvn clean test`
- [ ] Integration tests pass: `mvn clean verify`
- [ ] All endpoints respond: `curl http://localhost:8080/actuator/health`
- [ ] Metrics available: `curl http://localhost:8080/actuator/prometheus`
- [ ] API integration works: Test with sample partner
- [ ] Webhook processing works: Send test webhook
- [ ] Circuit breaker functions: Simulate failures
- [ ] Rate limiter works: Send rapid requests
- [ ] Authentication enforced: Try without token
- [ ] CORS enabled: Test cross-origin request
- [ ] Error handling works: Send invalid data
- [ ] Logs are generated: Check logs/ directory

## Code Quality Checks

```bash
# Run tests with coverage
mvn clean test jacoco:report

# Check for vulnerabilities
mvn clean install org.dependency-check:dependency-check_maven:8.1.0:check

# Check code style (if checkstyle configured)
mvn clean checkstyle:check

# Generate documentation
mvn javadoc:javadoc
```

## IDE Configuration Tips

### IntelliJ IDEA
```
1. File → Settings → Build Tools → Maven
   - Set JDK to 21
2. File → Settings → Languages & Frameworks → Java Compiler
   - Project bytecode version: 21
3. File → Settings → Plugins
   - Install Lombok, Spring Boot plugins
4. Enable annotation processing:
   - File → Settings → Compiler → Annotation Processors
   - Check "Enable annotation processing"
```

### VS Code
```
1. Install "Extension Pack for Java"
2. Install "Spring Boot Extension Pack"
3. Set JAVA_HOME to JDK 21 installation
4. settings.json:
   {
     "java.configuration.runtimes": [
       {
         "name": "JavaSE-21",
         "path": "/path/to/jdk21",
         "default": true
       }
     ]
   }
```

## Useful Commands

```bash
# Start application
mvn spring-boot:run

# Build JAR
mvn clean package -DskipTests

# Run tests
mvn clean test

# Run specific test
mvn test -Dtest=ApiIntegrationServiceTest

# View dependencies
mvn dependency:tree

# Check for outdated dependencies
mvn versions:display-dependency-updates

# Build with specific profile
mvn clean package -Pprod

# View Spring Bean information
mvn spring-boot:run -Dspring-boot.run.arguments="--debug"
```

## Performance Benchmarking

```bash
# Simple load test with Apache Bench
ab -n 1000 -c 10 http://localhost:8080/api/v1/integration/health

# JMeter for complex scenarios
jmeter -n -t test_plan.jmx -l results.jtl -j jmeter.log

# Wrk for sustained load
wrk -t4 -c100 -d30s http://localhost:8080/api/v1/integration/health
```

---

**Last Updated**: June 20, 2026
**Version**: 1.0
**Java Version**: 21
**Spring Boot**: 3.3.0

