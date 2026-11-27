package com.sportygroup.f1betting.provider.openf1;

import com.sportygroup.f1betting.config.CacheConfig;
import com.sportygroup.f1betting.domain.Driver;
import com.sportygroup.f1betting.domain.EventFilter;
import com.sportygroup.f1betting.domain.F1Event;
import com.sportygroup.f1betting.domain.SessionType;
import com.sportygroup.f1betting.exception.EventProviderException;
import com.sportygroup.f1betting.provider.F1EventProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriBuilder;

import java.net.URI;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * {@link F1EventProvider} backed by the public OpenF1 API (https://openf1.org).
 *
 * OpenF1 quirks handled here, so nothing outside this package needs to know about them:
 * - filters are case-sensitive ("Race", "Belgium"), so input is normalised;
 * - "no results" is answered with HTTP 404 instead of an empty list;
 * - there are rate limits (3 requests/second, 30/minute), so drivers for many sessions are fetched
 *   in one call using repeated query parameters ({@code ?session_key=1&session_key=2}), and
 *   responses are cached (historical F1 data does not change). Errors are never cached.
 */
@Component
@ConditionalOnProperty(name = "f1.provider.name", havingValue = "openf1", matchIfMissing = true)
public class OpenF1EventProvider implements F1EventProvider {

    /** Keeps the request URL short enough for the server. */
    private static final int MAX_SESSION_KEYS_PER_REQUEST = 50;

    private static final ParameterizedTypeReference<List<OpenF1Session>> SESSION_LIST = new ParameterizedTypeReference<>() { };
    private static final ParameterizedTypeReference<List<OpenF1Driver>> DRIVER_LIST = new ParameterizedTypeReference<>() { };

    private final RestClient restClient;

    public OpenF1EventProvider(@Qualifier("openF1RestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    @Cacheable(CacheConfig.EVENTS_CACHE)
    public List<F1Event> findEvents(EventFilter filter) {
        List<OpenF1Session> sessions = get(uri -> {
            UriBuilder builder = uri.path("/sessions");
            if (filter.sessionType() != null) {
                builder.queryParam("session_type", toOpenF1SessionType(filter.sessionType()));
            }
            if (filter.year() != null) {
                builder.queryParam("year", filter.year());
            }
            if (filter.country() != null && !filter.country().isBlank()) {
                builder.queryParam("country_name", toTitleCase(filter.country()));
            }
            return builder.build();
        }, SESSION_LIST);

        return sessions.stream()
                .filter(session -> session.sessionKey() != null)
                .map(OpenF1EventProvider::toF1Event)
                .sorted(Comparator.comparing(F1Event::startTime, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }

    @Override
    @Cacheable(CacheConfig.DRIVERS_CACHE)
    public Map<String, List<Driver>> findDriversByEventIds(Collection<String> eventIds) {
        Map<String, List<Driver>> result = new LinkedHashMap<>();
        eventIds.forEach(id -> result.put(id, new ArrayList<>()));

        // OpenF1 session keys are numbers; any other ID cannot belong to OpenF1.
        List<Integer> sessionKeys = eventIds.stream()
                .filter(id -> id.matches("\\d{1,9}"))
                .map(Integer::valueOf)
                .distinct()
                .toList();

        for (int from = 0; from < sessionKeys.size(); from += MAX_SESSION_KEYS_PER_REQUEST) {
            List<Integer> chunk = sessionKeys.subList(from, Math.min(from + MAX_SESSION_KEYS_PER_REQUEST, sessionKeys.size()));
            List<OpenF1Driver> drivers = get(uri -> uri.path("/drivers")
                    .queryParam("session_key", chunk.toArray())
                    .build(), DRIVER_LIST);

            drivers.stream()
                    .filter(d -> d.sessionKey() != null && d.driverNumber() != null)
                    .collect(Collectors.groupingBy(d -> String.valueOf(d.sessionKey())))
                    .forEach((eventId, sessionDrivers) -> {
                        List<Driver> target = result.get(eventId);
                        if (target != null) {
                            target.addAll(toUniqueSortedDrivers(sessionDrivers));
                        }
                    });
        }
        // Read-only copy: the result is cached and shared between requests.
        Map<String, List<Driver>> readOnly = new LinkedHashMap<>();
        result.forEach((eventId, drivers) -> readOnly.put(eventId, List.copyOf(drivers)));
        return Collections.unmodifiableMap(readOnly);
    }

    /** Calls OpenF1 and returns the list body. A 404 means "no results" for OpenF1. */
    private <T> List<T> get(Function<UriBuilder, URI> uriFunction, ParameterizedTypeReference<List<T>> type) {
        try {
            List<T> body = restClient.get().uri(uriFunction).retrieve().body(type);
            return body != null ? body : List.of();
        } catch (HttpClientErrorException.NotFound e) {
            return List.of();
        } catch (HttpClientErrorException.TooManyRequests e) {
            throw new EventProviderException("OpenF1 rate limit exceeded, please retry shortly", e);
        } catch (RestClientException e) {
            throw new EventProviderException("OpenF1 request failed: " + e.getMessage(), e);
        }
    }

    private static F1Event toF1Event(OpenF1Session s) {
        return new F1Event(
                String.valueOf(s.sessionKey()),
                s.sessionName(),
                fromOpenF1SessionType(s.sessionType()),
                s.year() != null ? s.year() : 0,
                s.countryName(),
                s.location(),
                toInstant(s.dateStart()),
                toInstant(s.dateEnd()),
                Boolean.TRUE.equals(s.cancelled()));
    }

    /** OpenF1 can list the same driver twice for a session; keep one entry per driver number. */
    private static List<Driver> toUniqueSortedDrivers(List<OpenF1Driver> drivers) {
        Map<Integer, Driver> byNumber = new LinkedHashMap<>();
        for (OpenF1Driver d : drivers) {
            byNumber.putIfAbsent(d.driverNumber(), new Driver(d.driverNumber(), displayName(d)));
        }
        return byNumber.values().stream()
                .sorted(Comparator.comparingInt(Driver::driverNumber))
                .toList();
    }

    private static String displayName(OpenF1Driver d) {
        if (d.fullName() != null && !d.fullName().isBlank()) {
            return d.fullName();
        }
        return Objects.requireNonNullElse(d.broadcastName(), "Driver #" + d.driverNumber());
    }

    private static String toOpenF1SessionType(SessionType type) {
        return switch (type) {
            case PRACTICE -> "Practice";
            case QUALIFYING -> "Qualifying";
            case RACE -> "Race";
        };
    }

    private static SessionType fromOpenF1SessionType(String value) {
        if (value == null) {
            return null;
        }
        return Arrays.stream(SessionType.values())
                .filter(type -> type.name().equalsIgnoreCase(value.trim()))
                .findFirst()
                .orElse(null);
    }

    /** "united   states" -> "United States" (OpenF1 country filter is case-sensitive). */
    private static String toTitleCase(String text) {
        return Arrays.stream(text.trim().toLowerCase(Locale.ROOT).split("\\s+"))
                .map(word -> Character.toUpperCase(word.charAt(0)) + word.substring(1))
                .collect(Collectors.joining(" "));
    }

    private static Instant toInstant(OffsetDateTime dateTime) {
        return dateTime != null ? dateTime.toInstant() : null;
    }
}
