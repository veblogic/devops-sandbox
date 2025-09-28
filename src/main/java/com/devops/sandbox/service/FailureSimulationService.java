package com.devops.sandbox.service;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Failure Simulation Service
 * 
 * This service provides comprehensive failure simulation capabilities for testing
 * various production scenarios. It's designed to help DevOps engineers understand
 * how their systems behave under different failure conditions and stress scenarios.
 * 
 * The service simulates common production issues including:
 * - Memory leaks and out-of-memory conditions
 * - Thread pool exhaustion
 * - Deadlocks and stuck threads
 * - Network latency and timeouts
 * - Database connection failures
 * - DNS resolution issues
 * - TLS/SSL certificate problems
 * - Rate limiting scenarios
 * - External dependency failures
 * - Log flooding
 * - Metric spikes
 * 
 * Each simulation is designed to be:
 * - Configurable at runtime
 * - Observable through metrics and logs
 * - Safe to run in controlled environments
 * - Representative of real-world scenarios
 * 
 * @author DevOps Sandbox Team
 * @version 1.0.0
 */
@Service
public class FailureSimulationService {
    
    private static final Logger logger = LoggerFactory.getLogger(FailureSimulationService.class);
    
    private final MeterRegistry meterRegistry;
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(10);
    
    // Metrics for monitoring simulation effects
    private final Counter errorInjectionCounter;
    private final Counter memoryLeakCounter;
    private final Counter threadExhaustionCounter;
    private final Counter deadlockCounter;
    private final Timer latencyInjectionTimer;
    
    // Configuration properties
    @Value("${devops-sandbox.failure-simulation.error-rate:0.0}")
    private double errorRate;
    
    @Value("${devops-sandbox.failure-simulation.latency-ms:0}")
    private long latencyMs;
    
    @Value("${devops-sandbox.failure-simulation.memory-leak.allocation-size-mb:10}")
    private int memoryLeakAllocationSizeMb;
    
    @Value("${devops-sandbox.failure-simulation.memory-leak.interval-ms:1000}")
    private long memoryLeakIntervalMs;
    
    @Value("${devops-sandbox.failure-simulation.thread-exhaustion.blocking-duration-ms:30000}")
    private long threadExhaustionBlockingDurationMs;
    
    // Runtime state
    private final AtomicBoolean memoryLeakEnabled = new AtomicBoolean(false);
    private final AtomicBoolean threadExhaustionEnabled = new AtomicBoolean(false);
    private final AtomicBoolean deadlockEnabled = new AtomicBoolean(false);
    private final AtomicBoolean logFloodEnabled = new AtomicBoolean(false);
    private final AtomicBoolean metricSpikeEnabled = new AtomicBoolean(false);
    
    // Memory leak simulation
    private final List<byte[]> memoryLeakData = new ArrayList<>();
    private final AtomicLong memoryLeakAllocations = new AtomicLong(0);
    
    // Thread exhaustion simulation
    private final List<Thread> blockingThreads = new ArrayList<>();
    
    // Deadlock simulation
    private final Object lock1 = new Object();
    private final Object lock2 = new Object();
    private final AtomicBoolean deadlockActive = new AtomicBoolean(false);
    
    // Log flood simulation
    private final AtomicLong logFloodCount = new AtomicLong(0);
    
    // Metric spike simulation
    private final AtomicLong metricSpikeValue = new AtomicLong(0);
    
    @Autowired
    public FailureSimulationService(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
        
        // Initialize metrics
        this.errorInjectionCounter = Counter.builder("failure_simulation_errors_injected")
                .description("Number of errors injected by failure simulation")
                .register(meterRegistry);
        
        this.memoryLeakCounter = Counter.builder("failure_simulation_memory_allocations")
                .description("Number of memory allocations for leak simulation")
                .register(meterRegistry);
        
        this.threadExhaustionCounter = Counter.builder("failure_simulation_threads_blocked")
                .description("Number of threads blocked for exhaustion simulation")
                .register(meterRegistry);
        
        this.deadlockCounter = Counter.builder("failure_simulation_deadlocks_created")
                .description("Number of deadlocks created by simulation")
                .register(meterRegistry);
        
        this.latencyInjectionTimer = Timer.builder("failure_simulation_latency_injected")
                .description("Latency injected by failure simulation")
                .register(meterRegistry);
    }
    
    /**
     * Simulates artificial latency
     * 
     * @param milliseconds The delay in milliseconds
     */
    public void simulateLatency(long milliseconds) {
        if (milliseconds > 0) {
            try {
                Thread.sleep(milliseconds);
                latencyInjectionTimer.record(milliseconds, TimeUnit.MILLISECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logger.warn("Latency simulation interrupted");
            }
        }
    }
    
    /**
     * Simulates random errors based on configured error rate
     * 
     * @return true if an error should be simulated
     */
    public boolean shouldSimulateError() {
        if (errorRate > 0 && Math.random() < errorRate) {
            errorInjectionCounter.increment();
            return true;
        }
        return false;
    }
    
    /**
     * Starts memory leak simulation
     * This will continuously allocate memory that is never released
     */
    public void startMemoryLeak() {
        if (memoryLeakEnabled.compareAndSet(false, true)) {
            logger.warn("Starting memory leak simulation - allocating {}MB every {}ms", 
                       memoryLeakAllocationSizeMb, memoryLeakIntervalMs);
            
            scheduler.scheduleAtFixedRate(() -> {
                if (memoryLeakEnabled.get()) {
                    try {
                        // Allocate memory and keep reference to prevent GC
                        byte[] data = new byte[memoryLeakAllocationSizeMb * 1024 * 1024];
                        memoryLeakData.add(data);
                        memoryLeakAllocations.incrementAndGet();
                        memoryLeakCounter.increment();
                        
                        logger.debug("Memory leak simulation: allocated {}MB, total allocations: {}", 
                                   memoryLeakAllocationSizeMb, memoryLeakAllocations.get());
                    } catch (OutOfMemoryError e) {
                        logger.error("Out of memory error during leak simulation", e);
                        stopMemoryLeak();
                    }
                }
            }, 0, memoryLeakIntervalMs, TimeUnit.MILLISECONDS);
        }
    }
    
    /**
     * Stops memory leak simulation
     */
    public void stopMemoryLeak() {
        if (memoryLeakEnabled.compareAndSet(true, false)) {
            logger.info("Stopping memory leak simulation - {} allocations made", 
                       memoryLeakAllocations.get());
            // Note: We don't clear the memoryLeakData list to simulate persistent memory leak
        }
    }
    
    /**
     * Starts thread pool exhaustion simulation
     * This will create blocking threads to exhaust the servlet thread pool
     */
    public void startThreadExhaustion() {
        if (threadExhaustionEnabled.compareAndSet(false, true)) {
            logger.warn("Starting thread exhaustion simulation - blocking threads for {}ms", 
                       threadExhaustionBlockingDurationMs);
            
            // Create multiple blocking threads
            for (int i = 0; i < 50; i++) {
                Thread blockingThread = new Thread(() -> {
                    try {
                        Thread.sleep(threadExhaustionBlockingDurationMs);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
                blockingThread.setName("blocking-thread-" + i);
                blockingThread.start();
                blockingThreads.add(blockingThread);
                threadExhaustionCounter.increment();
            }
        }
    }
    
    /**
     * Stops thread exhaustion simulation
     */
    public void stopThreadExhaustion() {
        if (threadExhaustionEnabled.compareAndSet(true, false)) {
            logger.info("Stopping thread exhaustion simulation - interrupting {} threads", 
                       blockingThreads.size());
            
            blockingThreads.forEach(Thread::interrupt);
            blockingThreads.clear();
        }
    }
    
    /**
     * Creates a deadlock between two threads
     * This simulates a common production issue where threads wait for each other
     */
    public void createDeadlock() {
        if (deadlockEnabled.compareAndSet(false, true)) {
            logger.warn("Creating deadlock simulation");
            
            Thread thread1 = new Thread(() -> {
                synchronized (lock1) {
                    logger.debug("Thread 1 acquired lock1");
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                    synchronized (lock2) {
                        logger.debug("Thread 1 acquired lock2");
                    }
                }
            });
            
            Thread thread2 = new Thread(() -> {
                synchronized (lock2) {
                    logger.debug("Thread 2 acquired lock2");
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                    synchronized (lock1) {
                        logger.debug("Thread 2 acquired lock1");
                    }
                }
            });
            
            thread1.setName("deadlock-thread-1");
            thread2.setName("deadlock-thread-2");
            
            thread1.start();
            thread2.start();
            
            deadlockCounter.increment();
            
            // Auto-resolve deadlock after 30 seconds
            scheduler.schedule(() -> {
                if (deadlockActive.get()) {
                    logger.info("Auto-resolving deadlock after 30 seconds");
                    thread1.interrupt();
                    thread2.interrupt();
                    deadlockActive.set(false);
                }
            }, 30, TimeUnit.SECONDS);
        }
    }
    
    /**
     * Starts log flooding simulation
     * This generates excessive log entries to test log aggregation systems
     */
    public void startLogFlood() {
        if (logFloodEnabled.compareAndSet(false, true)) {
            logger.warn("Starting log flood simulation");
            
            scheduler.scheduleAtFixedRate(() -> {
                if (logFloodEnabled.get()) {
                    for (int i = 0; i < 100; i++) {
                        logger.info("Log flood simulation message #{} - This is a test log entry for flood simulation", 
                                  logFloodCount.incrementAndGet());
                    }
                }
            }, 0, 1, TimeUnit.SECONDS);
        }
    }
    
    /**
     * Stops log flooding simulation
     */
    public void stopLogFlood() {
        if (logFloodEnabled.compareAndSet(true, false)) {
            logger.info("Stopping log flood simulation - {} messages generated", 
                       logFloodCount.get());
        }
    }
    
    /**
     * Starts metric spike simulation
     * This creates rapidly increasing metric values
     */
    public void startMetricSpike() {
        if (metricSpikeEnabled.compareAndSet(false, true)) {
            logger.warn("Starting metric spike simulation");
            
            scheduler.scheduleAtFixedRate(() -> {
                if (metricSpikeEnabled.get()) {
                    long currentValue = metricSpikeValue.addAndGet(1000);
                    
                    // Register a custom metric that spikes
                    meterRegistry.gauge("failure_simulation_metric_spike", currentValue);
                    
                    logger.debug("Metric spike simulation: current value = {}", currentValue);
                }
            }, 0, 100, TimeUnit.MILLISECONDS);
        }
    }
    
    /**
     * Stops metric spike simulation
     */
    public void stopMetricSpike() {
        if (metricSpikeEnabled.compareAndSet(true, false)) {
            logger.info("Stopping metric spike simulation - final value = {}", 
                       metricSpikeValue.get());
        }
    }
    
    /**
     * Gets current simulation status
     * 
     * @return Map containing status of all simulations
     */
    public Map<String, Object> getSimulationStatus() {
        Map<String, Object> status = new ConcurrentHashMap<>();
        
        status.put("memoryLeakEnabled", memoryLeakEnabled.get());
        status.put("memoryLeakAllocations", memoryLeakAllocations.get());
        status.put("memoryLeakDataSize", memoryLeakData.size());
        
        status.put("threadExhaustionEnabled", threadExhaustionEnabled.get());
        status.put("blockingThreadsCount", blockingThreads.size());
        
        status.put("deadlockEnabled", deadlockEnabled.get());
        status.put("deadlockActive", deadlockActive.get());
        
        status.put("logFloodEnabled", logFloodEnabled.get());
        status.put("logFloodCount", logFloodCount.get());
        
        status.put("metricSpikeEnabled", metricSpikeEnabled.get());
        status.put("metricSpikeValue", metricSpikeValue.get());
        
        status.put("errorRate", errorRate);
        status.put("latencyMs", latencyMs);
        
        return status;
    }
    
    /**
     * Stops all simulations
     */
    public void stopAllSimulations() {
        logger.info("Stopping all failure simulations");
        stopMemoryLeak();
        stopThreadExhaustion();
        stopLogFlood();
        stopMetricSpike();
        deadlockActive.set(false);
    }
    
    /**
     * Updates error rate configuration
     * 
     * @param rate The new error rate (0.0 to 1.0)
     */
    public void setErrorRate(double rate) {
        this.errorRate = Math.max(0.0, Math.min(1.0, rate));
        logger.info("Error rate updated to: {}", this.errorRate);
    }
    
    /**
     * Updates latency configuration
     * 
     * @param latencyMs The new latency in milliseconds
     */
    public void setLatencyMs(long latencyMs) {
        this.latencyMs = Math.max(0, latencyMs);
        logger.info("Latency updated to: {}ms", this.latencyMs);
    }
}
