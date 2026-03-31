package com.ucm.model;

import jakarta.persistence.*;

@Entity
@Table(name = "child_data_protections")
public class ChildDataProtection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "protection_id", nullable = false, unique = true)
    private String protectionId;

    @Column(name = "principal_id", nullable = false)
    private Long principalId;

    @Column(name = "is_minor")
    private Integer isMinor = 0;

    @Column(name = "date_of_birth")
    private String dateOfBirth;

    @Column(name = "age_verified")
    private Integer ageVerified = 0;

    @Column(name = "verification_method")
    private String verificationMethod;

    @Column(name = "guardian_principal_id")
    private Long guardianPrincipalId;

    @Column(name = "guardian_consent_id")
    private String guardianConsentId;

    @Column(name = "guardian_verified")
    private Integer guardianVerified = 0;

    @Column(name = "restricted_categories")
    private String restrictedCategories;

    @Column(name = "enhanced_safeguards")
    private String enhancedSafeguards;

    @Column(name = "created_at")
    private String createdAt;

    @Column(name = "updated_at")
    private String updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getProtectionId() { return protectionId; }
    public void setProtectionId(String protectionId) { this.protectionId = protectionId; }
    public Long getPrincipalId() { return principalId; }
    public void setPrincipalId(Long principalId) { this.principalId = principalId; }
    public Integer getIsMinor() { return isMinor; }
    public void setIsMinor(Integer isMinor) { this.isMinor = isMinor; }
    public String getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(String dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    public Integer getAgeVerified() { return ageVerified; }
    public void setAgeVerified(Integer ageVerified) { this.ageVerified = ageVerified; }
    public String getVerificationMethod() { return verificationMethod; }
    public void setVerificationMethod(String verificationMethod) { this.verificationMethod = verificationMethod; }
    public Long getGuardianPrincipalId() { return guardianPrincipalId; }
    public void setGuardianPrincipalId(Long guardianPrincipalId) { this.guardianPrincipalId = guardianPrincipalId; }
    public String getGuardianConsentId() { return guardianConsentId; }
    public void setGuardianConsentId(String guardianConsentId) { this.guardianConsentId = guardianConsentId; }
    public Integer getGuardianVerified() { return guardianVerified; }
    public void setGuardianVerified(Integer guardianVerified) { this.guardianVerified = guardianVerified; }
    public String getRestrictedCategories() { return restrictedCategories; }
    public void setRestrictedCategories(String restrictedCategories) { this.restrictedCategories = restrictedCategories; }
    public String getEnhancedSafeguards() { return enhancedSafeguards; }
    public void setEnhancedSafeguards(String enhancedSafeguards) { this.enhancedSafeguards = enhancedSafeguards; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
}
