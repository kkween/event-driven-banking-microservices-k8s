package com.bank.transfer.service;

import com.bank.transfer.client.AccountValidationClient;
import com.bank.transfer.domain.*;
import com.bank.transfer.repository.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaOperations;
import java.math.BigDecimal;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferSagaOrchestratorTest {
    @Mock TransferRepository transferRepo;
    @Mock OutboxRepository outboxRepo;
    @Mock AccountValidationClient validationClient;
    @Mock KafkaOperations<String, String> kafkaOperations;

    TransferSagaOrchestrator orchestrator;

    @BeforeEach
    void setUp() {
        orchestrator = new TransferSagaOrchestrator(transferRepo, outboxRepo, validationClient, kafkaOperations, new ObjectMapper());
    }

    @Test
    void shouldCreatePendingTransferAndOutboxEvent() {
        UUID from = UUID.randomUUID(), to = UUID.randomUUID();
        when(transferRepo.findByIdempotencyKey("key-1")).thenReturn(Optional.empty());
        when(validationClient.isAccountActive(from)).thenReturn(true);
        when(transferRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Transfer result = orchestrator.initiateTransfer("key-1", from, to, new BigDecimal("100.00"));

        assertEquals(TransferStatus.PENDING, result.getStatus());
        verify(outboxRepo, times(1)).save(any(OutboxEvent.class));
    }
}
