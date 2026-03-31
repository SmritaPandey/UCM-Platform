package com.ucm.model;

import jakarta.persistence.*;

@Entity
@Table(name = "voice_records")
public class VoiceRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "record_id", nullable = false, unique = true)
    private String recordId;

    @Column(name = "consent_id")
    private String consentId;

    @Column(name = "file_path", nullable = false)
    private String filePath;

    @Column(name = "file_format", nullable = false)
    private String fileFormat;

    @Column(name = "duration_seconds")
    private Double durationSeconds;

    @Column(name = "file_size_bytes")
    private Long fileSizeBytes;

    @Column(name = "language_detected")
    private String languageDetected;

    @Column(name = "language_confidence")
    private Double languageConfidence;

    @Column(name = "sample_rate")
    private Integer sampleRate;

    @Column(nullable = false)
    private String hash;

    @Column(name = "created_at")
    private String createdAt;

    public VoiceRecord() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getRecordId() { return recordId; }
    public void setRecordId(String recordId) { this.recordId = recordId; }

    public String getConsentId() { return consentId; }
    public void setConsentId(String consentId) { this.consentId = consentId; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public String getFileFormat() { return fileFormat; }
    public void setFileFormat(String fileFormat) { this.fileFormat = fileFormat; }

    public Double getDurationSeconds() { return durationSeconds; }
    public void setDurationSeconds(Double durationSeconds) { this.durationSeconds = durationSeconds; }

    public Long getFileSizeBytes() { return fileSizeBytes; }
    public void setFileSizeBytes(Long fileSizeBytes) { this.fileSizeBytes = fileSizeBytes; }

    public String getLanguageDetected() { return languageDetected; }
    public void setLanguageDetected(String languageDetected) { this.languageDetected = languageDetected; }

    public Double getLanguageConfidence() { return languageConfidence; }
    public void setLanguageConfidence(Double languageConfidence) { this.languageConfidence = languageConfidence; }

    public Integer getSampleRate() { return sampleRate; }
    public void setSampleRate(Integer sampleRate) { this.sampleRate = sampleRate; }

    public String getHash() { return hash; }
    public void setHash(String hash) { this.hash = hash; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
