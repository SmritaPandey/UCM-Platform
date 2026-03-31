package com.ucm.repository;

import com.ucm.model.DataUsageLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface DataUsageLogRepository extends JpaRepository<DataUsageLog, Long> {
    List<DataUsageLog> findByConsentId(String consentId);
    List<DataUsageLog> findByPrincipalId(Long principalId);
    List<DataUsageLog> findByFiduciaryId(Long fiduciaryId);
    List<DataUsageLog> findByClassification(String classification);
    List<DataUsageLog> findByFlagged(Integer flagged);
    List<DataUsageLog> findByActionType(String actionType);
}
