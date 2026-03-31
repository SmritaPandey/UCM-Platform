package com.ucm.model;

import jakarta.persistence.*;

@Entity
@Table(name = "obligation_tracker")
public class ObligationTracker {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tracker_id", nullable = false, unique = true)
    private String trackerId;

    @Column(name = "fiduciary_id", nullable = false)
    private Long fiduciaryId;

    @Column(name = "obligation_type", nullable = false)
    private String obligationType;

    @Column(name = "compliance_score")
    private Integer complianceScore;

    @Column(name = "status")
    private String status = "COMPLIANT";

    @Column(name = "last_assessed")
    private String lastAssessed;

    @Column(name = "violations_count")
    private Integer violationsCount = 0;

    @Column(name = "details")
    private String details;

    @Column(name = "created_at")
    private String createdAt;

    @Column(name = "updated_at")
    private String updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTrackerId() { return trackerId; }
    public void setTrackerId(String trackerId) { this.trackerId = trackerId; }
    public Long getFiduciaryId() { return fiduciaryId; }
    public void setFiduciaryId(Long fiduciaryId) { this.fiduciaryId = fiduciaryId; }
    public String getObligationType() { return obligationType; }
    public void setObligationType(String obligationType) { this.obligationType = obligationType; }
    public Integer getComplianceScore() { return complianceScore; }
    public void setComplianceScore(Integer complianceScore) { this.complianceScore = complianceScore; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getLastAssessed() { return lastAssessed; }
    public void setLastAssessed(String lastAssessed) { this.lastAssessed = lastAssessed; }
    public Integer getViolationsCount() { return violationsCount; }
    public void setViolationsCount(Integer violationsCount) { this.violationsCount = violationsCount; }
    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
}
