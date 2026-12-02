package com.bank.common.event;

import java.math.BigDecimal;
import java.util.UUID;

public record RefundAccountCommand(
    UUID transactionId,
    UUID accountId,
    BigDecimal amount
) {}
