package com.ucm.service;

import com.ucm.model.*;
import com.ucm.repository.*;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Global Interoperability Service
 * Cross-border consent validation with GDPR/OECD/ISO 27701 alignment.
 * Standardizes consent artifacts for international transfer.
 */
@Service
public class GlobalInteropService {

    private final CrossBorderConsentRepository xbRepo;
    private final StandardMappingRepository mappingRepo;

    public GlobalInteropService(CrossBorderConsentRepository xbRepo, StandardMappingRepository mappingRepo) {
        this.xbRepo = xbRepo;
        this.mappingRepo = mappingRepo;
    }

    @PostConstruct
    public void seedMappings() {
        if (mappingRepo.count() > 0) return;
        String[][] mappings = {
            {"DPDP-2023", "Section 4", "GDPR", "Article 6", "EQUIVALENT", "Legal basis for processing"},
            {"DPDP-2023", "Section 5", "GDPR", "Articles 13-14", "EQUIVALENT", "Notice requirements"},
            {"DPDP-2023", "Section 6", "GDPR", "Article 7", "EQUIVALENT", "Consent requirements"},
            {"DPDP-2023", "Section 8", "GDPR", "Articles 33-34", "EQUIVALENT", "Breach notification"},
            {"DPDP-2023", "Section 11", "GDPR", "Articles 15-22", "EQUIVALENT", "Data principal rights"},
            {"DPDP-2023", "Section 4", "ISO-27701", "7.2.2", "ALIGNED", "Conditions for processing"},
            {"DPDP-2023", "Section 6", "ISO-27701", "7.2.3", "ALIGNED", "Consent management"},
            {"DPDP-2023", "Section 8", "ISO-27701", "6.13", "ALIGNED", "Incident management"},
            {"GDPR", "Article 44", "DPDP-2023", "Section 16", "PARTIAL", "Cross-border transfer"},
            {"GDPR", "Article 25", "ISO-27701", "7.4", "ALIGNED", "Privacy by design"},
        };
        int i = 1;
        for (String[] m : mappings) {
            StandardMapping sm = new StandardMapping();
            sm.setMappingId("MAP-" + String.format("%04d", i++));
            sm.setSourceStandard(m[0]); sm.setSourceSection(m[1]);
            sm.setTargetStandard(m[2]); sm.setTargetSection(m[3]);
            sm.setEquivalence(m[4]); sm.setNotes(m[5]);
            sm.setCreatedAt(LocalDateTime.now().toString());
            mappingRepo.save(sm);
        }
    }

    /** Initiate cross-border consent transfer */
    public CrossBorderConsent initiateTransfer(String consentId, String sourceJurisdiction,
                                               String targetJurisdiction, String legalBasis) {
        CrossBorderConsent xb = new CrossBorderConsent();
        xb.setTransferId("XBT-" + UUID.randomUUID().toString().substring(0, 8));
        xb.setConsentId(consentId);
        xb.setSourceJurisdiction(sourceJurisdiction);
        xb.setTargetJurisdiction(targetJurisdiction);
        xb.setLegalBasis(legalBasis);
        xb.setStatus("PENDING");
        xb.setCreatedAt(LocalDateTime.now().toString());
        // Auto-assess based on mappings
        List<StandardMapping> relevant = mappingRepo.findBySourceStandardAndTargetStandard(
                sourceJurisdiction.contains("India") ? "DPDP-2023" : "GDPR",
                targetJurisdiction.contains("EU") ? "GDPR" : "DPDP-2023");
        xb.setRiskAssessment(relevant.isEmpty() ? "HIGH — No standard mapping found" : "LOW — " + relevant.size() + " mappings applicable");
        return xbRepo.save(xb);
    }

    public List<StandardMapping> getMappings(String source, String target) {
        return mappingRepo.findBySourceStandardAndTargetStandard(source, target);
    }
    public List<StandardMapping> getAllMappings() { return mappingRepo.findAll(); }
    public List<CrossBorderConsent> getTransfers() { return xbRepo.findAll(); }

    public Map<String, Object> getStats() {
        Map<String, Object> s = new LinkedHashMap<>();
        s.put("totalTransfers", xbRepo.count());
        s.put("standardMappings", mappingRepo.count());
        s.put("pendingTransfers", xbRepo.findByStatus("PENDING").size());
        return s;
    }
}
