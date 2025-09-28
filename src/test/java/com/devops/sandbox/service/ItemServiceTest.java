package com.devops.sandbox.service;

import com.devops.sandbox.model.Item;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Item Service Tests
 * 
 * This class contains comprehensive unit tests for the ItemService class.
 * The tests verify that all CRUD operations work correctly and that the
 * service handles edge cases and error conditions properly.
 * 
 * The tests cover:
 * - Creating items with valid and invalid data
 * - Retrieving items by ID and category
 * - Updating existing items
 * - Deleting items
 * - Error handling and validation
 * - Memory statistics and monitoring
 * 
 * @author DevOps Sandbox Team
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class ItemServiceTest {

    private ItemService itemService;

    @BeforeEach
    void setUp() {
        itemService = new ItemService();
    }

    /**
     * Test creating a valid item
     */
    @Test
    void testCreateItem_ValidItem_ReturnsCreatedItem() {
        // Arrange
        Item item = new Item("Test Item", "Test Description", 99.99, "Test Category");

        // Act
        Item createdItem = itemService.createItem(item);

        // Assert
        assertNotNull(createdItem);
        assertNotNull(createdItem.getId());
        assertEquals("Test Item", createdItem.getName());
        assertEquals("Test Description", createdItem.getDescription());
        assertEquals(99.99, createdItem.getPrice());
        assertEquals("Test Category", createdItem.getCategory());
        assertNotNull(createdItem.getCreatedAt());
        assertNotNull(createdItem.getUpdatedAt());
    }

    /**
     * Test creating an item with null name throws exception
     */
    @Test
    void testCreateItem_NullName_ThrowsException() {
        // Arrange
        Item item = new Item(null, "Test Description", 99.99, "Test Category");

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            itemService.createItem(item);
        });

        assertEquals("Item name cannot be null or empty", exception.getMessage());
    }

    /**
     * Test creating an item with empty name throws exception
     */
    @Test
    void testCreateItem_EmptyName_ThrowsException() {
        // Arrange
        Item item = new Item("", "Test Description", 99.99, "Test Category");

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            itemService.createItem(item);
        });

        assertEquals("Item name cannot be null or empty", exception.getMessage());
    }

    /**
     * Test creating an item with null price throws exception
     */
    @Test
    void testCreateItem_NullPrice_ThrowsException() {
        // Arrange
        Item item = new Item("Test Item", "Test Description", null, "Test Category");

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            itemService.createItem(item);
        });

        assertEquals("Item price must be positive", exception.getMessage());
    }

    /**
     * Test creating an item with negative price throws exception
     */
    @Test
    void testCreateItem_NegativePrice_ThrowsException() {
        // Arrange
        Item item = new Item("Test Item", "Test Description", -10.0, "Test Category");

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            itemService.createItem(item);
        });

        assertEquals("Item price must be positive", exception.getMessage());
    }

    /**
     * Test creating an item with name too long throws exception
     */
    @Test
    void testCreateItem_NameTooLong_ThrowsException() {
        // Arrange
        String longName = "a".repeat(101);
        Item item = new Item(longName, "Test Description", 99.99, "Test Category");

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            itemService.createItem(item);
        });

        assertEquals("Item name cannot exceed 100 characters", exception.getMessage());
    }

    /**
     * Test creating an item with description too long throws exception
     */
    @Test
    void testCreateItem_DescriptionTooLong_ThrowsException() {
        // Arrange
        String longDescription = "a".repeat(501);
        Item item = new Item("Test Item", longDescription, 99.99, "Test Category");

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            itemService.createItem(item);
        });

        assertEquals("Item description cannot exceed 500 characters", exception.getMessage());
    }

    /**
     * Test retrieving all items when none exist
     */
    @Test
    void testGetAllItems_NoItems_ReturnsEmptyList() {
        // Act
        List<Item> items = itemService.getAllItems();

        // Assert
        assertNotNull(items);
        assertTrue(items.isEmpty());
    }

    /**
     * Test retrieving all items when items exist
     */
    @Test
    void testGetAllItems_ItemsExist_ReturnsAllItems() {
        // Arrange
        Item item1 = new Item("Item 1", "Description 1", 10.0, "Category 1");
        Item item2 = new Item("Item 2", "Description 2", 20.0, "Category 2");
        
        itemService.createItem(item1);
        itemService.createItem(item2);

        // Act
        List<Item> items = itemService.getAllItems();

        // Assert
        assertNotNull(items);
        assertEquals(2, items.size());
    }

    /**
     * Test retrieving item by ID when item exists
     */
    @Test
    void testGetItemById_ItemExists_ReturnsItem() {
        // Arrange
        Item item = new Item("Test Item", "Test Description", 99.99, "Test Category");
        Item createdItem = itemService.createItem(item);

        // Act
        Optional<Item> retrievedItem = itemService.getItemById(createdItem.getId());

        // Assert
        assertTrue(retrievedItem.isPresent());
        assertEquals(createdItem.getId(), retrievedItem.get().getId());
        assertEquals("Test Item", retrievedItem.get().getName());
    }

    /**
     * Test retrieving item by ID when item does not exist
     */
    @Test
    void testGetItemById_ItemNotExists_ReturnsEmpty() {
        // Act
        Optional<Item> retrievedItem = itemService.getItemById(999L);

        // Assert
        assertFalse(retrievedItem.isPresent());
    }

    /**
     * Test updating an existing item
     */
    @Test
    void testUpdateItem_ValidUpdate_ReturnsUpdatedItem() {
        // Arrange
        Item item = new Item("Original Name", "Original Description", 99.99, "Original Category");
        Item createdItem = itemService.createItem(item);
        
        Item updatedItem = new Item("Updated Name", "Updated Description", 199.99, "Updated Category");

        // Act
        Item result = itemService.updateItem(createdItem.getId(), updatedItem);

        // Assert
        assertNotNull(result);
        assertEquals(createdItem.getId(), result.getId());
        assertEquals("Updated Name", result.getName());
        assertEquals("Updated Description", result.getDescription());
        assertEquals(199.99, result.getPrice());
        assertEquals("Updated Category", result.getCategory());
        assertEquals(createdItem.getCreatedAt(), result.getCreatedAt());
        assertTrue(result.getUpdatedAt().isAfter(createdItem.getUpdatedAt()));
    }

    /**
     * Test updating a non-existent item throws exception
     */
    @Test
    void testUpdateItem_ItemNotExists_ThrowsException() {
        // Arrange
        Item updatedItem = new Item("Updated Name", "Updated Description", 199.99, "Updated Category");

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            itemService.updateItem(999L, updatedItem);
        });

        assertEquals("Item not found with ID: 999", exception.getMessage());
    }

    /**
     * Test deleting an existing item
     */
    @Test
    void testDeleteItem_ItemExists_ReturnsTrue() {
        // Arrange
        Item item = new Item("Test Item", "Test Description", 99.99, "Test Category");
        Item createdItem = itemService.createItem(item);

        // Act
        boolean deleted = itemService.deleteItem(createdItem.getId());

        // Assert
        assertTrue(deleted);
        assertFalse(itemService.getItemById(createdItem.getId()).isPresent());
    }

    /**
     * Test deleting a non-existent item returns false
     */
    @Test
    void testDeleteItem_ItemNotExists_ReturnsFalse() {
        // Act
        boolean deleted = itemService.deleteItem(999L);

        // Assert
        assertFalse(deleted);
    }

    /**
     * Test retrieving items by category
     */
    @Test
    void testGetItemsByCategory_ItemsExist_ReturnsFilteredItems() {
        // Arrange
        Item item1 = new Item("Item 1", "Description 1", 10.0, "Electronics");
        Item item2 = new Item("Item 2", "Description 2", 20.0, "Books");
        Item item3 = new Item("Item 3", "Description 3", 30.0, "Electronics");
        
        itemService.createItem(item1);
        itemService.createItem(item2);
        itemService.createItem(item3);

        // Act
        List<Item> electronicsItems = itemService.getItemsByCategory("Electronics");

        // Assert
        assertNotNull(electronicsItems);
        assertEquals(2, electronicsItems.size());
        assertTrue(electronicsItems.stream().allMatch(item -> "Electronics".equals(item.getCategory())));
    }

    /**
     * Test retrieving items by category when no items exist
     */
    @Test
    void testGetItemsByCategory_NoItems_ReturnsEmptyList() {
        // Act
        List<Item> items = itemService.getItemsByCategory("NonExistent");

        // Assert
        assertNotNull(items);
        assertTrue(items.isEmpty());
    }

    /**
     * Test getting item count
     */
    @Test
    void testGetItemCount_ItemsExist_ReturnsCorrectCount() {
        // Arrange
        Item item1 = new Item("Item 1", "Description 1", 10.0, "Category 1");
        Item item2 = new Item("Item 2", "Description 2", 20.0, "Category 2");
        
        itemService.createItem(item1);
        itemService.createItem(item2);

        // Act
        long count = itemService.getItemCount();

        // Assert
        assertEquals(2, count);
    }

    /**
     * Test clearing all items
     */
    @Test
    void testClearAllItems_ItemsExist_ReturnsCountAndClearsItems() {
        // Arrange
        Item item1 = new Item("Item 1", "Description 1", 10.0, "Category 1");
        Item item2 = new Item("Item 2", "Description 2", 20.0, "Category 2");
        
        itemService.createItem(item1);
        itemService.createItem(item2);

        // Act
        long clearedCount = itemService.clearAllItems();

        // Assert
        assertEquals(2, clearedCount);
        assertEquals(0, itemService.getItemCount());
        assertTrue(itemService.getAllItems().isEmpty());
    }

    /**
     * Test getting memory statistics
     */
    @Test
    void testGetMemoryStats_ReturnsValidStats() {
        // Arrange
        Item item = new Item("Test Item", "Test Description", 99.99, "Test Category");
        itemService.createItem(item);

        // Act
        Map<String, Object> stats = itemService.getMemoryStats();

        // Assert
        assertNotNull(stats);
        assertTrue(stats.containsKey("itemCount"));
        assertTrue(stats.containsKey("nextId"));
        assertTrue(stats.containsKey("memoryUsage"));
        assertTrue(stats.containsKey("maxMemory"));
        assertTrue(stats.containsKey("freeMemory"));
        
        assertEquals(1, stats.get("itemCount"));
        assertTrue((Long) stats.get("nextId") > 0);
        assertTrue((Long) stats.get("memoryUsage") >= 0);
        assertTrue((Long) stats.get("maxMemory") > 0);
        assertTrue((Long) stats.get("freeMemory") >= 0);
    }

    /**
     * Test that item touch method updates the updatedAt timestamp
     */
    @Test
    void testItemTouch_UpdatesTimestamp() {
        // Arrange
        Item item = new Item("Test Item", "Test Description", 99.99, "Test Category");
        Item createdItem = itemService.createItem(item);
        LocalDateTime originalUpdatedAt = createdItem.getUpdatedAt();

        // Act
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } // Small delay to ensure timestamp difference
        createdItem.touch();

        // Assert
        assertTrue(createdItem.getUpdatedAt().isAfter(originalUpdatedAt));
    }
}
