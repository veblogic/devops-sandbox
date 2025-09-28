package com.devops.sandbox.config;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.UUID;

/**
 * Correlation ID Filter
 * 
 * This filter automatically generates and manages correlation IDs for all HTTP requests.
 * Correlation IDs are essential for distributed tracing and log correlation in microservices
 * architectures and are a fundamental DevOps practice.
 * 
 * What this filter does:
 * - Generates a unique correlation ID for each incoming request
 * - Adds the correlation ID to the response headers
 * - Stores the correlation ID in the MDC (Mapped Diagnostic Context) for logging
 * - Preserves existing correlation IDs if they're already present in the request
 * 
 * Why this is important for DevOps:
 * - Enables request tracing across multiple services
 * - Makes it easy to correlate logs from different components
 * - Essential for debugging distributed systems
 * - Required for proper observability and monitoring
 * - Helps with performance analysis and bottleneck identification
 * 
 * The correlation ID follows the format: "req-" + UUID
 * It's added to both request and response headers as "X-Correlation-ID"
 * 
 * @author DevOps Sandbox Team
 * @version 1.0.0
 */
@Component
@Order(1) // High priority to ensure correlation ID is set early in the filter chain
public class CorrelationIdFilter implements Filter {
    
    /**
     * Header name for correlation ID
     */
    private static final String CORRELATION_ID_HEADER = "X-Correlation-ID";
    
    /**
     * MDC key for storing correlation ID in logs
     */
    private static final String CORRELATION_ID_MDC_KEY = "correlationId";
    
    /**
     * Prefix for generated correlation IDs
     */
    private static final String CORRELATION_ID_PREFIX = "req-";
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        try {
            // Get existing correlation ID from request headers, or generate a new one
            String correlationId = getOrGenerateCorrelationId(httpRequest);
            
            // Add correlation ID to response headers
            httpResponse.setHeader(CORRELATION_ID_HEADER, correlationId);
            
            // Store correlation ID in MDC for logging
            MDC.put(CORRELATION_ID_MDC_KEY, correlationId);
            
            // Continue with the filter chain
            chain.doFilter(request, response);
            
        } finally {
            // Always clean up MDC to prevent memory leaks
            // This is crucial in thread-pooled environments like web servers
            MDC.remove(CORRELATION_ID_MDC_KEY);
        }
    }
    
    /**
     * Gets the correlation ID from request headers or generates a new one
     * 
     * @param request The HTTP request
     * @return The correlation ID to use for this request
     */
    private String getOrGenerateCorrelationId(HttpServletRequest request) {
        // Check if correlation ID is already present in request headers
        String existingCorrelationId = request.getHeader(CORRELATION_ID_HEADER);
        
        if (existingCorrelationId != null && !existingCorrelationId.trim().isEmpty()) {
            // Use existing correlation ID (useful for distributed tracing)
            return existingCorrelationId;
        } else {
            // Generate new correlation ID
            return CORRELATION_ID_PREFIX + UUID.randomUUID().toString();
        }
    }
}
