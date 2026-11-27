package com.sportygroup.f1betting.service;

import com.sportygroup.f1betting.domain.Driver;
import com.sportygroup.f1betting.exception.DriverNotInEventException;
import com.sportygroup.f1betting.exception.EventNotFoundException;
import com.sportygroup.f1betting.provider.F1EventProvider;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Answers "what are the odds for driver X in event Y?" - and, by doing so, checks that the
 * event exists and that the driver takes part in it.
 *
 * Fast path: the market was already shown (odds are stored) - no external call needed.
 * Slow path: fetch the event's drivers from the provider and create its market first.
 *
 * Not @Transactional on purpose: it may call the external provider (see EventService).
 */
@Service
public class DriverMarketService {

    private final F1EventProvider eventProvider;
    private final DriverOddsService driverOddsService;

    public DriverMarketService(F1EventProvider eventProvider, DriverOddsService driverOddsService) {
        this.eventProvider = eventProvider;
        this.driverOddsService = driverOddsService;
    }

    /**
     * @throws EventNotFoundException     the event is unknown or has no drivers
     * @throws DriverNotInEventException  the driver does not take part in the event
     */
    public int getOdds(String eventId, int driverNumber) {
        Map<Integer, Integer> odds = driverOddsService.findStoredOdds(eventId);

        if (odds.isEmpty()) {
            List<Driver> drivers = eventProvider.findDriversByEventIds(List.of(eventId))
                    .getOrDefault(eventId, List.of());
            if (drivers.isEmpty()) {
                throw new EventNotFoundException(eventId);
            }
            odds = driverOddsService.getOrCreateOdds(Map.of(eventId, drivers))
                    .getOrDefault(eventId, Map.of());
        }

        Integer driverOdds = odds.get(driverNumber);
        if (driverOdds == null) {
            throw new DriverNotInEventException(eventId, driverNumber);
        }
        return driverOdds;
    }
}
