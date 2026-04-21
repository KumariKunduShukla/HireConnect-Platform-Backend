package com.hireconnect.notification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * FIX 2 — MAIN APPLICATION CLASS
 *
 * Problem:
 *   @EnableDiscoveryClient was missing.
 *   Without it, the service starts but does NOT register itself with Eureka.
 *   The API Gateway uses Eureka to find NOTIFICATION-SERVICE by name (lb://NOTIFICATION-SERVICE).
 *   If the service is not registered, every gateway request fails with:
 *   "503 Service Unavailable — No instances available for NOTIFICATION-SERVICE"
 *
 * Fix:
 *   Added @EnableDiscoveryClient — the service now registers with Eureka on startup.
 */
@SpringBootApplication
@EnableDiscoveryClient
public class NotificationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(NotificationServiceApplication.class, args);
    }
}