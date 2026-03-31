package com.ucm.repository;

import com.ucm.model.Transcript;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface TranscriptRepository extends JpaRepository<Transcript, Long> {
    Optional<Transcript> findByTranscriptId(String transcriptId);
    List<Transcript> findByVoiceRecordId(Long voiceRecordId);
}
