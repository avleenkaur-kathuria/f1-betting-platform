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
 * Request to bet a user's EUR stake on a driver winning an event.
 *
 * @param userId registered user placing the bet
 * @param eventId identifier returned by the event listing endpoint
 * @param driverNumber participating driver's number
 * @param amount stake in EUR, at least 0.01 and at most two decimal places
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
