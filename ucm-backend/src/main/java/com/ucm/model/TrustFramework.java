package com.ucm.model;
import jakarta.persistence.*;
@Entity @Table(name = "trust_framework")
public class TrustFramework {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "org_id", unique = true) private String orgId;
    @Column(name = "org_name") private String orgName;
    @Column(name = "org_type") private String orgType;
    @Column(name = "sector_code") private String sectorCode;
    @Column(name = "trust_level") private String trustLevel = "STANDARD";
    @Column(name = "public_key", columnDefinition = "TEXT") private String publicKey;
    @Column(name = "api_endpoint") private String apiEndpoint;
    @Column(name = "registered_at") private String registeredAt;
    @Column(name = "last_verified") private String lastVerified;
    private Integer active = 1;
    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getOrgId() { return orgId; } public void setOrgId(String v) { this.orgId = v; }
    public String getOrgName() { return orgName; } public void setOrgName(String v) { this.orgName = v; }
    public String getOrgType() { return orgType; } public void setOrgType(String v) { this.orgType = v; }
    public String getSectorCode() { return sectorCode; } public void setSectorCode(String v) { this.sectorCode = v; }
    public String getTrustLevel() { return trustLevel; } public void setTrustLevel(String v) { this.trustLevel = v; }
    public String getPublicKey() { return publicKey; } public void setPublicKey(String v) { this.publicKey = v; }
    public String getApiEndpoint() { return apiEndpoint; } public void setApiEndpoint(String v) { this.apiEndpoint = v; }
    public String getRegisteredAt() { return registeredAt; } public void setRegisteredAt(String v) { this.registeredAt = v; }
    public String getLastVerified() { return lastVerified; } public void setLastVerified(String v) { this.lastVerified = v; }
    public Integer getActive() { return active; } public void setActive(Integer v) { this.active = v; }
}
