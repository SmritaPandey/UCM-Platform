package com.ucm.model;

import jakarta.persistence.*;

@Entity
@Table(name = "data_principals")
public class DataPrincipal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "external_id", unique = true)
    private String externalId;

    @Column(name = "name_token")
    private String nameToken;

    @Column(name = "email_token")
    private String emailToken;

    @Column(name = "phone_token")
    private String phoneToken;

    @Column(name = "preferred_lang")
    private String preferredLang = "en";

    @Column(columnDefinition = "TEXT")
    private String accessibility; // JSON

    @Column(name = "created_at")
    private String createdAt;

    @Column(name = "updated_at")
    private String updatedAt;

    public DataPrincipal() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getExternalId() { return externalId; }
    public void setExternalId(String externalId) { this.externalId = externalId; }

    public String getNameToken() { return nameToken; }
    public void setNameToken(String nameToken) { this.nameToken = nameToken; }

    public String getEmailToken() { return emailToken; }
    public void setEmailToken(String emailToken) { this.emailToken = emailToken; }

    public String getPhoneToken() { return phoneToken; }
    public void setPhoneToken(String phoneToken) { this.phoneToken = phoneToken; }

    public String getPreferredLang() { return preferredLang; }
    public void setPreferredLang(String preferredLang) { this.preferredLang = preferredLang; }

    public String getAccessibility() { return accessibility; }
    public void setAccessibility(String accessibility) { this.accessibility = accessibility; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
}
