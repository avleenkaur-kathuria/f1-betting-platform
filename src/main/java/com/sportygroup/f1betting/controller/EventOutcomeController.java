package com.sportygroup.f1betting.controller;

import com.sportygroup.f1betting.dto.EventOutcomeRequest;
import com.sportygroup.f1betting.dto.EventOutcomeResponse;
import com.sportygroup.f1betting.service.SettlementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Simulates "the event has finished": receives the winner and settles all bets on the event.
 */
@RestController
@RequestMapping("/api/v1/events/{eventId}/outcome")
@Tag(name = "Event outcome", description = "Record the winner of a finished event and settle its bets")
public class EventOutcomeController {

    private final SettlementService settlementService;

    public EventOutcomeController(SettlementService settlementService) {
        this.settlementService = settlementService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Record the event outcome and settle its bets",
            description = "Saves the winner, marks every pending bet on the event WON or LOST, and adds "
                    + "amount x odds to the balance of each winning user. An event can be settled only once.")
    @ApiResponse(responseCode = "201", description = "Outcome saved and bets settled; returns a summary")
    @ApiResponse(responseCode = "400", description = "Invalid request body",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Event not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Event already settled",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "422", description = "Winning driver did not take part in the event",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public EventOutcomeResponse recordOutcome(@PathVariable String eventId,
                                              @Valid @RequestBody EventOutcomeRequest request) {
        return settlementService.settle(eventId, request.winningDriverNumber());
    }
}
