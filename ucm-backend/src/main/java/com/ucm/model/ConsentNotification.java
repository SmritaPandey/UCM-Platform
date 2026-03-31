package com.ucm.model;
import jakarta.persistence.*;
@Entity @Table(name = "consent_notifications")
public class ConsentNotification {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "notification_id", unique = true) private String notificationId;
    @Column(name = "principal_id") private Long principalId;
    @Column(name = "fiduciary_id") private Long fiduciaryId;
    @Column(name = "consent_id") private String consentId;
    @Column(name = "event_type") private String eventType;
    private String title;
    @Column(columnDefinition = "TEXT") private String message;
    private String severity = "INFO";
    @Column(name = "read_status") private Integer readStatus = 0;
    @Column(name = "created_at") private String createdAt;
    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getNotificationId() { return notificationId; } public void setNotificationId(String v) { this.notificationId = v; }
    public Long getPrincipalId() { return principalId; } public void setPrincipalId(Long v) { this.principalId = v; }
    public Long getFiduciaryId() { return fiduciaryId; } public void setFiduciaryId(Long v) { this.fiduciaryId = v; }
    public String getConsentId() { return consentId; } public void setConsentId(String v) { this.consentId = v; }
    public String getEventType() { return eventType; } public void setEventType(String v) { this.eventType = v; }
    public String getTitle() { return title; } public void setTitle(String v) { this.title = v; }
    public String getMessage() { return message; } public void setMessage(String v) { this.message = v; }
    public String getSeverity() { return severity; } public void setSeverity(String v) { this.severity = v; }
    public Integer getReadStatus() { return readStatus; } public void setReadStatus(Integer v) { this.readStatus = v; }
    public String getCreatedAt() { return createdAt; } public void setCreatedAt(String v) { this.createdAt = v; }
}
