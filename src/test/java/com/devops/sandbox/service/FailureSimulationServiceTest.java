package com.devops.sandbox.service;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Failure Simulation Service Tests
 * 
 * This class contains comprehensive unit tests for the FailureSimulationService class.
 * The tests verify that all failure simulation features work correctly and that the
 * service handles various scenarios properly.
 * 
 * The tests cover:
 * - Error rate simulation
 * - Latency injection
 * - Memory leak simulation
 * - Thread exhaustion simulation
 * - Deadlock creation
 * - Log flooding simulation
 * - Metric spike simulation
 * - Status monitoring
 * - Configuration updates
 * 
 * @author DevOps Sandbox Team
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class FailureSimulationServiceTest {

    private FailureSimulationService failureSimulationService;
    private MeterRegistry meterRegistry;

    @BeforeEach
    void setUp() {
        meterRegistry = new SimpleMeterRegistry();
        failureSimulationService = new FailureSimulationService(meterRegistry);
    }

    /**
     * Test that error rate simulation works correctly
     */
    @Test
    void testShouldSimulateError_WithErrorRate_ReturnsCorrectResults() {
        // Arrange
        failureSimulationService.setErrorRate(0.5); // 50% error rate
        
        int totalTests = 1000;
        int errorCount = 0;

        // Act
        for (int i = 0; i < totalTests; i++) {
            if (failureSimulationService.shouldSimulateError()) {
                errorCount++;
            }
        }

        // Assert
        // With 50% error rate, we should get approximately 500 errors
        // Allow for some variance due to randomness
        assertTrue(errorCount > 400 && errorCount < 600, 
                  "Error count should be around 500, but was " + errorCount);
    }

    /**
     * Test that error rate simulation with 0% rate never returns errors
     */
    @Test
    void testShouldSimulateError_WithZeroErrorRate_NeverReturnsErrors() {
        // Arrange
        failureSimulationService.setErrorRate(0.0);
        
        int totalTests = 100;

        // Act
        for (int i = 0; i < totalTests; i++) {
            boolean shouldError = failureSimulationService.shouldSimulateError();
            assertFalse(shouldError, "Should never simulate error with 0% error rate");
        }
    }

    /**
     * Test that error rate simulation with 100% rate always returns errors
     */
    @Test
    void testShouldSimulateError_WithFullErrorRate_AlwaysReturnsErrors() {
        // Arrange
        failureSimulationService.setErrorRate(1.0);
        
        int totalTests = 100;

        // Act
        for (int i = 0; i < totalTests; i++) {
            boolean shouldError = failureSimulationService.shouldSimulateError();
            assertTrue(shouldError, "Should always simulate error with 100% error rate");
        }
    }

    /**
     * Test that latency simulation works correctly
     */
    @Test
    void testSimulateLatency_WithValidDelay_DelaysCorrectly() throws InterruptedException {
        // Arrange
        long expectedDelay = 100; // 100ms
        long startTime = System.currentTimeMillis();

        // Act
        failureSimulationService.simulateLatency(expectedDelay);
        long actualDelay = System.currentTimeMillis() - startTime;

        // Assert
        assertTrue(actualDelay >= expectedDelay, 
                  "Actual delay should be at least " + expectedDelay + "ms, but was " + actualDelay);
        assertTrue(actualDelay < expectedDelay + 50, 
                  "Actual delay should not exceed " + (expectedDelay + 50) + "ms, but was " + actualDelay);
    }

    /**
     * Test that latency simulation with 0 delay returns immediately
     */
    @Test
    void testSimulateLatency_WithZeroDelay_ReturnsImmediately() throws InterruptedException {
        // Arrange
        long startTime = System.currentTimeMillis();

        // Act
        failureSimulationService.simulateLatency(0);
        long actualDelay = System.currentTimeMillis() - startTime;

        // Assert
        assertTrue(actualDelay < 10, 
                  "Actual delay should be minimal with 0ms delay, but was " + actualDelay);
    }

    /**
     * Test that memory leak simulation starts correctly
     */
    @Test
    void testStartMemoryLeak_StartsSimulation() throws InterruptedException {
        // Act
        failureSimulationService.startMemoryLeak();
        
        // Wait a bit for the simulation to start
        Thread.sleep(100);

        // Assert
        Map<String, Object> status = failureSimulationService.getSimulationStatus();
        assertTrue((Boolean) status.get("memoryLeakEnabled"), "Memory leak should be enabled");
    }

    /**
     * Test that memory leak simulation stops correctly
     */
    @Test
    void testStopMemoryLeak_StopsSimulation() throws InterruptedException {
        // Arrange
        failureSimulationService.startMemoryLeak();
        Thread.sleep(100);

        // Act
        failureSimulationService.stopMemoryLeak();

        // Assert
        Map<String, Object> status = failureSimulationService.getSimulationStatus();
        assertFalse((Boolean) status.get("memoryLeakEnabled"), "Memory leak should be disabled");
    }

    /**
     * Test that thread exhaustion simulation starts correctly
     */
    @Test
    void testStartThreadExhaustion_StartsSimulation() throws InterruptedException {
        // Act
        failureSimulationService.startThreadExhaustion();
        
        // Wait a bit for the simulation to start
        Thread.sleep(100);

        // Assert
        Map<String, Object> status = failureSimulationService.getSimulationStatus();
        assertTrue((Boolean) status.get("threadExhaustionEnabled"), "Thread exhaustion should be enabled");
    }

    /**
     * Test that thread exhaustion simulation stops correctly
     */
    @Test
    void testStopThreadExhaustion_StopsSimulation() throws InterruptedException {
        // Arrange
        failureSimulationService.startThreadExhaustion();
        Thread.sleep(100);

        // Act
        failureSimulationService.stopThreadExhaustion();

        // Assert
        Map<String, Object> status = failureSimulationService.getSimulationStatus();
        assertFalse((Boolean) status.get("threadExhaustionEnabled"), "Thread exhaustion should be disabled");
    }

    /**
     * Test that deadlock creation works correctly
     */
    @Test
    void testCreateDeadlock_CreatesDeadlock() throws InterruptedException {
        // Act
        failureSimulationService.createDeadlock();
        
        // Wait a bit for the deadlock to be created
        Thread.sleep(100);

        // Assert
        Map<String, Object> status = failureSimulationService.getSimulationStatus();
        assertTrue((Boolean) status.get("deadlockEnabled"), "Deadlock should be enabled");
    }

    /**
     * Test that log flood simulation starts correctly
     */
    @Test
    void testStartLogFlood_StartsSimulation() throws InterruptedException {
        // Act
        failureSimulationService.startLogFlood();
        
        // Wait a bit for the simulation to start
        Thread.sleep(100);

        // Assert
        Map<String, Object> status = failureSimulationService.getSimulationStatus();
        assertTrue((Boolean) status.get("logFloodEnabled"), "Log flood should be enabled");
    }

    /**
     * Test that log flood simulation stops correctly
     */
    @Test
    void testStopLogFlood_StopsSimulation() throws InterruptedException {
        // Arrange
        failureSimulationService.startLogFlood();
        Thread.sleep(100);

        // Act
        failureSimulationService.stopLogFlood();

        // Assert
        Map<String, Object> status = failureSimulationService.getSimulationStatus();
        assertFalse((Boolean) status.get("logFloodEnabled"), "Log flood should be disabled");
    }

    /**
     * Test that metric spike simulation starts correctly
     */
    @Test
    void testStartMetricSpike_StartsSimulation() throws InterruptedException {
        // Act
        failureSimulationService.startMetricSpike();
        
        // Wait a bit for the simulation to start
        Thread.sleep(100);

        // Assert
        Map<String, Object> status = failureSimulationService.getSimulationStatus();
        assertTrue((Boolean) status.get("metricSpikeEnabled"), "Metric spike should be enabled");
    }

    /**
     * Test that metric spike simulation stops correctly
     */
    @Test
    void testStopMetricSpike_StopsSimulation() throws InterruptedException {
        // Arrange
        failureSimulationService.startMetricSpike();
        Thread.sleep(100);

        // Act
        failureSimulationService.stopMetricSpike();

        // Assert
        Map<String, Object> status = failureSimulationService.getSimulationStatus();
        assertFalse((Boolean) status.get("metricSpikeEnabled"), "Metric spike should be disabled");
    }

    /**
     * Test that getting simulation status returns valid data
     */
    @Test
    void testGetSimulationStatus_ReturnsValidStatus() {
        // Act
        Map<String, Object> status = failureSimulationService.getSimulationStatus();

        // Assert
        assertNotNull(status);
        assertTrue(status.containsKey("memoryLeakEnabled"));
        assertTrue(status.containsKey("threadExhaustionEnabled"));
        assertTrue(status.containsKey("deadlockEnabled"));
        assertTrue(status.containsKey("logFloodEnabled"));
        assertTrue(status.containsKey("metricSpikeEnabled"));
        assertTrue(status.containsKey("errorRate"));
        assertTrue(status.containsKey("latencyMs"));
        
        assertFalse((Boolean) status.get("memoryLeakEnabled"));
        assertFalse((Boolean) status.get("threadExhaustionEnabled"));
        assertFalse((Boolean) status.get("deadlockEnabled"));
        assertFalse((Boolean) status.get("logFloodEnabled"));
        assertFalse((Boolean) status.get("metricSpikeEnabled"));
    }

    /**
     * Test that stopping all simulations works correctly
     */
    @Test
    void testStopAllSimulations_StopsAllSimulations() throws InterruptedException {
        // Arrange
        failureSimulationService.startMemoryLeak();
        failureSimulationService.startThreadExhaustion();
        failureSimulationService.startLogFlood();
        failureSimulationService.startMetricSpike();
        Thread.sleep(100);

        // Act
        failureSimulationService.stopAllSimulations();

        // Assert
        Map<String, Object> status = failureSimulationService.getSimulationStatus();
        assertFalse((Boolean) status.get("memoryLeakEnabled"));
        assertFalse((Boolean) status.get("threadExhaustionEnabled"));
        assertFalse((Boolean) status.get("logFloodEnabled"));
        assertFalse((Boolean) status.get("metricSpikeEnabled"));
    }

    /**
     * Test that setting error rate works correctly
     */
    @Test
    void testSetErrorRate_WithValidRate_SetsCorrectly() {
        // Arrange
        double testRate = 0.75;

        // Act
        failureSimulationService.setErrorRate(testRate);

        // Assert
        Map<String, Object> status = failureSimulationService.getSimulationStatus();
        assertEquals(testRate, (Double) status.get("errorRate"));
    }

    /**
     * Test that setting error rate with negative value is clamped to 0
     */
    @Test
    void testSetErrorRate_WithNegativeRate_ClampsToZero() {
        // Arrange
        double negativeRate = -0.5;

        // Act
        failureSimulationService.setErrorRate(negativeRate);

        // Assert
        Map<String, Object> status = failureSimulationService.getSimulationStatus();
        assertEquals(0.0, (Double) status.get("errorRate"));
    }

    /**
     * Test that setting error rate with value greater than 1 is clamped to 1
     */
    @Test
    void testSetErrorRate_WithRateGreaterThanOne_ClampsToOne() {
        // Arrange
        double highRate = 1.5;

        // Act
        failureSimulationService.setErrorRate(highRate);

        // Assert
        Map<String, Object> status = failureSimulationService.getSimulationStatus();
        assertEquals(1.0, (Double) status.get("errorRate"));
    }

    /**
     * Test that setting latency works correctly
     */
    @Test
    void testSetLatencyMs_WithValidLatency_SetsCorrectly() {
        // Arrange
        long testLatency = 2000;

        // Act
        failureSimulationService.setLatencyMs(testLatency);

        // Assert
        Map<String, Object> status = failureSimulationService.getSimulationStatus();
        assertEquals(testLatency, (Long) status.get("latencyMs"));
    }

    /**
     * Test that setting latency with negative value is clamped to 0
     */
    @Test
    void testSetLatencyMs_WithNegativeLatency_ClampsToZero() {
        // Arrange
        long negativeLatency = -100;

        // Act
        failureSimulationService.setLatencyMs(negativeLatency);

        // Assert
        Map<String, Object> status = failureSimulationService.getSimulationStatus();
        assertEquals(0L, (Long) status.get("latencyMs"));
    }

    /**
     * Test that memory leak simulation increments allocation count
     */
    @Test
    void testMemoryLeakSimulation_IncrementsAllocationCount() throws InterruptedException {
        // Arrange
        CountDownLatch latch = new CountDownLatch(1);

        // Act
        failureSimulationService.startMemoryLeak();
        
        // Wait for at least one allocation
        Thread.sleep(2000);
        
        failureSimulationService.stopMemoryLeak();

        // Assert
        Map<String, Object> status = failureSimulationService.getSimulationStatus();
        assertTrue((Long) status.get("memoryLeakAllocations") > 0, 
                  "Memory leak should have made at least one allocation");
    }

    /**
     * Test that log flood simulation increments log count
     */
    @Test
    void testLogFloodSimulation_IncrementsLogCount() throws InterruptedException {
        // Act
        failureSimulationService.startLogFlood();
        
        // Wait for at least one log flood cycle
        Thread.sleep(2000);
        
        failureSimulationService.stopLogFlood();

        // Assert
        Map<String, Object> status = failureSimulationService.getSimulationStatus();
        assertTrue((Long) status.get("logFloodCount") > 0, 
                  "Log flood should have generated at least one log message");
    }

    /**
     * Test that metric spike simulation increments metric value
     */
    @Test
    void testMetricSpikeSimulation_IncrementsMetricValue() throws InterruptedException {
        // Act
        failureSimulationService.startMetricSpike();
        
        // Wait for at least one metric spike cycle
        Thread.sleep(2000);
        
        failureSimulationService.stopMetricSpike();

        // Assert
        Map<String, Object> status = failureSimulationService.getSimulationStatus();
        assertTrue((Long) status.get("metricSpikeValue") > 0, 
                  "Metric spike should have incremented the metric value");
    }
}
