package com.bank.transfer.service;

import com.bank.common.event.*;
import com.bank.transfer.client.AccountValidationClient;
import com.bank.transfer.domain.*;
import com.bank.transfer.repository.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.core.KafkaOperations;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.UUID;

@Service
public class TransferSagaOrchestrator {
    private final TransferRepository transferRepo;
    private final OutboxRepository outboxRepo;
    private final AccountValidationClient validationClient;
    private final KafkaOperations<String, String> kafkaOperations;
    private final ObjectMapper objectMapper;

    public TransferSagaOrchestrator(TransferRepository transferRepo, OutboxRepository outboxRepo,
                                    AccountValidationClient validationClient, KafkaOperations<String, String> kafkaOperations,
                                    ObjectMapper objectMapper) {
        this.transferRepo = transferRepo; this.outboxRepo = outboxRepo;
        this.validationClient = validationClient; this.kafkaOperations = kafkaOperations;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public Transfer initiateTransfer(String idempotencyKey, UUID fromId, UUID toId, BigDecimal amount) {
        return transferRepo.findByIdempotencyKey(idempotencyKey).orElseGet(() -> {
            if (!validationClient.isAccountActive(fromId)) {
                throw new IllegalArgumentException("Source account is inactive");
            }
            Transfer transfer = transferRepo.save(
                new Transfer(UUID.randomUUID(), idempotencyKey, fromId, toId, amount, TransferStatus.PENDING)
            );
            saveOutbox("transfer.commands", transfer.getId().toString(),
                new DebitAccountCommand(transfer.getId(), fromId, toId, amount));
            return transfer;
        });
    }

    @Transactional
    public void onAccountDebited(AccountDebitedEvent event) {
        Transfer transfer = transferRepo.findById(event.transactionId()).orElseThrow();
        transfer.setStatus(TransferStatus.DEBITED);
        transferRepo.save(transfer);
        saveOutbox("transfer.commands", transfer.getId().toString(),
            new CreditAccountCommand(transfer.getId(), transfer.getToAccountId(), transfer.getAmount()));
    }

    @Transactional
    public void onAccountCredited(AccountCreditedEvent event) {
        Transfer transfer = transferRepo.findById(event.transactionId()).orElseThrow();
        transfer.setStatus(TransferStatus.COMPLETED);
        transferRepo.save(transfer);
        saveOutbox("transfer.events", transfer.getId().toString(),
            new TransferCompletedEvent(transfer.getId(), transfer.getFromAccountId(), transfer.getToAccountId(), transfer.getAmount()));
    }

    private void saveOutbox(String topic, String key, Object payload) {
        try {
            outboxRepo.save(new OutboxEvent(UUID.randomUUID(), topic, key, objectMapper.writeValueAsString(payload), false));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Scheduled(fixedDelay = 1000)
    @Transactional
    public void publishOutbox() {
        for (OutboxEvent event : outboxRepo.findTop50ByPublishedFalseOrderByCreatedAtAsc()) {
            kafkaOperations.send(event.getTopic(), event.getEventKey(), event.getPayload());
            event.setPublished(true);
            outboxRepo.save(event);
        }
    }
}
