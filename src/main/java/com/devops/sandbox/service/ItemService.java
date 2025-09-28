package com.devops.sandbox.service;

import com.devops.sandbox.model.Item;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Item Service
 * 
 * This service provides CRUD operations for Item entities. It's designed to simulate
 * typical business logic that you would find in a real-world application, including
 * data validation, business rules, and error handling.
 * 
 * The service is intentionally kept simple but includes patterns that are common
 * in production applications:
 * - In-memory data storage (simulating database operations)
 * - Data validation and business logic
 * - Error handling and exception management
 * - Logging for observability
 * - Performance considerations
 * 
 * This service helps test various DevOps scenarios:
 * - Database connection failures (simulated)
 * - Slow query performance
 * - Data corruption issues
 * - Memory usage patterns
 * - Thread safety in concurrent environments
 * 
 * @author DevOps Sandbox Team
 * @version 1.0.0
 */
@Service
public class ItemService {
    
    private static final Logger logger = LoggerFactory.getLogger(ItemService.class);
    
    /**
     * In-memory storage for items (simulating database)
     * Using ConcurrentHashMap for thread safety in multi-threaded environments
     */
    private final Map<Long, Item> items = new ConcurrentHashMap<>();
    
    /**
     * Atomic counter for generating unique IDs
     * Thread-safe alternative to regular long counter
     */
    private final AtomicLong idGenerator = new AtomicLong(1);
    
    /**
     * Retrieves all items
     * 
     * @return List of all items
     */
    public List<Item> getAllItems() {
        logger.debug("Retrieving all items, current count: {}", items.size());
        return new ArrayList<>(items.values());
    }
    
    /**
     * Retrieves an item by ID
     * 
     * @param id The item ID
     * @return Optional containing the item if found
     */
    public Optional<Item> getItemById(Long id) {
        logger.debug("Retrieving item with ID: {}", id);
        Item item = items.get(id);
        if (item != null) {
            logger.debug("Item found: {}", item.getName());
        } else {
            logger.debug("Item not found with ID: {}", id);
        }
        return Optional.ofNullable(item);
    }
    
    /**
     * Creates a new item
     * 
     * @param item The item to create (ID will be generated)
     * @return The created item with generated ID
     * @throws IllegalArgumentException if item data is invalid
     */
    public Item createItem(Item item) {
        logger.info("Creating new item: {}", item.getName());
        
        // Validate item data
        validateItem(item);
        
        // Generate new ID
        Long newId = idGenerator.getAndIncrement();
        item.setId(newId);
        
        // Set timestamps
        LocalDateTime now = LocalDateTime.now();
        item.setCreatedAt(now);
        item.setUpdatedAt(now);
        
        // Store the item
        items.put(newId, item);
        
        logger.info("Item created successfully with ID: {}", newId);
        return item;
    }
    
    /**
     * Updates an existing item
     * 
     * @param id The ID of the item to update
     * @param updatedItem The updated item data
     * @return The updated item
     * @throws IllegalArgumentException if item is not found or data is invalid
     */
    public Item updateItem(Long id, Item updatedItem) {
        logger.info("Updating item with ID: {}", id);
        
        // Check if item exists
        Item existingItem = items.get(id);
        if (existingItem == null) {
            logger.warn("Attempted to update non-existent item with ID: {}", id);
            throw new IllegalArgumentException("Item not found with ID: " + id);
        }
        
        // Validate updated item data
        validateItem(updatedItem);
        
        // Preserve original ID and creation timestamp
        updatedItem.setId(id);
        updatedItem.setCreatedAt(existingItem.getCreatedAt());
        updatedItem.setUpdatedAt(LocalDateTime.now());
        
        // Update the item
        items.put(id, updatedItem);
        
        logger.info("Item updated successfully: {}", updatedItem.getName());
        return updatedItem;
    }
    
    /**
     * Deletes an item by ID
     * 
     * @param id The ID of the item to delete
     * @return true if item was deleted, false if not found
     */
    public boolean deleteItem(Long id) {
        logger.info("Deleting item with ID: {}", id);
        
        Item removedItem = items.remove(id);
        boolean deleted = removedItem != null;
        
        if (deleted) {
            logger.info("Item deleted successfully: {}", removedItem.getName());
        } else {
            logger.warn("Attempted to delete non-existent item with ID: {}", id);
        }
        
        return deleted;
    }
    
    /**
     * Searches items by category
     * 
     * @param category The category to search for
     * @return List of items in the specified category
     */
    public List<Item> getItemsByCategory(String category) {
        logger.debug("Searching items by category: {}", category);
        
        return items.values().stream()
                .filter(item -> category.equalsIgnoreCase(item.getCategory()))
                .toList();
    }
    
    /**
     * Gets the total count of items
     * 
     * @return The number of items stored
     */
    public long getItemCount() {
        return items.size();
    }
    
    /**
     * Clears all items (useful for testing)
     * 
     * @return The number of items that were cleared
     */
    public long clearAllItems() {
        logger.warn("Clearing all items, count: {}", items.size());
        long count = items.size();
        items.clear();
        return count;
    }
    
    /**
     * Validates item data
     * 
     * @param item The item to validate
     * @throws IllegalArgumentException if validation fails
     */
    private void validateItem(Item item) {
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null");
        }
        
        if (item.getName() == null || item.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Item name cannot be null or empty");
        }
        
        if (item.getPrice() == null || item.getPrice() <= 0) {
            throw new IllegalArgumentException("Item price must be positive");
        }
        
        // Additional business validation
        if (item.getName().length() > 100) {
            throw new IllegalArgumentException("Item name cannot exceed 100 characters");
        }
        
        if (item.getDescription() != null && item.getDescription().length() > 500) {
            throw new IllegalArgumentException("Item description cannot exceed 500 characters");
        }
    }
    
    /**
     * Gets memory usage statistics
     * Useful for monitoring and observability
     * 
     * @return Map containing memory usage information
     */
    public Map<String, Object> getMemoryStats() {
        Map<String, Object> stats = new ConcurrentHashMap<>();
        stats.put("itemCount", items.size());
        stats.put("nextId", idGenerator.get());
        stats.put("memoryUsage", Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory());
        stats.put("maxMemory", Runtime.getRuntime().maxMemory());
        stats.put("freeMemory", Runtime.getRuntime().freeMemory());
        return stats;
    }
}
