package com.sportygroup.f1betting.exception;

/** Indicates that a requested user does not exist. */
public class UserNotFoundException extends ResourceNotFoundException {

    /**
     * Creates an exception for the missing user identifier.
     *
     * @param userId identifier of the missing user
     */
    public UserNotFoundException(Long userId) {
        super("User " + userId + " not found");
    }
}
