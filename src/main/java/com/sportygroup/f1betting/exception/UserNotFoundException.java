package com.sportygroup.f1betting.exception;

public class UserNotFoundException extends ResourceNotFoundException {

    public UserNotFoundException(Long userId) {
        super("User " + userId + " not found");
    }
}
