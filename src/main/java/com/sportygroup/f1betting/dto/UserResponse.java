package com.sportygroup.f1betting.dto;

import com.sportygroup.f1betting.domain.User;

import java.math.BigDecimal;

/**
 * Public user details and the current balance in EUR.
 *
 * @param userId user's identifier
 * @param username user's display name
 * @param balance current EUR balance
 */
public record UserResponse(Long userId, String username, BigDecimal balance) {

    /**
     * Converts a stored user to its API response form.
     *
     * @param user stored user
     * @return public representation of the user
     */
    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getUsername(), user.getBalance());
    }
}
