package com.sportygroup.f1betting.provider;

import com.sportygroup.f1betting.domain.Driver;
import com.sportygroup.f1betting.domain.EventFilter;
import com.sportygroup.f1betting.domain.F1Event;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Abstraction for an external source of F1 events and participating drivers.
 *
 *  Implementations should translate provider-specific data into the application's domain types and throw
 * {@link com.sportygroup.f1betting.exception.EventProviderException} when the source is unavailable.
 */
public interface F1EventProvider {

    /**
     * Finds events matching the supplied filters.
     *
     * @param filter optional event filters
     * @return matching events, ordered by start time when the provider supports it
     */
    List<F1Event> findEvents(EventFilter filter);

    /**
     * Finds participating drivers for the requested events.
     *
     * @param eventIds event identifiers
     * @return drivers grouped by event identifier; events without drivers may map to an empty list
     */
    Map<String, List<Driver>> findDriversByEventIds(Collection<String> eventIds);
}
