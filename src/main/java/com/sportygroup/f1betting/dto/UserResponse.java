package com.sportygroup.f1betting.dto;

import com.sportygroup.f1betting.domain.User;

import java.math.BigDecimal;

/**
 * @param balance balance in EUR
 */
public record UserResponse(Long userId, String username, BigDecimal balance) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getUsername(), user.getBalance());
    }
}
