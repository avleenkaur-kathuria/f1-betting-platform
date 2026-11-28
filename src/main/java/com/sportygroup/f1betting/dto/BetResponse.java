package com.sportygroup.f1betting.dto;

import com.sportygroup.f1betting.domain.Bet;
import com.sportygroup.f1betting.domain.BetStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Public representation of a bet, including its current result and payout.
 *
 * @param betId bet identifier
 * @param userId user who placed the bet
 * @param eventId event the bet is on
 * @param driverNumber selected driver's number
 * @param amount stake in EUR
 * @param odds fixed odds accepted for the bet
 * @param potentialPayout amount paid if the bet wins
 * @param status current bet status
 * @param payout actual payout, or {@code null} until settlement
 * @param placedAt time the bet was placed
 * @param settledAt time the bet was settled, or {@code null} while pending
 */
public record BetResponse(
        Long betId,
        Long userId,
        String eventId,
        int driverNumber,

        @Schema(description = "Stake in EUR, deducted from the user's balance when the bet is placed",
                example = "10.00")
        BigDecimal amount,

        @Schema(description = "Decimal odds fixed at placement time", example = "3")
        int odds,

        @Schema(description = "amount × odds; what the user receives if the bet is WON", example = "30.00")
        BigDecimal potentialPayout,

        BetStatus status,

        @Schema(description = "null while PENDING; equals potentialPayout when WON; 0.00 when LOST",
                nullable = true, example = "30.00")
        BigDecimal payout,

        Instant placedAt,

        @Schema(description = "When the event outcome settled this bet; null while PENDING", nullable = true)
        Instant settledAt
) {

    /**
     * Converts a persisted bet into its API response form.
     *
     * @param bet persisted bet
     * @return API representation of the bet
     */
    public static BetResponse from(Bet bet) {
        return new BetResponse(
                bet.getId(),
                bet.getUserId(),
                bet.getEventId(),
                bet.getDriverNumber(),
                bet.getAmount(),
                bet.getOdds(),
                bet.potentialPayout(),
                bet.getStatus(),
                bet.getPayout(),
                bet.getPlacedAt(),
                bet.getSettledAt());
    }
}
