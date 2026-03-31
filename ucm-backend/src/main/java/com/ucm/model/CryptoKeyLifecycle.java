package com.ucm.model;
import jakarta.persistence.*;
@Entity @Table(name = "crypto_key_lifecycle")
public class CryptoKeyLifecycle {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "key_id", unique = true) private String keyId;
    @Column(name = "key_type") private String keyType;
    private String algorithm;
    @Column(name = "key_size") private Integer keySize;
    private String purpose;
    private String owner;
    private String status = "ACTIVE";
    @Column(name = "public_key_hex", columnDefinition = "TEXT") private String publicKeyHex;
    @Column(name = "created_at") private String createdAt;
    @Column(name = "rotated_at") private String rotatedAt;
    @Column(name = "expires_at") private String expiresAt;
    @Column(name = "revoked_at") private String revokedAt;
    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getKeyId() { return keyId; } public void setKeyId(String v) { this.keyId = v; }
    public String getKeyType() { return keyType; } public void setKeyType(String v) { this.keyType = v; }
    public String getAlgorithm() { return algorithm; } public void setAlgorithm(String v) { this.algorithm = v; }
    public Integer getKeySize() { return keySize; } public void setKeySize(Integer v) { this.keySize = v; }
    public String getPurpose() { return purpose; } public void setPurpose(String v) { this.purpose = v; }
    public String getOwner() { return owner; } public void setOwner(String v) { this.owner = v; }
    public String getStatus() { return status; } public void setStatus(String v) { this.status = v; }
    public String getPublicKeyHex() { return publicKeyHex; } public void setPublicKeyHex(String v) { this.publicKeyHex = v; }
    public String getCreatedAt() { return createdAt; } public void setCreatedAt(String v) { this.createdAt = v; }
    public String getRotatedAt() { return rotatedAt; } public void setRotatedAt(String v) { this.rotatedAt = v; }
    public String getExpiresAt() { return expiresAt; } public void setExpiresAt(String v) { this.expiresAt = v; }
    public String getRevokedAt() { return revokedAt; } public void setRevokedAt(String v) { this.revokedAt = v; }
}
