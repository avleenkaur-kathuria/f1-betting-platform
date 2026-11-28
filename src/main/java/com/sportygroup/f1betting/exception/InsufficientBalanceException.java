package com.sportygroup.f1betting.exception;

import java.math.BigDecimal;

/** Indicates that a user does not have enough balance for a requested stake. */
public class InsufficientBalanceException extends BusinessRuleViolationException {

    /**
     * Creates an exception describing the requested and available amounts.
     *
     * @param userId user who attempted the bet
     * @param requested requested stake in EUR
     * @param available user's available balance in EUR
     */
    public InsufficientBalanceException(Long userId, BigDecimal requested, BigDecimal available) {
        super("User " + userId + " cannot bet " + requested + " EUR: balance is " + available + " EUR");
    }
}
