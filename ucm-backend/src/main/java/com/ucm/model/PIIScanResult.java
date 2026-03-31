package com.ucm.model;

import jakarta.persistence.*;

/**
 * PII Scan Result — Phase 3
 * Stores results from PII discovery scans
 */
@Entity
@Table(name = "pii_scan_results")
public class PIIScanResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "scan_id", nullable = false)
    private String scanId;

    @Column(name = "source_type", nullable = false)
    private String sourceType; // DATABASE, API, FILE, LOG

    @Column(name = "source_name", nullable = false)
    private String sourceName; // Table name, API endpoint, file path

    @Column(name = "field_name")
    private String fieldName;

    @Column(name = "pii_type", nullable = false)
    private String piiType; // AADHAAR, PAN, IFSC, EMAIL, PHONE, HEALTH_ID, FINANCIAL, NAME, ADDRESS

    @Column(name = "pattern_matched")
    private String patternMatched;

    @Column(name = "sample_masked")
    private String sampleMasked; // Masked sample: XXXX-XXXX-1234

    @Column(nullable = false)
    private String classification = "NORMAL"; // NORMAL, SENSITIVE, CRITICAL

    @Column(name = "record_count")
    private Integer recordCount = 0;

    @Column(nullable = false)
    private String status = "ACTIVE"; // ACTIVE, ACKNOWLEDGED, RESOLVED

    @Column(name = "created_at")
    private String createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getScanId() { return scanId; }
    public void setScanId(String scanId) { this.scanId = scanId; }
    public String getSourceType() { return sourceType; }
    public void setSourceType(String sourceType) { this.sourceType = sourceType; }
    public String getSourceName() { return sourceName; }
    public void setSourceName(String sourceName) { this.sourceName = sourceName; }
    public String getFieldName() { return fieldName; }
    public void setFieldName(String fieldName) { this.fieldName = fieldName; }
    public String getPiiType() { return piiType; }
    public void setPiiType(String piiType) { this.piiType = piiType; }
    public String getPatternMatched() { return patternMatched; }
    public void setPatternMatched(String patternMatched) { this.patternMatched = patternMatched; }
    public String getSampleMasked() { return sampleMasked; }
    public void setSampleMasked(String sampleMasked) { this.sampleMasked = sampleMasked; }
    public String getClassification() { return classification; }
    public void setClassification(String classification) { this.classification = classification; }
    public Integer getRecordCount() { return recordCount; }
    public void setRecordCount(Integer recordCount) { this.recordCount = recordCount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
