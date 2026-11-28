package com.sportygroup.f1betting.repository;

import com.sportygroup.f1betting.domain.Bet;
import com.sportygroup.f1betting.domain.BetStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Database access for bets and queries used by users and settlement. */
public interface BetRepository extends JpaRepository<Bet, Long> {

    /** Finds pending bets for one event during settlement. */
    List<Bet> findByEventIdAndStatus(String eventId, BetStatus status);

    /** Finds a user's bets in newest-first order. */
    List<Bet> findByUserIdOrderByPlacedAtDesc(Long userId);
}
