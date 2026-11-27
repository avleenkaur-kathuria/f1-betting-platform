package com.sportygroup.f1betting.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;

/**
 * Turns on Spring's caching. Cache size and expiry are set in application.properties
 * ({@code spring.cache.caffeine.spec}).
 */
@Configuration
@EnableCaching
public class CacheConfig {

    public static final String EVENTS_CACHE = "f1Events";
    public static final String DRIVERS_CACHE = "f1Drivers";
}
