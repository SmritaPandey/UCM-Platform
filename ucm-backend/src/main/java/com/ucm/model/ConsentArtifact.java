package com.ucm.model;

import jakarta.persistence.*;

@Entity
@Table(name = "consent_artifacts")
public class ConsentArtifact {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "artifact_id", nullable = false, unique = true)
    private String artifactId;

    @Column(name = "consent_id", nullable = false)
    private String consentId;

    @Column(name = "sector_code", nullable = false)
    private String sectorCode;

    @Column(name = "purpose_code")
    private String purposeCode;

    @Column(name = "data_categories", columnDefinition = "TEXT")
    private String dataCategories;

    @Column(name = "consent_text", nullable = false, columnDefinition = "TEXT")
    private String consentText;

    @Column(nullable = false)
    private String language;

    @Column(name = "capture_mode", nullable = false)
    private String captureMode;

    @Column(name = "voice_record_id")
    private Long voiceRecordId;

    @Column(name = "transcript_id")
    private Long transcriptId;

    @Column(nullable = false)
    private String timestamp;

    @Column(nullable = false)
    private String hash;

    @Column(name = "previous_hash")
    private String previousHash;

    private Integer version = 1;

    @Column(name = "device_info")
    private String deviceInfo;

    private String channel;

    private String signature;

    @Column(name = "created_at")
    private String createdAt;

    public ConsentArtifact() {}

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getArtifactId() { return artifactId; }
    public void setArtifactId(String artifactId) { this.artifactId = artifactId; }

    public String getConsentId() { return consentId; }
    public void setConsentId(String consentId) { this.consentId = consentId; }

    public String getSectorCode() { return sectorCode; }
    public void setSectorCode(String sectorCode) { this.sectorCode = sectorCode; }

    public String getPurposeCode() { return purposeCode; }
    public void setPurposeCode(String purposeCode) { this.purposeCode = purposeCode; }

    public String getDataCategories() { return dataCategories; }
    public void setDataCategories(String dataCategories) { this.dataCategories = dataCategories; }

    public String getConsentText() { return consentText; }
    public void setConsentText(String consentText) { this.consentText = consentText; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }

    public String getCaptureMode() { return captureMode; }
    public void setCaptureMode(String captureMode) { this.captureMode = captureMode; }

    public Long getVoiceRecordId() { return voiceRecordId; }
    public void setVoiceRecordId(Long voiceRecordId) { this.voiceRecordId = voiceRecordId; }

    public Long getTranscriptId() { return transcriptId; }
    public void setTranscriptId(Long transcriptId) { this.transcriptId = transcriptId; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    public String getHash() { return hash; }
    public void setHash(String hash) { this.hash = hash; }

    public String getPreviousHash() { return previousHash; }
    public void setPreviousHash(String previousHash) { this.previousHash = previousHash; }

    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }

    public String getDeviceInfo() { return deviceInfo; }
    public void setDeviceInfo(String deviceInfo) { this.deviceInfo = deviceInfo; }

    public String getChannel() { return channel; }
    public void setChannel(String channel) { this.channel = channel; }

    public String getSignature() { return signature; }
    public void setSignature(String signature) { this.signature = signature; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
