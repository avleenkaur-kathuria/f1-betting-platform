package com.sportygroup.f1betting.provider;

import com.sportygroup.f1betting.domain.Driver;
import com.sportygroup.f1betting.domain.EventFilter;
import com.sportygroup.f1betting.domain.F1Event;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * External source of F1 events. Services only depend on this interface, so a new provider
 * is just another implementation. Throws EventProviderException when the source is unavailable.
 */
public interface F1EventProvider {

    List<F1Event> findEvents(EventFilter filter);

    Map<String, List<Driver>> findDriversByEventIds(Collection<String> eventIds);
}
