package com.sportygroup.f1betting.repository;

import com.sportygroup.f1betting.domain.Bet;
import com.sportygroup.f1betting.domain.BetStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BetRepository extends JpaRepository<Bet, Long> {

    List<Bet> findByEventIdAndStatus(String eventId, BetStatus status);

    List<Bet> findByUserIdOrderByPlacedAtDesc(Long userId);
}
