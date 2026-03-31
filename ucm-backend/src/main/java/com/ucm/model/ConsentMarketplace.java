package com.ucm.model;
import jakarta.persistence.*;
@Entity @Table(name = "consent_marketplace")
public class ConsentMarketplace {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "listing_id", unique = true) private String listingId;
    @Column(name = "fiduciary_id") private Long fiduciaryId;
    @Column(columnDefinition = "TEXT") private String purpose;
    @Column(name = "data_categories") private String dataCategories;
    private String compensation;
    @Column(name = "sector_code") private String sectorCode;
    private String status = "ACTIVE";
    @Column(name = "opt_in_count") private Integer optInCount = 0;
    @Column(name = "created_at") private String createdAt;
    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getListingId() { return listingId; } public void setListingId(String v) { this.listingId = v; }
    public Long getFiduciaryId() { return fiduciaryId; } public void setFiduciaryId(Long v) { this.fiduciaryId = v; }
    public String getPurpose() { return purpose; } public void setPurpose(String v) { this.purpose = v; }
    public String getDataCategories() { return dataCategories; } public void setDataCategories(String v) { this.dataCategories = v; }
    public String getCompensation() { return compensation; } public void setCompensation(String v) { this.compensation = v; }
    public String getSectorCode() { return sectorCode; } public void setSectorCode(String v) { this.sectorCode = v; }
    public String getStatus() { return status; } public void setStatus(String v) { this.status = v; }
    public Integer getOptInCount() { return optInCount; } public void setOptInCount(Integer v) { this.optInCount = v; }
    public String getCreatedAt() { return createdAt; } public void setCreatedAt(String v) { this.createdAt = v; }
}
