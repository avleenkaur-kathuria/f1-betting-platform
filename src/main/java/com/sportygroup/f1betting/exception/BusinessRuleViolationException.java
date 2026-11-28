package com.sportygroup.f1betting.exception;

/** Base exception for a request that violates a betting business rule. */
public abstract class BusinessRuleViolationException extends RuntimeException {

    /**
     * Creates the exception with a message describing the violated rule.
     *
     * @param message explanation of the violated business rule
     */
    protected BusinessRuleViolationException(String message) {
        super(message);
    }
}
