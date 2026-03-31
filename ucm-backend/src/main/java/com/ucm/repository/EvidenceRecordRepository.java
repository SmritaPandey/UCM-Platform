package com.ucm.repository;

import com.ucm.model.EvidenceRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface EvidenceRecordRepository extends JpaRepository<EvidenceRecord, Long> {
    Optional<EvidenceRecord> findByEvidenceId(String evidenceId);
    List<EvidenceRecord> findByEntityTypeAndEntityId(String entityType, String entityId);
    List<EvidenceRecord> findByEvidenceType(String evidenceType);
    List<EvidenceRecord> findByLegalAdmissible(Integer admissible);
}
