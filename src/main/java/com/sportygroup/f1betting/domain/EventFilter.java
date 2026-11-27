package com.sportygroup.f1betting.domain;

/**
 * Optional filters for listing events. A {@code null} field means "do not filter on this".
 */
public record EventFilter(SessionType sessionType, Integer year, String country) {
}
