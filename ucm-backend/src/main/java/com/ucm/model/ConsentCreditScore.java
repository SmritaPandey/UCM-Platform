package com.ucm.model;
import jakarta.persistence.*;

@Entity @Table(name = "consent_credit_scores")
public class ConsentCreditScore {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "score_id", unique = true) private String scoreId;
    @Column(name = "fiduciary_id") private Long fiduciaryId;
    @Column(name = "organization_name") private String organizationName;
    @Column(name = "sector_code") private String sectorCode;
    @Column(name = "overall_score") private Double overallScore = 0.0;
    @Column(name = "consent_coverage") private Double consentCoverage = 0.0;
    @Column(name = "misuse_penalty") private Double misusePenalty = 0.0;
    @Column(name = "breach_penalty") private Double breachPenalty = 0.0;
    @Column(name = "grievance_score") private Double grievanceScore = 0.0;
    @Column(name = "vendor_risk_score") private Double vendorRiskScore = 0.0;
    @Column(name = "retention_score") private Double retentionScore = 0.0;
    @Column(name = "risk_level") private String riskLevel = "MEDIUM";
    @Column(name = "trust_index") private String trustIndex = "STANDARD";
    @Column(name = "certificate_level") private String certificateLevel;
    @Column(name = "valid_from") private String validFrom;
    @Column(name = "valid_until") private String validUntil;
    @Column(name = "calculated_at") private String calculatedAt;

    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getScoreId() { return scoreId; } public void setScoreId(String v) { this.scoreId = v; }
    public Long getFiduciaryId() { return fiduciaryId; } public void setFiduciaryId(Long v) { this.fiduciaryId = v; }
    public String getOrganizationName() { return organizationName; } public void setOrganizationName(String v) { this.organizationName = v; }
    public String getSectorCode() { return sectorCode; } public void setSectorCode(String v) { this.sectorCode = v; }
    public Double getOverallScore() { return overallScore; } public void setOverallScore(Double v) { this.overallScore = v; }
    public Double getConsentCoverage() { return consentCoverage; } public void setConsentCoverage(Double v) { this.consentCoverage = v; }
    public Double getMisusePenalty() { return misusePenalty; } public void setMisusePenalty(Double v) { this.misusePenalty = v; }
    public Double getBreachPenalty() { return breachPenalty; } public void setBreachPenalty(Double v) { this.breachPenalty = v; }
    public Double getGrievanceScore() { return grievanceScore; } public void setGrievanceScore(Double v) { this.grievanceScore = v; }
    public Double getVendorRiskScore() { return vendorRiskScore; } public void setVendorRiskScore(Double v) { this.vendorRiskScore = v; }
    public Double getRetentionScore() { return retentionScore; } public void setRetentionScore(Double v) { this.retentionScore = v; }
    public String getRiskLevel() { return riskLevel; } public void setRiskLevel(String v) { this.riskLevel = v; }
    public String getTrustIndex() { return trustIndex; } public void setTrustIndex(String v) { this.trustIndex = v; }
    public String getCertificateLevel() { return certificateLevel; } public void setCertificateLevel(String v) { this.certificateLevel = v; }
    public String getValidFrom() { return validFrom; } public void setValidFrom(String v) { this.validFrom = v; }
    public String getValidUntil() { return validUntil; } public void setValidUntil(String v) { this.validUntil = v; }
    public String getCalculatedAt() { return calculatedAt; } public void setCalculatedAt(String v) { this.calculatedAt = v; }
}
