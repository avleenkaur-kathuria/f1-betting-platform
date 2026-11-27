package com.sportygroup.f1betting.integration;

import com.jayway.jsonpath.JsonPath;
import com.sportygroup.f1betting.exception.EventAlreadySettledException;
import com.sportygroup.f1betting.service.SettlementService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Use case 3 - event outcome - end to end: HTTP -> service -> real database.
 */
class EventOutcomeIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    SettlementService settlementService;

    @Test
    void outcome_marksBetsWonOrLost_andPaysWinnersAmountTimesOdds() throws Exception {
        long aliceWinningBet = placeBet(1, 44, "10.00");
        long aliceLosingBet = placeBet(1, 1, "5.00");
        long bobLosingBet = placeBet(2, 1, "20.00");
        BigDecimal expectedPayout = new BigDecimal("10.00").multiply(BigDecimal.valueOf(storedOdds(EVENT_ID, 44)));

        settle(EVENT_ID, 44)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.eventId").value(EVENT_ID))
                .andExpect(jsonPath("$.winningDriverNumber").value(44))
                .andExpect(jsonPath("$.betsSettled").value(3))
                .andExpect(jsonPath("$.betsWon").value(1))
                .andExpect(jsonPath("$.betsLost").value(2))
                .andExpect(jsonPath("$.totalPayout").value(expectedPayout.doubleValue()));

        // alice: 100 - 10 - 5 + 10 x odds ; bob: 100 - 20
        assertThat(balanceOf(1)).isEqualByComparingTo(new BigDecimal("85.00").add(expectedPayout));
        assertThat(balanceOf(2)).isEqualByComparingTo("80.00");

        mockMvc.perform(get("/api/v1/bets/" + aliceWinningBet))
                .andExpect(jsonPath("$.status").value("WON"))
                .andExpect(jsonPath("$.payout").value(expectedPayout.doubleValue()))
                .andExpect(jsonPath("$.settledAt").isNotEmpty());
        mockMvc.perform(get("/api/v1/bets/" + aliceLosingBet))
                .andExpect(jsonPath("$.status").value("LOST"))
                .andExpect(jsonPath("$.payout").value(0.0));
        mockMvc.perform(get("/api/v1/bets/" + bobLosingBet))
                .andExpect(jsonPath("$.status").value("LOST"));
    }

    @Test
    void outcome_withSeveralWinningBetsOfOneUser_paysEachOfThem() throws Exception {
        placeBet(3, 11, "10.00");
        placeBet(3, 11, "30.00");
        int odds = storedOdds(EVENT_ID, 11);

        settle(EVENT_ID, 11).andExpect(jsonPath("$.betsWon").value(2));

        // 100 - 40 + 40 x odds
        assertThat(balanceOf(3)).isEqualByComparingTo(
                new BigDecimal("60.00").add(new BigDecimal("40.00").multiply(BigDecimal.valueOf(odds))));
    }

    @Test
    void outcome_forEventWithoutBets_isRecorded() throws Exception {
        settle(EVENT_ID, 1)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.betsSettled").value(0))
                .andExpect(jsonPath("$.totalPayout").value(0.0));
    }

    @Test
    void outcome_cannotBeRecordedTwice_soNobodyIsPaidTwice() throws Exception {
        placeBet(1, 44, "10.00");
        settle(EVENT_ID, 44).andExpect(status().isCreated());
        BigDecimal balanceAfterFirstSettlement = balanceOf(1);

        settle(EVENT_ID, 44)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail", containsString("already has an outcome")));

        assertThat(balanceOf(1)).isEqualByComparingTo(balanceAfterFirstSettlement);
    }

    @Test
    void bettingOnASettledEvent_isRefused() throws Exception {
        settle(EVENT_ID, 44).andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/bets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(betJson(1, EVENT_ID, 44, "10")))
                .andExpect(status().isConflict());
        assertThat(balanceOf(1)).isEqualByComparingTo("100.00");
    }

    @Test
    void outcome_withWinnerNotInTheEvent_returns422_andSettlesNothing() throws Exception {
        placeBet(1, 44, "10.00");

        settle(EVENT_ID, 99).andExpect(status().isUnprocessableContent());

        assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM event_outcome", Integer.class)).isZero();
        assertThat(jdbcTemplate.queryForObject("SELECT status FROM bet", String.class)).isEqualTo("PENDING");
    }

    @Test
    void outcome_forUnknownEvent_returns404() throws Exception {
        settle("does-not-exist", 1).andExpect(status().isNotFound());
    }

    @Test
    void outcome_withoutWinner_returns400() throws Exception {
        mockMvc.perform(post("/api/v1/events/" + EVENT_ID + "/outcome")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("winningDriverNumber: must not be null"));
    }

    /** The same outcome arrives 5 times at once (e.g. a retrying client): only one may pay out. */
    @Test
    void concurrentSettlements_payOutExactlyOnce() throws Exception {
        placeBet(1, 44, "10.00");
        BigDecimal expectedBalance = new BigDecimal("90.00")
                .add(new BigDecimal("10.00").multiply(BigDecimal.valueOf(storedOdds(EVENT_ID, 44))));

        List<Callable<Boolean>> attempts = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            attempts.add(() -> {
                try {
                    settlementService.settle(EVENT_ID, 44);
                    return true;
                } catch (EventAlreadySettledException e) {
                    return false;
                }
            });
        }

        int succeeded = 0;
        try (ExecutorService pool = Executors.newFixedThreadPool(5)) {
            for (Future<Boolean> result : pool.invokeAll(attempts)) {
                succeeded += result.get() ? 1 : 0;
            }
        }

        assertThat(succeeded).isEqualTo(1);
        assertThat(balanceOf(1)).isEqualByComparingTo(expectedBalance);
    }

    private long placeBet(long userId, int driverNumber, String amount) throws Exception {
        String json = mockMvc.perform(post("/api/v1/bets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(betJson(userId, EVENT_ID, driverNumber, amount)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(json, "$.bet.betId")).longValue();
    }

    private org.springframework.test.web.servlet.ResultActions settle(String eventId, int winner) throws Exception {
        return mockMvc.perform(post("/api/v1/events/" + eventId + "/outcome")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"winningDriverNumber\": " + winner + "}"));
    }
}
