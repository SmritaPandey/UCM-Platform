package com.ucm.model;
import jakarta.persistence.*;
@Entity @Table(name = "exchange_transactions")
public class ExchangeTransaction {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "transaction_id", unique = true) private String transactionId;
    @Column(name = "source_org_id") private String sourceOrgId;
    @Column(name = "target_org_id") private String targetOrgId;
    @Column(name = "consent_id") private String consentId;
    @Column(name = "transaction_type") private String transactionType;
    private String status = "PENDING";
    @Column(name = "request_payload", columnDefinition = "TEXT") private String requestPayload;
    @Column(name = "response_payload", columnDefinition = "TEXT") private String responsePayload;
    @Column(name = "digital_signature") private String digitalSignature;
    @Column(name = "latency_ms") private Integer latencyMs;
    @Column(name = "created_at") private String createdAt;
    @Column(name = "completed_at") private String completedAt;
    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getTransactionId() { return transactionId; } public void setTransactionId(String v) { this.transactionId = v; }
    public String getSourceOrgId() { return sourceOrgId; } public void setSourceOrgId(String v) { this.sourceOrgId = v; }
    public String getTargetOrgId() { return targetOrgId; } public void setTargetOrgId(String v) { this.targetOrgId = v; }
    public String getConsentId() { return consentId; } public void setConsentId(String v) { this.consentId = v; }
    public String getTransactionType() { return transactionType; } public void setTransactionType(String v) { this.transactionType = v; }
    public String getStatus() { return status; } public void setStatus(String v) { this.status = v; }
    public String getRequestPayload() { return requestPayload; } public void setRequestPayload(String v) { this.requestPayload = v; }
    public String getResponsePayload() { return responsePayload; } public void setResponsePayload(String v) { this.responsePayload = v; }
    public String getDigitalSignature() { return digitalSignature; } public void setDigitalSignature(String v) { this.digitalSignature = v; }
    public Integer getLatencyMs() { return latencyMs; } public void setLatencyMs(Integer v) { this.latencyMs = v; }
    public String getCreatedAt() { return createdAt; } public void setCreatedAt(String v) { this.createdAt = v; }
    public String getCompletedAt() { return completedAt; } public void setCompletedAt(String v) { this.completedAt = v; }
}
