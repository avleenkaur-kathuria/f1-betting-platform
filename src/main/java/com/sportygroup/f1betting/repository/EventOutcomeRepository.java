package com.sportygroup.f1betting.repository;

import com.sportygroup.f1betting.domain.EventOutcome;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventOutcomeRepository extends JpaRepository<EventOutcome, String> {
}
