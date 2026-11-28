package com.sportygroup.f1betting.service;

import com.sportygroup.f1betting.dto.BetResponse;
import com.sportygroup.f1betting.dto.UserResponse;
import com.sportygroup.f1betting.exception.UserNotFoundException;
import com.sportygroup.f1betting.repository.BetRepository;
import com.sportygroup.f1betting.repository.UserRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Provides read-only user, balance, and bet lookup operations. */
@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final BetRepository betRepository;

    public UserService(UserRepository userRepository, BetRepository betRepository) {
        this.userRepository = userRepository;
        this.betRepository = betRepository;
    }

    /**
     * Returns all registered users ordered by their identifiers.
     *
     * @return registered users and balances
     */
    public List<UserResponse> listUsers() {
        return userRepository.findAll(Sort.by("id")).stream()
                .map(UserResponse::from)
                .toList();
    }

    /**
     * Finds a user by identifier.
     *
     * @param userId user identifier
     * @return the user's public details and current balance
     * @throws UserNotFoundException if the user does not exist
     */
    public UserResponse getUser(Long userId) {
        return userRepository.findById(userId)
                .map(UserResponse::from)
                .orElseThrow(() -> new UserNotFoundException(userId));
    }

    /**
     * Returns a user's bets, newest first.
     *
     * @param userId user identifier
     * @return the user's bets
     * @throws UserNotFoundException if the user does not exist
     */
    public List<BetResponse> getUserBets(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new UserNotFoundException(userId);
        }
        return betRepository.findByUserIdOrderByPlacedAtDesc(userId).stream()
                .map(BetResponse::from)
                .toList();
    }
}
