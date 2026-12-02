package com.bank.common.event;

import java.math.BigDecimal;
import java.util.UUID;

public record TransferCompletedEvent(
    UUID transactionId,
    UUID fromAccountId,
    UUID toAccountId,
    BigDecimal amount
) {}
