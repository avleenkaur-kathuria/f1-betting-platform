package com.sportygroup.f1betting.controller;

import com.sportygroup.f1betting.domain.EventFilter;
import com.sportygroup.f1betting.domain.SessionType;
import com.sportygroup.f1betting.dto.EventResponse;
import com.sportygroup.f1betting.dto.PageResponse;
import com.sportygroup.f1betting.service.EventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** REST endpoint for searching and listing F1 events. */
@RestController
@RequestMapping("/api/v1/events")
@Tag(name = "Events", description = "F1 events (sessions) and their driver markets")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    /**
     * Lists a page of events matching the optional filters, with driver markets.
     *
     * @param sessionType optional session category
     * @param year optional season year
     * @param country optional country name
     * @param page zero-based page number
     * @param size number of events per page
     * @return the matching page of events
     */
    @GetMapping
    @Operation(
            summary = "List F1 events with their driver market",
            description = "Events are ordered by start time. Each event includes every driver with the odds "
                    + "(2, 3 or 4) for that driver winning. Odds are fixed once first shown.")
    @ApiResponse(responseCode = "200", description = "A page of events")
    @ApiResponse(responseCode = "400", description = "Invalid filter or paging parameter",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "503", description = "The external F1 data provider is unavailable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public PageResponse<EventResponse> listEvents(
            @Parameter(description = "Session type (case-insensitive, e.g. race or RACE)")
            @RequestParam(required = false) SessionType sessionType,
            @Parameter(description = "Season year", example = "2023")
            @RequestParam(required = false) @Min(1950) @Max(2100) Integer year,
            @Parameter(description = "Country name, case-insensitive", example = "Belgium")
            @RequestParam(required = false) String country,
            @Parameter(description = "Page number, starting at 0")
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @Parameter(description = "Events per page (1-50)")
            @RequestParam(defaultValue = "20") @Min(1) @Max(50) int size) {

        return eventService.listEvents(new EventFilter(sessionType, year, country), page, size);
    }
}
