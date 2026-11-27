package com.sportygroup.f1betting.provider.openf1;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * Settings bound from {@code f1.provider.openf1.*} in application.properties.
 */
@ConfigurationProperties(prefix = "f1.provider.openf1")
public record OpenF1Properties(String baseUrl, Duration connectTimeout, Duration readTimeout) {
}
