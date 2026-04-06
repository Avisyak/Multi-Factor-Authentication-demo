package com.mfa.demo.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Enables @Async and @Scheduled across the application.
 * The audit log write is done in a REQUIRES_NEW transaction
 * but having @EnableAsync available is good practice.
 */
@Configuration
@EnableAsync
@EnableScheduling
public class AppConfig {
}
