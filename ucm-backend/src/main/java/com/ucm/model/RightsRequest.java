package com.ucm.model;

import jakarta.persistence.*;

@Entity
@Table(name = "rights_requests")
public class RightsRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "request_id", nullable = false, unique = true)
    private String requestId;

    @Column(name = "principal_id", nullable = false)
    private Long principalId;

    @Column(name = "fiduciary_id")
    private Long fiduciaryId;

    @Column(name = "right_type", nullable = false)
    private String rightType; // ACCESS, CORRECTION, ERASURE, WITHDRAW_CONSENT, DATA_PORTABILITY, RESTRICT_PROCESSING

    @Column(name = "status")
    private String status = "SUBMITTED";

    @Column(name = "description")
    private String description;

    @Column(name = "response")
    private String response;

    @Column(name = "sla_deadline")
    private String slaDeadline;

    @Column(name = "completed_at")
    private String completedAt;

    @Column(name = "created_at")
    private String createdAt;

    @Column(name = "updated_at")
    private String updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }
    public Long getPrincipalId() { return principalId; }
    public void setPrincipalId(Long principalId) { this.principalId = principalId; }
    public Long getFiduciaryId() { return fiduciaryId; }
    public void setFiduciaryId(Long fiduciaryId) { this.fiduciaryId = fiduciaryId; }
    public String getRightType() { return rightType; }
    public void setRightType(String rightType) { this.rightType = rightType; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getResponse() { return response; }
    public void setResponse(String response) { this.response = response; }
    public String getSlaDeadline() { return slaDeadline; }
    public void setSlaDeadline(String slaDeadline) { this.slaDeadline = slaDeadline; }
    public String getCompletedAt() { return completedAt; }
    public void setCompletedAt(String completedAt) { this.completedAt = completedAt; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
}
