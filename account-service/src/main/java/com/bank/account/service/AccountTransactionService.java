package com.bank.account.service;

import com.bank.account.domain.*;
import com.bank.account.repository.*;
import com.bank.common.event.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service
public class AccountTransactionService {
    private final AccountRepository accountRepo;
    private final ProcessedTransactionRepository processedRepo;
    private final OutboxRepository outboxRepo;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public AccountTransactionService(AccountRepository accountRepo, ProcessedTransactionRepository processedRepo,
                                     OutboxRepository outboxRepo, KafkaTemplate<String, String> kafkaTemplate,
                                     ObjectMapper objectMapper) {
        this.accountRepo = accountRepo;
        this.processedRepo = processedRepo;
        this.outboxRepo = outboxRepo;
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public void handleDebit(DebitAccountCommand cmd) throws Exception {
        if (processedRepo.existsByTransactionIdAndOperation(cmd.transactionId(), "DEBIT")) return;
        Account account = accountRepo.findById(cmd.fromAccountId()).orElseThrow();
        account.debit(cmd.amount());
        accountRepo.save(account);
        processedRepo.save(new ProcessedTransaction(cmd.transactionId(), "DEBIT"));
        String payload = objectMapper.writeValueAsString(new AccountDebitedEvent(cmd.transactionId(), cmd.fromAccountId(), cmd.amount()));
        outboxRepo.save(new OutboxEvent(UUID.randomUUID(), "account.events", cmd.transactionId().toString(), payload, false));
    }

    @Transactional
    public void handleCredit(CreditAccountCommand cmd) throws Exception {
        if (processedRepo.existsByTransactionIdAndOperation(cmd.transactionId(), "CREDIT")) return;
        Account account = accountRepo.findById(cmd.toAccountId()).orElseThrow();
        account.credit(cmd.amount());
        accountRepo.save(account);
        processedRepo.save(new ProcessedTransaction(cmd.transactionId(), "CREDIT"));
        String payload = objectMapper.writeValueAsString(new AccountCreditedEvent(cmd.transactionId(), cmd.toAccountId(), cmd.amount()));
        outboxRepo.save(new OutboxEvent(UUID.randomUUID(), "account.events", cmd.transactionId().toString(), payload, false));
    }

    @Transactional
    public void handleRefund(RefundAccountCommand cmd) throws Exception {
        if (processedRepo.existsByTransactionIdAndOperation(cmd.transactionId(), "REFUND")) return;
        Account account = accountRepo.findById(cmd.accountId()).orElseThrow();
        account.credit(cmd.amount());
        accountRepo.save(account);
        processedRepo.save(new ProcessedTransaction(cmd.transactionId(), "REFUND"));
    }

    @Scheduled(fixedDelay = 1000)
    @Transactional
    public void publishOutbox() {
        for (OutboxEvent event : outboxRepo.findTop50ByPublishedFalseOrderByCreatedAtAsc()) {
            kafkaTemplate.send(event.getTopic(), event.getEventKey(), event.getPayload());
            event.setPublished(true);
            outboxRepo.save(event);
        }
    }
}
