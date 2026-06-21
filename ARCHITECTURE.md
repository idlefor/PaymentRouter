# Architecture & Design Patterns

## System Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                    External Partners & Providers                │
│  (Payment Gateways, KYC/Compliance, Operations, Settlements)   │
└────────────────────┬────────────────────────────────────────────┘
                     │
        ┌────────────┴──────────────┐
        │                           │
        │ HTTPS API Calls    Webhooks
        │                           │
┌───────▼────────────────────────────▼────────────────────────────┐
│                    API Gateway Layer                            │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │ • Request Routing & Filtering                            │  │
│  │ • Authentication & Authorization                         │  │
│  │ • Rate Limiting & Traffic Management                     │  │
│  │ • Request/Response Logging                               │  │
│  └──────────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────────┘
                            │
        ┌───────────────────┼───────────────────┐
        │                   │                   │
┌───────▼────────┐  ┌───────▼────────┐  ┌──────▼─────────┐
│ Integration    │  │ Webhook        │  │ Monitoring &   │
│ Service        │  │ Handler        │  │ Observability  │
│                │  │                │  │                │
│ • API Routing  │  │ • Event        │  │ • Metrics      │
│ • Resilience   │  │   Verification │  │ • Logging      │
│ • Auth         │  │ • Event        │  │ • Dashboards   │
│ • Retry/CB     │  │   Routing      │  │ • Alerts       │
└────────────────┘  └────────────────┘  └────────────────┘
        │                   │                   │
        └───────────────────┼───────────────────┘
                            │
        ┌───────────────────┼───────────────────┐
        │                   │                   │
┌───────▼────────────┐ ┌────▼─────────┐ ┌─────▼──────────┐
│ Security & Auth    │ │ Data Layer   │ │ Configuration  │
│ Service            │ │              │ │ & Properties   │
│                    │ │ • JWT Tokens │ │                │
│ • JWT Generation   │ │ • Credentials│ │ • Resilience   │
│ • OAuth2 Support   │ │ • Events     │ │ • Security     │
│ • HMAC Signing     │ │ • Webhooks   │ │ • Partners     │
│ • RSA Verification │ │              │ │                │
│ • Basic Auth       │ └──────────────┘ └────────────────┘
└────────────────────┘
```

## Core Design Patterns

### 1. Circuit Breaker Pattern

**Purpose**: Prevents cascading failures when external services are down

**Implementation**: Resilience4j CircuitBreaker

**States**:
- **CLOSED**: Normal operation, requests pass through
- **OPEN**: Failures exceed threshold, fast-fail responses
- **HALF_OPEN**: Testing if service recovered, limited requests

**Configuration**:
```
Failure Rate Threshold: 50%
Slow Call Rate: 50%
Half-Open Calls: 5
Open Duration: 30 seconds
```

**Fallback Strategy**: Returns 503 response when open

```java
@CircuitBreaker(name = "apiIntegration", fallbackMethod = "fallbackApiCall")
public ApiResponseDto executeApiRequest(ApiRequestDto request) { ... }

public ApiResponseDto fallbackApiCall(ApiRequestDto request, Exception e) {
    return ApiResponseDto.builder()
        .statusCode(503)
        .statusMessage("Service Unavailable - Circuit breaker is open")
        .build();
}
```

### 2. Retry Pattern

**Purpose**: Handles transient failures automatically

**Configuration**:
- Max Attempts: 3
- Initial Backoff: 500ms
- Multiplier: 2x (exponential)

**Retry Conditions**:
- Transient network errors
- Timeout exceptions
- NOT for business logic errors (4xx HTTP responses)

```java
@Retry(name = "apiIntegration")
public ApiResponseDto executeApiRequest(ApiRequestDto request) { ... }
```

### 3. Rate Limiter Pattern

**Purpose**: Prevents API overload and ensures fair usage

**Configuration**:
- Limit: 100 requests/second
- Timeout: 5 seconds
- Per-partner customization supported

**Usage**:
```java
@RateLimiter(name = "apiIntegration")
public ApiResponseDto executeApiRequest(ApiRequestDto request) { ... }
```

### 4. Time Limiter Pattern

**Purpose**: Prevents hanging/stuck requests

**Configuration**:
- Timeout: 10 seconds
- Cancel Future: True (forcefully cancel)

```java
@TimeLimiter(name = "apiIntegration")
public ApiResponseDto executeApiRequest(ApiRequestDto request) { ... }
```

### 5. Strategy Pattern (Authentication)

**Purpose**: Support multiple authentication mechanisms

**Implementations**:
- JWT Token Generation
- OAuth2 Token Retrieval
- HMAC Signature Generation/Verification
- RSA Signature Generation/Verification
- Basic Authentication
- API Key Management

```java
switch (credentials.getAuthType().toUpperCase()) {
    case "JWT":
        headers.setBearerAuth(authenticationService.generateJwtToken(...));
        break;
    case "OAUTH2":
        headers.setBearerAuth(getOAuth2Token(...));
        break;
    case "HMAC":
        // Add signature to headers
        break;
    case "RSA":
        // Add RSA signature
        break;
}
```

### 6. Observer Pattern (Event-Driven)

**Purpose**: Route webhook events to appropriate handlers

**Implementation**:
```java
public void routeWebhookEvent(WebhookEventDto event) {
    switch (event.getEventType()) {
        case "payment.success":
            handlePaymentSuccess(event);
            break;
        case "payment.failed":
            handlePaymentFailure(event);
            break;
        case "reconciliation":
            handleReconciliation(event);
            break;
    }
}
```

### 7. Decorator Pattern (Security)

**Purpose**: Add security layers without modifying core logic

**Layers**:
- CORS validation
- Authentication/Authorization
- Request validation
- Security headers

### 8. Adapter Pattern

**Purpose**: Abstract external API differences

**Implementation**: `ApiIntegrationService` adapts different API formats to unified `ApiResponseDto`

## Request Flow

### API Integration Flow

```
1. Client Request
   │
   ├─> Receive via REST Controller
   │
2. Build Request
   │
   ├─> Generate request ID
   ├─> Resolve partner credentials
   └─> Build HTTP headers with auth
   │
3. Apply Resilience Patterns (in order)
   │
   ├─> Rate Limiter (check if allowed)
   ├─> Time Limiter (set timeout)
   ├─> Circuit Breaker (check if open)
   │   ├─> If OPEN: return fallback response
   │   └─> If CLOSED/HALF_OPEN: proceed
   │
4. Execute Request
   │
   ├─> Retry Logic (up to 3 times)
   │   ├─> Build HTTP request
   │   ├─> Set authentication headers
   │   ├─> Execute via RestTemplate
   │   └─> On transient error: retry
   │
5. Collect Metrics
   │
   ├─> Record execution time
   ├─> Record success/failure
   ├─> Update gauges
   └─> Increment counters
   │
6. Return Response
   │
   └─> Format as ApiResponseDto
```

### Webhook Processing Flow

```
1. External Partner sends Webhook
   │
   ├─> POST /api/v1/webhooks/receive
   │
2. Receive & Parse
   │
   ├─> Extract event ID
   ├─> Parse payload
   └─> Extract headers
   │
3. Signature Verification
   │
   ├─> Get partner credentials
   ├─> Determine signature method (HMAC/RSA)
   ├─> Recompute signature
   └─> Compare (constant-time)
   │
4. Route Event
   │
   ├─> Extract event type
   ├─> Call appropriate handler
   │   ├─> handlePaymentSuccess()
   │   ├─> handlePaymentFailure()
   │   ├─> handleReconciliation()
   │   └─> etc.
   │
5. Respond to Partner
   │
   ├─> Return 200 OK with event ID
   └─> Partner can retry if needed
   │
6. Async Processing (optional)
   │
   ├─> Queue for background processing
   ├─> Update business state
   └─> Send callbacks to other systems
```

## Error Handling Strategy

### Resilience Layers

```
Request
  │
  ├─> Circuit Breaker Fallback (503)
  │   │
  │   └─> Rate Limit Exceeded (429)
  │       │
  │       └─> Time Limit Exceeded (504)
  │           │
  │           └─> Retry Logic
  │               │
  │               ├─> Success: Return response
  │               ├─> Transient Error: Retry
  │               └─> Permanent Error: Error response
  │
  └─> Global Exception Handler
      │
      ├─> Validation Error (400)
      ├─> Authentication Error (401)
      ├─> Authorization Error (403)
      ├─> Not Found (404)
      ├─> Conflict (409)
      ├─> Rate Limited (429)
      └─> Server Error (500)
```

## Security Model

### Authentication Methods Hierarchy

```
Strong Security (Recommended for sensitive operations)
  │
  ├─> RSA Signature Verification
  │   (Asymmetric, non-repudiation)
  │
  ├─> OAuth2 with Authorization Code
  │   (Industry standard, access token + refresh)
  │
├─ JWT with Expiration
  │ (Symmetric, stateless, short-lived)
  │
  ├─> HMAC with Secret
  │   (Symmetric, simple signature verification)
  │
  └─> API Key + Basic Auth
      (Weakest, use over HTTPS only)
```

### Webhook Security

```
1. Signature Verification
   │
   ├─> Extract signature from header
   ├─> Recompute using partner secret
   └─> Constant-time comparison
   │
2. Timestamp Validation (optional)
   │
   ├─> Check event timestamp
   └─> Reject if older than threshold
   │
3. Event ID Tracking
   │
   ├─> Store processed event IDs
   └─> Reject duplicates
   │
4. Source Validation
   │
   ├─> Verify sender IP (optional)
   └─> Validate partner credentials
```

## Monitoring Strategy

### Metrics Collection Points

```
1. Request Level
   ├─> Request arrival
   ├─> Authentication check
   ├─> Rate limit check
   └─> Execution time

2. Service Level
   ├─> Circuit breaker state changes
   ├─> Retry attempts
   ├─> Timeout events
   └─> Success/failure rates

3. Partner Level
   ├─> Per-partner error rates
   ├─> Per-partner latency
   ├─> Per-partner throughput
   └─> Per-partner success rate

4. System Level
   ├─> Active connections
   ├─> Thread pool utilization
   ├─> Memory usage
   └─> GC events
```

### Alert Conditions

```
Critical:
  - Circuit breaker OPEN > 5 minutes
  - Error rate > 50%
  - Latency p99 > 30 seconds

Warning:
  - Error rate > 10%
  - Latency p95 > 10 seconds
  - Rate limit hits > 10% of limit

Info:
  - Rate limit approaching
  - Retry attempts > threshold
  - Webhook verification failures
```

## Scalability Considerations

### Horizontal Scaling

```
Load Balancer
  │
  ├─> Instance 1 (Port 8080)
  ├─> Instance 2 (Port 8081)
  └─> Instance N (Port 808N)
  
Shared Resources:
  ├─> Distributed Rate Limiter (Redis)
  ├─> Shared Credentials Store (Vault)
  ├─> Distributed Tracing (Jaeger)
  └─> Centralized Logging (ELK)
```

### Performance Optimization

```
1. Connection Pooling
   ├─> HTTP connection pool
   ├─> Database connection pool
   └─> Thread pool sizing

2. Caching Strategy
   ├─> Credential caching (with TTL)
   ├─> Response caching (if applicable)
   └─> Rate limit state caching

3. Async Processing
   ├─> Webhook processing
   ├─> Event publishing
   └─> Metrics collection
```

## Testing Strategy

### Unit Tests
- Service layer logic
- Authentication mechanisms
- Error handling

### Integration Tests
- API endpoint behavior
- Webhook verification
- Resilience pattern application

### Performance Tests
- Load testing with high request volume
- Circuit breaker stress testing
- Rate limiter validation

## Future Enhancements

1. **Distributed Tracing**
   - Spring Cloud Sleuth integration
   - Jaeger/Zipkin backend

2. **Advanced Caching**
   - Spring Cache abstraction
   - Redis/Memcached integration

3. **Event Sourcing**
   - Kafka integration for event streaming
   - Event replay capability

4. **GraphQL Support**
   - GraphQL endpoint for flexible queries
   - Federation support

5. **Multi-tenancy**
   - Tenant isolation
   - Per-tenant configurations
   - Separate credential stores

