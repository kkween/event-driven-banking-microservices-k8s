package com.bank.common.event;

import java.math.BigDecimal;
import java.util.UUID;

public record CreditAccountCommand(
    UUID transactionId,
    UUID toAccountId,
    BigDecimal amount
) {}
