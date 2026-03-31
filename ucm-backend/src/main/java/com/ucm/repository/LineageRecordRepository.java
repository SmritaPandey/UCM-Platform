package com.ucm.repository;

import com.ucm.model.LineageRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface LineageRecordRepository extends JpaRepository<LineageRecord, Long> {
    List<LineageRecord> findByPrincipalIdOrderBySequenceNumber(Long principalId);
    List<LineageRecord> findByConsentId(String consentId);
    List<LineageRecord> findByDataCategory(String dataCategory);
    List<LineageRecord> findBySourceSystem(String sourceSystem);
}
