# DevOps Sandbox - Complete User Guide

## Table of Contents
1. [Getting Started](#getting-started)
2. [Admin Dashboard Guide](#admin-dashboard-guide)
3. [API Endpoints Reference](#api-endpoints-reference)
4. [Failure Simulation Scenarios](#failure-simulation-scenarios)
5. [Monitoring & Observability](#monitoring--observability)
6. [Testing Scenarios](#testing-scenarios)
7. [Troubleshooting](#troubleshooting)

---

## Getting Started

### Prerequisites
- Java 17 or higher
- Maven 3.6 or higher
- Web browser (Chrome, Firefox, Safari, Edge)

### Quick Setup
```bash
# Clone or download the project
cd devops-sandbox

# Build the application
mvn clean compile

# Run the application
mvn spring-boot:run

# Open your browser to:
# Admin Dashboard: http://localhost:8080
# API Base: http://localhost:8080/api/
```

---

## Admin Dashboard Guide

### Dashboard Overview
The admin dashboard is your control center for all DevOps experiments. It provides:
- Real-time status of all simulations
- Easy-to-use controls for toggling behaviors
- Visual feedback on system state
- Quick access to all features

### Navigation
- **Simulation Status Panel**: Shows current state of all simulations
- **Control Panels**: Individual controls for each simulation type
- **API Endpoints Panel**: Quick reference to available endpoints

---

## API Endpoints Reference

### Core Application Endpoints

#### 1. Root Endpoint
```
GET /
```
**Purpose**: Welcome message and application overview
**Use Case**: Health check, service discovery
**Example**:
```bash
curl http://localhost:8080/
```

#### 2. Health Check
```
GET /api/health
```
**Purpose**: Detailed health information
**Use Case**: Load balancer health checks, monitoring
**Example**:
```bash
curl http://localhost:8080/api/health
```

#### 3. Version Information
```
GET /api/version
```
**Purpose**: Application version and build info
**Use Case**: Deployment verification, service registry
**Example**:
```bash
curl http://localhost:8080/api/version
```

### Performance Testing Endpoints

#### 4. Slow Response Simulation
```
GET /api/slow?delayMs={milliseconds}
```
**Purpose**: Simulate slow network conditions
**Parameters**:
- `delayMs` (optional): Delay in milliseconds (default: 1000)

**Use Cases**:
- Timeout testing
- Performance monitoring
- User experience testing

**Examples**:
```bash
# Default 1 second delay
curl http://localhost:8080/api/slow

# Custom 5 second delay
curl http://localhost:8080/api/slow?delayMs=5000

# Very slow 30 second delay
curl http://localhost:8080/api/slow?delayMs=30000
```

#### 5. Error Simulation
```
GET /api/error?statusCode={http_code}
```
**Purpose**: Simulate various error conditions
**Parameters**:
- `statusCode` (optional): HTTP status code (default: 500)

**Use Cases**:
- Error handling testing
- Monitoring alert testing
- Client resilience testing

**Examples**:
```bash
# Default 500 error
curl http://localhost:8080/api/error

# 404 Not Found
curl http://localhost:8080/api/error?statusCode=404

# 503 Service Unavailable
curl http://localhost:8080/api/error?statusCode=503

# 400 Bad Request
curl http://localhost:8080/api/error?statusCode=400
```

#### 6. Load Generation
```
GET /api/load?durationMs={milliseconds}&intensity={1-10}
```
**Purpose**: Generate CPU and memory load
**Parameters**:
- `durationMs` (optional): Load duration in milliseconds (default: 5000)
- `intensity` (optional): Load intensity 1-10 (default: 5)

**Use Cases**:
- Resource monitoring
- Auto-scaling testing
- Performance benchmarking

**Examples**:
```bash
# Default 5 second load with intensity 5
curl http://localhost:8080/api/load

# Light load for 10 seconds
curl http://localhost:8080/api/load?durationMs=10000&intensity=2

# Heavy load for 30 seconds
curl http://localhost:8080/api/load?durationMs=30000&intensity=9
```

### Rate Limiting Endpoints

#### 7. Rate Limited Endpoint
```
GET /api/rate-limited
```
**Purpose**: Test rate limiting functionality
**Use Cases**:
- DDoS protection testing
- API management
- Client throttling

**Examples**:
```bash
# Single request
curl http://localhost:8080/api/rate-limited

# Multiple rapid requests (will hit rate limit)
for i in {1..20}; do curl http://localhost:8080/api/rate-limited; done
```

#### 8. Rate Limit Status
```
GET /api/rate-limit/status
```
**Purpose**: View rate limiting statistics
**Use Cases**:
- Rate limit monitoring
- Client behavior analysis

**Example**:
```bash
curl http://localhost:8080/api/rate-limit/status
```

#### 9. Reset Rate Limits
```
POST /api/rate-limit/reset?clientId={optional_client_id}
```
**Purpose**: Reset rate limits for testing
**Parameters**:
- `clientId` (optional): Specific client to reset (resets all if omitted)

**Examples**:
```bash
# Reset all rate limits
curl -X POST http://localhost:8080/api/rate-limit/reset

# Reset specific client
curl -X POST http://localhost:8080/api/rate-limit/reset?clientId=192.168.1.100
```

### External Dependency Simulation

#### 10. External Service Call
```
GET /api/call-external?serviceName={name}&timeoutMs={milliseconds}
```
**Purpose**: Simulate external service calls
**Parameters**:
- `serviceName` (optional): Service name (default: "external-service")
- `timeoutMs` (optional): Timeout in milliseconds (default: 5000)

**Use Cases**:
- Circuit breaker testing
- Service mesh testing
- Dependency monitoring

**Examples**:
```bash
# Default external service call
curl http://localhost:8080/api/call-external

# Custom service with timeout
curl http://localhost:8080/api/call-external?serviceName=payment-service&timeoutMs=2000
```

#### 11. Slow External Service
```
GET /api/call-external/slow?delayMs={milliseconds}
```
**Purpose**: Simulate slow external services
**Parameters**:
- `delayMs` (optional): Delay in milliseconds (default: 3000)

**Examples**:
```bash
# Default 3 second delay
curl http://localhost:8080/api/call-external/slow

# Very slow 10 second delay
curl http://localhost:8080/api/call-external/slow?delayMs=10000
```

#### 12. Failing External Service
```
GET /api/call-external/fail?failureRate={0.0-1.0}
```
**Purpose**: Simulate failing external services
**Parameters**:
- `failureRate` (optional): Failure rate 0.0-1.0 (default: 0.5)

**Examples**:
```bash
# 50% failure rate
curl http://localhost:8080/api/call-external/fail

# 90% failure rate
curl http://localhost:8080/api/call-external/fail?failureRate=0.9

# 10% failure rate
curl http://localhost:8080/api/call-external/fail?failureRate=0.1
```

#### 13. Circuit Breaker Simulation
```
GET /api/call-external/circuit-breaker
```
**Purpose**: Test circuit breaker patterns
**Use Cases**:
- Circuit breaker configuration
- Failure isolation testing

**Example**:
```bash
curl http://localhost:8080/api/call-external/circuit-breaker
```

### Item Management (CRUD Operations)

#### 14. List All Items
```
GET /api/items
```
**Purpose**: Retrieve all items
**Use Cases**:
- Data retrieval testing
- Pagination testing
- Performance testing

**Example**:
```bash
curl http://localhost:8080/api/items
```

#### 15. Get Item by ID
```
GET /api/items/{id}
```
**Purpose**: Retrieve specific item
**Use Cases**:
- Data lookup testing
- Caching testing
- Error handling

**Examples**:
```bash
# Get item with ID 1
curl http://localhost:8080/api/items/1

# Get non-existent item (will return 404)
curl http://localhost:8080/api/items/999
```

#### 16. Create New Item
```
POST /api/items
Content-Type: application/json
```
**Purpose**: Create new item
**Use Cases**:
- Data creation testing
- Validation testing
- Concurrency testing

**Example**:
```bash
curl -X POST http://localhost:8080/api/items \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Test Item",
    "description": "A test item for DevOps practice",
    "price": 99.99,
    "category": "Testing"
  }'
```

#### 17. Update Item
```
PUT /api/items/{id}
Content-Type: application/json
```
**Purpose**: Update existing item
**Use Cases**:
- Data modification testing
- Concurrency testing
- Validation testing

**Example**:
```bash
curl -X PUT http://localhost:8080/api/items/1 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Updated Item",
    "description": "Updated description",
    "price": 149.99,
    "category": "Updated"
  }'
```

#### 18. Delete Item
```
DELETE /api/items/{id}
```
**Purpose**: Delete item
**Use Cases**:
- Data cleanup testing
- Soft delete testing
- Cascade delete testing

**Example**:
```bash
curl -X DELETE http://localhost:8080/api/items/1
```

#### 19. Get Items by Category
```
GET /api/items/category/{category}
```
**Purpose**: Filter items by category
**Use Cases**:
- Filtering testing
- Search functionality testing
- Performance testing

**Example**:
```bash
curl http://localhost:8080/api/items/category/Testing
```

#### 20. Get Item Statistics
```
GET /api/items/stats
```
**Purpose**: Retrieve item service statistics
**Use Cases**:
- Monitoring
- Analytics
- Performance analysis

**Example**:
```bash
curl http://localhost:8080/api/items/stats
```

---

## Failure Simulation Scenarios

### Scenario 1: Memory Leak Detection

#### Objective
Learn to detect, monitor, and respond to memory leaks in production systems.

#### Steps

**1. Start Memory Leak Simulation**
- Open admin dashboard: http://localhost:8080
- In "Memory Leak Simulation" panel, click "Start Memory Leak"
- Watch the "Memory Allocations" counter increase

**2. Monitor Memory Usage**
```bash
# Check memory stats via API
curl http://localhost:8080/api/items/stats

# Monitor JVM metrics
curl http://localhost:8080/actuator/prometheus | grep jvm_memory
```

**3. Observe Effects**
- Memory usage gradually increases
- Garbage collection becomes less effective
- Application performance degrades
- Eventually OutOfMemoryError occurs

**4. Practice Response**
- Set up memory usage alerts
- Practice incident response procedures
- Test memory monitoring tools
- Practice capacity planning

**5. Stop Simulation**
- Click "Stop Memory Leak" in admin dashboard
- Monitor memory recovery

#### What to Learn
- Memory monitoring techniques
- OOM detection and alerting
- Incident response procedures
- Capacity planning strategies

### Scenario 2: Error Rate Monitoring

#### Objective
Practice error handling, monitoring, and incident response.

#### Steps

**1. Configure Error Injection**
- In admin dashboard, set error rate to 0.3 (30%)
- Click "Set Error Rate"

**2. Generate Errors**
```bash
# Make multiple requests to trigger errors
for i in {1..20}; do
  curl http://localhost:8080/api/error
  sleep 1
done
```

**3. Monitor Error Rates**
```bash
# Check error metrics
curl http://localhost:8080/actuator/prometheus | grep error

# Monitor application logs
tail -f logs/devops-sandbox.log | grep ERROR
```

**4. Practice Response**
- Set up error rate alerts
- Practice incident response
- Test error handling procedures
- Practice root cause analysis

**5. Reset Error Rate**
- Set error rate back to 0.0
- Verify system returns to normal

#### What to Learn
- Error monitoring and alerting
- Incident response procedures
- Error handling patterns
- Root cause analysis techniques

### Scenario 3: Performance Degradation

#### Objective
Learn performance monitoring, capacity planning, and optimization.

#### Steps

**1. Set High Latency**
- In admin dashboard, set latency to 5000ms
- Click "Set Latency"

**2. Test Performance Impact**
```bash
# Test slow endpoint
time curl http://localhost:8080/api/slow

# Test normal endpoint with injected latency
time curl http://localhost:8080/api/items
```

**3. Monitor Performance Metrics**
```bash
# Check response time metrics
curl http://localhost:8080/actuator/prometheus | grep http_server_requests

# Monitor system resources
curl http://localhost:8080/api/health
```

**4. Practice Response**
- Set up latency alerts
- Practice performance troubleshooting
- Test capacity planning
- Practice optimization techniques

**5. Reset Latency**
- Set latency back to 0ms
- Verify performance returns to normal

#### What to Learn
- Performance monitoring
- Capacity planning
- Performance optimization
- Troubleshooting techniques

### Scenario 4: Thread Pool Exhaustion

#### Objective
Understand thread management, capacity planning, and resource monitoring.

#### Steps

**1. Start Thread Exhaustion**
- In admin dashboard, click "Start Thread Exhaustion"
- Monitor the "Blocking Threads Count"

**2. Test Thread Pool Impact**
```bash
# Make concurrent requests to exhaust thread pool
for i in {1..50}; do
  curl http://localhost:8080/api/items &
done
wait
```

**3. Monitor Thread Usage**
```bash
# Check thread metrics
curl http://localhost:8080/actuator/prometheus | grep jvm_threads

# Get thread dump
curl http://localhost:8080/actuator/threaddump
```

**4. Practice Response**
- Set up thread pool alerts
- Practice capacity planning
- Test thread monitoring tools
- Practice resource optimization

**5. Stop Thread Exhaustion**
- Click "Stop Thread Exhaustion"
- Monitor thread recovery

#### What to Learn
- Thread pool monitoring
- Capacity planning
- Resource optimization
- Thread debugging techniques

### Scenario 5: Deadlock Detection

#### Objective
Learn deadlock detection, thread debugging, and system monitoring.

#### Steps

**1. Create Deadlock**
- In admin dashboard, click "Create Deadlock"
- Monitor the deadlock status

**2. Observe System Behavior**
```bash
# Check if system becomes unresponsive
curl http://localhost:8080/api/health

# Get thread dump to see deadlock
curl http://localhost:8080/actuator/threaddump
```

**3. Practice Detection**
- Use thread dump analysis
- Practice deadlock detection tools
- Learn thread debugging techniques
- Practice system monitoring

**4. Wait for Auto-Resolution**
- Deadlock auto-resolves after 30 seconds
- Monitor system recovery

#### What to Learn
- Deadlock detection techniques
- Thread debugging
- System monitoring
- Thread dump analysis

### Scenario 6: Log Flooding

#### Objective
Practice log aggregation, storage management, and log monitoring.

#### Steps

**1. Start Log Flooding**
- In admin dashboard, click "Start Log Flood"
- Monitor the "Log Messages" counter

**2. Observe Log Generation**
```bash
# Monitor log file growth
tail -f logs/devops-sandbox.log

# Check log file size
ls -lh logs/devops-sandbox.log
```

**3. Practice Log Management**
- Set up log rotation
- Practice log aggregation
- Test log storage limits
- Practice log monitoring

**4. Stop Log Flooding**
- Click "Stop Log Flood"
- Monitor log generation return to normal

#### What to Learn
- Log aggregation techniques
- Log storage management
- Log monitoring and alerting
- Log rotation strategies

### Scenario 7: Metric Spikes

#### Objective
Learn metric monitoring, alerting, and threshold management.

#### Steps

**1. Start Metric Spike**
- In admin dashboard, click "Start Metric Spike"
- Monitor the "Metric Spike Value"

**2. Observe Metric Behavior**
```bash
# Check custom metrics
curl http://localhost:8080/actuator/prometheus | grep failure_simulation_metric_spike

# Monitor metric growth
watch -n 1 'curl -s http://localhost:8080/actuator/prometheus | grep failure_simulation_metric_spike'
```

**3. Practice Alerting**
- Set up metric alerts
- Practice threshold configuration
- Test notification systems
- Practice alert management

**4. Stop Metric Spike**
- Click "Stop Metric Spike"
- Monitor metric return to baseline

#### What to Learn
- Metric monitoring techniques
- Alert configuration
- Threshold management
- Notification systems

---

## Monitoring & Observability

### Prometheus Metrics

#### Application Metrics
```bash
# HTTP request metrics
curl http://localhost:8080/actuator/prometheus | grep http_server_requests

# JVM memory metrics
curl http://localhost:8080/actuator/prometheus | grep jvm_memory

# JVM thread metrics
curl http://localhost:8080/actuator/prometheus | grep jvm_threads

# Garbage collection metrics
curl http://localhost:8080/actuator/prometheus | grep jvm_gc
```

#### Custom Metrics
```bash
# Failure simulation metrics
curl http://localhost:8080/actuator/prometheus | grep failure_simulation

# Item service metrics
curl http://localhost:8080/actuator/prometheus | grep item_service

# Rate limiting metrics
curl http://localhost:8080/actuator/prometheus | grep rate_limit
```

### Health Checks

#### Basic Health Check
```bash
curl http://localhost:8080/api/health
```

#### Detailed Health Information
```bash
curl http://localhost:8080/actuator/health
```

### Logging

#### View Application Logs
```bash
# Real-time log monitoring
tail -f logs/devops-sandbox.log

# Search for specific patterns
grep "ERROR" logs/devops-sandbox.log

# Search by correlation ID
grep "req-12345678" logs/devops-sandbox.log
```

#### Log Analysis
```bash
# Count log levels
grep -c "ERROR" logs/devops-sandbox.log
grep -c "WARN" logs/devops-sandbox.log
grep -c "INFO" logs/devops-sandbox.log

# Analyze response times
grep "duration" logs/devops-sandbox.log | awk '{print $NF}' | sort -n
```

---

## Testing Scenarios

### Load Testing

#### Basic Load Test
```bash
# Simple load test with curl
for i in {1..100}; do
  curl http://localhost:8080/api/items &
done
wait
```

#### Advanced Load Testing with Apache Bench
```bash
# Install Apache Bench (if not available)
# Ubuntu/Debian: sudo apt-get install apache2-utils
# macOS: brew install httpd
# Windows: Download from Apache website

# Basic load test
ab -n 1000 -c 10 http://localhost:8080/api/items

# Load test with different endpoints
ab -n 500 -c 5 http://localhost:8080/api/slow
ab -n 500 -c 5 http://localhost:8080/api/error
```

### Stress Testing

#### Memory Stress Test
```bash
# Start memory leak simulation
curl -X POST http://localhost:8080/api/simulation/memory-leak/start

# Monitor memory usage
watch -n 1 'curl -s http://localhost:8080/api/items/stats | jq .data.memoryUsage'
```

#### CPU Stress Test
```bash
# Generate CPU load
curl http://localhost:8080/api/load?durationMs=30000&intensity=9

# Monitor CPU usage
top -p $(pgrep -f "devops-sandbox")
```

### Chaos Engineering

#### Random Failure Injection
```bash
# Set random error rate
curl -X POST "http://localhost:8080/api/simulation/error-rate?errorRate=0.2"

# Set random latency
curl -X POST "http://localhost:8080/api/simulation/latency?latencyMs=2000"

# Test system resilience
for i in {1..50}; do
  curl http://localhost:8080/api/items
  sleep 0.5
done
```

#### Service Degradation Testing
```bash
# Gradually increase latency
for delay in 100 500 1000 2000 5000; do
  curl -X POST "http://localhost:8080/api/simulation/latency?latencyMs=$delay"
  echo "Testing with ${delay}ms latency"
  time curl http://localhost:8080/api/items
  sleep 2
done
```

---

## Troubleshooting

### Common Issues

#### Application Won't Start
```bash
# Check Java version
java -version

# Check port availability
netstat -an | grep 8080

# Check application logs
tail -f logs/devops-sandbox.log
```

#### Admin Dashboard Not Loading
```bash
# Check if application is running
curl http://localhost:8080/api/health

# Check browser console for errors
# Open browser developer tools (F12)

# Check CORS settings
curl -H "Origin: http://localhost:3000" http://localhost:8080/api/health
```

#### API Endpoints Not Responding
```bash
# Check application status
curl http://localhost:8080/api/health

# Check specific endpoint
curl -v http://localhost:8080/api/items

# Check for rate limiting
curl http://localhost:8080/api/rate-limit/status
```

#### Memory Issues
```bash
# Check memory usage
curl http://localhost:8080/api/items/stats

# Get heap dump
curl http://localhost:8080/actuator/heapdump -o heapdump.hprof

# Check JVM metrics
curl http://localhost:8080/actuator/prometheus | grep jvm_memory
```

#### Performance Issues
```bash
# Check response times
curl http://localhost:8080/actuator/prometheus | grep http_server_requests

# Get thread dump
curl http://localhost:8080/actuator/threaddump

# Check system resources
curl http://localhost:8080/api/health
```

### Debugging Commands

#### System Information
```bash
# Application info
curl http://localhost:8080/actuator/info

# Environment variables
curl http://localhost:8080/actuator/env

# Configuration properties
curl http://localhost:8080/actuator/configprops

# Spring beans
curl http://localhost:8080/actuator/beans
```

#### Performance Analysis
```bash
# Thread dump
curl http://localhost:8080/actuator/threaddump

# Memory dump
curl http://localhost:8080/actuator/heapdump -o heapdump.hprof

# Metrics
curl http://localhost:8080/actuator/metrics
```

### Best Practices

#### Monitoring Setup
1. Set up Prometheus to scrape metrics
2. Configure Grafana dashboards
3. Set up log aggregation (ELK stack)
4. Configure alerting rules
5. Set up distributed tracing

#### Testing Strategy
1. Start with basic functionality tests
2. Progress to failure simulation tests
3. Practice incident response procedures
4. Test monitoring and alerting
5. Practice capacity planning

#### Security Considerations
1. Use rate limiting in production
2. Implement proper authentication
3. Monitor for security events
4. Practice security incident response
5. Test security monitoring tools

---

## Conclusion

This user guide provides comprehensive documentation for using the DevOps Sandbox application. Use it as a reference for:

- Understanding all available features
- Learning DevOps practices through hands-on experimentation
- Practicing incident response procedures
- Testing monitoring and alerting systems
- Developing troubleshooting skills

Remember: The goal is to learn by doing. Don't be afraid to break things - that's how you learn to fix them in production!

For additional help, refer to the main README.md file or check the application logs for detailed error information.
