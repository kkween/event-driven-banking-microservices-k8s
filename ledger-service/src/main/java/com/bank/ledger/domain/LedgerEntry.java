package com.bank.ledger.domain;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
@Entity
@Table(name = "ledger_entries")
public class LedgerEntry {
@Id
@GeneratedValue(strategy = GenerationType.UUID)
private UUID id;
private UUID transactionId;
private UUID accountId;
private String entryType;
private BigDecimal amount;
private Instant createdAt = Instant.now();
public LedgerEntry() {}
public static LedgerEntry debit(UUID txId, UUID accountId, BigDecimal amount) {
LedgerEntry e = new LedgerEntry();
e.transactionId = txId; e.accountId = accountId; e.entryType = "DEBIT"; e.amount = amount;
return e;
}
public static LedgerEntry credit(UUID txId, UUID accountId, BigDecimal amount) {
LedgerEntry e = new LedgerEntry();
e.transactionId = txId; e.accountId = accountId; e.entryType = "CREDIT"; e.amount = amount;
return e;
}
public UUID getId() { return id; }
public UUID getTransactionId() { return transactionId; }
public UUID getAccountId() { return accountId; }
public String getEntryType() { return entryType; }
public BigDecimal getAmount() { return amount; }
public Instant getCreatedAt() { return createdAt; }
}
