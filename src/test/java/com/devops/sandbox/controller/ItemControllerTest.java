package com.devops.sandbox.controller;

import com.devops.sandbox.model.Item;
import com.devops.sandbox.service.ItemService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Item Controller Tests
 * 
 * This class contains comprehensive unit tests for the ItemController class.
 * The tests verify that all REST endpoints work correctly and that the
 * controller handles various scenarios properly.
 * 
 * The tests cover:
 * - GET /api/items - Retrieve all items
 * - GET /api/items/{id} - Retrieve item by ID
 * - POST /api/items - Create new item
 * - PUT /api/items/{id} - Update existing item
 * - DELETE /api/items/{id} - Delete item
 * - GET /api/items/category/{category} - Retrieve items by category
 * - GET /api/items/stats - Retrieve item statistics
 * - Error handling and validation
 * - Response format and status codes
 * 
 * @author DevOps Sandbox Team
 * @version 1.0.0
 */
@WebMvcTest(ItemController.class)
class ItemControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ItemService itemService;

    @Autowired
    private ObjectMapper objectMapper;

    private Item testItem;

    @BeforeEach
    void setUp() {
        testItem = new Item("Test Item", "Test Description", 99.99, "Test Category");
        testItem.setId(1L);
        testItem.setCreatedAt(LocalDateTime.now());
        testItem.setUpdatedAt(LocalDateTime.now());
    }

    /**
     * Test GET /api/items - Retrieve all items successfully
     */
    @Test
    void testGetAllItems_Success_ReturnsItems() throws Exception {
        // Arrange
        List<Item> items = Arrays.asList(testItem);
        when(itemService.getAllItems()).thenReturn(items);

        // Act & Assert
        mockMvc.perform(get("/api/items")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].id").value(1))
                .andExpect(jsonPath("$.data[0].name").value("Test Item"))
                .andExpect(jsonPath("$.data[0].description").value("Test Description"))
                .andExpect(jsonPath("$.data[0].price").value(99.99))
                .andExpect(jsonPath("$.data[0].category").value("Test Category"))
                .andExpect(jsonPath("$.requestId").exists())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.durationMs").exists());

        verify(itemService, times(1)).getAllItems();
    }

    /**
     * Test GET /api/items - Handle service exception
     */
    @Test
    void testGetAllItems_ServiceException_ReturnsInternalServerError() throws Exception {
        // Arrange
        when(itemService.getAllItems()).thenThrow(new RuntimeException("Service error"));

        // Act & Assert
        mockMvc.perform(get("/api/items")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("Failed to retrieve items: Service error"));

        verify(itemService, times(1)).getAllItems();
    }

    /**
     * Test GET /api/items/{id} - Retrieve item by ID successfully
     */
    @Test
    void testGetItemById_Success_ReturnsItem() throws Exception {
        // Arrange
        when(itemService.getItemById(1L)).thenReturn(Optional.of(testItem));

        // Act & Assert
        mockMvc.perform(get("/api/items/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.name").value("Test Item"))
                .andExpect(jsonPath("$.data.description").value("Test Description"))
                .andExpect(jsonPath("$.data.price").value(99.99))
                .andExpect(jsonPath("$.data.category").value("Test Category"));

        verify(itemService, times(1)).getItemById(1L);
    }

    /**
     * Test GET /api/items/{id} - Item not found
     */
    @Test
    void testGetItemById_ItemNotFound_ReturnsNotFound() throws Exception {
        // Arrange
        when(itemService.getItemById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        mockMvc.perform(get("/api/items/999")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Item not found with ID: 999"));

        verify(itemService, times(1)).getItemById(999L);
    }

    /**
     * Test POST /api/items - Create item successfully
     */
    @Test
    void testCreateItem_Success_ReturnsCreatedItem() throws Exception {
        // Arrange
        Item newItem = new Item("New Item", "New Description", 149.99, "New Category");
        Item createdItem = new Item("New Item", "New Description", 149.99, "New Category");
        createdItem.setId(2L);
        createdItem.setCreatedAt(LocalDateTime.now());
        createdItem.setUpdatedAt(LocalDateTime.now());

        when(itemService.createItem(any(Item.class))).thenReturn(createdItem);

        // Act & Assert
        mockMvc.perform(post("/api/items")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newItem)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.data.id").value(2))
                .andExpect(jsonPath("$.data.name").value("New Item"))
                .andExpect(jsonPath("$.data.description").value("New Description"))
                .andExpect(jsonPath("$.data.price").value(149.99))
                .andExpect(jsonPath("$.data.category").value("New Category"));

        verify(itemService, times(1)).createItem(any(Item.class));
    }

    /**
     * Test POST /api/items - Validation error
     */
    @Test
    void testCreateItem_ValidationError_ReturnsBadRequest() throws Exception {
        // Arrange
        Item invalidItem = new Item("", "Description", 99.99, "Category");
        when(itemService.createItem(any(Item.class)))
                .thenThrow(new IllegalArgumentException("Item name cannot be null or empty"));

        // Act & Assert
        mockMvc.perform(post("/api/items")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidItem)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Item name cannot be null or empty"));

        verify(itemService, times(1)).createItem(any(Item.class));
    }

    /**
     * Test PUT /api/items/{id} - Update item successfully
     */
    @Test
    void testUpdateItem_Success_ReturnsUpdatedItem() throws Exception {
        // Arrange
        Item updatedItem = new Item("Updated Item", "Updated Description", 199.99, "Updated Category");
        Item savedItem = new Item("Updated Item", "Updated Description", 199.99, "Updated Category");
        savedItem.setId(1L);
        savedItem.setCreatedAt(LocalDateTime.now());
        savedItem.setUpdatedAt(LocalDateTime.now());

        when(itemService.updateItem(eq(1L), any(Item.class))).thenReturn(savedItem);

        // Act & Assert
        mockMvc.perform(put("/api/items/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedItem)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.name").value("Updated Item"))
                .andExpect(jsonPath("$.data.description").value("Updated Description"))
                .andExpect(jsonPath("$.data.price").value(199.99))
                .andExpect(jsonPath("$.data.category").value("Updated Category"));

        verify(itemService, times(1)).updateItem(eq(1L), any(Item.class));
    }

    /**
     * Test PUT /api/items/{id} - Item not found
     */
    @Test
    void testUpdateItem_ItemNotFound_ReturnsBadRequest() throws Exception {
        // Arrange
        Item updatedItem = new Item("Updated Item", "Updated Description", 199.99, "Updated Category");
        when(itemService.updateItem(eq(999L), any(Item.class)))
                .thenThrow(new IllegalArgumentException("Item not found with ID: 999"));

        // Act & Assert
        mockMvc.perform(put("/api/items/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedItem)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Item not found with ID: 999"));

        verify(itemService, times(1)).updateItem(eq(999L), any(Item.class));
    }

    /**
     * Test DELETE /api/items/{id} - Delete item successfully
     */
    @Test
    void testDeleteItem_Success_ReturnsOk() throws Exception {
        // Arrange
        when(itemService.deleteItem(1L)).thenReturn(true);

        // Act & Assert
        mockMvc.perform(delete("/api/items/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data").value("Item deleted successfully"));

        verify(itemService, times(1)).deleteItem(1L);
    }

    /**
     * Test DELETE /api/items/{id} - Item not found
     */
    @Test
    void testDeleteItem_ItemNotFound_ReturnsNotFound() throws Exception {
        // Arrange
        when(itemService.deleteItem(999L)).thenReturn(false);

        // Act & Assert
        mockMvc.perform(delete("/api/items/999")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Item not found with ID: 999"));

        verify(itemService, times(1)).deleteItem(999L);
    }

    /**
     * Test GET /api/items/category/{category} - Retrieve items by category successfully
     */
    @Test
    void testGetItemsByCategory_Success_ReturnsItems() throws Exception {
        // Arrange
        List<Item> items = Arrays.asList(testItem);
        when(itemService.getItemsByCategory("Test Category")).thenReturn(items);

        // Act & Assert
        mockMvc.perform(get("/api/items/category/Test Category")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].id").value(1))
                .andExpect(jsonPath("$.data[0].name").value("Test Item"))
                .andExpect(jsonPath("$.data[0].category").value("Test Category"));

        verify(itemService, times(1)).getItemsByCategory("Test Category");
    }

    /**
     * Test GET /api/items/stats - Retrieve item statistics successfully
     */
    @Test
    void testGetItemStats_Success_ReturnsStats() throws Exception {
        // Arrange
        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        stats.put("itemCount", 5L);
        stats.put("nextId", 6L);
        stats.put("memoryUsage", 1024L);
        stats.put("maxMemory", 2048L);
        stats.put("freeMemory", 1024L);

        when(itemService.getMemoryStats()).thenReturn(stats);

        // Act & Assert
        mockMvc.perform(get("/api/items/stats")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data.itemCount").value(5))
                .andExpect(jsonPath("$.data.nextId").value(6))
                .andExpect(jsonPath("$.data.memoryUsage").value(1024))
                .andExpect(jsonPath("$.data.maxMemory").value(2048))
                .andExpect(jsonPath("$.data.freeMemory").value(1024));

        verify(itemService, times(1)).getMemoryStats();
    }

    /**
     * Test that all endpoints include correlation ID in response
     */
    @Test
    void testAllEndpoints_IncludeCorrelationId() throws Exception {
        // Arrange
        when(itemService.getAllItems()).thenReturn(Arrays.asList(testItem));

        // Act & Assert
        mockMvc.perform(get("/api/items")
                .header("X-Correlation-ID", "test-correlation-id")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.requestId").value("test-correlation-id"));

        verify(itemService, times(1)).getAllItems();
    }

    /**
     * Test that all endpoints include duration in response
     */
    @Test
    void testAllEndpoints_IncludeDuration() throws Exception {
        // Arrange
        when(itemService.getAllItems()).thenReturn(Arrays.asList(testItem));

        // Act & Assert
        mockMvc.perform(get("/api/items")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.durationMs").exists())
                .andExpect(jsonPath("$.durationMs").isNumber());

        verify(itemService, times(1)).getAllItems();
    }
}
