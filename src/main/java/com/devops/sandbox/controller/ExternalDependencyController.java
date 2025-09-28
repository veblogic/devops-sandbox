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
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * External Dependency Controller
 * 
 * This controller simulates interactions with external dependencies such as
 * third-party APIs, databases, and microservices. It demonstrates common
 * patterns for handling external service calls and the various failure modes
 * that can occur in distributed systems.
 * 
 * The controller provides:
 * - Simulated external API calls
 * - Configurable failure rates and latencies
 * - Timeout handling
 * - Circuit breaker patterns
 * - Retry mechanisms
 * - Fallback responses
 * 
 * This helps with DevOps scenarios like:
 * - Service mesh configuration
 * - Circuit breaker implementation
 * - Timeout and retry policies
 * - Monitoring external dependencies
 * - Handling cascading failures
 * - Load balancing and failover
 * 
 * @author DevOps Sandbox Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ExternalDependencyController {
    
    private static final Logger logger = LoggerFactory.getLogger(ExternalDependencyController.class);
    
    private final FailureSimulationService failureSimulationService;
    
    @Autowired
    public ExternalDependencyController(FailureSimulationService failureSimulationService) {
        this.failureSimulationService = failureSimulationService;
    }
    
    /**
     * GET /api/call-external
     * 
     * Simulates a call to an external dependency
     * 
     * @param serviceName Optional service name to simulate (default: "external-service")
     * @param timeoutMs Optional timeout in milliseconds (default: 5000)
     * @param request HTTP request for correlation ID extraction
     * @return Response from simulated external service
     */
    @GetMapping("/call-external")
    public ResponseEntity<ApiResponse<Map<String, Object>>> callExternal(
            @RequestParam(defaultValue = "external-service") String serviceName,
            @RequestParam(defaultValue = "5000") long timeoutMs,
            HttpServletRequest request) {
        
        String correlationId = request.getHeader("X-Correlation-ID");
        long startTime = System.currentTimeMillis();
        
        logger.info("GET /api/call-external - Calling external service: {} [{}]", 
                   serviceName, correlationId);
        
        try {
            // Simulate external service call
            CompletableFuture<Map<String, Object>> externalCall = CompletableFuture.supplyAsync(() -> {
                try {
                    // Simulate network latency
                    Thread.sleep(100 + (long)(Math.random() * 500));
                    
                    // Simulate potential failure
                    if (Math.random() < 0.1) { // 10% failure rate
                        throw new RuntimeException("External service unavailable");
                    }
                    
                    // Return simulated response
                    Map<String, Object> response = new HashMap<>();
                    response.put("service", serviceName);
                    response.put("status", "success");
                    response.put("data", Map.of(
                        "id", System.currentTimeMillis(),
                        "message", "Response from " + serviceName,
                        "timestamp", LocalDateTime.now()
                    ));
                    
                    return response;
                    
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("External service call interrupted", e);
                }
            });
            
            // Wait for response with timeout
            Map<String, Object> result = externalCall.get(timeoutMs, TimeUnit.MILLISECONDS);
            
            long duration = System.currentTimeMillis() - startTime;
            
            logger.info("GET /api/call-external - External service call completed in {}ms [{}]", 
                       duration, correlationId);
            
            ApiResponse<Map<String, Object>> response = ApiResponse.success(result, correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            
            if (e.getMessage().contains("timeout") || e.getMessage().contains("TimeoutException")) {
                logger.warn("GET /api/call-external - External service call timed out after {}ms [{}]", 
                           timeoutMs, correlationId);
                
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("error", "External service timeout");
                errorResponse.put("service", serviceName);
                errorResponse.put("timeout", timeoutMs);
                errorResponse.put("timestamp", LocalDateTime.now());
                
                ApiResponse<Map<String, Object>> response = ApiResponse.error(
                    504, "External service timeout", correlationId);
                response.setData(errorResponse);
                response.setDurationMs(duration);
                
                return ResponseEntity.status(HttpStatus.GATEWAY_TIMEOUT).body(response);
                
            } else {
                logger.error("GET /api/call-external - External service call failed [{}]: {}", 
                            correlationId, e.getMessage(), e);
                
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("error", "External service error");
                errorResponse.put("service", serviceName);
                errorResponse.put("message", e.getMessage());
                errorResponse.put("timestamp", LocalDateTime.now());
                
                ApiResponse<Map<String, Object>> response = ApiResponse.error(
                    502, "External service error", correlationId);
                response.setData(errorResponse);
                response.setDurationMs(duration);
                
                return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(response);
            }
        }
    }
    
    /**
     * GET /api/call-external/slow
     * 
     * Simulates a slow external service call
     * 
     * @param delayMs Delay in milliseconds (default: 3000)
     * @param request HTTP request for correlation ID extraction
     * @return Response from slow external service
     */
    @GetMapping("/call-external/slow")
    public ResponseEntity<ApiResponse<Map<String, Object>>> callSlowExternal(
            @RequestParam(defaultValue = "3000") long delayMs,
            HttpServletRequest request) {
        
        String correlationId = request.getHeader("X-Correlation-ID");
        long startTime = System.currentTimeMillis();
        
        logger.info("GET /api/call-external/slow - Calling slow external service with delay {}ms [{}]", 
                   delayMs, correlationId);
        
        try {
            // Simulate slow external service call
            Thread.sleep(delayMs);
            
            Map<String, Object> response = new HashMap<>();
            response.put("service", "slow-external-service");
            response.put("status", "success");
            response.put("delay", delayMs);
            response.put("data", Map.of(
                "id", System.currentTimeMillis(),
                "message", "Slow response from external service",
                "timestamp", LocalDateTime.now()
            ));
            
            long duration = System.currentTimeMillis() - startTime;
            
            logger.info("GET /api/call-external/slow - Slow external service call completed in {}ms [{}]", 
                       duration, correlationId);
            
            ApiResponse<Map<String, Object>> apiResponse = ApiResponse.success(response, correlationId);
            apiResponse.setDurationMs(duration);
            return ResponseEntity.ok(apiResponse);
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            long duration = System.currentTimeMillis() - startTime;
            
            logger.warn("GET /api/call-external/slow - Slow external service call interrupted [{}]", 
                       correlationId);
            
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "External service call interrupted");
            errorResponse.put("service", "slow-external-service");
            errorResponse.put("timestamp", LocalDateTime.now());
            
            ApiResponse<Map<String, Object>> response = ApiResponse.error(
                408, "External service call interrupted", correlationId);
            response.setData(errorResponse);
            response.setDurationMs(duration);
            
            return ResponseEntity.status(HttpStatus.REQUEST_TIMEOUT).body(response);
            
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            logger.error("GET /api/call-external/slow - Error in slow external service call [{}]: {}", 
                        correlationId, e.getMessage(), e);
            
            ApiResponse<Map<String, Object>> response = ApiResponse.internalError(
                "Slow external service call error: " + e.getMessage(), correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * GET /api/call-external/fail
     * 
     * Simulates a failing external service call
     * 
     * @param failureRate Failure rate (0.0 to 1.0, default: 0.5)
     * @param request HTTP request for correlation ID extraction
     * @return Response from failing external service
     */
    @GetMapping("/call-external/fail")
    public ResponseEntity<ApiResponse<Map<String, Object>>> callFailingExternal(
            @RequestParam(defaultValue = "0.5") double failureRate,
            HttpServletRequest request) {
        
        String correlationId = request.getHeader("X-Correlation-ID");
        long startTime = System.currentTimeMillis();
        
        logger.info("GET /api/call-external/fail - Calling failing external service with failure rate {} [{}]", 
                   failureRate, correlationId);
        
        try {
            // Simulate potential failure
            if (Math.random() < failureRate) {
                throw new RuntimeException("External service is down");
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("service", "failing-external-service");
            response.put("status", "success");
            response.put("failureRate", failureRate);
            response.put("data", Map.of(
                "id", System.currentTimeMillis(),
                "message", "Response from failing external service",
                "timestamp", LocalDateTime.now()
            ));
            
            long duration = System.currentTimeMillis() - startTime;
            
            logger.info("GET /api/call-external/fail - Failing external service call succeeded [{}]", 
                       correlationId);
            
            ApiResponse<Map<String, Object>> apiResponse = ApiResponse.success(response, correlationId);
            apiResponse.setDurationMs(duration);
            return ResponseEntity.ok(apiResponse);
            
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            
            logger.warn("GET /api/call-external/fail - Failing external service call failed [{}]: {}", 
                       correlationId, e.getMessage());
            
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "External service failure");
            errorResponse.put("service", "failing-external-service");
            errorResponse.put("failureRate", failureRate);
            errorResponse.put("message", e.getMessage());
            errorResponse.put("timestamp", LocalDateTime.now());
            
            ApiResponse<Map<String, Object>> response = ApiResponse.error(
                502, "External service failure", correlationId);
            response.setData(errorResponse);
            response.setDurationMs(duration);
            
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(response);
        }
    }
    
    /**
     * GET /api/call-external/circuit-breaker
     * 
     * Simulates a circuit breaker pattern for external service calls
     * 
     * @param request HTTP request for correlation ID extraction
     * @return Response with circuit breaker status
     */
    @GetMapping("/call-external/circuit-breaker")
    public ResponseEntity<ApiResponse<Map<String, Object>>> callExternalWithCircuitBreaker(
            HttpServletRequest request) {
        
        String correlationId = request.getHeader("X-Correlation-ID");
        long startTime = System.currentTimeMillis();
        
        logger.info("GET /api/call-external/circuit-breaker - Calling external service with circuit breaker [{}]", 
                   correlationId);
        
        try {
            // Simulate circuit breaker logic
            // In a real implementation, this would check circuit breaker state
            boolean circuitOpen = Math.random() < 0.2; // 20% chance circuit is open
            
            if (circuitOpen) {
                logger.warn("GET /api/call-external/circuit-breaker - Circuit breaker is open [{}]", 
                           correlationId);
                
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("error", "Circuit breaker is open");
                errorResponse.put("service", "external-service");
                errorResponse.put("circuitState", "OPEN");
                errorResponse.put("timestamp", LocalDateTime.now());
                
                long duration = System.currentTimeMillis() - startTime;
                
                ApiResponse<Map<String, Object>> response = ApiResponse.error(
                    503, "Circuit breaker is open", correlationId);
                response.setData(errorResponse);
                response.setDurationMs(duration);
                
                return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(response);
            }
            
            // Simulate successful external service call
            Thread.sleep(100 + (long)(Math.random() * 200));
            
            Map<String, Object> response = new HashMap<>();
            response.put("service", "external-service");
            response.put("status", "success");
            response.put("circuitState", "CLOSED");
            response.put("data", Map.of(
                "id", System.currentTimeMillis(),
                "message", "Response from external service via circuit breaker",
                "timestamp", LocalDateTime.now()
            ));
            
            long duration = System.currentTimeMillis() - startTime;
            
            logger.info("GET /api/call-external/circuit-breaker - External service call completed [{}]", 
                       correlationId);
            
            ApiResponse<Map<String, Object>> apiResponse = ApiResponse.success(response, correlationId);
            apiResponse.setDurationMs(duration);
            return ResponseEntity.ok(apiResponse);
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            long duration = System.currentTimeMillis() - startTime;
            
            logger.warn("GET /api/call-external/circuit-breaker - External service call interrupted [{}]", 
                       correlationId);
            
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "External service call interrupted");
            errorResponse.put("service", "external-service");
            errorResponse.put("timestamp", LocalDateTime.now());
            
            ApiResponse<Map<String, Object>> response = ApiResponse.error(
                408, "External service call interrupted", correlationId);
            response.setData(errorResponse);
            response.setDurationMs(duration);
            
            return ResponseEntity.status(HttpStatus.REQUEST_TIMEOUT).body(response);
            
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            logger.error("GET /api/call-external/circuit-breaker - Error in external service call [{}]: {}", 
                        correlationId, e.getMessage(), e);
            
            ApiResponse<Map<String, Object>> response = ApiResponse.internalError(
                "External service call error: " + e.getMessage(), correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}
