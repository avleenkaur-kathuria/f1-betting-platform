package com.sportygroup.f1betting.domain;

/**
 * Optional criteria used when searching for events.
 *
 * @param sessionType session category to include, or {@code null} for any
 * @param year season year to include, or {@code null} for any
 * @param country country to include, or {@code null} for any
 */
public record EventFilter(SessionType sessionType, Integer year, String country) {
}
