package com.devops.sandbox.controller;

import com.devops.sandbox.model.ApiResponse;
import com.devops.sandbox.service.FailureSimulationService;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Health Controller
 * 
 * This controller provides health check endpoints that are essential for
 * monitoring and observability in production environments. Health checks
 * are used by load balancers, orchestrators, and monitoring systems to
 * determine if the application is healthy and ready to serve traffic.
 * 
 * The controller provides:
 * - Basic health check endpoint
 * - Detailed health information
 * - System status and metrics
 * - Version and build information
 * - Custom health indicators
 * 
 * This helps with DevOps scenarios like:
 * - Load balancer health checks
 * - Kubernetes liveness and readiness probes
 * - Monitoring system health status
 * - Service discovery and registration
 * - Automated failover and recovery
 * 
 * @author DevOps Sandbox Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class HealthController {
    
    private static final Logger logger = LoggerFactory.getLogger(HealthController.class);
    
    private final FailureSimulationService failureSimulationService;
    
    @Autowired
    public HealthController(FailureSimulationService failureSimulationService) {
        this.failureSimulationService = failureSimulationService;
    }
    
    /**
     * GET /
     * 
     * Root endpoint providing welcome message and basic application information
     * 
     * @param request HTTP request for correlation ID extraction
     * @return Welcome message and application info
     */
    @GetMapping("/")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getRoot(HttpServletRequest request) {
        String correlationId = request.getHeader("X-Correlation-ID");
        long startTime = System.currentTimeMillis();
        
        logger.info("GET / - Root endpoint accessed [{}]", correlationId);
        
        try {
            Map<String, Object> info = new HashMap<>();
            info.put("application", "DevOps Sandbox");
            info.put("version", "1.0.0");
            info.put("description", "A self-contained web application for experimenting with DevOps practices");
            info.put("timestamp", LocalDateTime.now());
            info.put("status", "running");
            info.put("endpoints", Map.of(
                "health", "/api/health",
                "version", "/api/version",
                "items", "/api/items",
                "simulation", "/api/simulation",
                "metrics", "/actuator/prometheus",
                "actuator", "/actuator"
            ));
            
            long duration = System.currentTimeMillis() - startTime;
            
            logger.info("GET / - Root endpoint response generated [{}]", correlationId);
            
            ApiResponse<Map<String, Object>> response = ApiResponse.success(info, correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            logger.error("GET / - Error generating root response [{}]: {}", 
                        correlationId, e.getMessage(), e);
            
            ApiResponse<Map<String, Object>> response = ApiResponse.internalError(
                "Failed to generate root response: " + e.getMessage(), correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * GET /api/health
     * 
     * Health check endpoint for monitoring and load balancers
     * 
     * @param request HTTP request for correlation ID extraction
     * @return Health status information
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getHealth(HttpServletRequest request) {
        String correlationId = request.getHeader("X-Correlation-ID");
        long startTime = System.currentTimeMillis();
        
        logger.debug("GET /api/health - Health check requested [{}]", correlationId);
        
        try {
            Map<String, Object> health = new HashMap<>();
            health.put("status", "UP");
            health.put("timestamp", LocalDateTime.now());
            health.put("uptime", System.currentTimeMillis() - startTime);
            
            // System health indicators
            Map<String, Object> system = new HashMap<>();
            system.put("memory", Map.of(
                "total", Runtime.getRuntime().totalMemory(),
                "free", Runtime.getRuntime().freeMemory(),
                "used", Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory(),
                "max", Runtime.getRuntime().maxMemory()
            ));
            system.put("processors", Runtime.getRuntime().availableProcessors());
            system.put("threads", Thread.activeCount());
            
            health.put("system", system);
            
            // Application health indicators
            Map<String, Object> application = new HashMap<>();
            application.put("name", "DevOps Sandbox");
            application.put("version", "1.0.0");
            application.put("environment", "development");
            
            health.put("application", application);
            
            long duration = System.currentTimeMillis() - startTime;
            
            logger.debug("GET /api/health - Health check completed [{}]", correlationId);
            
            ApiResponse<Map<String, Object>> response = ApiResponse.success(health, correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            logger.error("GET /api/health - Health check failed [{}]: {}", 
                        correlationId, e.getMessage(), e);
            
            ApiResponse<Map<String, Object>> response = ApiResponse.internalError(
                "Health check failed: " + e.getMessage(), correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * GET /api/version
     * 
     * Version and build information endpoint
     * 
     * @param request HTTP request for correlation ID extraction
     * @return Version and build information
     */
    @GetMapping("/version")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getVersion(HttpServletRequest request) {
        String correlationId = request.getHeader("X-Correlation-ID");
        long startTime = System.currentTimeMillis();
        
        logger.debug("GET /api/version - Version info requested [{}]", correlationId);
        
        try {
            Map<String, Object> version = new HashMap<>();
            version.put("application", "DevOps Sandbox");
            version.put("version", "1.0.0");
            version.put("buildTime", "2024-01-01T00:00:00Z");
            version.put("javaVersion", System.getProperty("java.version"));
            version.put("springBootVersion", "3.2.0");
            version.put("timestamp", LocalDateTime.now());
            
            long duration = System.currentTimeMillis() - startTime;
            
            logger.debug("GET /api/version - Version info generated [{}]", correlationId);
            
            ApiResponse<Map<String, Object>> response = ApiResponse.success(version, correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            logger.error("GET /api/version - Error generating version info [{}]: {}", 
                        correlationId, e.getMessage(), e);
            
            ApiResponse<Map<String, Object>> response = ApiResponse.internalError(
                "Failed to generate version info: " + e.getMessage(), correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * GET /api/slow
     * 
     * Endpoint that simulates slow response times
     * Useful for testing timeout scenarios and performance monitoring
     * 
     * @param delayMs Optional delay in milliseconds (default: 1000)
     * @param request HTTP request for correlation ID extraction
     * @return Response with configured delay
     */
    @GetMapping("/slow")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSlow(@RequestParam(defaultValue = "1000") long delayMs, 
                                                                   HttpServletRequest request) {
        String correlationId = request.getHeader("X-Correlation-ID");
        long startTime = System.currentTimeMillis();
        
        logger.info("GET /api/slow - Slow endpoint called with delay {}ms [{}]", 
                   delayMs, correlationId);
        
        try {
            // Apply configured latency from failure simulation service
            failureSimulationService.simulateLatency(delayMs);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Slow response simulated");
            response.put("requestedDelay", delayMs);
            response.put("timestamp", LocalDateTime.now());
            
            long duration = System.currentTimeMillis() - startTime;
            
            logger.info("GET /api/slow - Slow response completed in {}ms [{}]", 
                       duration, correlationId);
            
            ApiResponse<Map<String, Object>> apiResponse = ApiResponse.success(response, correlationId);
            apiResponse.setDurationMs(duration);
            return ResponseEntity.ok(apiResponse);
            
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            logger.error("GET /api/slow - Error in slow endpoint [{}]: {}", 
                        correlationId, e.getMessage(), e);
            
            ApiResponse<Map<String, Object>> response = ApiResponse.internalError(
                "Slow endpoint error: " + e.getMessage(), correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * GET /api/error
     * 
     * Endpoint that can simulate various error conditions
     * Useful for testing error handling and monitoring
     * 
     * @param statusCode Optional HTTP status code to return (default: 500)
     * @param request HTTP request for correlation ID extraction
     * @return Error response with specified status code
     */
    @GetMapping("/error")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getError(@RequestParam(defaultValue = "500") int statusCode, 
                                                                    HttpServletRequest request) {
        String correlationId = request.getHeader("X-Correlation-ID");
        long startTime = System.currentTimeMillis();
        
        logger.warn("GET /api/error - Error endpoint called with status {} [{}]", 
                   statusCode, correlationId);
        
        try {
            // Check if we should simulate an error based on configured error rate
            if (failureSimulationService.shouldSimulateError()) {
                logger.warn("GET /api/error - Error simulation triggered [{}]", correlationId);
                
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("error", "Simulated error");
                errorResponse.put("statusCode", statusCode);
                errorResponse.put("timestamp", LocalDateTime.now());
                errorResponse.put("message", "This is a simulated error for testing purposes");
                
                long duration = System.currentTimeMillis() - startTime;
                
                ApiResponse<Map<String, Object>> response = ApiResponse.error(
                    statusCode, "Simulated error", correlationId);
                response.setData(errorResponse);
                response.setDurationMs(duration);
                
                return ResponseEntity.status(statusCode).body(response);
            } else {
                // Return success response
                Map<String, Object> successResponse = new HashMap<>();
                successResponse.put("message", "No error simulated");
                successResponse.put("timestamp", LocalDateTime.now());
                
                long duration = System.currentTimeMillis() - startTime;
                
                ApiResponse<Map<String, Object>> response = ApiResponse.success(successResponse, correlationId);
                response.setDurationMs(duration);
                return ResponseEntity.ok(response);
            }
            
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            logger.error("GET /api/error - Error in error endpoint [{}]: {}", 
                        correlationId, e.getMessage(), e);
            
            ApiResponse<Map<String, Object>> response = ApiResponse.internalError(
                "Error endpoint error: " + e.getMessage(), correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * GET /api/load
     * 
     * Endpoint that generates CPU and memory load
     * Useful for testing resource monitoring and scaling
     * 
     * @param durationMs Duration of load generation in milliseconds (default: 5000)
     * @param intensity Load intensity (1-10, default: 5)
     * @param request HTTP request for correlation ID extraction
     * @return Response with load generation results
     */
    @GetMapping("/load")
    public ResponseEntity<ApiResponse<Map<String, Object>>> generateLoad(@RequestParam(defaultValue = "5000") long durationMs, 
                                                                        @RequestParam(defaultValue = "5") int intensity, 
                                                                        HttpServletRequest request) {
        String correlationId = request.getHeader("X-Correlation-ID");
        long startTime = System.currentTimeMillis();
        
        logger.warn("GET /api/load - Load generation requested: {}ms, intensity {} [{}]", 
                   durationMs, intensity, correlationId);
        
        try {
            // Validate intensity parameter
            intensity = Math.max(1, Math.min(10, intensity));
            
            // Generate CPU load
            long loadStartTime = System.currentTimeMillis();
            long iterations = 0;
            
            while (System.currentTimeMillis() - loadStartTime < durationMs) {
                // CPU-intensive operation
                for (int i = 0; i < intensity * 1000000; i++) {
                    Math.sqrt(i);
                    iterations++;
                }
                
                // Small delay to prevent complete CPU lockup
                Thread.sleep(1);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Load generation completed");
            response.put("duration", durationMs);
            response.put("intensity", intensity);
            response.put("iterations", iterations);
            response.put("timestamp", LocalDateTime.now());
            
            long duration = System.currentTimeMillis() - startTime;
            
            logger.warn("GET /api/load - Load generation completed: {} iterations in {}ms [{}]", 
                       iterations, duration, correlationId);
            
            ApiResponse<Map<String, Object>> apiResponse = ApiResponse.success(response, correlationId);
            apiResponse.setDurationMs(duration);
            return ResponseEntity.ok(apiResponse);
            
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            logger.error("GET /api/load - Error in load generation [{}]: {}", 
                        correlationId, e.getMessage(), e);
            
            ApiResponse<Map<String, Object>> response = ApiResponse.internalError(
                "Load generation error: " + e.getMessage(), correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}
