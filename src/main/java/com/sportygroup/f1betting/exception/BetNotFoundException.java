package com.sportygroup.f1betting.exception;

/** Indicates that a requested bet does not exist. */
public class BetNotFoundException extends ResourceNotFoundException {

    /**
     * Creates an exception for the missing bet identifier.
     *
     * @param betId identifier of the missing bet
     */
    public BetNotFoundException(Long betId) {
        super("Bet " + betId + " not found");
    }
}
