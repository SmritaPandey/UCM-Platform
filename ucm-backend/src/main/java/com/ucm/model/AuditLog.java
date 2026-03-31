package com.ucm.model;

import jakarta.persistence.*;

@Entity
@Table(name = "audit_log")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", nullable = false, unique = true)
    private String eventId;

    @Column(name = "entity_type", nullable = false)
    private String entityType;

    @Column(name = "entity_id", nullable = false)
    private String entityId;

    @Column(nullable = false)
    private String action;

    @Column(name = "actor_type")
    private String actorType;

    @Column(name = "actor_id")
    private String actorId;

    @Column(columnDefinition = "TEXT")
    private String details;

    private String hash;

    @Column(name = "previous_hash")
    private String previousHash;

    @Column(name = "ip_address")
    private String ipAddress;

    private String timestamp;

    public AuditLog() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getEventId() { return eventId; }
    public void setEventId(String e) { this.eventId = e; }
    public String getEntityType() { return entityType; }
    public void setEntityType(String e) { this.entityType = e; }
    public String getEntityId() { return entityId; }
    public void setEntityId(String e) { this.entityId = e; }
    public String getAction() { return action; }
    public void setAction(String a) { this.action = a; }
    public String getActorType() { return actorType; }
    public void setActorType(String a) { this.actorType = a; }
    public String getActorId() { return actorId; }
    public void setActorId(String a) { this.actorId = a; }
    public String getDetails() { return details; }
    public void setDetails(String d) { this.details = d; }
    public String getHash() { return hash; }
    public void setHash(String h) { this.hash = h; }
    public String getPreviousHash() { return previousHash; }
    public void setPreviousHash(String p) { this.previousHash = p; }
    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String i) { this.ipAddress = i; }
    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String t) { this.timestamp = t; }
}
