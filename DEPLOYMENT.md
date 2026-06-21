# Deployment Guide

## Pre-Deployment Checklist

- [ ] All tests pass: `mvn clean test`
- [ ] Code quality checks passed
- [ ] Security audit completed
- [ ] Performance benchmarks acceptable
- [ ] Documentation updated
- [ ] Environment-specific configs prepared
- [ ] API contracts defined
- [ ] External dependencies verified
- [ ] Backup and recovery plans documented
- [ ] Monitoring and alerting configured

## Build Process

### Local Build
```bash
# Clean and compile
mvn clean compile

# Run tests
mvn clean test

# Build JAR (with tests)
mvn clean package

# Build JAR (skip tests)
mvn clean package -DskipTests

# Build with profiles
mvn clean package -Pprod

# Verify build
java -jar target/PaymentRouter-1.0-SNAPSHOT.jar --version
```

### CI/CD Pipeline

**GitHub Actions Example**:
```yaml
name: Build & Deploy

on:
  push:
    branches: [main]
  pull_request:
    branches: [main]

jobs:
  build:
    runs-on: ubuntu-latest
    
    steps:
    - uses: actions/checkout@v2
    
    - name: Set up JDK 21
      uses: actions/setup-java@v2
      with:
        java-version: '21'
        distribution: 'temurin'
    
    - name: Build with Maven
      run: mvn clean package
    
    - name: Upload artifacts
      uses: actions/upload-artifact@v2
      with:
        name: payment-router-jar
        path: target/PaymentRouter-*.jar
```

## Docker Deployment

### Dockerfile
```dockerfile
# Multi-stage build for smaller image
FROM maven:3.8.1-openjdk-21 AS builder
WORKDIR /app
COPY . .
RUN mvn clean package -DskipTests

FROM openjdk:21-slim
WORKDIR /app
COPY --from=builder /app/target/PaymentRouter-*.jar app.jar

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=5s --retries=3 \
  CMD java -cp app.jar org.springframework.boot.loader.JarLauncher \
  --server.port=8080 \
  --management.endpoints.web.exposure.include=health \
  || exit 1

EXPOSE 8080

# Run with optimizations for Java 21
ENTRYPOINT ["java", \
  "-XX:+UseG1GC", \
  "-XX:MaxGCPauseMillis=200", \
  "-Dspring.profiles.active=prod", \
  "-jar", "app.jar"]
```

### Build Docker Image
```bash
# Build
docker build -t payment-router:1.0 .

# Run
docker run -p 8080:8080 \
  -e JWT_SECRET=your-secret \
  -e SPRING_PROFILES_ACTIVE=prod \
  payment-router:1.0

# Run with volume for logs
docker run -p 8080:8080 \
  -v ./logs:/app/logs \
  -e JWT_SECRET=your-secret \
  payment-router:1.0
```

## Kubernetes Deployment

### Deployment YAML
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: payment-router
  namespace: payment-services
  labels:
    app: payment-router
    version: v1
spec:
  replicas: 3
  strategy:
    type: RollingUpdate
    rollingUpdate:
      maxSurge: 1
      maxUnavailable: 0
  selector:
    matchLabels:
      app: payment-router
  template:
    metadata:
      labels:
        app: payment-router
    spec:
      serviceAccountName: payment-router
      containers:
      - name: payment-router
        image: payment-router:1.0
        imagePullPolicy: IfNotPresent
        ports:
        - containerPort: 8080
          name: http
          protocol: TCP
        env:
        - name: SPRING_PROFILES_ACTIVE
          value: "prod"
        - name: JWT_SECRET
          valueFrom:
            secretKeyRef:
              name: payment-secrets
              key: jwt-secret
        - name: OAUTH2_CLIENT_SECRET
          valueFrom:
            secretKeyRef:
              name: payment-secrets
              key: oauth2-secret
        resources:
          requests:
            memory: "512Mi"
            cpu: "250m"
          limits:
            memory: "1Gi"
            cpu: "500m"
        livenessProbe:
          httpGet:
            path: /actuator/health/liveness
            port: 8080
          initialDelaySeconds: 20
          periodSeconds: 10
        readinessProbe:
          httpGet:
            path: /actuator/health/readiness
            port: 8080
          initialDelaySeconds: 10
          periodSeconds: 5
        volumeMounts:
        - name: logs
          mountPath: /app/logs
      volumes:
      - name: logs
        emptyDir: {}
```

### Service YAML
```yaml
apiVersion: v1
kind: Service
metadata:
  name: payment-router
  namespace: payment-services
spec:
  type: ClusterIP
  ports:
  - port: 8080
    targetPort: 8080
    protocol: TCP
    name: http
  selector:
    app: payment-router
```

### Ingress YAML
```yaml
apiVersion: networking.k8s.io/v1
kind: Ingress
metadata:
  name: payment-router
  namespace: payment-services
  annotations:
    cert-manager.io/cluster-issuer: "letsencrypt-prod"
spec:
  ingressClassName: nginx
  tls:
  - hosts:
    - api.payment.example.com
    secretName: payment-router-tls
  rules:
  - host: api.payment.example.com
    http:
      paths:
      - path: /
        pathType: Prefix
        backend:
          service:
            name: payment-router
            port:
              number: 8080
```

### Deploy to Kubernetes
```bash
# Create namespace
kubectl create namespace payment-services

# Create secrets
kubectl create secret generic payment-secrets \
  --from-literal=jwt-secret=your-secret \
  --from-literal=oauth2-secret=your-oauth-secret \
  -n payment-services

# Deploy
kubectl apply -f deployment.yaml
kubectl apply -f service.yaml
kubectl apply -f ingress.yaml

# Verify deployment
kubectl get pods -n payment-services
kubectl logs -f deployment/payment-router -n payment-services

# Check status
kubectl describe pod <pod-name> -n payment-services
```

## Environment Configuration

### Development Environment
```properties
spring.profiles.active=dev
logging.level.root=DEBUG
security.cors.allowed-origins=http://localhost:3000,http://localhost:8080
```

### Staging Environment
```properties
spring.profiles.active=staging
logging.level.root=INFO
security.cors.allowed-origins=https://staging.payment.example.com
```

### Production Environment
```properties
spring.profiles.active=prod
logging.level.root=WARN
security.cors.allowed-origins=https://api.payment.example.com
```

## Database Setup

### Initialize Database Schema
```sql
CREATE TABLE api_credentials (
  id UUID PRIMARY KEY,
  partner_id VARCHAR(255) NOT NULL UNIQUE,
  auth_type VARCHAR(50) NOT NULL,
  api_key VARCHAR(500),
  client_id VARCHAR(500),
  client_secret VARCHAR(500),
  jwt_secret VARCHAR(1000),
  hmac_secret VARCHAR(500),
  public_key TEXT,
  private_key TEXT,
  active BOOLEAN DEFAULT true,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE webhook_events (
  id UUID PRIMARY KEY,
  event_id VARCHAR(255) NOT NULL UNIQUE,
  source VARCHAR(255) NOT NULL,
  event_type VARCHAR(100) NOT NULL,
  payload JSONB NOT NULL,
  signature VARCHAR(1000),
  verified BOOLEAN DEFAULT false,
  received_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  processed_at TIMESTAMP
);

CREATE TABLE api_request_log (
  id UUID PRIMARY KEY,
  request_id VARCHAR(255) NOT NULL UNIQUE,
  partner_id VARCHAR(255) NOT NULL,
  endpoint VARCHAR(500) NOT NULL,
  method VARCHAR(10) NOT NULL,
  status_code INT,
  execution_time_ms INT,
  success BOOLEAN,
  request_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  response_at TIMESTAMP
);

CREATE INDEX idx_webhook_source ON webhook_events(source);
CREATE INDEX idx_webhook_event_type ON webhook_events(event_type);
CREATE INDEX idx_request_partner ON api_request_log(partner_id);
CREATE INDEX idx_request_time ON api_request_log(request_at);
```

## Backup & Recovery

### Automated Backups
```bash
# Daily backup script
#!/bin/bash
DATE=$(date +%Y%m%d_%H%M%S)
BACKUP_DIR="/backups"

# Backup database
pg_dump -Fc payment_router_db > $BACKUP_DIR/db_$DATE.sql.gz

# Backup configs
tar -czf $BACKUP_DIR/configs_$DATE.tar.gz /etc/payment-router/

# Upload to S3
aws s3 cp $BACKUP_DIR/db_$DATE.sql.gz s3://backups/payment-router/
aws s3 cp $BACKUP_DIR/configs_$DATE.tar.gz s3://backups/payment-router/

# Cleanup old backups (keep 30 days)
find $BACKUP_DIR -name "db_*.sql.gz" -mtime +30 -delete
```

### Recovery Process
```bash
# Restore database from backup
pg_restore -Fc /backups/db_20260620_120000.sql.gz | psql payment_router_db

# Restore configurations
tar -xzf /backups/configs_20260620_120000.tar.gz

# Restart application
systemctl restart payment-router
```

## Monitoring & Logging

### Setup Prometheus
```bash
# Install Prometheus
wget https://github.com/prometheus/prometheus/releases/download/v2.30.0/prometheus-2.30.0.linux-amd64.tar.gz
tar xvfz prometheus-2.30.0.linux-amd64.tar.gz

# Configure prometheus.yml
global:
  scrape_interval: 15s
scrape_configs:
  - job_name: 'payment-router'
    metrics_path: '/actuator/prometheus'
    static_configs:
      - targets: ['localhost:8080']
```

### Setup ELK Stack
```bash
# Docker Compose for ELK
docker-compose up -d elasticsearch kibana logstash

# Configure logstash to ship logs
output {
  elasticsearch {
    hosts => ["elasticsearch:9200"]
    index => "payment-router-%{+YYYY.MM.dd}"
  }
}
```

## Health Check & Verification

### Pre-Deployment Tests
```bash
# Health check
curl -X GET http://localhost:8080/actuator/health

# Metrics
curl -X GET http://localhost:8080/actuator/metrics

# API integration test
curl -X POST http://localhost:8080/api/v1/integration/execute \
  -H "Content-Type: application/json" \
  -d '{"apiEndpoint": "https://jsonplaceholder.typicode.com/posts/1", ...}'

# Webhook test
curl -X POST http://localhost:8080/api/v1/webhooks/receive \
  -H "X-Partner-Id: test" \
  -d '{...}'
```

### Load Testing
```bash
# Using Apache Bench
ab -n 1000 -c 10 http://localhost:8080/api/v1/integration/health

# Using JMeter
jmeter -n -t test_plan.jmx -l results.jtl

# Using Gatling
gatling.sh -m -rd "comment" -rf <report_folder> -s YourScenario
```

## Rollback Plan

### Quick Rollback
```bash
# Kubernetes rollback
kubectl rollout history deployment/payment-router -n payment-services
kubectl rollout undo deployment/payment-router -n payment-services

# Docker rollback
docker run -p 8080:8080 payment-router:1.0.0  # Previous version
```

### Data Consistency Check
```bash
# Verify webhook processing
SELECT COUNT(*) FROM webhook_events WHERE verified = true;

# Check API logs
SELECT COUNT(*) FROM api_request_log WHERE success = true;

# Validate credentials
SELECT COUNT(*) FROM api_credentials WHERE active = true;
```

## Post-Deployment

1. **Verify Deployment**
   - Check all pods are running
   - Verify endpoints are responding
   - Check logs for errors

2. **Monitor Metrics**
   - API response times
   - Error rates
   - Circuit breaker states
   - Rate limiter activity

3. **Run Smoke Tests**
   - Test all critical API endpoints
   - Verify webhook processing
   - Check integration with partners

4. **Document Issues**
   - Known issues
   - Workarounds
   - Resolution steps

5. **Update Runbooks**
   - Operational procedures
   - Troubleshooting guides
   - Escalation paths

