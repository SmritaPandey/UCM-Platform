package com.ucm.model;

import jakarta.persistence.*;

@Entity
@Table(name = "data_usage_logs")
public class DataUsageLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "log_id", nullable = false, unique = true)
    private String logId;

    @Column(name = "consent_id")
    private String consentId;

    @Column(name = "principal_id")
    private Long principalId;

    @Column(name = "fiduciary_id")
    private Long fiduciaryId;

    @Column(name = "processor_id")
    private String processorId;

    @Column(name = "data_category", nullable = false)
    private String dataCategory;

    @Column(name = "purpose_code", nullable = false)
    private String purposeCode;

    @Column(name = "action_type", nullable = false)
    private String actionType; // COLLECTION, STORAGE, PROCESSING, SHARING, TRANSFER, DELETION, ANONYMIZATION

    @Column(name = "classification")
    private String classification = "VALID"; // VALID, OVERUSE, MISUSE, UNAUTHORIZED

    @Column(name = "destination")
    private String destination;

    @Column(name = "justification")
    private String justification;

    @Column(name = "flagged")
    private Integer flagged = 0;

    @Column(name = "created_at")
    private String createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getLogId() { return logId; }
    public void setLogId(String logId) { this.logId = logId; }
    public String getConsentId() { return consentId; }
    public void setConsentId(String consentId) { this.consentId = consentId; }
    public Long getPrincipalId() { return principalId; }
    public void setPrincipalId(Long principalId) { this.principalId = principalId; }
    public Long getFiduciaryId() { return fiduciaryId; }
    public void setFiduciaryId(Long fiduciaryId) { this.fiduciaryId = fiduciaryId; }
    public String getProcessorId() { return processorId; }
    public void setProcessorId(String processorId) { this.processorId = processorId; }
    public String getDataCategory() { return dataCategory; }
    public void setDataCategory(String dataCategory) { this.dataCategory = dataCategory; }
    public String getPurposeCode() { return purposeCode; }
    public void setPurposeCode(String purposeCode) { this.purposeCode = purposeCode; }
    public String getActionType() { return actionType; }
    public void setActionType(String actionType) { this.actionType = actionType; }
    public String getClassification() { return classification; }
    public void setClassification(String classification) { this.classification = classification; }
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    public String getJustification() { return justification; }
    public void setJustification(String justification) { this.justification = justification; }
    public Integer getFlagged() { return flagged; }
    public void setFlagged(Integer flagged) { this.flagged = flagged; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
