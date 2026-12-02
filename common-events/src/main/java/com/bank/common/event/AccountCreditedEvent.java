package com.bank.common.event;

import java.math.BigDecimal;
import java.util.UUID;

public record AccountCreditedEvent(
    UUID transactionId,
    UUID toAccountId,
    BigDecimal amount
) {}
