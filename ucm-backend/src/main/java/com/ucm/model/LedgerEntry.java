package com.ucm.model;
import jakarta.persistence.*;

@Entity @Table(name = "ledger_entries")
public class LedgerEntry {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "entry_id", unique = true, nullable = false) private String entryId;
    @Column(name = "block_id", nullable = false) private String blockId;
    @Column(name = "consent_id", nullable = false) private String consentId;
    @Column(name = "principal_id") private String principalId;
    @Column(name = "fiduciary_id") private String fiduciaryId;
    @Column(nullable = false) private String action;
    @Column(name = "data_hash", nullable = false) private String dataHash;
    @Column(name = "entry_hash", nullable = false) private String entryHash;
    @Column(name = "created_at") private String createdAt;

    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getEntryId() { return entryId; } public void setEntryId(String v) { this.entryId = v; }
    public String getBlockId() { return blockId; } public void setBlockId(String v) { this.blockId = v; }
    public String getConsentId() { return consentId; } public void setConsentId(String v) { this.consentId = v; }
    public String getPrincipalId() { return principalId; } public void setPrincipalId(String v) { this.principalId = v; }
    public String getFiduciaryId() { return fiduciaryId; } public void setFiduciaryId(String v) { this.fiduciaryId = v; }
    public String getAction() { return action; } public void setAction(String v) { this.action = v; }
    public String getDataHash() { return dataHash; } public void setDataHash(String v) { this.dataHash = v; }
    public String getEntryHash() { return entryHash; } public void setEntryHash(String v) { this.entryHash = v; }
    public String getCreatedAt() { return createdAt; } public void setCreatedAt(String v) { this.createdAt = v; }
}
