package com.ucm.model;
import jakarta.persistence.*;

@Entity @Table(name = "ledger_blocks")
public class LedgerBlock {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "block_id", unique = true, nullable = false) private String blockId;
    @Column(name = "block_number") private Integer blockNumber;
    @Column(name = "prev_hash", nullable = false) private String prevHash;
    @Column(name = "merkle_root", nullable = false) private String merkleRoot;
    @Column(nullable = false) private String hash;
    @Column(name = "entry_count") private Integer entryCount = 0;
    private Integer nonce = 0;
    @Column(name = "created_by") private String createdBy;
    @Column(name = "created_at") private String createdAt;

    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getBlockId() { return blockId; } public void setBlockId(String v) { this.blockId = v; }
    public Integer getBlockNumber() { return blockNumber; } public void setBlockNumber(Integer v) { this.blockNumber = v; }
    public String getPrevHash() { return prevHash; } public void setPrevHash(String v) { this.prevHash = v; }
    public String getMerkleRoot() { return merkleRoot; } public void setMerkleRoot(String v) { this.merkleRoot = v; }
    public String getHash() { return hash; } public void setHash(String v) { this.hash = v; }
    public Integer getEntryCount() { return entryCount; } public void setEntryCount(Integer v) { this.entryCount = v; }
    public Integer getNonce() { return nonce; } public void setNonce(Integer v) { this.nonce = v; }
    public String getCreatedBy() { return createdBy; } public void setCreatedBy(String v) { this.createdBy = v; }
    public String getCreatedAt() { return createdAt; } public void setCreatedAt(String v) { this.createdAt = v; }
}
