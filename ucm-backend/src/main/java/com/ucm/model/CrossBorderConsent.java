package com.ucm.model;
import jakarta.persistence.*;
@Entity @Table(name = "cross_border_consents")
public class CrossBorderConsent {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "transfer_id", unique = true) private String transferId;
    @Column(name = "consent_id") private String consentId;
    @Column(name = "source_jurisdiction") private String sourceJurisdiction;
    @Column(name = "target_jurisdiction") private String targetJurisdiction;
    @Column(name = "legal_basis") private String legalBasis;
    @Column(name = "risk_assessment", columnDefinition = "TEXT") private String riskAssessment;
    @Column(name = "standard_artifact", columnDefinition = "TEXT") private String standardArtifact;
    private String status = "PENDING";
    @Column(name = "approved_by") private String approvedBy;
    @Column(name = "created_at") private String createdAt;
    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getTransferId() { return transferId; } public void setTransferId(String v) { this.transferId = v; }
    public String getConsentId() { return consentId; } public void setConsentId(String v) { this.consentId = v; }
    public String getSourceJurisdiction() { return sourceJurisdiction; } public void setSourceJurisdiction(String v) { this.sourceJurisdiction = v; }
    public String getTargetJurisdiction() { return targetJurisdiction; } public void setTargetJurisdiction(String v) { this.targetJurisdiction = v; }
    public String getLegalBasis() { return legalBasis; } public void setLegalBasis(String v) { this.legalBasis = v; }
    public String getRiskAssessment() { return riskAssessment; } public void setRiskAssessment(String v) { this.riskAssessment = v; }
    public String getStandardArtifact() { return standardArtifact; } public void setStandardArtifact(String v) { this.standardArtifact = v; }
    public String getStatus() { return status; } public void setStatus(String v) { this.status = v; }
    public String getApprovedBy() { return approvedBy; } public void setApprovedBy(String v) { this.approvedBy = v; }
    public String getCreatedAt() { return createdAt; } public void setCreatedAt(String v) { this.createdAt = v; }
}
