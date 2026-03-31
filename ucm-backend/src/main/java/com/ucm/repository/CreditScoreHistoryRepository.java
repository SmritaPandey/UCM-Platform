package com.ucm.repository;
import com.ucm.model.CreditScoreHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface CreditScoreHistoryRepository extends JpaRepository<CreditScoreHistory, Long> {
    List<CreditScoreHistory> findByScoreIdOrderByRecordedAtDesc(String scoreId);
    List<CreditScoreHistory> findByFiduciaryId(Long fiduciaryId);
}
