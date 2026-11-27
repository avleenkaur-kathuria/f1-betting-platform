package com.sportygroup.f1betting.controller;

import com.sportygroup.f1betting.domain.EventFilter;
import com.sportygroup.f1betting.domain.SessionType;
import com.sportygroup.f1betting.dto.DriverMarketResponse;
import com.sportygroup.f1betting.dto.EventResponse;
import com.sportygroup.f1betting.dto.PageResponse;
import com.sportygroup.f1betting.exception.EventProviderException;
import com.sportygroup.f1betting.service.EventService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Web-layer test: real Spring MVC (routing, JSON, validation, error handler), fake service.
 */
@WebMvcTest(EventController.class)
class EventControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EventService eventService;

    @Test
    void listEvents_passesFiltersAndReturnsJson() throws Exception {
        EventResponse event = new EventResponse("9141", "Race", SessionType.RACE, 2023, "Belgium", "Spa-Francorchamps",
                Instant.parse("2023-07-30T13:00:00Z"), Instant.parse("2023-07-30T15:00:00Z"),
                List.of(new DriverMarketResponse(1, "Max VERSTAPPEN", 3)));
        when(eventService.listEvents(new EventFilter(SessionType.RACE, 2023, "Belgium"), 0, 10))
                .thenReturn(PageResponse.of(List.of(event), 0, 10, 1));

        mockMvc.perform(get("/api/v1/events")
                        .param("sessionType", "race")   // lower case on purpose
                        .param("year", "2023")
                        .param("country", "Belgium")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].eventId").value("9141"))
                .andExpect(jsonPath("$.content[0].sessionType").value("RACE"))
                .andExpect(jsonPath("$.content[0].startTime").value("2023-07-30T13:00:00Z"))
                .andExpect(jsonPath("$.content[0].driverMarket[0].fullName").value("Max VERSTAPPEN"))
                .andExpect(jsonPath("$.content[0].driverMarket[0].driverNumber").value(1))
                .andExpect(jsonPath("$.content[0].driverMarket[0].odds").value(3));
    }

    @Test
    void listEvents_withoutParameters_usesDefaults() throws Exception {
        when(eventService.listEvents(any(), anyInt(), anyInt())).thenReturn(PageResponse.of(List.of(), 0, 20, 0));

        mockMvc.perform(get("/api/v1/events")).andExpect(status().isOk());

        verify(eventService).listEvents(new EventFilter(null, null, null), 0, 20);
    }

    @Test
    void listEvents_withUnknownSessionType_returns400ListingAllowedValues() throws Exception {
        mockMvc.perform(get("/api/v1/events").param("sessionType", "banana"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("PRACTICE, QUALIFYING, RACE")));
    }

    @Test
    void listEvents_withTooLargePageSize_returns400() throws Exception {
        mockMvc.perform(get("/api/v1/events").param("size", "500"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("size")));
    }

    @Test
    void listEvents_whenProviderIsDown_returns503() throws Exception {
        when(eventService.listEvents(any(), anyInt(), anyInt()))
                .thenThrow(new EventProviderException("boom", null));

        mockMvc.perform(get("/api/v1/events"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.title").value("Event provider unavailable"));
    }
}
