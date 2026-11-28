package com.sportygroup.f1betting.repository;

import com.sportygroup.f1betting.domain.EventOutcome;
import org.springframework.data.jpa.repository.JpaRepository;

/** Database access for the single recorded outcome of each settled event. */
public interface EventOutcomeRepository extends JpaRepository<EventOutcome, String> {
}
