package com.ucm.model;

import jakarta.persistence.*;

@Entity
@Table(name = "evidence_records")
public class EvidenceRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "evidence_id", nullable = false, unique = true)
    private String evidenceId;

    @Column(name = "entity_type", nullable = false)
    private String entityType;

    @Column(name = "entity_id", nullable = false)
    private String entityId;

    @Column(name = "evidence_type", nullable = false)
    private String evidenceType;

    @Column(name = "file_path")
    private String filePath;

    @Column(name = "content_hash", nullable = false)
    private String contentHash;

    @Column(name = "metadata")
    private String metadata;

    @Column(name = "chain_hash")
    private String chainHash;

    @Column(name = "previous_chain_hash")
    private String previousChainHash;

    @Column(name = "legal_admissible")
    private Integer legalAdmissible = 1;

    @Column(name = "retention_until")
    private String retentionUntil;

    @Column(name = "created_at")
    private String createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getEvidenceId() { return evidenceId; }
    public void setEvidenceId(String evidenceId) { this.evidenceId = evidenceId; }
    public String getEntityType() { return entityType; }
    public void setEntityType(String entityType) { this.entityType = entityType; }
    public String getEntityId() { return entityId; }
    public void setEntityId(String entityId) { this.entityId = entityId; }
    public String getEvidenceType() { return evidenceType; }
    public void setEvidenceType(String evidenceType) { this.evidenceType = evidenceType; }
    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
    public String getContentHash() { return contentHash; }
    public void setContentHash(String contentHash) { this.contentHash = contentHash; }
    public String getMetadata() { return metadata; }
    public void setMetadata(String metadata) { this.metadata = metadata; }
    public String getChainHash() { return chainHash; }
    public void setChainHash(String chainHash) { this.chainHash = chainHash; }
    public String getPreviousChainHash() { return previousChainHash; }
    public void setPreviousChainHash(String previousChainHash) { this.previousChainHash = previousChainHash; }
    public Integer getLegalAdmissible() { return legalAdmissible; }
    public void setLegalAdmissible(Integer legalAdmissible) { this.legalAdmissible = legalAdmissible; }
    public String getRetentionUntil() { return retentionUntil; }
    public void setRetentionUntil(String retentionUntil) { this.retentionUntil = retentionUntil; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
