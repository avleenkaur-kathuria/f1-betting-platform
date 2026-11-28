package com.sportygroup.f1betting.service;

import com.sportygroup.f1betting.domain.Driver;
import com.sportygroup.f1betting.exception.DriverNotInEventException;
import com.sportygroup.f1betting.exception.EventNotFoundException;
import com.sportygroup.f1betting.provider.F1EventProvider;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Looks up the odds for a driver in an event, which also validates the event and driver.
 * Uses stored odds when available, otherwise loads the drivers from the provider.
 */
/** Finds a driver's fixed odds and verifies that the driver belongs to the event. */
@Service
public class DriverMarketService {

    private final F1EventProvider eventProvider;
    private final DriverOddsService driverOddsService;

    public DriverMarketService(F1EventProvider eventProvider, DriverOddsService driverOddsService) {
        this.eventProvider = eventProvider;
        this.driverOddsService = driverOddsService;
    }

    /**
     * Gets stored odds, creating the event market from provider data when necessary.
     *
     * @param eventId event identifier
     * @param driverNumber participating driver's number
     * @return the driver's odds
     * @throws EventNotFoundException if the event has no drivers
     * @throws DriverNotInEventException if the driver is not part of the event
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
