package com.ucm.repository;

import com.ucm.model.ValidationAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface ValidationAlertRepository extends JpaRepository<ValidationAlert, Long> {
    Optional<ValidationAlert> findByAlertId(String alertId);
    List<ValidationAlert> findByConsentId(String consentId);
    List<ValidationAlert> findByClassification(String classification);
    List<ValidationAlert> findByStatus(String status);
    List<ValidationAlert> findBySeverity(String severity);
}
