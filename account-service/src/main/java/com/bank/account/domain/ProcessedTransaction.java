package com.bank.account.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "processed_transactions", uniqueConstraints = @UniqueConstraint(columnNames = {"transactionId", "operation"}))
public class ProcessedTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private UUID transactionId;
    private String operation;
    private Instant processedAt = Instant.now();

    public ProcessedTransaction() {}
    public ProcessedTransaction(UUID transactionId, String operation) {
        this.transactionId = transactionId;
        this.operation = operation;
    }
}
