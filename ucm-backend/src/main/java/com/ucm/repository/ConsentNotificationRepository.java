package com.ucm.repository;
import com.ucm.model.ConsentNotification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ConsentNotificationRepository extends JpaRepository<ConsentNotification, Long> {
    List<ConsentNotification> findByPrincipalIdOrderByCreatedAtDesc(Long principalId);
    List<ConsentNotification> findByPrincipalIdAndReadStatus(Long principalId, Integer readStatus);
    List<ConsentNotification> findByConsentId(String consentId);
}
