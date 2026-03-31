package com.ucm.model;

import jakarta.persistence.*;

@Entity
@Table(name = "cross_border_transfers")
public class CrossBorderTransfer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "transfer_id", nullable = false, unique = true)
    private String transferId;

    @Column(name = "consent_id")
    private String consentId;

    @Column(name = "fiduciary_id", nullable = false)
    private Long fiduciaryId;

    @Column(name = "principal_id", nullable = false)
    private Long principalId;

    @Column(name = "source_country")
    private String sourceCountry = "IN";

    @Column(name = "destination_country", nullable = false)
    private String destinationCountry;

    @Column(name = "data_categories", nullable = false)
    private String dataCategories;

    @Column(name = "legal_basis", nullable = false)
    private String legalBasis;

    @Column(name = "risk_score")
    private Integer riskScore;

    @Column(name = "approved_jurisdiction")
    private Integer approvedJurisdiction = 0;

    @Column(name = "transfer_mechanism")
    private String transferMechanism;

    @Column(name = "status")
    private String status = "PENDING";

    @Column(name = "created_at")
    private String createdAt;

    @Column(name = "updated_at")
    private String updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTransferId() { return transferId; }
    public void setTransferId(String transferId) { this.transferId = transferId; }
    public String getConsentId() { return consentId; }
    public void setConsentId(String consentId) { this.consentId = consentId; }
    public Long getFiduciaryId() { return fiduciaryId; }
    public void setFiduciaryId(Long fiduciaryId) { this.fiduciaryId = fiduciaryId; }
    public Long getPrincipalId() { return principalId; }
    public void setPrincipalId(Long principalId) { this.principalId = principalId; }
    public String getSourceCountry() { return sourceCountry; }
    public void setSourceCountry(String sourceCountry) { this.sourceCountry = sourceCountry; }
    public String getDestinationCountry() { return destinationCountry; }
    public void setDestinationCountry(String destinationCountry) { this.destinationCountry = destinationCountry; }
    public String getDataCategories() { return dataCategories; }
    public void setDataCategories(String dataCategories) { this.dataCategories = dataCategories; }
    public String getLegalBasis() { return legalBasis; }
    public void setLegalBasis(String legalBasis) { this.legalBasis = legalBasis; }
    public Integer getRiskScore() { return riskScore; }
    public void setRiskScore(Integer riskScore) { this.riskScore = riskScore; }
    public Integer getApprovedJurisdiction() { return approvedJurisdiction; }
    public void setApprovedJurisdiction(Integer approvedJurisdiction) { this.approvedJurisdiction = approvedJurisdiction; }
    public String getTransferMechanism() { return transferMechanism; }
    public void setTransferMechanism(String transferMechanism) { this.transferMechanism = transferMechanism; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
}
