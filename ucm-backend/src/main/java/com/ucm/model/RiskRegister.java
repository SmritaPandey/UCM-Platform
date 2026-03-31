package com.ucm.model;

import jakarta.persistence.*;

@Entity
@Table(name = "risk_register")
public class RiskRegister {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "risk_id", unique = true, nullable = false)
    private String riskId;

    @Column(name = "sector_code")
    private String sectorCode;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "risk_source")
    private String riskSource;

    private Integer likelihood = 3;
    private Integer impact = 3;

    @Column(name = "risk_score")
    private Double riskScore;

    @Column(name = "risk_level")
    private String riskLevel = "MEDIUM";

    @Column(name = "dpdp_section")
    private String dpdpSection;

    @Column(name = "control_ids")
    private String controlIds;

    private String owner;

    @Column(columnDefinition = "TEXT")
    private String mitigation;

    private String status = "OPEN";

    @Column(name = "residual_score")
    private Double residualScore;

    @Column(name = "review_date")
    private String reviewDate;

    @Column(name = "created_at")
    private String createdAt;

    @Column(name = "updated_at")
    private String updatedAt;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getRiskId() { return riskId; }
    public void setRiskId(String riskId) { this.riskId = riskId; }
    public String getSectorCode() { return sectorCode; }
    public void setSectorCode(String sectorCode) { this.sectorCode = sectorCode; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getRiskSource() { return riskSource; }
    public void setRiskSource(String riskSource) { this.riskSource = riskSource; }
    public Integer getLikelihood() { return likelihood; }
    public void setLikelihood(Integer likelihood) { this.likelihood = likelihood; }
    public Integer getImpact() { return impact; }
    public void setImpact(Integer impact) { this.impact = impact; }
    public Double getRiskScore() { return riskScore; }
    public void setRiskScore(Double riskScore) { this.riskScore = riskScore; }
    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }
    public String getDpdpSection() { return dpdpSection; }
    public void setDpdpSection(String dpdpSection) { this.dpdpSection = dpdpSection; }
    public String getControlIds() { return controlIds; }
    public void setControlIds(String controlIds) { this.controlIds = controlIds; }
    public String getOwner() { return owner; }
    public void setOwner(String owner) { this.owner = owner; }
    public String getMitigation() { return mitigation; }
    public void setMitigation(String mitigation) { this.mitigation = mitigation; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Double getResidualScore() { return residualScore; }
    public void setResidualScore(Double residualScore) { this.residualScore = residualScore; }
    public String getReviewDate() { return reviewDate; }
    public void setReviewDate(String reviewDate) { this.reviewDate = reviewDate; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
}
