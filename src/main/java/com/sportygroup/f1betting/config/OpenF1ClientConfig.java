package com.sportygroup.f1betting.config;

import com.sportygroup.f1betting.provider.openf1.OpenF1Properties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * Creates the HTTP client used by the OpenF1 provider, with its base URL and timeouts.
 * Timeouts matter: without them, a slow external API could block our request threads forever.
 */
@Configuration
@EnableConfigurationProperties(OpenF1Properties.class)
@ConditionalOnProperty(name = "f1.provider.name", havingValue = "openf1", matchIfMissing = true)
public class OpenF1ClientConfig {

    @Bean
    RestClient openF1RestClient(RestClient.Builder builder, OpenF1Properties properties) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(properties.connectTimeout());
        requestFactory.setReadTimeout(properties.readTimeout());

        return builder
                .baseUrl(properties.baseUrl())
                .requestFactory(requestFactory)
                .build();
    }
}
