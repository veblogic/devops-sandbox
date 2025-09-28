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

import java.util.Map;

/**
 * Failure Simulation Controller
 * 
 * This controller provides RESTful API endpoints for controlling various failure
 * simulation scenarios. It's designed to help DevOps engineers test how their
 * systems behave under different failure conditions and stress scenarios.
 * 
 * The controller provides endpoints for:
 * - Configuring error injection rates
 * - Setting artificial latency
 * - Controlling memory leak simulation
 * - Managing thread pool exhaustion
 * - Creating deadlocks
 * - Simulating log flooding
 * - Generating metric spikes
 * - Monitoring simulation status
 * 
 * Each endpoint is designed to be:
 * - Safe to use in controlled environments
 * - Observable through metrics and logs
 * - Configurable at runtime
 * - Representative of real-world scenarios
 * 
 * @author DevOps Sandbox Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/simulation")
@CrossOrigin(origins = "*")
public class FailureSimulationController {
    
    private static final Logger logger = LoggerFactory.getLogger(FailureSimulationController.class);
    
    private final FailureSimulationService failureSimulationService;
    
    @Autowired
    public FailureSimulationController(FailureSimulationService failureSimulationService) {
        this.failureSimulationService = failureSimulationService;
    }
    
    /**
     * GET /api/simulation/status
     * 
     * Retrieves the current status of all failure simulations
     * 
     * @param request HTTP request for correlation ID extraction
     * @return Current simulation status
     */
    @GetMapping("/status")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSimulationStatus(HttpServletRequest request) {
        String correlationId = request.getHeader("X-Correlation-ID");
        long startTime = System.currentTimeMillis();
        
        logger.info("GET /api/simulation/status - Retrieving simulation status [{}]", correlationId);
        
        try {
            Map<String, Object> status = failureSimulationService.getSimulationStatus();
            long duration = System.currentTimeMillis() - startTime;
            
            logger.info("GET /api/simulation/status - Status retrieved [{}]", correlationId);
            
            ApiResponse<Map<String, Object>> response = ApiResponse.success(status, correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            logger.error("GET /api/simulation/status - Error retrieving status [{}]: {}", 
                        correlationId, e.getMessage(), e);
            
            ApiResponse<Map<String, Object>> response = ApiResponse.internalError(
                "Failed to retrieve simulation status: " + e.getMessage(), correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * POST /api/simulation/error-rate
     * 
     * Sets the error injection rate
     * 
     * @param errorRate The error rate (0.0 to 1.0)
     * @param request HTTP request for correlation ID extraction
     * @return Success response
     */
    @PostMapping("/error-rate")
    public ResponseEntity<ApiResponse<String>> setErrorRate(@RequestParam double errorRate, 
                                                           HttpServletRequest request) {
        String correlationId = request.getHeader("X-Correlation-ID");
        long startTime = System.currentTimeMillis();
        
        logger.info("POST /api/simulation/error-rate - Setting error rate to {} [{}]", 
                   errorRate, correlationId);
        
        try {
            failureSimulationService.setErrorRate(errorRate);
            long duration = System.currentTimeMillis() - startTime;
            
            logger.info("POST /api/simulation/error-rate - Error rate set to {} [{}]", 
                       errorRate, correlationId);
            
            ApiResponse<String> response = ApiResponse.success(
                "Error rate set to " + errorRate, correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            logger.error("POST /api/simulation/error-rate - Error setting error rate [{}]: {}", 
                        correlationId, e.getMessage(), e);
            
            ApiResponse<String> response = ApiResponse.internalError(
                "Failed to set error rate: " + e.getMessage(), correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * POST /api/simulation/latency
     * 
     * Sets the artificial latency
     * 
     * @param latencyMs The latency in milliseconds
     * @param request HTTP request for correlation ID extraction
     * @return Success response
     */
    @PostMapping("/latency")
    public ResponseEntity<ApiResponse<String>> setLatency(@RequestParam long latencyMs, 
                                                         HttpServletRequest request) {
        String correlationId = request.getHeader("X-Correlation-ID");
        long startTime = System.currentTimeMillis();
        
        logger.info("POST /api/simulation/latency - Setting latency to {}ms [{}]", 
                   latencyMs, correlationId);
        
        try {
            failureSimulationService.setLatencyMs(latencyMs);
            long duration = System.currentTimeMillis() - startTime;
            
            logger.info("POST /api/simulation/latency - Latency set to {}ms [{}]", 
                       latencyMs, correlationId);
            
            ApiResponse<String> response = ApiResponse.success(
                "Latency set to " + latencyMs + "ms", correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            logger.error("POST /api/simulation/latency - Error setting latency [{}]: {}", 
                        correlationId, e.getMessage(), e);
            
            ApiResponse<String> response = ApiResponse.internalError(
                "Failed to set latency: " + e.getMessage(), correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * POST /api/simulation/memory-leak/start
     * 
     * Starts memory leak simulation
     * 
     * @param request HTTP request for correlation ID extraction
     * @return Success response
     */
    @PostMapping("/memory-leak/start")
    public ResponseEntity<ApiResponse<String>> startMemoryLeak(HttpServletRequest request) {
        String correlationId = request.getHeader("X-Correlation-ID");
        long startTime = System.currentTimeMillis();
        
        logger.warn("POST /api/simulation/memory-leak/start - Starting memory leak simulation [{}]", 
                   correlationId);
        
        try {
            failureSimulationService.startMemoryLeak();
            long duration = System.currentTimeMillis() - startTime;
            
            logger.warn("POST /api/simulation/memory-leak/start - Memory leak simulation started [{}]", 
                       correlationId);
            
            ApiResponse<String> response = ApiResponse.success(
                "Memory leak simulation started", correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            logger.error("POST /api/simulation/memory-leak/start - Error starting memory leak [{}]: {}", 
                        correlationId, e.getMessage(), e);
            
            ApiResponse<String> response = ApiResponse.internalError(
                "Failed to start memory leak simulation: " + e.getMessage(), correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * POST /api/simulation/memory-leak/stop
     * 
     * Stops memory leak simulation
     * 
     * @param request HTTP request for correlation ID extraction
     * @return Success response
     */
    @PostMapping("/memory-leak/stop")
    public ResponseEntity<ApiResponse<String>> stopMemoryLeak(HttpServletRequest request) {
        String correlationId = request.getHeader("X-Correlation-ID");
        long startTime = System.currentTimeMillis();
        
        logger.info("POST /api/simulation/memory-leak/stop - Stopping memory leak simulation [{}]", 
                   correlationId);
        
        try {
            failureSimulationService.stopMemoryLeak();
            long duration = System.currentTimeMillis() - startTime;
            
            logger.info("POST /api/simulation/memory-leak/stop - Memory leak simulation stopped [{}]", 
                       correlationId);
            
            ApiResponse<String> response = ApiResponse.success(
                "Memory leak simulation stopped", correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            logger.error("POST /api/simulation/memory-leak/stop - Error stopping memory leak [{}]: {}", 
                        correlationId, e.getMessage(), e);
            
            ApiResponse<String> response = ApiResponse.internalError(
                "Failed to stop memory leak simulation: " + e.getMessage(), correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * POST /api/simulation/thread-exhaustion/start
     * 
     * Starts thread pool exhaustion simulation
     * 
     * @param request HTTP request for correlation ID extraction
     * @return Success response
     */
    @PostMapping("/thread-exhaustion/start")
    public ResponseEntity<ApiResponse<String>> startThreadExhaustion(HttpServletRequest request) {
        String correlationId = request.getHeader("X-Correlation-ID");
        long startTime = System.currentTimeMillis();
        
        logger.warn("POST /api/simulation/thread-exhaustion/start - Starting thread exhaustion simulation [{}]", 
                   correlationId);
        
        try {
            failureSimulationService.startThreadExhaustion();
            long duration = System.currentTimeMillis() - startTime;
            
            logger.warn("POST /api/simulation/thread-exhaustion/start - Thread exhaustion simulation started [{}]", 
                       correlationId);
            
            ApiResponse<String> response = ApiResponse.success(
                "Thread exhaustion simulation started", correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            logger.error("POST /api/simulation/thread-exhaustion/start - Error starting thread exhaustion [{}]: {}", 
                        correlationId, e.getMessage(), e);
            
            ApiResponse<String> response = ApiResponse.internalError(
                "Failed to start thread exhaustion simulation: " + e.getMessage(), correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * POST /api/simulation/thread-exhaustion/stop
     * 
     * Stops thread pool exhaustion simulation
     * 
     * @param request HTTP request for correlation ID extraction
     * @return Success response
     */
    @PostMapping("/thread-exhaustion/stop")
    public ResponseEntity<ApiResponse<String>> stopThreadExhaustion(HttpServletRequest request) {
        String correlationId = request.getHeader("X-Correlation-ID");
        long startTime = System.currentTimeMillis();
        
        logger.info("POST /api/simulation/thread-exhaustion/stop - Stopping thread exhaustion simulation [{}]", 
                   correlationId);
        
        try {
            failureSimulationService.stopThreadExhaustion();
            long duration = System.currentTimeMillis() - startTime;
            
            logger.info("POST /api/simulation/thread-exhaustion/stop - Thread exhaustion simulation stopped [{}]", 
                       correlationId);
            
            ApiResponse<String> response = ApiResponse.success(
                "Thread exhaustion simulation stopped", correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            logger.error("POST /api/simulation/thread-exhaustion/stop - Error stopping thread exhaustion [{}]: {}", 
                        correlationId, e.getMessage(), e);
            
            ApiResponse<String> response = ApiResponse.internalError(
                "Failed to stop thread exhaustion simulation: " + e.getMessage(), correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * POST /api/simulation/deadlock/create
     * 
     * Creates a deadlock simulation
     * 
     * @param request HTTP request for correlation ID extraction
     * @return Success response
     */
    @PostMapping("/deadlock/create")
    public ResponseEntity<ApiResponse<String>> createDeadlock(HttpServletRequest request) {
        String correlationId = request.getHeader("X-Correlation-ID");
        long startTime = System.currentTimeMillis();
        
        logger.warn("POST /api/simulation/deadlock/create - Creating deadlock simulation [{}]", 
                   correlationId);
        
        try {
            failureSimulationService.createDeadlock();
            long duration = System.currentTimeMillis() - startTime;
            
            logger.warn("POST /api/simulation/deadlock/create - Deadlock simulation created [{}]", 
                       correlationId);
            
            ApiResponse<String> response = ApiResponse.success(
                "Deadlock simulation created", correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            logger.error("POST /api/simulation/deadlock/create - Error creating deadlock [{}]: {}", 
                        correlationId, e.getMessage(), e);
            
            ApiResponse<String> response = ApiResponse.internalError(
                "Failed to create deadlock simulation: " + e.getMessage(), correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * POST /api/simulation/log-flood/start
     * 
     * Starts log flooding simulation
     * 
     * @param request HTTP request for correlation ID extraction
     * @return Success response
     */
    @PostMapping("/log-flood/start")
    public ResponseEntity<ApiResponse<String>> startLogFlood(HttpServletRequest request) {
        String correlationId = request.getHeader("X-Correlation-ID");
        long startTime = System.currentTimeMillis();
        
        logger.warn("POST /api/simulation/log-flood/start - Starting log flood simulation [{}]", 
                   correlationId);
        
        try {
            failureSimulationService.startLogFlood();
            long duration = System.currentTimeMillis() - startTime;
            
            logger.warn("POST /api/simulation/log-flood/start - Log flood simulation started [{}]", 
                       correlationId);
            
            ApiResponse<String> response = ApiResponse.success(
                "Log flood simulation started", correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            logger.error("POST /api/simulation/log-flood/start - Error starting log flood [{}]: {}", 
                        correlationId, e.getMessage(), e);
            
            ApiResponse<String> response = ApiResponse.internalError(
                "Failed to start log flood simulation: " + e.getMessage(), correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * POST /api/simulation/log-flood/stop
     * 
     * Stops log flooding simulation
     * 
     * @param request HTTP request for correlation ID extraction
     * @return Success response
     */
    @PostMapping("/log-flood/stop")
    public ResponseEntity<ApiResponse<String>> stopLogFlood(HttpServletRequest request) {
        String correlationId = request.getHeader("X-Correlation-ID");
        long startTime = System.currentTimeMillis();
        
        logger.info("POST /api/simulation/log-flood/stop - Stopping log flood simulation [{}]", 
                   correlationId);
        
        try {
            failureSimulationService.stopLogFlood();
            long duration = System.currentTimeMillis() - startTime;
            
            logger.info("POST /api/simulation/log-flood/stop - Log flood simulation stopped [{}]", 
                       correlationId);
            
            ApiResponse<String> response = ApiResponse.success(
                "Log flood simulation stopped", correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            logger.error("POST /api/simulation/log-flood/stop - Error stopping log flood [{}]: {}", 
                        correlationId, e.getMessage(), e);
            
            ApiResponse<String> response = ApiResponse.internalError(
                "Failed to stop log flood simulation: " + e.getMessage(), correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * POST /api/simulation/metric-spike/start
     * 
     * Starts metric spike simulation
     * 
     * @param request HTTP request for correlation ID extraction
     * @return Success response
     */
    @PostMapping("/metric-spike/start")
    public ResponseEntity<ApiResponse<String>> startMetricSpike(HttpServletRequest request) {
        String correlationId = request.getHeader("X-Correlation-ID");
        long startTime = System.currentTimeMillis();
        
        logger.warn("POST /api/simulation/metric-spike/start - Starting metric spike simulation [{}]", 
                   correlationId);
        
        try {
            failureSimulationService.startMetricSpike();
            long duration = System.currentTimeMillis() - startTime;
            
            logger.warn("POST /api/simulation/metric-spike/start - Metric spike simulation started [{}]", 
                       correlationId);
            
            ApiResponse<String> response = ApiResponse.success(
                "Metric spike simulation started", correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            logger.error("POST /api/simulation/metric-spike/start - Error starting metric spike [{}]: {}", 
                        correlationId, e.getMessage(), e);
            
            ApiResponse<String> response = ApiResponse.internalError(
                "Failed to start metric spike simulation: " + e.getMessage(), correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * POST /api/simulation/metric-spike/stop
     * 
     * Stops metric spike simulation
     * 
     * @param request HTTP request for correlation ID extraction
     * @return Success response
     */
    @PostMapping("/metric-spike/stop")
    public ResponseEntity<ApiResponse<String>> stopMetricSpike(HttpServletRequest request) {
        String correlationId = request.getHeader("X-Correlation-ID");
        long startTime = System.currentTimeMillis();
        
        logger.info("POST /api/simulation/metric-spike/stop - Stopping metric spike simulation [{}]", 
                   correlationId);
        
        try {
            failureSimulationService.stopMetricSpike();
            long duration = System.currentTimeMillis() - startTime;
            
            logger.info("POST /api/simulation/metric-spike/stop - Metric spike simulation stopped [{}]", 
                       correlationId);
            
            ApiResponse<String> response = ApiResponse.success(
                "Metric spike simulation stopped", correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            logger.error("POST /api/simulation/metric-spike/stop - Error stopping metric spike [{}]: {}", 
                        correlationId, e.getMessage(), e);
            
            ApiResponse<String> response = ApiResponse.internalError(
                "Failed to stop metric spike simulation: " + e.getMessage(), correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * POST /api/simulation/stop-all
     * 
     * Stops all active simulations
     * 
     * @param request HTTP request for correlation ID extraction
     * @return Success response
     */
    @PostMapping("/stop-all")
    public ResponseEntity<ApiResponse<String>> stopAllSimulations(HttpServletRequest request) {
        String correlationId = request.getHeader("X-Correlation-ID");
        long startTime = System.currentTimeMillis();
        
        logger.info("POST /api/simulation/stop-all - Stopping all simulations [{}]", correlationId);
        
        try {
            failureSimulationService.stopAllSimulations();
            long duration = System.currentTimeMillis() - startTime;
            
            logger.info("POST /api/simulation/stop-all - All simulations stopped [{}]", correlationId);
            
            ApiResponse<String> response = ApiResponse.success(
                "All simulations stopped", correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            logger.error("POST /api/simulation/stop-all - Error stopping all simulations [{}]: {}", 
                        correlationId, e.getMessage(), e);
            
            ApiResponse<String> response = ApiResponse.internalError(
                "Failed to stop all simulations: " + e.getMessage(), correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}
