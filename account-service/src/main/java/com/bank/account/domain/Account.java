package com.bank.account.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "accounts")
public class Account {
    @Id
    private UUID id;
    private String ownerName;
    private String accountType;
    private BigDecimal balance;
    private boolean active;

    @Version
    private Long version;

    public Account() {}

    public Account(UUID id, String ownerName, String accountType, BigDecimal balance, boolean active) {
        this.id = id;
        this.ownerName = ownerName;
        this.accountType = accountType;
        this.balance = balance;
        this.active = active;
    }

    public void debit(BigDecimal amount) {
        if (!active) throw new IllegalStateException("Account is frozen/inactive");
        if (amount.compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException("Amount must be positive");
        if (this.balance.compareTo(amount) < 0) throw new IllegalStateException("Insufficient funds");
        this.balance = this.balance.subtract(amount);
    }

    public void credit(BigDecimal amount) {
        if (!active) throw new IllegalStateException("Account is frozen/inactive");
        if (amount.compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException("Amount must be positive");
        this.balance = this.balance.add(amount);
    }

    public UUID getId() { return id; }
    public String getOwnerName() { return ownerName; }
    public String getAccountType() { return accountType; }
    public BigDecimal getBalance() { return balance; }
    public boolean isActive() { return active; }
}
