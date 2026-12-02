package com.bank.transfer.client;

import java.util.UUID;

public interface AccountValidationClient {
    boolean isAccountActive(UUID accountId);
}
