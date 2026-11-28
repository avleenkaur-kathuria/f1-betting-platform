package com.sportygroup.f1betting.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/** A registered platform user and their balance in EUR. */
@Entity
@Table(name = "app_user")
public class User {

    @Id
    private Long id;

    @Column(nullable = false, unique = true, updatable = false)
    private String username;

    // only changed via UserRepository.debit/credit (atomic updates)
    @Column(nullable = false, precision = 12, scale = 2, insertable = false, updatable = false)
    private BigDecimal balance;

    protected User() {
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public BigDecimal getBalance() {
        return balance;
    }
}
