package com.bank.ledger.kafka;
import com.bank.common.event.TransferCompletedEvent;
import com.bank.ledger.domain.LedgerEntry;
import com.bank.ledger.repository.LedgerRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Component
public class TransferCompletedConsumer {
private final LedgerRepository ledgerRepo;
private final ObjectMapper objectMapper;
public TransferCompletedConsumer(LedgerRepository ledgerRepo, ObjectMapper objectMapper) {
this.ledgerRepo = ledgerRepo;
this.objectMapper = objectMapper;
}
@KafkaListener(topics = "transfer.events", groupId = "ledger-service-group")
@Transactional
public void recordDoubleEntry(String message) throws Exception {
TransferCompletedEvent event = objectMapper.readValue(message, TransferCompletedEvent.class);
if (ledgerRepo.existsByTransactionId(event.transactionId())) return;
LedgerEntry debitRow = LedgerEntry.debit(event.transactionId(), event.fromAccountId(), event.amount().negate());
LedgerEntry creditRow = LedgerEntry.credit(event.transactionId(), event.toAccountId(), event.amount());
ledgerRepo.saveAll(List.of(debitRow, creditRow));
}
}
