package com.ucm.model;

import jakarta.persistence.*;

@Entity
@Table(name = "policies")
public class Policy {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "policy_id", unique = true, nullable = false)
    private String policyId;

    @Column(name = "sector_code")
    private String sectorCode;

    @Column(nullable = false)
    private String title;

    private String description;

    @Column(nullable = false)
    private String category;

    @Column(name = "dpdp_section")
    private String dpdpSection;

    @Column(name = "iso_reference")
    private String isoReference;

    @Column(nullable = false)
    private String status = "DRAFT";

    private Integer version = 1;

    @Column(name = "content_parameterized", columnDefinition = "TEXT")
    private String contentParameterized;

    @Column(name = "content_formatted", columnDefinition = "TEXT")
    private String contentFormatted;

    @Column(name = "risk_level")
    private String riskLevel = "MEDIUM";

    private String owner;
    private String reviewer;

    @Column(name = "approved_by")
    private String approvedBy;

    @Column(name = "effective_date")
    private String effectiveDate;

    @Column(name = "review_date")
    private String reviewDate;

    @Column(name = "expiry_date")
    private String expiryDate;

    private String tags;

    @Column(name = "policy_procedures", columnDefinition = "TEXT")
    private String procedures;

    @Column(name = "policy_controls", columnDefinition = "TEXT")
    private String controls;

    @Column(name = "policy_metrics", columnDefinition = "TEXT")
    private String metrics;

    @Column(name = "created_at")
    private String createdAt;

    @Column(name = "updated_at")
    private String updatedAt;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getPolicyId() { return policyId; }
    public void setPolicyId(String policyId) { this.policyId = policyId; }
    public String getSectorCode() { return sectorCode; }
    public void setSectorCode(String sectorCode) { this.sectorCode = sectorCode; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getDpdpSection() { return dpdpSection; }
    public void setDpdpSection(String dpdpSection) { this.dpdpSection = dpdpSection; }
    public String getIsoReference() { return isoReference; }
    public void setIsoReference(String isoReference) { this.isoReference = isoReference; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }
    public String getContentParameterized() { return contentParameterized; }
    public void setContentParameterized(String contentParameterized) { this.contentParameterized = contentParameterized; }
    public String getContentFormatted() { return contentFormatted; }
    public void setContentFormatted(String contentFormatted) { this.contentFormatted = contentFormatted; }
    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }
    public String getOwner() { return owner; }
    public void setOwner(String owner) { this.owner = owner; }
    public String getReviewer() { return reviewer; }
    public void setReviewer(String reviewer) { this.reviewer = reviewer; }
    public String getApprovedBy() { return approvedBy; }
    public void setApprovedBy(String approvedBy) { this.approvedBy = approvedBy; }
    public String getEffectiveDate() { return effectiveDate; }
    public void setEffectiveDate(String effectiveDate) { this.effectiveDate = effectiveDate; }
    public String getReviewDate() { return reviewDate; }
    public void setReviewDate(String reviewDate) { this.reviewDate = reviewDate; }
    public String getExpiryDate() { return expiryDate; }
    public void setExpiryDate(String expiryDate) { this.expiryDate = expiryDate; }
    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }
    public String getProcedures() { return procedures; }
    public void setProcedures(String procedures) { this.procedures = procedures; }
    public String getControls() { return controls; }
    public void setControls(String controls) { this.controls = controls; }
    public String getMetrics() { return metrics; }
    public void setMetrics(String metrics) { this.metrics = metrics; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
}
