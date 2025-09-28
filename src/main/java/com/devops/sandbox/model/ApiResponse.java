package com.devops.sandbox.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Standard API Response Wrapper
 * 
 * This class provides a consistent response format for all API endpoints.
 * It includes metadata about the request/response cycle that is useful for
 * observability, debugging, and monitoring purposes.
 * 
 * The ApiResponse class helps with:
 * - Consistent API response formatting
 * - Request correlation and tracing
 * - Error handling standardization
 * - Performance monitoring (response time tracking)
 * - Debugging and troubleshooting
 * 
 * This is particularly useful for DevOps scenarios where you need to:
 * - Track request flows across services
 * - Monitor API performance and errors
 * - Debug issues in production environments
 * - Implement proper error handling patterns
 * 
 * @author DevOps Sandbox Team
 * @version 1.0.0
 */
public class ApiResponse<T> {
    
    /**
     * Indicates whether the request was successful
     */
    @JsonProperty("success")
    private boolean success;
    
    /**
     * HTTP status code of the response
     */
    @JsonProperty("status")
    private int status;
    
    /**
     * Human-readable message describing the result
     */
    @JsonProperty("message")
    private String message;
    
    /**
     * The actual data payload (can be any type)
     */
    @JsonProperty("data")
    private T data;
    
    /**
     * Unique identifier for tracing this request
     * Useful for correlating logs and metrics
     */
    @JsonProperty("requestId")
    private String requestId;
    
    /**
     * Timestamp when the response was generated
     */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
    @JsonProperty("timestamp")
    private LocalDateTime timestamp;
    
    /**
     * Time taken to process the request in milliseconds
     * Useful for performance monitoring
     */
    @JsonProperty("durationMs")
    private long durationMs;
    
    /**
     * Additional metadata about the request/response
     * Can include things like pagination info, warnings, etc.
     */
    @JsonProperty("metadata")
    private Map<String, Object> metadata;
    
    /**
     * Default constructor
     */
    public ApiResponse() {
        this.timestamp = LocalDateTime.now();
    }
    
    /**
     * Constructor for successful responses
     * 
     * @param data The response data
     * @param requestId Unique identifier for the request
     */
    public ApiResponse(T data, String requestId) {
        this();
        this.success = true;
        this.status = 200;
        this.message = "Success";
        this.data = data;
        this.requestId = requestId;
    }
    
    /**
     * Constructor for error responses
     * 
     * @param status HTTP status code
     * @param message Error message
     * @param requestId Unique identifier for the request
     */
    public ApiResponse(int status, String message, String requestId) {
        this();
        this.success = false;
        this.status = status;
        this.message = message;
        this.requestId = requestId;
    }
    
    /**
     * Constructor with all fields
     * 
     * @param success Whether the request was successful
     * @param status HTTP status code
     * @param message Response message
     * @param data Response data
     * @param requestId Request identifier
     * @param durationMs Processing duration
     * @param metadata Additional metadata
     */
    public ApiResponse(boolean success, int status, String message, T data, 
                      String requestId, long durationMs, Map<String, Object> metadata) {
        this();
        this.success = success;
        this.status = status;
        this.message = message;
        this.data = data;
        this.requestId = requestId;
        this.durationMs = durationMs;
        this.metadata = metadata;
    }
    
    // Static factory methods for common response types
    
    /**
     * Creates a successful response with data
     * 
     * @param data The response data
     * @param requestId Request identifier
     * @return ApiResponse with success=true
     */
    public static <T> ApiResponse<T> success(T data, String requestId) {
        return new ApiResponse<>(data, requestId);
    }
    
    /**
     * Creates a successful response with data and custom message
     * 
     * @param data The response data
     * @param message Custom success message
     * @param requestId Request identifier
     * @return ApiResponse with success=true
     */
    public static <T> ApiResponse<T> success(T data, String message, String requestId) {
        ApiResponse<T> response = new ApiResponse<>(data, requestId);
        response.setMessage(message);
        return response;
    }
    
    /**
     * Creates an error response
     * 
     * @param status HTTP status code
     * @param message Error message
     * @param requestId Request identifier
     * @return ApiResponse with success=false
     */
    public static <T> ApiResponse<T> error(int status, String message, String requestId) {
        return new ApiResponse<>(status, message, requestId);
    }
    
    /**
     * Creates a bad request error response
     * 
     * @param message Error message
     * @param requestId Request identifier
     * @return ApiResponse with status 400
     */
    public static <T> ApiResponse<T> badRequest(String message, String requestId) {
        return error(400, message, requestId);
    }
    
    /**
     * Creates a not found error response
     * 
     * @param message Error message
     * @param requestId Request identifier
     * @return ApiResponse with status 404
     */
    public static <T> ApiResponse<T> notFound(String message, String requestId) {
        return error(404, message, requestId);
    }
    
    /**
     * Creates an internal server error response
     * 
     * @param message Error message
     * @param requestId Request identifier
     * @return ApiResponse with status 500
     */
    public static <T> ApiResponse<T> internalError(String message, String requestId) {
        return error(500, message, requestId);
    }
    
    // Getters and Setters
    
    public boolean isSuccess() {
        return success;
    }
    
    public void setSuccess(boolean success) {
        this.success = success;
    }
    
    public int getStatus() {
        return status;
    }
    
    public void setStatus(int status) {
        this.status = status;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public T getData() {
        return data;
    }
    
    public void setData(T data) {
        this.data = data;
    }
    
    public String getRequestId() {
        return requestId;
    }
    
    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    public long getDurationMs() {
        return durationMs;
    }
    
    public void setDurationMs(long durationMs) {
        this.durationMs = durationMs;
    }
    
    public Map<String, Object> getMetadata() {
        return metadata;
    }
    
    public void setMetadata(Map<String, Object> metadata) {
        this.metadata = metadata;
    }
}
