package com.ucm.repository;

import com.ucm.model.VoiceRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface VoiceRecordRepository extends JpaRepository<VoiceRecord, Long> {
    Optional<VoiceRecord> findByRecordId(String recordId);
    List<VoiceRecord> findByConsentId(String consentId);
}
