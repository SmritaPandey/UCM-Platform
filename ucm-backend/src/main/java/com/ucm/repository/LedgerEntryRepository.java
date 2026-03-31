package com.ucm.repository;
import com.ucm.model.LedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, Long> {
    List<LedgerEntry> findByBlockId(String blockId);
    List<LedgerEntry> findByConsentId(String consentId);
}
