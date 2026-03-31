package com.ucm.repository;

import com.ucm.model.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    Optional<AuditLog> findByEventId(String eventId);
    List<AuditLog> findByEntityTypeAndEntityId(String entityType, String entityId);
    Optional<AuditLog> findTopByOrderByIdDesc();
    List<AuditLog> findByActorId(String actorId);
}
