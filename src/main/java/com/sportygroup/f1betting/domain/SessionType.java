package com.sportygroup.f1betting.domain;

/** F1 session categories supported by event filtering
 * Currently, the application only supports these three session types, but more may be added in the future.
 */
public enum SessionType {
    /** A practice session. */
    PRACTICE,
    /** A qualifying session. */
    QUALIFYING,
    /** A race session. */
    RACE
}
