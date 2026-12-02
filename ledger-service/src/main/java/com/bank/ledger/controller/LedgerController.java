package com.bank.ledger.controller;
import com.bank.ledger.domain.LedgerEntry;
import com.bank.ledger.repository.LedgerRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;
@RestController
@RequestMapping("/api/v1/ledger")
public class LedgerController {
private final LedgerRepository ledgerRepo;
public LedgerController(LedgerRepository ledgerRepo) {
this.ledgerRepo = ledgerRepo;
}
@GetMapping("/{transactionId}")
public List getEntries(@PathVariable UUID transactionId) {
return ledgerRepo.findByTransactionId(transactionId);
}
}
