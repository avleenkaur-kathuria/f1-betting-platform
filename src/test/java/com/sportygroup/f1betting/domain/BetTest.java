package com.sportygroup.f1betting.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BetTest {

    private static final Instant PLACED = Instant.parse("2026-01-01T10:00:00Z");
    private static final Instant SETTLED = Instant.parse("2026-01-01T12:00:00Z");

    @Test
    void newBet_isPending_withPotentialPayoutOfAmountTimesOdds() {
        Bet bet = Bet.place(1L, "9141", 44, new BigDecimal("12.50"), 3, PLACED);

        assertThat(bet.getStatus()).isEqualTo(BetStatus.PENDING);
        assertThat(bet.getPayout()).isNull();
        assertThat(bet.potentialPayout()).isEqualByComparingTo("37.50");
    }

    @Test
    void settle_withChosenDriverWinning_marksWon_andPaysAmountTimesOdds() {
        Bet bet = Bet.place(1L, "9141", 44, new BigDecimal("10"), 4, PLACED);

        BigDecimal credited = bet.settle(44, SETTLED);

        assertThat(credited).isEqualByComparingTo("40.00");
        assertThat(bet.getStatus()).isEqualTo(BetStatus.WON);
        assertThat(bet.getPayout()).isEqualByComparingTo("40.00");
        assertThat(bet.getSettledAt()).isEqualTo(SETTLED);
    }

    @Test
    void settle_withAnotherDriverWinning_marksLost_andPaysNothing() {
        Bet bet = Bet.place(1L, "9141", 44, new BigDecimal("10"), 4, PLACED);

        BigDecimal credited = bet.settle(1, SETTLED);

        assertThat(credited).isEqualByComparingTo("0");
        assertThat(bet.getStatus()).isEqualTo(BetStatus.LOST);
        assertThat(bet.getPayout()).isEqualByComparingTo("0");
    }

    @Test
    void settle_twice_isRefused() {
        Bet bet = Bet.place(1L, "9141", 44, new BigDecimal("10"), 2, PLACED);
        bet.settle(44, SETTLED);

        assertThatThrownBy(() -> bet.settle(44, SETTLED)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void place_withZeroAmount_isRefused() {
        assertThatThrownBy(() -> Bet.place(1L, "9141", 44, BigDecimal.ZERO, 2, PLACED))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
