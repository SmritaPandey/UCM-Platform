package com.ucm.model;

import jakarta.persistence.*;

@Entity
@Table(name = "breach_incidents")
public class BreachIncident {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "incident_id", nullable = false, unique = true)
    private String incidentId;

    @Column(name = "fiduciary_id", nullable = false)
    private Long fiduciaryId;

    @Column(name = "sector_id", nullable = false)
    private Long sectorId;

    @Column(nullable = false)
    private String severity;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "data_categories", columnDefinition = "TEXT")
    private String dataCategories;

    @Column(name = "affected_count")
    private Integer affectedCount;

    @Column(name = "detected_at", nullable = false)
    private String detectedAt;

    @Column(name = "reported_at")
    private String reportedAt;

    @Column(name = "resolved_at")
    private String resolvedAt;

    private String status = "DETECTED";

    @Column(name = "notification_sent")
    private Integer notificationSent = 0;

    @Column(name = "notification_lang")
    private String notificationLang;

    @Column(name = "notification_mode")
    private String notificationMode;

    @Column(name = "created_at")
    private String createdAt;

    @Column(name = "updated_at")
    private String updatedAt;

    public BreachIncident() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getIncidentId() { return incidentId; }
    public void setIncidentId(String i) { this.incidentId = i; }
    public Long getFiduciaryId() { return fiduciaryId; }
    public void setFiduciaryId(Long f) { this.fiduciaryId = f; }
    public Long getSectorId() { return sectorId; }
    public void setSectorId(Long s) { this.sectorId = s; }
    public String getSeverity() { return severity; }
    public void setSeverity(String s) { this.severity = s; }
    public String getDescription() { return description; }
    public void setDescription(String d) { this.description = d; }
    public String getDataCategories() { return dataCategories; }
    public void setDataCategories(String d) { this.dataCategories = d; }
    public Integer getAffectedCount() { return affectedCount; }
    public void setAffectedCount(Integer a) { this.affectedCount = a; }
    public String getDetectedAt() { return detectedAt; }
    public void setDetectedAt(String d) { this.detectedAt = d; }
    public String getReportedAt() { return reportedAt; }
    public void setReportedAt(String r) { this.reportedAt = r; }
    public String getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(String r) { this.resolvedAt = r; }
    public String getStatus() { return status; }
    public void setStatus(String s) { this.status = s; }
    public Integer getNotificationSent() { return notificationSent; }
    public void setNotificationSent(Integer n) { this.notificationSent = n; }
    public String getNotificationLang() { return notificationLang; }
    public void setNotificationLang(String n) { this.notificationLang = n; }
    public String getNotificationMode() { return notificationMode; }
    public void setNotificationMode(String n) { this.notificationMode = n; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String c) { this.createdAt = c; }
    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String u) { this.updatedAt = u; }
}
