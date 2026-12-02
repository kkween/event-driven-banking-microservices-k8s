package com.bank.transfer.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "transfers")
public class Transfer {
    @Id
    private UUID id;
    @Column(unique = true, nullable = false)
    private String idempotencyKey;
    private UUID fromAccountId;
    private UUID toAccountId;
    private BigDecimal amount;
    @Enumerated(EnumType.STRING)
    private TransferStatus status;
    private Instant createdAt = Instant.now();

    public Transfer() {}
    public Transfer(UUID id, String idempotencyKey, UUID fromAccountId, UUID toAccountId, BigDecimal amount, TransferStatus status) {
        this.id = id; this.idempotencyKey = idempotencyKey; this.fromAccountId = fromAccountId;
        this.toAccountId = toAccountId; this.amount = amount; this.status = status;
    }

    public UUID getId() { return id; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public UUID getFromAccountId() { return fromAccountId; }
    public UUID getToAccountId() { return toAccountId; }
    public BigDecimal getAmount() { return amount; }
    public TransferStatus getStatus() { return status; }
    public void setStatus(TransferStatus status) { this.status = status; }
}
