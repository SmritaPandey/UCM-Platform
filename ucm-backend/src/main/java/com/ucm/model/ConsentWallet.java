package com.ucm.model;
import jakarta.persistence.*;
@Entity @Table(name = "consent_wallets")
public class ConsentWallet {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "wallet_id", unique = true) private String walletId;
    @Column(name = "principal_id") private Long principalId;
    @Column(name = "principal_name") private String principalName;
    @Column(name = "total_consents") private Integer totalConsents = 0;
    @Column(name = "active_consents") private Integer activeConsents = 0;
    @Column(name = "revoked_count") private Integer revokedCount = 0;
    @Column(name = "breached_count") private Integer breachedCount = 0;
    @Column(name = "last_activity") private String lastActivity;
    @Column(name = "created_at") private String createdAt;
    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getWalletId() { return walletId; } public void setWalletId(String v) { this.walletId = v; }
    public Long getPrincipalId() { return principalId; } public void setPrincipalId(Long v) { this.principalId = v; }
    public String getPrincipalName() { return principalName; } public void setPrincipalName(String v) { this.principalName = v; }
    public Integer getTotalConsents() { return totalConsents; } public void setTotalConsents(Integer v) { this.totalConsents = v; }
    public Integer getActiveConsents() { return activeConsents; } public void setActiveConsents(Integer v) { this.activeConsents = v; }
    public Integer getRevokedCount() { return revokedCount; } public void setRevokedCount(Integer v) { this.revokedCount = v; }
    public Integer getBreachedCount() { return breachedCount; } public void setBreachedCount(Integer v) { this.breachedCount = v; }
    public String getLastActivity() { return lastActivity; } public void setLastActivity(String v) { this.lastActivity = v; }
    public String getCreatedAt() { return createdAt; } public void setCreatedAt(String v) { this.createdAt = v; }
}
