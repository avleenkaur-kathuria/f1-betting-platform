package com.sportygroup.f1betting.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * "User {@code userId} bets {@code amount} EUR that driver {@code driverNumber} wins event {@code eventId}."
 */
public record PlaceBetRequest(
        @Schema(example = "1")
        @NotNull @Positive Long userId,

        @Schema(description = "eventId from GET /api/v1/events", example = "9141")
        @NotBlank @Size(max = 64) String eventId,

        @Schema(description = "driverNumber from the event's driverMarket", example = "1")
        @NotNull @Positive Integer driverNumber,

        @Schema(description = "Stake in EUR, max 2 decimals", example = "10.00")
        @NotNull @DecimalMin("0.01") @Digits(integer = 10, fraction = 2) BigDecimal amount
) {
}
