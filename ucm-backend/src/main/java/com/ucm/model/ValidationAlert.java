package com.ucm.model;

import jakarta.persistence.*;

/**
 * Validation Alert — Phase 4
 * Tracks consent validation results (VALID/MISUSE/OVERUSE)
 */
@Entity
@Table(name = "validation_alerts")
public class ValidationAlert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "alert_id", nullable = false, unique = true)
    private String alertId;

    @Column(name = "consent_id")
    private String consentId;

    @Column(name = "usage_log_id")
    private String usageLogId;

    @Column(nullable = false)
    private String classification; // VALID, MISUSE, OVERUSE, UNAUTHORIZED

    @Column(nullable = false)
    private String severity = "MEDIUM"; // LOW, MEDIUM, HIGH, CRITICAL

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "purpose_consented")
    private String purposeConsented;

    @Column(name = "purpose_used")
    private String purposeUsed;

    @Column(name = "data_category")
    private String dataCategory;

    @Column(nullable = false)
    private String status = "OPEN"; // OPEN, INVESTIGATING, RESOLVED, FALSE_POSITIVE

    @Column(name = "resolved_at")
    private String resolvedAt;

    @Column(name = "resolved_by")
    private String resolvedBy;

    @Column(name = "created_at")
    private String createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getAlertId() { return alertId; }
    public void setAlertId(String alertId) { this.alertId = alertId; }
    public String getConsentId() { return consentId; }
    public void setConsentId(String consentId) { this.consentId = consentId; }
    public String getUsageLogId() { return usageLogId; }
    public void setUsageLogId(String usageLogId) { this.usageLogId = usageLogId; }
    public String getClassification() { return classification; }
    public void setClassification(String classification) { this.classification = classification; }
    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getPurposeConsented() { return purposeConsented; }
    public void setPurposeConsented(String purposeConsented) { this.purposeConsented = purposeConsented; }
    public String getPurposeUsed() { return purposeUsed; }
    public void setPurposeUsed(String purposeUsed) { this.purposeUsed = purposeUsed; }
    public String getDataCategory() { return dataCategory; }
    public void setDataCategory(String dataCategory) { this.dataCategory = dataCategory; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(String resolvedAt) { this.resolvedAt = resolvedAt; }
    public String getResolvedBy() { return resolvedBy; }
    public void setResolvedBy(String resolvedBy) { this.resolvedBy = resolvedBy; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
