package com.bank.account.kafka;

import com.bank.account.service.AccountTransactionService;
import com.bank.common.event.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class TransferCommandConsumer {
    private final AccountTransactionService transactionService;
    private final ObjectMapper objectMapper;

    public TransferCommandConsumer(AccountTransactionService transactionService, ObjectMapper objectMapper) {
        this.transactionService = transactionService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "transfer.commands", groupId = "account-service-group")
    public void consume(String message) throws Exception {
        JsonNode node = objectMapper.readTree(message);
        if (node.has("fromAccountId") && node.has("toAccountId")) {
            transactionService.handleDebit(objectMapper.treeToValue(node, DebitAccountCommand.class));
        } else if (node.has("toAccountId")) {
            transactionService.handleCredit(objectMapper.treeToValue(node, CreditAccountCommand.class));
        } else if (node.has("accountId")) {
            transactionService.handleRefund(objectMapper.treeToValue(node, RefundAccountCommand.class));
        }
    }
}
