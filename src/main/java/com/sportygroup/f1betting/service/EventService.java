package com.sportygroup.f1betting.service;

import com.sportygroup.f1betting.domain.Driver;
import com.sportygroup.f1betting.domain.EventFilter;
import com.sportygroup.f1betting.domain.F1Event;
import com.sportygroup.f1betting.dto.DriverMarketResponse;
import com.sportygroup.f1betting.dto.EventResponse;
import com.sportygroup.f1betting.dto.PageResponse;
import com.sportygroup.f1betting.provider.F1EventProvider;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

// Not @Transactional on purpose: don't hold a DB connection while waiting on the provider.
/** Retrieves provider events and builds the driver market returned by the API. */
@Service
public class EventService {

    private final F1EventProvider eventProvider;
    private final DriverOddsService driverOddsService;

    public EventService(F1EventProvider eventProvider, DriverOddsService driverOddsService) {
        this.eventProvider = eventProvider;
        this.driverOddsService = driverOddsService;
    }

    /**
     * Finds matching events and returns the requested page with drivers and stored odds.
     *
     * @param filter optional event filters
     * @param page zero-based page number
     * @param size number of events per page
     * @return the event page, including its total count
     */
    public PageResponse<EventResponse> listEvents(EventFilter filter, int page, int size) {
        List<F1Event> allEvents = eventProvider.findEvents(filter).stream()
                .filter(event -> !event.cancelled())
                .toList();

        // paginate first so drivers are only fetched for this page
        int from = (int) Math.min((long) page * size, allEvents.size());
        int to = Math.min(from + size, allEvents.size());
        List<F1Event> pageEvents = allEvents.subList(from, to);

        if (pageEvents.isEmpty()) {
            return PageResponse.of(List.of(), page, size, allEvents.size());
        }

        List<String> eventIds = pageEvents.stream().map(F1Event::id).toList();
        Map<String, List<Driver>> driversByEvent = eventProvider.findDriversByEventIds(eventIds);
        Map<String, Map<Integer, Integer>> oddsByEvent = driverOddsService.getOrCreateOdds(driversByEvent);

        List<EventResponse> content = pageEvents.stream()
                .map(event -> toResponse(event,
                        driversByEvent.getOrDefault(event.id(), List.of()),
                        oddsByEvent.getOrDefault(event.id(), Map.of())))
                .toList();

        return PageResponse.of(content, page, size, allEvents.size());
    }

    private static EventResponse toResponse(F1Event event, List<Driver> drivers, Map<Integer, Integer> odds) {
        List<DriverMarketResponse> market = drivers.stream()
                .filter(driver -> odds.containsKey(driver.driverNumber()))
                .map(driver -> new DriverMarketResponse(driver.driverNumber(), driver.fullName(), odds.get(driver.driverNumber())))
                .toList();

        return new EventResponse(
                event.id(),
                event.name(),
                event.sessionType(),
                event.year(),
                event.country(),
                event.location(),
                event.startTime(),
                event.endTime(),
                market);
    }
}
