package com.ucm.service;

import com.ucm.model.ComplianceMapping;
import com.ucm.repository.ComplianceMappingRepository;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.util.*;

/**
 * Legal Compliance Mapping Engine
 * Maps every system action to DPDP Act 2023 sections + GDPR articles.
 * Provides machine-readable legal justifications for automated audits.
 */
@Service
public class ComplianceMappingService {

    private final ComplianceMappingRepository repository;

    public ComplianceMappingService(ComplianceMappingRepository repository) {
        this.repository = repository;
    }

    @PostConstruct
    public void init() {
        if (repository.count() == 0) {
            seedComplianceMappings();
        }
    }

    private void seedComplianceMappings() {
        List<ComplianceMapping> mappings = List.of(
            createMapping("CMP-001", "CONSENT", "CONSENT_CREATED", "Section 6", "Section 6(1)", "Notice required before processing", "Art. 6(1)(a)", "{\"action\":\"consent_creation\",\"requirement\":\"notice_before_processing\",\"section\":\"6\"}"),
            createMapping("CMP-002", "CONSENT", "CONSENT_GRANTED", "Section 6", "Section 6(1)", "Valid consent must be free, specific, informed, unambiguous", "Art. 7", "{\"action\":\"consent_grant\",\"validation\":[\"free\",\"specific\",\"informed\",\"unambiguous\"]}"),
            createMapping("CMP-003", "CONSENT", "CONSENT_REVOKED", "Section 6", "Section 6(6)", "Data principal may withdraw consent at any time", "Art. 7(3)", "{\"action\":\"consent_withdrawal\",\"right\":\"unconditional\"}"),
            createMapping("CMP-004", "RIGHTS", "DATA_ACCESS", "Section 11", "Section 11(1)(a)", "Right to obtain summary of personal data", "Art. 15", "{\"action\":\"data_access\",\"right\":\"access\",\"section\":\"11(1)(a)\"}"),
            createMapping("CMP-005", "RIGHTS", "DATA_CORRECTION", "Section 11", "Section 11(1)(b)", "Right to correction of inaccurate data", "Art. 16", "{\"action\":\"data_correction\",\"right\":\"rectification\"}"),
            createMapping("CMP-006", "RIGHTS", "DATA_ERASURE", "Section 11", "Section 11(1)(c)", "Right to erasure of personal data", "Art. 17", "{\"action\":\"data_erasure\",\"right\":\"erasure\",\"conditions\":[\"consent_withdrawn\",\"purpose_fulfilled\"]}"),
            createMapping("CMP-007", "BREACH", "BREACH_DETECTED", "Section 8", "Section 8(6)", "Fiduciary must notify Board of data breach", "Art. 33", "{\"action\":\"breach_notification\",\"deadline\":\"72_hours\",\"notifyTo\":\"DPDP_Board\"}"),
            createMapping("CMP-008", "FIDUCIARY", "OBLIGATION_TRACKED", "Section 8", "Section 8(1)-(5)", "Fiduciary obligations: purpose limitation, data minimization, accuracy", "Art. 5", "{\"obligations\":[\"purpose_limitation\",\"data_minimization\",\"storage_limitation\",\"accuracy\"]}"),
            createMapping("CMP-009", "CONSENT", "NOTICE_PRESENTED", "Section 5", "Section 5(1)", "Notice must describe personal data, purpose, rights", "Art. 13", "{\"action\":\"notice\",\"required_elements\":[\"data_description\",\"purpose\",\"rights\",\"grievance_officer\"]}"),
            createMapping("CMP-010", "CHILD", "CHILD_CONSENT", "Section 9", "Section 9(1)", "Processing of child data requires verifiable guardian consent", "Art. 8", "{\"action\":\"child_consent\",\"requirement\":\"verifiable_guardian_consent\",\"age_threshold\":18}"),
            createMapping("CMP-011", "CROSS_BORDER", "DATA_TRANSFER", "Section 16", "Section 16(1)", "Transfer to approved jurisdictions or with Central Government approval", "Art. 44-49", "{\"action\":\"cross_border_transfer\",\"requirement\":\"approved_jurisdiction_or_approval\"}"),
            createMapping("CMP-012", "CONSENT", "VOICE_CONSENT", "Section 6", "Section 6(1)", "Voice consent valid if intent clearly captured and transcribed", "Art. 7", "{\"action\":\"voice_consent\",\"validity\":[\"clear_intent\",\"transcription\",\"language_verified\"]}"),
            createMapping("CMP-013", "GRIEVANCE", "GRIEVANCE_FILED", "Section 11", "Section 11(2)", "Data principal may file grievance with Data Fiduciary", "Art. 77", "{\"action\":\"grievance\",\"escalation_path\":[\"fiduciary\",\"dpo\",\"dpdp_board\"]}"),
            createMapping("CMP-014", "AUDIT", "AUDIT_CHAIN_VERIFIED", "Section 8", "Section 8(4)", "Fiduciary must maintain reasonable security safeguards", "Art. 32", "{\"action\":\"audit_verification\",\"mechanism\":\"sha256_hash_chain\",\"tamper_evident\":true}")
        );
        repository.saveAll(mappings);
    }

    private ComplianceMapping createMapping(String refId, String module, String action, String section, String clause, String justification, String gdpr, String machineReadable) {
        ComplianceMapping m = new ComplianceMapping();
        m.setComplianceRefId(refId);
        m.setFeatureModule(module);
        m.setSystemAction(action);
        m.setDpdpSection(section);
        m.setDpdpClause(clause);
        m.setLegalJustification(justification);
        m.setGdprMapping(gdpr);
        m.setMachineReadable(machineReadable);
        return m;
    }

    public List<ComplianceMapping> getAllMappings() {
        return repository.findByActive(1);
    }

    public List<ComplianceMapping> getByModule(String module) {
        return repository.findByFeatureModule(module);
    }

    public List<ComplianceMapping> getByAction(String action) {
        return repository.findBySystemAction(action);
    }

    /** Get legal basis for a consent action */
    public Map<String, Object> getLegalBasisForConsent(String consentAction) {
        List<ComplianceMapping> mappings = repository.findBySystemAction(consentAction);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("action", consentAction);

        if (!mappings.isEmpty()) {
            ComplianceMapping m = mappings.get(0);
            result.put("dpdpSection", m.getDpdpSection());
            result.put("dpdpClause", m.getDpdpClause());
            result.put("legalJustification", m.getLegalJustification());
            result.put("gdprMapping", m.getGdprMapping());
            result.put("machineReadable", m.getMachineReadable());
            result.put("explanation", generateExplanation(m));
        }
        return result;
    }

    /** Generate regulator-ready explanation */
    public String generateExplanation(ComplianceMapping mapping) {
        return String.format(
            "This action (%s) is legally justified under %s of the DPDP Act 2023: \"%s\". " +
            "The corresponding GDPR provision is %s. Justification: %s",
            mapping.getSystemAction(), mapping.getDpdpSection(),
            mapping.getDpdpClause(), mapping.getGdprMapping(),
            mapping.getLegalJustification()
        );
    }

    /** Validate if an action has a legal mapping */
    public boolean isActionCompliant(String action) {
        return !repository.findBySystemAction(action).isEmpty();
    }
}
