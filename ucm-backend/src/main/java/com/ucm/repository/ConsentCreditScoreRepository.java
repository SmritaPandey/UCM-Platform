package com.ucm.repository;
import com.ucm.model.ConsentCreditScore;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;
public interface ConsentCreditScoreRepository extends JpaRepository<ConsentCreditScore, Long> {
    Optional<ConsentCreditScore> findByScoreId(String scoreId);
    List<ConsentCreditScore> findByFiduciaryId(Long fiduciaryId);
    List<ConsentCreditScore> findBySectorCode(String sectorCode);
    List<ConsentCreditScore> findByRiskLevel(String riskLevel);
}
