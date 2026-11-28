package com.sportygroup.f1betting.controller;

import com.sportygroup.f1betting.dto.BetResponse;
import com.sportygroup.f1betting.dto.PlaceBetRequest;
import com.sportygroup.f1betting.dto.PlaceBetResponse;
import com.sportygroup.f1betting.service.BetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

/** REST endpoints for placing and retrieving bets. */
@RestController
@RequestMapping("/api/v1/bets")
@Tag(name = "Bets", description = """
        Place single bets on a driver winning an event.

        **Bet status lifecycle**

        | Status | Meaning | `payout` | `settledAt` |
        |---|---|---|---|
        | `PENDING` | Bet accepted and stake deducted from the user's balance; waiting for the event outcome. | `null` | `null` |
        | `WON` | The selected driver won the event. The user's balance was credited with `amount × odds`. | `potentialPayout` | settlement time |
        | `LOST` | Another driver won the event. The stake is not returned. | `0.00` | settlement time |

        Every bet starts as `PENDING`. When an outcome is submitted via `POST /api/v1/events/{eventId}/outcome`, \
        each pending bet on that event moves to `WON` or `LOST`. `WON` and `LOST` are final. After an event \
        is settled, no new bets can be placed on it.""")
public class BetController {

    private final BetService betService;

    public BetController(BetService betService) {
        this.betService = betService;
    }

    /**
     * Places a bet and returns the created bet and updated user balance.
     *
     * @param request validated bet details
     * @return the created bet and user's updated balance
     */
    @PostMapping
    @Operation(
            summary = "Place a single bet",
            description = "Bets that a driver wins an event, at the odds shown in the event's driver market. "
                    + "The stake is taken from the user's balance immediately.")
    @ApiResponse(responseCode = "201", description = "Bet placed; returns the bet and the new balance")
    @ApiResponse(responseCode = "400", description = "Invalid request body",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "User or event not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Event already settled",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "422", description = "Insufficient balance, or driver not in the event",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<PlaceBetResponse> placeBet(@Valid @RequestBody PlaceBetRequest request) {
        PlaceBetResponse response = betService.placeBet(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{betId}")
                .buildAndExpand(response.bet().betId())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    /**
     * Returns a bet by its identifier.
     *
     * @param betId bet identifier
     * @return the requested bet
     */
    @GetMapping("/{betId}")
    @Operation(summary = "Get a bet, including its status (PENDING, WON, LOST) and payout")
    @ApiResponse(responseCode = "200", description = "The bet")
    @ApiResponse(responseCode = "404", description = "Bet not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public BetResponse getBet(@PathVariable Long betId) {
        return betService.getBet(betId);
    }
}
