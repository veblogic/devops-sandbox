package com.devops.sandbox.controller;

import com.devops.sandbox.model.ApiResponse;
import com.devops.sandbox.model.Item;
import com.devops.sandbox.service.ItemService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Item Controller
 * 
 * This controller provides RESTful API endpoints for managing Item entities.
 * It demonstrates typical CRUD operations and includes comprehensive error handling,
 * validation, and observability features that are essential for production applications.
 * 
 * The controller includes:
 * - Standard CRUD operations (Create, Read, Update, Delete)
 * - Input validation using Bean Validation annotations
 * - Comprehensive error handling with appropriate HTTP status codes
 * - Request/response logging for observability
 * - Correlation ID support for distributed tracing
 * - Performance monitoring hooks
 * 
 * This controller helps test various DevOps scenarios:
 * - API performance and latency
 * - Error handling and status code management
 * - Input validation and security
 * - Request/response logging and monitoring
 * - Load testing and stress testing
 * 
 * @author DevOps Sandbox Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/items")
@CrossOrigin(origins = "*") // Allow CORS for frontend integration
public class ItemController {
    
    private static final Logger logger = LoggerFactory.getLogger(ItemController.class);
    
    private final ItemService itemService;
    
    @Autowired
    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }
    
    /**
     * GET /api/items
     * 
     * Retrieves all items
     * 
     * @param request HTTP request for correlation ID extraction
     * @return List of all items
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<Item>>> getAllItems(HttpServletRequest request) {
        String correlationId = request.getHeader("X-Correlation-ID");
        long startTime = System.currentTimeMillis();
        
        logger.info("GET /api/items - Retrieving all items [{}]", correlationId);
        
        try {
            List<Item> items = itemService.getAllItems();
            long duration = System.currentTimeMillis() - startTime;
            
            logger.info("GET /api/items - Retrieved {} items in {}ms [{}]", 
                       items.size(), duration, correlationId);
            
            ApiResponse<List<Item>> response = ApiResponse.success(items, correlationId);
            response.setDurationMs(duration);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            logger.error("GET /api/items - Error retrieving items [{}]: {}", 
                        correlationId, e.getMessage(), e);
            
            ApiResponse<List<Item>> response = ApiResponse.internalError(
                "Failed to retrieve items: " + e.getMessage(), correlationId);
            response.setDurationMs(duration);
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * GET /api/items/{id}
     * 
     * Retrieves a specific item by ID
     * 
     * @param id The item ID
     * @param request HTTP request for correlation ID extraction
     * @return The item if found, 404 if not found
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Item>> getItemById(@PathVariable Long id, 
                                                        HttpServletRequest request) {
        String correlationId = request.getHeader("X-Correlation-ID");
        long startTime = System.currentTimeMillis();
        
        logger.info("GET /api/items/{} - Retrieving item [{}]", id, correlationId);
        
        try {
            Optional<Item> item = itemService.getItemById(id);
            long duration = System.currentTimeMillis() - startTime;
            
            if (item.isPresent()) {
                logger.info("GET /api/items/{} - Item found: {} [{}]", 
                           id, item.get().getName(), correlationId);
                
                ApiResponse<Item> response = ApiResponse.success(item.get(), correlationId);
                response.setDurationMs(duration);
                return ResponseEntity.ok(response);
            } else {
                logger.warn("GET /api/items/{} - Item not found [{}]", id, correlationId);
                
                ApiResponse<Item> response = ApiResponse.notFound(
                    "Item not found with ID: " + id, correlationId);
                response.setDurationMs(duration);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            logger.error("GET /api/items/{} - Error retrieving item [{}]: {}", 
                        id, correlationId, e.getMessage(), e);
            
            ApiResponse<Item> response = ApiResponse.internalError(
                "Failed to retrieve item: " + e.getMessage(), correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * POST /api/items
     * 
     * Creates a new item
     * 
     * @param item The item to create
     * @param request HTTP request for correlation ID extraction
     * @return The created item
     */
    @PostMapping
    public ResponseEntity<ApiResponse<Item>> createItem(@Valid @RequestBody Item item, 
                                                       HttpServletRequest request) {
        String correlationId = request.getHeader("X-Correlation-ID");
        long startTime = System.currentTimeMillis();
        
        logger.info("POST /api/items - Creating item: {} [{}]", item.getName(), correlationId);
        
        try {
            Item createdItem = itemService.createItem(item);
            long duration = System.currentTimeMillis() - startTime;
            
            logger.info("POST /api/items - Item created with ID: {} [{}]", 
                       createdItem.getId(), correlationId);
            
            ApiResponse<Item> response = ApiResponse.success(createdItem, correlationId);
            response.setDurationMs(duration);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
            
        } catch (IllegalArgumentException e) {
            long duration = System.currentTimeMillis() - startTime;
            logger.warn("POST /api/items - Validation error [{}]: {}", 
                       correlationId, e.getMessage());
            
            ApiResponse<Item> response = ApiResponse.badRequest(e.getMessage(), correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            logger.error("POST /api/items - Error creating item [{}]: {}", 
                        correlationId, e.getMessage(), e);
            
            ApiResponse<Item> response = ApiResponse.internalError(
                "Failed to create item: " + e.getMessage(), correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * PUT /api/items/{id}
     * 
     * Updates an existing item
     * 
     * @param id The item ID
     * @param item The updated item data
     * @param request HTTP request for correlation ID extraction
     * @return The updated item
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Item>> updateItem(@PathVariable Long id, 
                                                       @Valid @RequestBody Item item, 
                                                       HttpServletRequest request) {
        String correlationId = request.getHeader("X-Correlation-ID");
        long startTime = System.currentTimeMillis();
        
        logger.info("PUT /api/items/{} - Updating item [{}]", id, correlationId);
        
        try {
            Item updatedItem = itemService.updateItem(id, item);
            long duration = System.currentTimeMillis() - startTime;
            
            logger.info("PUT /api/items/{} - Item updated successfully [{}]", 
                       id, correlationId);
            
            ApiResponse<Item> response = ApiResponse.success(updatedItem, correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            long duration = System.currentTimeMillis() - startTime;
            logger.warn("PUT /api/items/{} - Error updating item [{}]: {}", 
                       id, correlationId, e.getMessage());
            
            ApiResponse<Item> response = ApiResponse.badRequest(e.getMessage(), correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            logger.error("PUT /api/items/{} - Error updating item [{}]: {}", 
                        id, correlationId, e.getMessage(), e);
            
            ApiResponse<Item> response = ApiResponse.internalError(
                "Failed to update item: " + e.getMessage(), correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * DELETE /api/items/{id}
     * 
     * Deletes an item by ID
     * 
     * @param id The item ID
     * @param request HTTP request for correlation ID extraction
     * @return Success or not found response
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteItem(@PathVariable Long id, 
                                                         HttpServletRequest request) {
        String correlationId = request.getHeader("X-Correlation-ID");
        long startTime = System.currentTimeMillis();
        
        logger.info("DELETE /api/items/{} - Deleting item [{}]", id, correlationId);
        
        try {
            boolean deleted = itemService.deleteItem(id);
            long duration = System.currentTimeMillis() - startTime;
            
            if (deleted) {
                logger.info("DELETE /api/items/{} - Item deleted successfully [{}]", 
                           id, correlationId);
                
                ApiResponse<String> response = ApiResponse.success(
                    "Item deleted successfully", correlationId);
                response.setDurationMs(duration);
                return ResponseEntity.ok(response);
            } else {
                logger.warn("DELETE /api/items/{} - Item not found [{}]", id, correlationId);
                
                ApiResponse<String> response = ApiResponse.notFound(
                    "Item not found with ID: " + id, correlationId);
                response.setDurationMs(duration);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            logger.error("DELETE /api/items/{} - Error deleting item [{}]: {}", 
                        id, correlationId, e.getMessage(), e);
            
            ApiResponse<String> response = ApiResponse.internalError(
                "Failed to delete item: " + e.getMessage(), correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * GET /api/items/category/{category}
     * 
     * Retrieves items by category
     * 
     * @param category The category to search for
     * @param request HTTP request for correlation ID extraction
     * @return List of items in the specified category
     */
    @GetMapping("/category/{category}")
    public ResponseEntity<ApiResponse<List<Item>>> getItemsByCategory(@PathVariable String category, 
                                                                     HttpServletRequest request) {
        String correlationId = request.getHeader("X-Correlation-ID");
        long startTime = System.currentTimeMillis();
        
        logger.info("GET /api/items/category/{} - Searching by category [{}]", 
                   category, correlationId);
        
        try {
            List<Item> items = itemService.getItemsByCategory(category);
            long duration = System.currentTimeMillis() - startTime;
            
            logger.info("GET /api/items/category/{} - Found {} items [{}]", 
                       category, items.size(), correlationId);
            
            ApiResponse<List<Item>> response = ApiResponse.success(items, correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            logger.error("GET /api/items/category/{} - Error searching by category [{}]: {}", 
                        category, correlationId, e.getMessage(), e);
            
            ApiResponse<List<Item>> response = ApiResponse.internalError(
                "Failed to search items by category: " + e.getMessage(), correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * GET /api/items/stats
     * 
     * Retrieves statistics about items and memory usage
     * 
     * @param request HTTP request for correlation ID extraction
     * @return Statistics about the item service
     */
    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getItemStats(HttpServletRequest request) {
        String correlationId = request.getHeader("X-Correlation-ID");
        long startTime = System.currentTimeMillis();
        
        logger.info("GET /api/items/stats - Retrieving item statistics [{}]", correlationId);
        
        try {
            Map<String, Object> stats = itemService.getMemoryStats();
            long duration = System.currentTimeMillis() - startTime;
            
            logger.info("GET /api/items/stats - Statistics retrieved [{}]", correlationId);
            
            ApiResponse<Map<String, Object>> response = ApiResponse.success(stats, correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            logger.error("GET /api/items/stats - Error retrieving statistics [{}]: {}", 
                        correlationId, e.getMessage(), e);
            
            ApiResponse<Map<String, Object>> response = ApiResponse.internalError(
                "Failed to retrieve statistics: " + e.getMessage(), correlationId);
            response.setDurationMs(duration);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}
