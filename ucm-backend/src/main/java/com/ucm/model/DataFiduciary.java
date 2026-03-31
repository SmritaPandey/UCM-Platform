package com.ucm.model;

import jakarta.persistence.*;

@Entity
@Table(name = "data_fiduciaries")
public class DataFiduciary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "registration_number", unique = true)
    private String registrationNumber;

    @Column(name = "sector_id")
    private Long sectorId;

    @Column(name = "dpo_name")
    private String dpoName;

    @Column(name = "dpo_email")
    private String dpoEmail;

    private Integer active = 1;

    @Column(name = "created_at")
    private String createdAt;

    @Column(name = "updated_at")
    private String updatedAt;

    public DataFiduciary() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(String r) { this.registrationNumber = r; }
    public Long getSectorId() { return sectorId; }
    public void setSectorId(Long sectorId) { this.sectorId = sectorId; }
    public String getDpoName() { return dpoName; }
    public void setDpoName(String dpoName) { this.dpoName = dpoName; }
    public String getDpoEmail() { return dpoEmail; }
    public void setDpoEmail(String dpoEmail) { this.dpoEmail = dpoEmail; }
    public Integer getActive() { return active; }
    public void setActive(Integer active) { this.active = active; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String c) { this.createdAt = c; }
    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String u) { this.updatedAt = u; }
}
