package com.ucm.model;

import jakarta.persistence.*;

@Entity
@Table(name = "lineage_records")
public class LineageRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "lineage_id", nullable = false, unique = true)
    private String lineageId;

    @Column(name = "data_category", nullable = false)
    private String dataCategory;

    @Column(name = "principal_id")
    private Long principalId;

    @Column(name = "source_system", nullable = false)
    private String sourceSystem;

    @Column(name = "source_entity")
    private String sourceEntity;

    @Column(name = "processing_step", nullable = false)
    private String processingStep;

    @Column(name = "destination_system")
    private String destinationSystem;

    @Column(name = "destination_entity")
    private String destinationEntity;

    @Column(name = "transformation")
    private String transformation;

    @Column(name = "consent_id")
    private String consentId;

    @Column(name = "timestamp")
    private String timestamp;

    @Column(name = "sequence_number")
    private Integer sequenceNumber = 1;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getLineageId() { return lineageId; }
    public void setLineageId(String lineageId) { this.lineageId = lineageId; }
    public String getDataCategory() { return dataCategory; }
    public void setDataCategory(String dataCategory) { this.dataCategory = dataCategory; }
    public Long getPrincipalId() { return principalId; }
    public void setPrincipalId(Long principalId) { this.principalId = principalId; }
    public String getSourceSystem() { return sourceSystem; }
    public void setSourceSystem(String sourceSystem) { this.sourceSystem = sourceSystem; }
    public String getSourceEntity() { return sourceEntity; }
    public void setSourceEntity(String sourceEntity) { this.sourceEntity = sourceEntity; }
    public String getProcessingStep() { return processingStep; }
    public void setProcessingStep(String processingStep) { this.processingStep = processingStep; }
    public String getDestinationSystem() { return destinationSystem; }
    public void setDestinationSystem(String destinationSystem) { this.destinationSystem = destinationSystem; }
    public String getDestinationEntity() { return destinationEntity; }
    public void setDestinationEntity(String destinationEntity) { this.destinationEntity = destinationEntity; }
    public String getTransformation() { return transformation; }
    public void setTransformation(String transformation) { this.transformation = transformation; }
    public String getConsentId() { return consentId; }
    public void setConsentId(String consentId) { this.consentId = consentId; }
    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
    public Integer getSequenceNumber() { return sequenceNumber; }
    public void setSequenceNumber(Integer sequenceNumber) { this.sequenceNumber = sequenceNumber; }
}
