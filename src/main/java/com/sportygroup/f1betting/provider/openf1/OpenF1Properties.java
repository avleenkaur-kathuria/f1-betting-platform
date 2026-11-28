package com.sportygroup.f1betting.provider.openf1;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * Configuration values for the OpenF1 HTTP client.
 *
 * @param baseUrl base URL of the OpenF1 API
 * @param connectTimeout maximum time to establish a connection
 * @param readTimeout maximum time to wait for response data
 */
@ConfigurationProperties(prefix = "f1.provider.openf1")
public record OpenF1Properties(String baseUrl, Duration connectTimeout, Duration readTimeout) {
}
