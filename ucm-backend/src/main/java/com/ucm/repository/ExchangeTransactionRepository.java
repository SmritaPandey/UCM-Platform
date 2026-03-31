package com.ucm.repository;
import com.ucm.model.ExchangeTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;
public interface ExchangeTransactionRepository extends JpaRepository<ExchangeTransaction, Long> {
    Optional<ExchangeTransaction> findByTransactionId(String transactionId);
    List<ExchangeTransaction> findBySourceOrgId(String sourceOrgId);
    List<ExchangeTransaction> findByTargetOrgId(String targetOrgId);
    List<ExchangeTransaction> findByStatus(String status);
}
