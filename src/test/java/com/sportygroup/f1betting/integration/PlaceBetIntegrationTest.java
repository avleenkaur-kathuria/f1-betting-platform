package com.sportygroup.f1betting.integration;

import com.sportygroup.f1betting.domain.F1Event;
import com.sportygroup.f1betting.domain.SessionType;
import com.sportygroup.f1betting.dto.PlaceBetRequest;
import com.sportygroup.f1betting.exception.InsufficientBalanceException;
import com.sportygroup.f1betting.service.BetService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Use case 2 - place a bet - end to end: HTTP -> service -> real database.
 */
class PlaceBetIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    BetService betService;

    @Test
    void placeBet_takesStakeFromBalance_andStoresPendingBet() throws Exception {
        mockMvc.perform(post("/api/v1/bets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(betJson(1, EVENT_ID, 44, "10.00")))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/v1/bets/" + latestBetId())))
                .andExpect(jsonPath("$.bet.userId").value(1))
                .andExpect(jsonPath("$.bet.eventId").value(EVENT_ID))
                .andExpect(jsonPath("$.bet.driverNumber").value(44))
                .andExpect(jsonPath("$.bet.amount").value(10.0))
                .andExpect(jsonPath("$.bet.odds").value(storedOdds(EVENT_ID, 44)))
                .andExpect(jsonPath("$.bet.potentialPayout").value(10.0 * storedOdds(EVENT_ID, 44)))
                .andExpect(jsonPath("$.bet.status").value("PENDING"))
                .andExpect(jsonPath("$.userBalance").value(90.0));

        assertThat(balanceOf(1)).isEqualByComparingTo("90.00");
        mockMvc.perform(get("/api/v1/users/1/bets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void placeBet_usesTheSameOddsTheUserSawInTheEventList() throws Exception {
        when(eventProvider.findEvents(any())).thenReturn(List.of(new F1Event(EVENT_ID, "Race", SessionType.RACE,
                2023, "Belgium", "Spa-Francorchamps", Instant.parse("2023-07-30T13:00:00Z"), null, false)));

        String listJson = mockMvc.perform(get("/api/v1/events"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        int shownOdds = storedOdds(EVENT_ID, 11);
        assertThat(listJson).contains("\"driverNumber\":11,\"fullName\":\"Driver 11\",\"odds\":" + shownOdds);

        mockMvc.perform(post("/api/v1/bets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(betJson(1, EVENT_ID, 11, "5")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.bet.odds").value(shownOdds));
    }

    @Test
    void placeBet_canUseTheWholeBalance() throws Exception {
        mockMvc.perform(post("/api/v1/bets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(betJson(2, EVENT_ID, 1, "100.00")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userBalance").value(0.0));
    }

    @Test
    void placeBet_withMoreThanTheBalance_isRejected_andNothingChanges() throws Exception {
        mockMvc.perform(post("/api/v1/bets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(betJson(1, EVENT_ID, 1, "100.01")))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail", containsString("balance is 100.00 EUR")));

        assertThat(balanceOf(1)).isEqualByComparingTo("100.00");
        assertThat(betCount()).isZero();
    }

    @Test
    void placeBet_forUnknownUser_returns404() throws Exception {
        mockMvc.perform(post("/api/v1/bets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(betJson(999, EVENT_ID, 1, "10")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("User 999 not found"));
    }

    @Test
    void placeBet_forUnknownEvent_returns404() throws Exception {
        mockMvc.perform(post("/api/v1/bets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(betJson(1, "does-not-exist", 1, "10")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail", containsString("does-not-exist")));
    }

    @Test
    void placeBet_onDriverNotInTheEvent_returns422() throws Exception {
        mockMvc.perform(post("/api/v1/bets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(betJson(1, EVENT_ID, 99, "10")))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("Driver 99 does not take part in event " + EVENT_ID));

        assertThat(balanceOf(1)).isEqualByComparingTo("100.00");
    }

    @Test
    void placeBet_withInvalidBody_returns400ListingEveryProblem() throws Exception {
        mockMvc.perform(post("/api/v1/bets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"userId": 1, "eventId": "", "driverNumber": 44, "amount": 10.555}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("amount: numeric value out of bounds")))
                .andExpect(jsonPath("$.detail", containsString("eventId: must not be blank")));
    }

    @Test
    void placeBet_withNegativeAmount_returns400() throws Exception {
        mockMvc.perform(post("/api/v1/bets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(betJson(1, EVENT_ID, 44, "-5")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("amount: must be greater than or equal to 0.01")));
    }

    /**
     * 10 bets of 20 EUR arrive at the same moment for a user with 100 EUR.
     * Exactly 5 may succeed - the balance must never go below zero.
     */
    @Test
    void concurrentBets_neverOverdrawTheBalance() throws Exception {
        PlaceBetRequest request = new PlaceBetRequest(3L, EVENT_ID, 1, new BigDecimal("20.00"));
        List<Callable<Boolean>> attempts = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            attempts.add(() -> {
                try {
                    betService.placeBet(request);
                    return true;
                } catch (InsufficientBalanceException e) {
                    return false;
                }
            });
        }

        int succeeded = 0;
        try (ExecutorService pool = Executors.newFixedThreadPool(10)) {
            for (Future<Boolean> result : pool.invokeAll(attempts)) {
                succeeded += result.get() ? 1 : 0;
            }
        }

        assertThat(succeeded).isEqualTo(5);
        assertThat(balanceOf(3)).isEqualByComparingTo("0.00");
        assertThat(betCount()).isEqualTo(5);
    }

    @Test
    void getBet_unknownId_returns404() throws Exception {
        mockMvc.perform(get("/api/v1/bets/123456"))
                .andExpect(status().isNotFound());
    }

    @Test
    void users_areSeededWith100Eur() throws Exception {
        mockMvc.perform(get("/api/v1/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].username").value("alice"))
                .andExpect(jsonPath("$[0].balance").value(100.0));
    }

    private int betCount() {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM bet", Integer.class);
    }

    private long latestBetId() {
        Long id = jdbcTemplate.queryForObject("SELECT MAX(id) FROM bet", Long.class);
        return id == null ? -1 : id;
    }
}
