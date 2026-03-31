package com.ucm.repository;

import com.ucm.model.ConsentRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ConsentRecordRepository extends JpaRepository<ConsentRecord, Long> {
    Optional<ConsentRecord> findByConsentId(String consentId);
    List<ConsentRecord> findByPrincipalId(Long principalId);
    List<ConsentRecord> findBySectorId(Long sectorId);
    List<ConsentRecord> findByStatus(String status);
    List<ConsentRecord> findByPrincipalIdAndSectorId(Long principalId, Long sectorId);

    @Query("SELECT COUNT(c) FROM ConsentRecord c WHERE c.status = ?1")
    long countByStatus(String status);

    @Query("SELECT COUNT(c) FROM ConsentRecord c WHERE c.sectorId = ?1")
    long countBySectorId(Long sectorId);

    @Query("SELECT c.status, COUNT(c) FROM ConsentRecord c GROUP BY c.status")
    List<Object[]> countGroupByStatus();

    @Query("SELECT c.sectorId, COUNT(c) FROM ConsentRecord c GROUP BY c.sectorId")
    List<Object[]> countGroupBySector();
}
