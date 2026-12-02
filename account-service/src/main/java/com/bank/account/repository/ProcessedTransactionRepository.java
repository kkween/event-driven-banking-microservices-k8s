package com.bank.account.repository;

import com.bank.account.domain.ProcessedTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface ProcessedTransactionRepository extends JpaRepository<ProcessedTransaction, UUID> {
    boolean existsByTransactionIdAndOperation(UUID transactionId, String operation);
}
