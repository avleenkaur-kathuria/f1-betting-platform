package com.sportygroup.f1betting.repository;

import com.sportygroup.f1betting.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;

public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Takes money from the balance only if there is enough - check and update happen in ONE
     * SQL statement, so two simultaneous bets cannot both pass the check and overdraw.
     *
     * @return 1 if debited, 0 if the balance was too low
     */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("UPDATE User u SET u.balance = u.balance - :amount WHERE u.id = :userId AND u.balance >= :amount")
    int debit(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    /** Adds money to the balance (atomic, safe under concurrency). */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("UPDATE User u SET u.balance = u.balance + :amount WHERE u.id = :userId")
    int credit(@Param("userId") Long userId, @Param("amount") BigDecimal amount);
}
