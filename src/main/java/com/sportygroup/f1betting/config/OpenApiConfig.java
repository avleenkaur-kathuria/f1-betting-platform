package com.sportygroup.f1betting.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Supplies title and descriptive metadata for the generated OpenAPI document. */
@Configuration
public class OpenApiConfig {

    /** Creates the API metadata displayed in the OpenAPI specification and Swagger UI. */
    @Bean
    OpenAPI f1BettingOpenApi() {
        return new OpenAPI().info(new Info()
                .title("F1 Betting Platform API")
                .version("v1")
                .description("""
                        Formula 1 betting backend: list F1 events with their driver market, \
                        place bets, and settle events. Event data comes from an external provider \
                        (currently OpenF1)."""));
    }
}
