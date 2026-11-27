package com.sportygroup.f1betting.provider;

import com.sportygroup.f1betting.domain.Driver;
import com.sportygroup.f1betting.domain.EventFilter;
import com.sportygroup.f1betting.domain.F1Event;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * The only way the rest of the application talks to an external F1 data source.
 * Services depend on this interface, never on a concrete provider, so adding a new
 * provider means adding a new implementation - nothing else changes.
 *
 * Implementations throw {@link com.sportygroup.f1betting.exception.EventProviderException}
 * when the external source cannot be reached or answers with an error.
 */
public interface F1EventProvider {

    /** Events matching the filter, ordered by start time. Empty list if none match. */
    List<F1Event> findEvents(EventFilter filter);

    /**
     * Drivers for each of the given events, fetched in as few calls as possible.
     * Events without known drivers map to an empty list.
     */
    Map<String, List<Driver>> findDriversByEventIds(Collection<String> eventIds);
}
