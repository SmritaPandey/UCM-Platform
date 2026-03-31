package com.ucm.model;

import jakarta.persistence.*;

@Entity
@Table(name = "consent_purposes")
public class ConsentPurpose {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "sector_id", nullable = false)
    private Long sectorId;

    @Column(nullable = false)
    private String code;

    @Column(nullable = false)
    private String name;

    private String description;

    private Integer mandatory = 0;

    private Integer active = 1;

    public ConsentPurpose() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getSectorId() { return sectorId; }
    public void setSectorId(Long s) { this.sectorId = s; }
    public String getCode() { return code; }
    public void setCode(String c) { this.code = c; }
    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
    public String getDescription() { return description; }
    public void setDescription(String d) { this.description = d; }
    public Integer getMandatory() { return mandatory; }
    public void setMandatory(Integer m) { this.mandatory = m; }
    public Integer getActive() { return active; }
    public void setActive(Integer a) { this.active = a; }
}
