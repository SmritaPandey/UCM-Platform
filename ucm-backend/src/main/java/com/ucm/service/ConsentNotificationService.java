package com.ucm.service;

import com.ucm.model.ConsentNotification;
import com.ucm.repository.ConsentNotificationRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Consent Notification Service — Real-time alerts for consent events.
 * Notifies Data Principals of consent use, misuse, and breach events.
 */
@Service
public class ConsentNotificationService {

    private final ConsentNotificationRepository notifRepo;

    public ConsentNotificationService(ConsentNotificationRepository notifRepo) { this.notifRepo = notifRepo; }

    /** Send notification */
    public ConsentNotification notify(Long principalId, Long fiduciaryId, String consentId,
                                      String eventType, String title, String message, String severity) {
        ConsentNotification n = new ConsentNotification();
        n.setNotificationId("NTF-" + UUID.randomUUID().toString().substring(0, 8));
        n.setPrincipalId(principalId);
        n.setFiduciaryId(fiduciaryId);
        n.setConsentId(consentId);
        n.setEventType(eventType);
        n.setTitle(title);
        n.setMessage(message);
        n.setSeverity(severity);
        n.setReadStatus(0);
        n.setCreatedAt(LocalDateTime.now().toString());
        return notifRepo.save(n);
    }

    /** Get notifications for a principal */
    public List<ConsentNotification> getForPrincipal(Long principalId) {
        return notifRepo.findByPrincipalIdOrderByCreatedAtDesc(principalId);
    }

    /** Get unread notifications */
    public List<ConsentNotification> getUnread(Long principalId) {
        return notifRepo.findByPrincipalIdAndReadStatus(principalId, 0);
    }

    /** Mark notification as read */
    public void markRead(Long notificationId) {
        notifRepo.findById(notificationId).ifPresent(n -> { n.setReadStatus(1); notifRepo.save(n); });
    }

    /** Mark all as read for a principal */
    public void markAllRead(Long principalId) {
        notifRepo.findByPrincipalIdAndReadStatus(principalId, 0).forEach(n -> { n.setReadStatus(1); notifRepo.save(n); });
    }

    public List<ConsentNotification> getAll() { return notifRepo.findAll(); }

    public Map<String, Object> getStats() {
        Map<String, Object> s = new LinkedHashMap<>();
        s.put("total", notifRepo.count());
        return s;
    }
}
