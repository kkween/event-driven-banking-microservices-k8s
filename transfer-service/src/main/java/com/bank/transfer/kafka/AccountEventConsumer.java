package com.bank.transfer.kafka;

import com.bank.common.event.*;
import com.bank.transfer.service.TransferSagaOrchestrator;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class AccountEventConsumer {
    private final TransferSagaOrchestrator orchestrator;
    private final ObjectMapper objectMapper;

    public AccountEventConsumer(TransferSagaOrchestrator orchestrator, ObjectMapper objectMapper) {
        this.orchestrator = orchestrator;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "account.events", groupId = "transfer-service-group")
    public void consume(String message) throws Exception {
        JsonNode node = objectMapper.readTree(message);
        if (node.has("fromAccountId")) {
            orchestrator.onAccountDebited(objectMapper.treeToValue(node, AccountDebitedEvent.class));
        } else if (node.has("toAccountId")) {
            orchestrator.onAccountCredited(objectMapper.treeToValue(node, AccountCreditedEvent.class));
        }
    }
}
