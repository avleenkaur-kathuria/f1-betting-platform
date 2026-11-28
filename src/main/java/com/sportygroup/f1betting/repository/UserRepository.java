package com.sportygroup.f1betting.repository;

import com.sportygroup.f1betting.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;

/** Database access for users, including atomic balance changes. */
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Deducts a stake only when the user has enough balance.
     *
     * @param userId user whose balance is changed
     * @param amount amount to deduct
     * @return number of rows updated; zero when the user is missing or has insufficient funds
     */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("UPDATE User u SET u.balance = u.balance - :amount WHERE u.id = :userId AND u.balance >= :amount")
    int debit(@Param("userId") Long userId, @Param("amount") BigDecimal amount);

    /**
     * Adds a payout to a user's balance.
     *
     * @param userId user receiving the payout
     * @param amount amount to add
     * @return number of rows updated
     */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("UPDATE User u SET u.balance = u.balance + :amount WHERE u.id = :userId")
    int credit(@Param("userId") Long userId, @Param("amount") BigDecimal amount);
}
