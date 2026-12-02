package com.bank.common.event;

import java.math.BigDecimal;
import java.util.UUID;

public record AccountDebitedEvent(
    UUID transactionId,
    UUID fromAccountId,
    BigDecimal amount
) {}
