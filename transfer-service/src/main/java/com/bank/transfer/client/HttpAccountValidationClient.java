package com.bank.transfer.client;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import java.util.UUID;

@Component
public class HttpAccountValidationClient implements AccountValidationClient {
    private final RestClient restClient;

    public HttpAccountValidationClient(RestClient.Builder builder,
                                       @Value("${ACCOUNT_SERVICE_URL:http://account-service:8080}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    @Override
    @CircuitBreaker(name = "accountService", fallbackMethod = "fallbackValidate")
    @Retry(name = "accountService")
    public boolean isAccountActive(UUID accountId) {
        return Boolean.TRUE.equals(restClient.get()
            .uri("/internal/accounts/{id}/active", accountId)
            .retrieve()
            .body(Boolean.class));
    }

    public boolean fallbackValidate(UUID accountId, Throwable t) {
        throw new IllegalStateException("Account validation temporarily unavailable", t);
    }
}
