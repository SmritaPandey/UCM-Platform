package com.ucm.model;
import jakarta.persistence.*;

@Entity @Table(name = "merkle_proofs")
public class MerkleProof {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "proof_id", unique = true) private String proofId;
    @Column(name = "consent_id") private String consentId;
    @Column(name = "block_id") private String blockId;
    @Column(name = "leaf_hash") private String leafHash;
    @Column(name = "merkle_root") private String merkleRoot;
    @Column(name = "proof_path") private String proofPath;
    @Column(name = "proof_dirs") private String proofDirs;
    @Column(name = "proof_length") private Integer proofLength;
    private Integer verified = 0;
    @Column(name = "created_at") private String createdAt;

    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getProofId() { return proofId; } public void setProofId(String v) { this.proofId = v; }
    public String getConsentId() { return consentId; } public void setConsentId(String v) { this.consentId = v; }
    public String getBlockId() { return blockId; } public void setBlockId(String v) { this.blockId = v; }
    public String getLeafHash() { return leafHash; } public void setLeafHash(String v) { this.leafHash = v; }
    public String getMerkleRoot() { return merkleRoot; } public void setMerkleRoot(String v) { this.merkleRoot = v; }
    public String getProofPath() { return proofPath; } public void setProofPath(String v) { this.proofPath = v; }
    public String getProofDirs() { return proofDirs; } public void setProofDirs(String v) { this.proofDirs = v; }
    public Integer getProofLength() { return proofLength; } public void setProofLength(Integer v) { this.proofLength = v; }
    public Integer getVerified() { return verified; } public void setVerified(Integer v) { this.verified = v; }
    public String getCreatedAt() { return createdAt; } public void setCreatedAt(String v) { this.createdAt = v; }
}
