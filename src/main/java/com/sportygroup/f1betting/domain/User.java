package com.sportygroup.f1betting.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/**
 * A registered user. Users are pre-registered (seeded by Liquibase) with 100 EUR.
 *
 * The balance is only changed through atomic SQL updates in
 * {@link com.sportygroup.f1betting.repository.UserRepository} (debit/credit), never by
 * "read, change in Java, save" - that pattern loses money when two requests run at once.
 */
@Entity
@Table(name = "app_user")
public class User {

    @Id
    private Long id;

    @Column(nullable = false, unique = true, updatable = false)
    private String username;

    /** Balance in EUR. */
    @Column(nullable = false, precision = 12, scale = 2, insertable = false, updatable = false)
    private BigDecimal balance;

    protected User() {
        // required by JPA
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
