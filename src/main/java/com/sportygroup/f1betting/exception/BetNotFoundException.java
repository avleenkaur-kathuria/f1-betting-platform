package com.sportygroup.f1betting.exception;

public class BetNotFoundException extends ResourceNotFoundException {

    public BetNotFoundException(Long betId) {
        super("Bet " + betId + " not found");
    }
}
