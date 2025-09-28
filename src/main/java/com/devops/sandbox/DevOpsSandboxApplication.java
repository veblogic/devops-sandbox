package com.devops.sandbox;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * DevOps Sandbox Application
 * 
 * This is the main Spring Boot application class that serves as the entry point
 * for our DevOps experimentation platform. The application is designed to simulate
 * various production scenarios including failures, performance issues, and system
 * stress conditions.
 * 
 * Key Features:
 * - RESTful API endpoints for testing different scenarios
 * - Configurable failure injection (errors, latency, resource exhaustion)
 * - Comprehensive observability with metrics, logging, and tracing
 * - Admin interface for runtime behavior control
 * - Simulation of real-world production issues
 * 
 * This application is specifically designed for learning DevOps practices including:
 * - Monitoring and alerting setup
 * - Log aggregation and analysis
 * - Performance testing and optimization
 * - Failure handling and resilience patterns
 * - CI/CD pipeline testing
 * 
 * @author DevOps Sandbox Team
 * @version 1.0.0
 * @since 2024-01-01
 */
@SpringBootApplication
@EnableAsync
@EnableScheduling
public class DevOpsSandboxApplication {

    /**
     * Main application entry point
     * 
     * Starts the Spring Boot application with all configured beans and endpoints.
     * The application will be available at http://localhost:8080 by default.
     * 
     * @param args Command line arguments passed to the application
     */
    public static void main(String[] args) {
        SpringApplication.run(DevOpsSandboxApplication.class, args);
    }
}
