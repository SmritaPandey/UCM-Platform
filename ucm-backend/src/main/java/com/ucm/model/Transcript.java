package com.ucm.model;

import com.ucm.model.enums.VoiceIntent;
import jakarta.persistence.*;

@Entity
@Table(name = "transcripts")
public class Transcript {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "transcript_id", nullable = false, unique = true)
    private String transcriptId;

    @Column(name = "voice_record_id", nullable = false)
    private Long voiceRecordId;

    @Column(name = "raw_text", nullable = false, columnDefinition = "TEXT")
    private String rawText;

    @Column(name = "normalized_text", columnDefinition = "TEXT")
    private String normalizedText;

    @Column(nullable = false)
    private String language;

    private Double confidence;

    @Enumerated(EnumType.STRING)
    private VoiceIntent intent;

    @Column(name = "intent_confidence")
    private Double intentConfidence;

    @Column(name = "processing_engine")
    private String processingEngine = "VOSK";

    @Column(name = "processing_time_ms")
    private Integer processingTimeMs;

    @Column(name = "created_at")
    private String createdAt;

    public Transcript() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTranscriptId() { return transcriptId; }
    public void setTranscriptId(String transcriptId) { this.transcriptId = transcriptId; }

    public Long getVoiceRecordId() { return voiceRecordId; }
    public void setVoiceRecordId(Long voiceRecordId) { this.voiceRecordId = voiceRecordId; }

    public String getRawText() { return rawText; }
    public void setRawText(String rawText) { this.rawText = rawText; }

    public String getNormalizedText() { return normalizedText; }
    public void setNormalizedText(String normalizedText) { this.normalizedText = normalizedText; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }

    public Double getConfidence() { return confidence; }
    public void setConfidence(Double confidence) { this.confidence = confidence; }

    public VoiceIntent getIntent() { return intent; }
    public void setIntent(VoiceIntent intent) { this.intent = intent; }

    public Double getIntentConfidence() { return intentConfidence; }
    public void setIntentConfidence(Double intentConfidence) { this.intentConfidence = intentConfidence; }

    public String getProcessingEngine() { return processingEngine; }
    public void setProcessingEngine(String processingEngine) { this.processingEngine = processingEngine; }

    public Integer getProcessingTimeMs() { return processingTimeMs; }
    public void setProcessingTimeMs(Integer processingTimeMs) { this.processingTimeMs = processingTimeMs; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
