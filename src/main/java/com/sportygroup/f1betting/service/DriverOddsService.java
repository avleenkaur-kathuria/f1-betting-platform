package com.sportygroup.f1betting.service;

import com.sportygroup.f1betting.domain.Driver;
import com.sportygroup.f1betting.domain.DriverOdds;
import com.sportygroup.f1betting.repository.DriverOddsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Creates and retrieves persisted odds for event driver markets. */
@Service
public class DriverOddsService {

    private final DriverOddsRepository repository;
    private final OddsGenerator oddsGenerator;

    public DriverOddsService(DriverOddsRepository repository, OddsGenerator oddsGenerator) {
        this.repository = repository;
        this.oddsGenerator = oddsGenerator;
    }

    // Odds are created once per (event, driver) and then reused, so listed odds = betting odds.
    /**
     * Loads existing odds and creates any missing event-driver odds.
     *
     * @param driversByEvent participating drivers grouped by event identifier
     * @return odds grouped by event identifier and driver number
     */
    @Transactional
    public Map<String, Map<Integer, Integer>> getOrCreateOdds(Map<String, List<Driver>> driversByEvent) {
        if (driversByEvent.isEmpty()) {
            return Map.of();
        }

        Map<String, Map<Integer, Integer>> odds = loadOdds(driversByEvent);

        boolean createdAny = false;
        for (Map.Entry<String, List<Driver>> entry : driversByEvent.entrySet()) {
            Map<Integer, Integer> eventOdds = odds.getOrDefault(entry.getKey(), Map.of());
            for (Driver driver : entry.getValue()) {
                if (!eventOdds.containsKey(driver.driverNumber())) {
                    repository.insertIfAbsent(entry.getKey(), driver.driverNumber(), oddsGenerator.nextOdds());
                    createdAny = true;
                }
            }
        }

        // re-read: a concurrent request may have inserted first
        return createdAny ? loadOdds(driversByEvent) : odds;
    }

    /**
     * Looks up all stored driver odds for an event.
     *
     * @param eventId event identifier
     * @return odds keyed by driver number; empty when none are stored
     */
    @Transactional(readOnly = true)
    public Map<Integer, Integer> findStoredOdds(String eventId) {
        Map<Integer, Integer> odds = new HashMap<>();
        for (DriverOdds row : repository.findByEventIdIn(List.of(eventId))) {
            odds.put(row.getDriverNumber(), row.getOdds());
        }
        return odds;
    }

    private Map<String, Map<Integer, Integer>> loadOdds(Map<String, List<Driver>> driversByEvent) {
        Map<String, Map<Integer, Integer>> odds = new HashMap<>();
        for (DriverOdds row : repository.findByEventIdIn(driversByEvent.keySet())) {
            odds.computeIfAbsent(row.getEventId(), id -> new HashMap<>())
                    .put(row.getDriverNumber(), row.getOdds());
        }
        return odds;
    }
}
