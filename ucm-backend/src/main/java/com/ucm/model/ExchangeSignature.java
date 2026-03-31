package com.ucm.model;
import jakarta.persistence.*;
@Entity @Table(name = "exchange_signatures")
public class ExchangeSignature {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "signature_id", unique = true) private String signatureId;
    @Column(name = "transaction_id") private String transactionId;
    @Column(name = "signer_org_id") private String signerOrgId;
    @Column(name = "signature_data", columnDefinition = "TEXT") private String signatureData;
    private String algorithm = "SHA256-HYBRID-PQC";
    private Integer verified = 0;
    @Column(name = "created_at") private String createdAt;
    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getSignatureId() { return signatureId; } public void setSignatureId(String v) { this.signatureId = v; }
    public String getTransactionId() { return transactionId; } public void setTransactionId(String v) { this.transactionId = v; }
    public String getSignerOrgId() { return signerOrgId; } public void setSignerOrgId(String v) { this.signerOrgId = v; }
    public String getSignatureData() { return signatureData; } public void setSignatureData(String v) { this.signatureData = v; }
    public String getAlgorithm() { return algorithm; } public void setAlgorithm(String v) { this.algorithm = v; }
    public Integer getVerified() { return verified; } public void setVerified(Integer v) { this.verified = v; }
    public String getCreatedAt() { return createdAt; } public void setCreatedAt(String v) { this.createdAt = v; }
}
