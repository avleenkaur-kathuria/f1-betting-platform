package com.sportygroup.f1betting.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Request containing the driver number of the event winner.
 *
 * @param winningDriverNumber number of the driver who won
 */
public record EventOutcomeRequest(
        @Schema(description = "driverNumber of the driver who won the event", example = "1")
        @NotNull @Positive Integer winningDriverNumber
) {
}
