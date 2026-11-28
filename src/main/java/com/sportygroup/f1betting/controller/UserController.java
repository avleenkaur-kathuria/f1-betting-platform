package com.sportygroup.f1betting.controller;

import com.sportygroup.f1betting.dto.BetResponse;
import com.sportygroup.f1betting.dto.UserResponse;
import com.sportygroup.f1betting.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** REST endpoints for reading users, balances, and their bets. */
@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Users", description = "Pre-registered users, their balance and bets")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Returns all registered users and their current balances.
     *
     * @return users ordered by identifier
     */
    @GetMapping
    @Operation(summary = "List all users and their balance")
    public List<UserResponse> listUsers() {
        return userService.listUsers();
    }

    /**
     * Returns one registered user and their current balance.
     *
     * @param userId user identifier
     * @return the requested user's details
     */
    @GetMapping("/{userId}")
    @Operation(summary = "Get a user and their current balance (EUR)")
    @ApiResponse(responseCode = "200", description = "The user")
    @ApiResponse(responseCode = "404", description = "User not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public UserResponse getUser(@PathVariable Long userId) {
        return userService.getUser(userId);
    }

    /**
     * Returns a user's bets, with the most recently placed bet first.
     *
     * @param userId user identifier
     * @return the user's bets
     */
    @GetMapping("/{userId}/bets")
    @Operation(summary = "List a user's bets, newest first")
    @ApiResponse(responseCode = "200", description = "The user's bets")
    @ApiResponse(responseCode = "404", description = "User not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public List<BetResponse> getUserBets(@PathVariable Long userId) {
        return userService.getUserBets(userId);
    }
}
