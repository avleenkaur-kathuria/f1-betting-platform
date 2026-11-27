package com.sportygroup.f1betting.service;

import com.sportygroup.f1betting.domain.Driver;
import com.sportygroup.f1betting.domain.EventFilter;
import com.sportygroup.f1betting.domain.F1Event;
import com.sportygroup.f1betting.domain.SessionType;
import com.sportygroup.f1betting.dto.DriverMarketResponse;
import com.sportygroup.f1betting.dto.EventResponse;
import com.sportygroup.f1betting.dto.PageResponse;
import com.sportygroup.f1betting.provider.F1EventProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    private static final EventFilter NO_FILTER = new EventFilter(null, null, null);

    @Mock
    private F1EventProvider eventProvider;

    @Mock
    private DriverOddsService driverOddsService;

    @InjectMocks
    private EventService eventService;

    @Test
    void listEvents_returnsEventsWithDriverMarket() {
        when(eventProvider.findEvents(NO_FILTER)).thenReturn(List.of(event("1")));
        Map<String, List<Driver>> drivers = Map.of("1", List.of(new Driver(1, "Max VERSTAPPEN"), new Driver(44, "Lewis HAMILTON")));
        when(eventProvider.findDriversByEventIds(List.of("1"))).thenReturn(drivers);
        when(driverOddsService.getOrCreateOdds(drivers)).thenReturn(Map.of("1", Map.of(1, 2, 44, 4)));

        PageResponse<EventResponse> result = eventService.listEvents(NO_FILTER, 0, 20);

        assertThat(result.totalElements()).isEqualTo(1);
        EventResponse event = result.content().getFirst();
        assertThat(event.eventId()).isEqualTo("1");
        assertThat(event.driverMarket()).containsExactly(
                new DriverMarketResponse(1, "Max VERSTAPPEN", 2),
                new DriverMarketResponse(44, "Lewis HAMILTON", 4));
    }

    @Test
    void listEvents_onlyLoadsDriversForTheRequestedPage() {
        when(eventProvider.findEvents(NO_FILTER)).thenReturn(List.of(event("1"), event("2"), event("3"), event("4"), event("5")));
        when(eventProvider.findDriversByEventIds(any())).thenReturn(Map.of());
        when(driverOddsService.getOrCreateOdds(any())).thenReturn(Map.of());

        PageResponse<EventResponse> result = eventService.listEvents(NO_FILTER, 1, 2);

        assertThat(result.content()).extracting(EventResponse::eventId).containsExactly("3", "4");
        assertThat(result.totalElements()).isEqualTo(5);
        assertThat(result.totalPages()).isEqualTo(3);
        verify(eventProvider).findDriversByEventIds(List.of("3", "4"));
    }

    @Test
    void listEvents_pageBeyondTheEnd_returnsEmptyContentWithoutLoadingDrivers() {
        when(eventProvider.findEvents(NO_FILTER)).thenReturn(List.of(event("1")));

        PageResponse<EventResponse> result = eventService.listEvents(NO_FILTER, 5, 20);

        assertThat(result.content()).isEmpty();
        assertThat(result.totalElements()).isEqualTo(1);
        verifyNoInteractions(driverOddsService);
    }

    @Test
    void listEvents_hidesCancelledEvents() {
        when(eventProvider.findEvents(NO_FILTER)).thenReturn(List.of(event("1"), cancelledEvent("2"), event("3")));
        when(eventProvider.findDriversByEventIds(any())).thenReturn(Map.of());
        when(driverOddsService.getOrCreateOdds(any())).thenReturn(Map.of());

        PageResponse<EventResponse> result = eventService.listEvents(NO_FILTER, 0, 20);

        assertThat(result.content()).extracting(EventResponse::eventId).containsExactly("1", "3");
        assertThat(result.totalElements()).isEqualTo(2);
    }

    private static F1Event event(String id) {
        return new F1Event(id, "Race", SessionType.RACE, 2023, "Belgium", "Spa-Francorchamps",
                Instant.parse("2023-07-30T13:00:00Z"), Instant.parse("2023-07-30T15:00:00Z"), false);
    }

    private static F1Event cancelledEvent(String id) {
        return new F1Event(id, "Race", SessionType.RACE, 2023, "Italy", "Imola",
                Instant.parse("2023-05-21T13:00:00Z"), Instant.parse("2023-05-21T15:00:00Z"), true);
    }
}
