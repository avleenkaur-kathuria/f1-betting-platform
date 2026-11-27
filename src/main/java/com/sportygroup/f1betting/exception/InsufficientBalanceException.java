package com.sportygroup.f1betting.exception;

import java.math.BigDecimal;

public class InsufficientBalanceException extends BusinessRuleViolationException {

    public InsufficientBalanceException(Long userId, BigDecimal requested, BigDecimal available) {
        super("User " + userId + " cannot bet " + requested + " EUR: balance is " + available + " EUR");
    }
}
