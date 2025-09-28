# DevOps Sandbox Application

A self-contained web application designed for hands-on experimentation with DevOps, CI/CD, observability, monitoring, APM, logging, and resilience engineering practices.

## 🎯 What is this?

This application is a **learning laboratory** that simulates real-world production scenarios so you can practice DevOps skills without affecting actual systems. It's like a flight simulator for DevOps engineers!

### Why does this exist?

- **Learn by doing**: Practice DevOps skills on a real application
- **Safe experimentation**: Test monitoring, alerting, and failure handling without risk
- **Real-world scenarios**: Simulate actual production issues and learn how to respond
- **Complete observability**: Built-in metrics, logging, and tracing for monitoring practice

## 🚀 Quick Start

### Prerequisites

- **Java 17** or higher
- **Maven 3.6** or higher
- **Web browser** (for the admin dashboard)

### Build and Run

1. **Clone or download** this project to your local machine

2. **Build the application**:
   ```bash
   mvn clean compile
   ```

3. **Run the application**:
   ```bash
   mvn spring-boot:run
   ```

4. **Open your browser** and go to:
   - **Admin Dashboard**: http://localhost:8080
   - **API Documentation**: http://localhost:8080/api/
   - **Health Check**: http://localhost:8080/api/health
   - **Metrics**: http://localhost:8080/actuator/prometheus

That's it! The application is now running and ready for experimentation.

## 📚 What You Can Learn

### 1. **Monitoring & Observability**
- Set up Prometheus metrics collection
- Create Grafana dashboards
- Configure log aggregation with ELK stack
- Implement distributed tracing

### 2. **Failure Handling & Resilience**
- Test circuit breakers and retry mechanisms
- Practice incident response procedures
- Learn about graceful degradation
- Understand failure modes and effects

### 3. **Performance & Scaling**
- Monitor resource usage (CPU, memory, threads)
- Test load balancing and auto-scaling
- Practice capacity planning
- Learn about performance bottlenecks

### 4. **CI/CD & Deployment**
- Test deployment strategies
- Practice rollback procedures
- Learn about blue-green deployments
- Understand canary releases

### 5. **Security & Compliance**
- Test rate limiting and DDoS protection
- Practice security monitoring
- Learn about compliance requirements
- Understand audit logging

## 🎮 How to Use the Admin Dashboard

The admin dashboard (http://localhost:8080) is your control center for simulating various scenarios:

### **Simulation Status Panel**
- Shows which simulations are currently active
- Displays real-time statistics
- Provides quick overview of system state

### **Error Injection**
- Set error rates (0% to 100%)
- Test error handling and recovery
- Practice incident response

### **Latency Injection**
- Add artificial delays to responses
- Test timeout handling
- Practice performance monitoring

### **Memory Leak Simulation**
- Continuously allocate memory
- Test OOM detection and alerting
- Practice memory monitoring

### **Thread Exhaustion**
- Block servlet threads
- Test thread pool monitoring
- Practice capacity planning

### **Deadlock Creation**
- Create thread deadlocks
- Test deadlock detection
- Practice thread monitoring

### **Log Flooding**
- Generate excessive log entries
- Test log aggregation systems
- Practice log storage management

### **Metric Spikes**
- Create rapidly increasing metrics
- Test alerting systems
- Practice threshold monitoring

## 🔧 API Endpoints

The application provides a comprehensive REST API for testing and monitoring:

### **Core Endpoints**

| Endpoint | Method | Description | Use Case |
|----------|--------|-------------|----------|
| `/api/` | GET | Welcome message and app info | Health check, service discovery |
| `/api/health` | GET | Detailed health information | Load balancer health checks |
| `/api/version` | GET | Version and build information | Deployment verification |
| `/api/slow` | GET | Simulate slow responses | Timeout testing, performance monitoring |
| `/api/error` | GET | Simulate error responses | Error handling, monitoring alerts |
| `/api/load` | GET | Generate CPU/memory load | Resource monitoring, scaling tests |
| `/api/rate-limited` | GET | Test rate limiting | DDoS protection, API management |
| `/api/call-external` | GET | Simulate external service calls | Circuit breakers, service mesh |

### **Item Management (CRUD Operations)**

| Endpoint | Method | Description | Use Case |
|----------|--------|-------------|----------|
| `/api/items` | GET | List all items | Data retrieval, pagination |
| `/api/items/{id}` | GET | Get item by ID | Data lookup, caching |
| `/api/items` | POST | Create new item | Data creation, validation |
| `/api/items/{id}` | PUT | Update existing item | Data modification, concurrency |
| `/api/items/{id}` | DELETE | Delete item | Data cleanup, soft deletes |
| `/api/items/category/{category}` | GET | Get items by category | Filtering, search |
| `/api/items/stats` | GET | Get item statistics | Monitoring, analytics |

### **Failure Simulation Control**

| Endpoint | Method | Description | Use Case |
|----------|--------|-------------|----------|
| `/api/simulation/status` | GET | Get simulation status | Monitoring, dashboards |
| `/api/simulation/error-rate` | POST | Set error injection rate | Testing error handling |
| `/api/simulation/latency` | POST | Set artificial latency | Performance testing |
| `/api/simulation/memory-leak/start` | POST | Start memory leak | OOM testing |
| `/api/simulation/memory-leak/stop` | POST | Stop memory leak | Recovery testing |
| `/api/simulation/thread-exhaustion/start` | POST | Start thread exhaustion | Thread monitoring |
| `/api/simulation/thread-exhaustion/stop` | POST | Stop thread exhaustion | Recovery testing |
| `/api/simulation/deadlock/create` | POST | Create deadlock | Thread debugging |
| `/api/simulation/log-flood/start` | POST | Start log flooding | Log aggregation testing |
| `/api/simulation/log-flood/stop` | POST | Stop log flooding | Log storage testing |
| `/api/simulation/metric-spike/start` | POST | Start metric spike | Alerting testing |
| `/api/simulation/metric-spike/stop` | POST | Stop metric spike | Threshold testing |
| `/api/simulation/stop-all` | POST | Stop all simulations | Emergency recovery |

### **Observability Endpoints**

| Endpoint | Method | Description | Use Case |
|----------|--------|-------------|----------|
| `/actuator/health` | GET | Detailed health check | Kubernetes probes, monitoring |
| `/actuator/prometheus` | GET | Prometheus metrics | Metrics collection |
| `/actuator/metrics` | GET | Application metrics | Performance monitoring |
| `/actuator/info` | GET | Application information | Service discovery |
| `/actuator/env` | GET | Environment variables | Configuration management |
| `/actuator/configprops` | GET | Configuration properties | Configuration validation |
| `/actuator/beans` | GET | Spring beans | Dependency analysis |
| `/actuator/threaddump` | GET | Thread dump | Thread debugging |
| `/actuator/heapdump` | GET | Heap dump | Memory analysis |

## 🧪 Example Scenarios

### **Scenario 1: Memory Leak Detection**

**Goal**: Learn how to detect and respond to memory leaks

**Steps**:
1. Open the admin dashboard
2. Click "Start Memory Leak" in the Memory Leak Simulation panel
3. Monitor the "Memory Allocations" counter
4. Watch memory usage grow in your monitoring system
5. Set up alerts for memory usage thresholds
6. Practice incident response procedures

**What to observe**:
- Memory usage gradually increases
- Garbage collection becomes less effective
- Application performance degrades
- Eventually, OutOfMemoryError occurs

### **Scenario 2: Error Rate Monitoring**

**Goal**: Practice error handling and alerting

**Steps**:
1. Set error rate to 0.5 (50%) in the Error Injection panel
2. Make multiple requests to `/api/error`
3. Monitor error rates in your metrics system
4. Set up alerts for high error rates
5. Practice incident response procedures

**What to observe**:
- Approximately 50% of requests return errors
- Error metrics increase in monitoring system
- Alerts trigger when thresholds are exceeded
- Need to investigate and resolve the issue

### **Scenario 3: Performance Degradation**

**Goal**: Learn about performance monitoring and capacity planning

**Steps**:
1. Set latency to 5000ms in the Latency Injection panel
2. Make requests to `/api/slow`
3. Monitor response times in your metrics system
4. Set up alerts for high latency
5. Practice performance troubleshooting

**What to observe**:
- Response times increase significantly
- User experience degrades
- Need to identify and resolve performance bottlenecks
- May need to scale resources

### **Scenario 4: Thread Pool Exhaustion**

**Goal**: Understand thread management and capacity planning

**Steps**:
1. Click "Start Thread Exhaustion" in the Thread Exhaustion panel
2. Make multiple concurrent requests
3. Monitor thread usage in your metrics system
4. Set up alerts for thread pool exhaustion
5. Practice capacity planning

**What to observe**:
- Thread pool becomes exhausted
- New requests are queued or rejected
- Application becomes unresponsive
- Need to increase thread pool size or optimize code

## 📊 Monitoring and Observability

### **Built-in Metrics**

The application exposes comprehensive metrics for monitoring:

#### **Application Metrics**
- `http.server.requests` - HTTP request metrics (count, duration, status codes)
- `jvm.memory.used` - JVM memory usage
- `jvm.gc.pause` - Garbage collection pause times
- `jvm.threads.live` - Live thread count
- `jvm.threads.daemon` - Daemon thread count

#### **Custom Metrics**
- `failure_simulation_errors_injected` - Number of errors injected
- `failure_simulation_memory_allocations` - Memory leak allocations
- `failure_simulation_threads_blocked` - Threads blocked for exhaustion
- `failure_simulation_deadlocks_created` - Deadlocks created
- `failure_simulation_latency_injected` - Latency injected

#### **Business Metrics**
- `item_service_operations` - CRUD operation counts
- `item_service_errors` - Item service error counts
- `rate_limit_violations` - Rate limit violation counts

### **Logging**

The application uses structured JSON logging with:

- **Correlation IDs**: Every request gets a unique ID for tracing
- **Structured format**: JSON logs for easy parsing and analysis
- **Multiple levels**: DEBUG, INFO, WARN, ERROR
- **Contextual information**: Request details, timing, errors

#### **Log Format**
```json
{
  "timestamp": "2024-01-01T12:00:00.000Z",
  "level": "INFO",
  "thread": "http-nio-8080-exec-1",
  "correlationId": "req-12345678-1234-1234-1234-123456789abc",
  "logger": "com.devops.sandbox.controller.ItemController",
  "message": "GET /api/items - Retrieved 5 items in 45ms",
  "duration": 45,
  "endpoint": "/api/items",
  "status": 200
}
```

### **Tracing**

The application supports distributed tracing with:

- **Trace IDs**: Unique identifiers for request flows
- **Span IDs**: Individual operation identifiers
- **Context propagation**: Trace context passed between services
- **Timing information**: Duration of each operation

## 🔧 Configuration

### **Application Properties**

The application can be configured through `application.yml`:

```yaml
# Server configuration
server:
  port: 8080
  servlet:
    context-path: /

# Failure simulation settings
devops-sandbox:
  failure-simulation:
    error-rate: 0.0  # 0.0 = no errors, 1.0 = 100% errors
    latency-ms: 0    # Artificial delay in milliseconds
    memory-leak:
      enabled: false
      allocation-size-mb: 10
      interval-ms: 1000
    thread-exhaustion:
      enabled: false
      blocking-duration-ms: 30000
    rate-limit:
      enabled: false
      requests-per-minute: 60
      burst-capacity: 10

# Logging configuration
logging:
  level:
    com.devops.sandbox: INFO
  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level [%X{traceId:-},%X{spanId:-}] %logger{36} - %msg%n"
  file:
    name: logs/devops-sandbox.log
    max-size: 100MB
    max-history: 30
```

### **Environment Variables**

You can override configuration using environment variables:

```bash
# Set error rate
export DEVOPS_SANDBOX_FAILURE_SIMULATION_ERROR_RATE=0.1

# Set latency
export DEVOPS_SANDBOX_FAILURE_SIMULATION_LATENCY_MS=1000

# Set memory leak allocation size
export DEVOPS_SANDBOX_FAILURE_SIMULATION_MEMORY_LEAK_ALLOCATION_SIZE_MB=20
```

## 🧪 Testing

### **Running Tests**

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=ItemServiceTest

# Run tests with coverage
mvn test jacoco:report
```

### **Test Categories**

- **Unit Tests**: Test individual components in isolation
- **Integration Tests**: Test component interactions
- **Controller Tests**: Test REST API endpoints
- **Service Tests**: Test business logic
- **Configuration Tests**: Test application configuration

### **Test Coverage**

The test suite covers:
- All CRUD operations
- Error handling and validation
- Failure simulation scenarios
- Configuration management
- API endpoint functionality
- Service layer logic

## 🚀 Deployment

### **Local Development**

```bash
# Run with Maven
mvn spring-boot:run

# Run with Java
mvn clean package
java -jar target/devops-sandbox-1.0.0.jar
```

### **Production Deployment**

The application is designed to be deployed in various environments:

#### **Docker**
```dockerfile
FROM openjdk:17-jre-slim
COPY target/devops-sandbox-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

#### **Kubernetes**
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: devops-sandbox
spec:
  replicas: 3
  selector:
    matchLabels:
      app: devops-sandbox
  template:
    metadata:
      labels:
        app: devops-sandbox
    spec:
      containers:
      - name: devops-sandbox
        image: devops-sandbox:1.0.0
        ports:
        - containerPort: 8080
        env:
        - name: SPRING_PROFILES_ACTIVE
          value: "production"
```

#### **Cloud Platforms**
- **AWS**: ECS, EKS, Elastic Beanstalk
- **Azure**: Container Instances, AKS, App Service
- **GCP**: Cloud Run, GKE, App Engine

## 📚 Learning Resources

### **DevOps Concepts**

#### **Monitoring & Observability**
- **Metrics**: Quantitative measurements of system behavior
- **Logs**: Detailed records of system events
- **Traces**: Request flow through distributed systems
- **Alerting**: Automated notifications when thresholds are exceeded

#### **Failure Handling**
- **Circuit Breakers**: Prevent cascading failures
- **Retry Mechanisms**: Handle transient failures
- **Graceful Degradation**: Maintain service with reduced functionality
- **Incident Response**: Systematic approach to handling failures

#### **Performance & Scaling**
- **Load Balancing**: Distribute traffic across multiple instances
- **Auto-scaling**: Automatically adjust resources based on demand
- **Capacity Planning**: Predict and prepare for resource needs
- **Performance Optimization**: Improve system efficiency

#### **CI/CD & Deployment**
- **Continuous Integration**: Automatically test and integrate code changes
- **Continuous Deployment**: Automatically deploy tested code
- **Blue-Green Deployment**: Zero-downtime deployment strategy
- **Canary Releases**: Gradual rollout of new features

### **Tools and Technologies**

#### **Monitoring**
- **Prometheus**: Metrics collection and alerting
- **Grafana**: Metrics visualization and dashboards
- **ELK Stack**: Log aggregation and analysis
- **Jaeger**: Distributed tracing

#### **Containerization**
- **Docker**: Container runtime and packaging
- **Kubernetes**: Container orchestration
- **Helm**: Kubernetes package management

#### **CI/CD**
- **Jenkins**: Continuous integration server
- **GitLab CI**: Integrated CI/CD platform
- **GitHub Actions**: CI/CD workflows
- **ArgoCD**: GitOps continuous deployment

## 🤝 Contributing

### **How to Contribute**

1. **Fork** the repository
2. **Create** a feature branch
3. **Make** your changes
4. **Add** tests for new functionality
5. **Submit** a pull request

### **Development Guidelines**

- Follow Java coding standards
- Write comprehensive tests
- Update documentation
- Use meaningful commit messages
- Ensure all tests pass

### **Reporting Issues**

When reporting issues, please include:
- Steps to reproduce
- Expected behavior
- Actual behavior
- Environment details
- Log files (if applicable)

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 🙏 Acknowledgments

- **Spring Boot** team for the excellent framework
- **Micrometer** team for the metrics library
- **Open source community** for inspiration and tools
- **DevOps practitioners** for sharing knowledge and best practices

## 📞 Support

### **Getting Help**

- **Documentation**: Check this README and code comments
- **Issues**: Report bugs and request features on GitHub
- **Discussions**: Ask questions and share experiences
- **Community**: Join DevOps communities and forums

### **Common Issues**

#### **Application won't start**
- Check Java version (requires Java 17+)
- Verify Maven installation
- Check port 8080 availability
- Review application logs

#### **Tests failing**
- Ensure Java 17+ is being used
- Check Maven configuration
- Verify test environment setup
- Review test logs

#### **Admin dashboard not loading**
- Check if application is running
- Verify port 8080 is accessible
- Check browser console for errors
- Review application logs

---

**Happy Learning! 🚀**

This application is designed to be your playground for DevOps experimentation. Don't be afraid to break things - that's how you learn! Use the admin dashboard to simulate various scenarios and practice your DevOps skills in a safe environment.

Remember: The goal is not just to run the application, but to understand how to monitor, debug, and maintain it in production-like conditions. Use this as a foundation to build your DevOps expertise!
