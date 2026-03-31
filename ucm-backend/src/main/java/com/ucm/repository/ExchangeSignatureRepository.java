package com.ucm.repository;
import com.ucm.model.ExchangeSignature;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ExchangeSignatureRepository extends JpaRepository<ExchangeSignature, Long> {
    List<ExchangeSignature> findByTransactionId(String transactionId);
}
