package com.bank.transfer.controller;

import com.bank.transfer.domain.Transfer;
import com.bank.transfer.repository.TransferRepository;
import com.bank.transfer.service.TransferSagaOrchestrator;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/transfers")
public class TransferController {
    private final TransferSagaOrchestrator orchestrator;
    private final TransferRepository transferRepo;

    public TransferController(TransferSagaOrchestrator orchestrator, TransferRepository transferRepo) {
        this.orchestrator = orchestrator;
        this.transferRepo = transferRepo;
    }

    public record TransferRequest(UUID fromAccountId, UUID toAccountId, BigDecimal amount) {}

    @PostMapping
    public ResponseEntity<Transfer> createTransfer(@RequestHeader("Idempotency-Key") String idempotencyKey,
                                                   @RequestBody TransferRequest req) {
        Transfer transfer = orchestrator.initiateTransfer(idempotencyKey, req.fromAccountId(), req.toAccountId(), req.amount());
        return ResponseEntity.status(202).body(transfer);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Transfer> getTransfer(@PathVariable UUID id) {
        return transferRepo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}
