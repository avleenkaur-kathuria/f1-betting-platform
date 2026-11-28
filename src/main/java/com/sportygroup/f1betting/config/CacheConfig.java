package com.sportygroup.f1betting.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;

/** Enables response caching for external F1 provider data. */
@Configuration
@EnableCaching
public class CacheConfig {

    public static final String EVENTS_CACHE = "f1Events";
    public static final String DRIVERS_CACHE = "f1Drivers";
}
