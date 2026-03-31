package com.ucm.repository;
import com.ucm.model.CrossBorderConsent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface CrossBorderConsentRepository extends JpaRepository<CrossBorderConsent, Long> {
    List<CrossBorderConsent> findByConsentId(String consentId);
    List<CrossBorderConsent> findByStatus(String status);
    List<CrossBorderConsent> findBySourceJurisdiction(String jurisdiction);
}
