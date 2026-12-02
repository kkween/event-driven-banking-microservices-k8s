package com.bank.ledger.repository;
import com.bank.ledger.domain.LedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;
public interface LedgerRepository extends JpaRepository<LedgerEntry, UUID> {
boolean existsByTransactionId(UUID transactionId);
List findByTransactionId(UUID transactionId);
}
