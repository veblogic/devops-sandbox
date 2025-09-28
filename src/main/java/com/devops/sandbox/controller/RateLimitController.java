package com.devops.sandbox.controller;

import com.devops.sandbox.model.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Rate Limit Controller
 * 
 * This controller demonstrates rate limiting functionality, which is a crucial
 * aspect of API management and protection in production environments. Rate limiting
 * helps prevent abuse, ensures fair usage, and protects backend services from
 * being overwhelmed by excessive requests.
 * 
 * The controller provides:
 * - Simple rate limiting based on request count per time window
 * - Configurable rate limits and time windows
 * - Rate limit headers in responses
 * - Different rate limit strategies (per IP, per user, global)
 * - Rate limit status and statistics
 * 
 * This helps with DevOps scenarios like:
 * - API gateway configuration
 * - DDoS protection
 * - Resource protection and fair usage
 * - Monitoring and alerting on rate limit violations
 * - Capacity planning and scaling decisions
 * 
 * @author DevOps Sandbox Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class RateLimitController {
    
    private static final Logger logger = LoggerFactory.getLogger(RateLimitController.class);
    
    // Rate limiting configuration
    private static final int DEFAULT_RATE_LIMIT = 10; // requests per minute
    private static final long RATE_LIMIT_WINDOW_MS = 60000; // 1 minute
    
    // Rate limiting state
    private final Map<String, RateLimitInfo> rateLimitMap = new ConcurrentHashMap<>();
    private final AtomicLong totalRequests = new AtomicLong(0);
    private final AtomicLong rateLimitedRequests = new AtomicLong(0);
    
    /**
     * Rate limit information for a client
     */
    private static class RateLimitInfo {
        private final AtomicInteger requestCount = new AtomicInteger(0);
        private final AtomicLong windowStart = new AtomicLong(System.currentTimeMillis());
        
        public int getRequestCount() {
            return requestCount.get();
        }
        
        public long getWindowStart() {
            return windowStart.get();
        }
        
        public void incrementRequest() {
            requestCount.incrementAndGet();
        }
        
        public void resetWindow() {
            requestCount.set(0);
            windowStart.set(System.currentTimeMillis());
        }
        
        public boolean isWindowExpired() {
            return System.currentTimeMillis() - windowStart.get() > RATE_LIMIT_WINDOW_MS;
        }
    }
    
    /**
     * GET /api/rate-limited
     * 
     * Endpoint that demonstrates rate limiting functionality
     * 
     * @param request HTTP request for correlation ID extraction
     * @return Response with rate limit information
     */
    @GetMapping("/rate-limited")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getRateLimited(HttpServletRequest request) {
        String correlationId = request.getHeader("X-Correlation-ID");
        String clientId = getClientId(request);
        long startTime = System.currentTimeMillis();
        
        logger.debug("GET /api/rate-limited - Rate limited endpoint accessed by {} [{}]", 
                   clientId, correlationId);
        
        try {
            totalRequests.incrementAndGet();
            
            // Check rate limit
            if (isRateLimited(clientId)) {
                rateLimitedRequests.incrementAndGet();
                
                logger.warn("GET /api/rate-limited - Rate limit exceeded for client {} [{}]", 
                           clientId, correlationId);
                
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("error", "Rate limit exceeded");
                errorResponse.put("message", "Too many requests. Please try again later.");
                errorResponse.put("clientId", clientId);
                errorResponse.put("timestamp", LocalDateTime.now());
                
                long duration = System.currentTimeMillis() - startTime;
                
                ApiResponse<Map<String, Object>> response = ApiResponse.error(
                    429, "Rate limit exceeded", correlationId);
                response.setData(errorResponse);
                response.setDurationMs(duration);
                
                // Add rate limit headers
                ResponseEntity<ApiResponse<Map<String, Object>>> responseEntity = 
                    ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(response);
                
                return addRateLimitHeaders(responseEntity, clientId, DEFAULT_RATE_LIMIT);
            }
            
            // Process request
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Rate limited endpoint accessed successfully");
            response.put("clientId", clientId);
            response.put("timestamp", LocalDateTime.now());
            response.put("rateLimitInfo", getRateLimitInfo(clientId));
            
            long duration = System.currentTimeMillis() - startTime;
            
            logger.debug("GET /api/rate-limited - Request processed for client {} [{}]", 
                        clientId, correlationId);
            
            ApiResponse<Map<String, Object>> apiResponse = ApiResponse.success(response, correlationId);
            apiResponse.setDurationMs(duration);
            
            ResponseEntity<ApiResponse<Map<String, Object>>> responseEntity = 
                ResponseEntity.ok(apiResponse);
            
            return addRateLimitHeaders(responseEntity, clientId, DEFAULT_RATE_LIMIT);
            
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            logger.error("GET /api/rate-limited - Error in rate limited endpoint [{}]: {}", 
                        correlationId, e.getMessage(), e);
            
            ApiResponse<Map<String, Object>> response = ApiResponse.internalError(
                "Rate limited endpoint error: " + e.getMessage(), correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * GET /api/rate-limit/status
     * 
     * Retrieves rate limiting status and statistics
     * 
     * @param request HTTP request for correlation ID extraction
     * @return Rate limiting status and statistics
     */
    @GetMapping("/rate-limit/status")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getRateLimitStatus(HttpServletRequest request) {
        String correlationId = request.getHeader("X-Correlation-ID");
        long startTime = System.currentTimeMillis();
        
        logger.debug("GET /api/rate-limit/status - Rate limit status requested [{}]", correlationId);
        
        try {
            Map<String, Object> status = new HashMap<>();
            status.put("totalRequests", totalRequests.get());
            status.put("rateLimitedRequests", rateLimitedRequests.get());
            status.put("activeClients", rateLimitMap.size());
            status.put("rateLimit", DEFAULT_RATE_LIMIT);
            status.put("windowMs", RATE_LIMIT_WINDOW_MS);
            status.put("timestamp", LocalDateTime.now());
            
            // Client-specific information
            Map<String, Object> clientInfo = new HashMap<>();
            for (Map.Entry<String, RateLimitInfo> entry : rateLimitMap.entrySet()) {
                String clientId = entry.getKey();
                RateLimitInfo info = entry.getValue();
                
                Map<String, Object> clientData = new HashMap<>();
                clientData.put("requestCount", info.getRequestCount());
                clientData.put("windowStart", info.getWindowStart());
                clientData.put("windowExpired", info.isWindowExpired());
                
                clientInfo.put(clientId, clientData);
            }
            status.put("clients", clientInfo);
            
            long duration = System.currentTimeMillis() - startTime;
            
            logger.debug("GET /api/rate-limit/status - Rate limit status generated [{}]", correlationId);
            
            ApiResponse<Map<String, Object>> response = ApiResponse.success(status, correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            logger.error("GET /api/rate-limit/status - Error generating rate limit status [{}]: {}", 
                        correlationId, e.getMessage(), e);
            
            ApiResponse<Map<String, Object>> response = ApiResponse.internalError(
                "Failed to generate rate limit status: " + e.getMessage(), correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * POST /api/rate-limit/reset
     * 
     * Resets rate limiting for a specific client or all clients
     * 
     * @param clientId Optional client ID to reset (if not provided, resets all)
     * @param request HTTP request for correlation ID extraction
     * @return Success response
     */
    @PostMapping("/rate-limit/reset")
    public ResponseEntity<ApiResponse<String>> resetRateLimit(@RequestParam(required = false) String clientId, 
                                                            HttpServletRequest request) {
        String correlationId = request.getHeader("X-Correlation-ID");
        long startTime = System.currentTimeMillis();
        
        logger.info("POST /api/rate-limit/reset - Rate limit reset requested for client {} [{}]", 
                   clientId != null ? clientId : "all", correlationId);
        
        try {
            if (clientId != null) {
                // Reset specific client
                RateLimitInfo info = rateLimitMap.get(clientId);
                if (info != null) {
                    info.resetWindow();
                    logger.info("POST /api/rate-limit/reset - Rate limit reset for client {} [{}]", 
                               clientId, correlationId);
                }
            } else {
                // Reset all clients
                rateLimitMap.values().forEach(RateLimitInfo::resetWindow);
                logger.info("POST /api/rate-limit/reset - Rate limit reset for all clients [{}]", 
                           correlationId);
            }
            
            long duration = System.currentTimeMillis() - startTime;
            
            ApiResponse<String> response = ApiResponse.success(
                "Rate limit reset successfully", correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            logger.error("POST /api/rate-limit/reset - Error resetting rate limit [{}]: {}", 
                        correlationId, e.getMessage(), e);
            
            ApiResponse<String> response = ApiResponse.internalError(
                "Failed to reset rate limit: " + e.getMessage(), correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * Checks if a client has exceeded the rate limit
     * 
     * @param clientId The client identifier
     * @return true if rate limited, false otherwise
     */
    private boolean isRateLimited(String clientId) {
        RateLimitInfo info = rateLimitMap.computeIfAbsent(clientId, k -> new RateLimitInfo());
        
        // Reset window if expired
        if (info.isWindowExpired()) {
            info.resetWindow();
        }
        
        // Check if rate limit exceeded
        if (info.getRequestCount() >= DEFAULT_RATE_LIMIT) {
            return true;
        }
        
        // Increment request count
        info.incrementRequest();
        return false;
    }
    
    /**
     * Gets rate limit information for a client
     * 
     * @param clientId The client identifier
     * @return Rate limit information
     */
    private Map<String, Object> getRateLimitInfo(String clientId) {
        RateLimitInfo info = rateLimitMap.get(clientId);
        Map<String, Object> rateLimitInfo = new HashMap<>();
        
        if (info != null) {
            rateLimitInfo.put("requestCount", info.getRequestCount());
            rateLimitInfo.put("limit", DEFAULT_RATE_LIMIT);
            rateLimitInfo.put("remaining", Math.max(0, DEFAULT_RATE_LIMIT - info.getRequestCount()));
            rateLimitInfo.put("windowStart", info.getWindowStart());
            rateLimitInfo.put("windowExpired", info.isWindowExpired());
        } else {
            rateLimitInfo.put("requestCount", 0);
            rateLimitInfo.put("limit", DEFAULT_RATE_LIMIT);
            rateLimitInfo.put("remaining", DEFAULT_RATE_LIMIT);
            rateLimitInfo.put("windowStart", System.currentTimeMillis());
            rateLimitInfo.put("windowExpired", false);
        }
        
        return rateLimitInfo;
    }
    
    /**
     * Adds rate limit headers to the response
     * 
     * @param responseEntity The response entity
     * @param clientId The client identifier
     * @param limit The rate limit
     * @return Response entity with rate limit headers
     */
    private ResponseEntity<ApiResponse<Map<String, Object>>> addRateLimitHeaders(
            ResponseEntity<ApiResponse<Map<String, Object>>> responseEntity, 
            String clientId, int limit) {
        
        RateLimitInfo info = rateLimitMap.get(clientId);
        if (info != null) {
            int remaining = Math.max(0, limit - info.getRequestCount());
            long resetTime = info.getWindowStart() + RATE_LIMIT_WINDOW_MS;
            
            // Add standard rate limit headers
            responseEntity.getHeaders().add("X-RateLimit-Limit", String.valueOf(limit));
            responseEntity.getHeaders().add("X-RateLimit-Remaining", String.valueOf(remaining));
            responseEntity.getHeaders().add("X-RateLimit-Reset", String.valueOf(resetTime));
        }
        
        return responseEntity;
    }
    
    /**
     * Gets client identifier from request
     * 
     * @param request HTTP request
     * @return Client identifier
     */
    private String getClientId(HttpServletRequest request) {
        // Try to get client ID from various sources
        String clientId = request.getHeader("X-Client-ID");
        if (clientId == null) {
            clientId = request.getHeader("X-Forwarded-For");
        }
        if (clientId == null) {
            clientId = request.getRemoteAddr();
        }
        if (clientId == null) {
            clientId = "unknown";
        }
        
        return clientId;
    }
}
