package com.ucm.service;

import com.ucm.model.ConsentRecord;
import com.ucm.model.DataUsageLog;
import com.ucm.repository.ConsentRecordRepository;
import com.ucm.repository.DataUsageLogRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Purpose Validation Engine — DPDP Act Section 5 Compliance
 * Validates data usage against declared purposes, detects dark patterns,
 * and monitors consent fatigue.
 */
@Service
public class PurposeValidationEngine {

    private final ConsentRecordRepository consentRepo;
    private final DataUsageLogRepository usageRepo;

    // 14 Dark Pattern types per DPDP Act Section 18
    private static final Map<String, String> DARK_PATTERNS = new LinkedHashMap<>() {{
        put("FORCED_ACTION", "Requiring consent for unrelated services to access core functionality");
        put("MISDIRECTION", "Using visual design to steer users toward less privacy-protective options");
        put("HIDDEN_INFO", "Concealing important data processing details in complex language");
        put("TRICK_QUESTION", "Using confusing double-negatives in consent prompts");
        put("DISGUISED_ADS", "Presenting marketing consent as system notifications");
        put("NAGGING", "Repeatedly requesting consent after refusal");
        put("CONFIRM_SHAMING", "Using guilt-inducing language for privacy-protective choices");
        put("OBSTRUCTION", "Making withdrawal more complex than granting consent");
        put("PRIVACY_ZUCKERING", "Confusing UI that leads users to share more than intended");
        put("BAIT_SWITCH", "Advertising one purpose but processing for another");
        put("ROACH_MOTEL", "Easy opt-in but nearly impossible opt-out");
        put("SNEAK_INTO_BASKET", "Adding consent for additional purposes without explicit agreement");
        put("FRIEND_SPAM", "Collecting contacts under pretext of connection suggestions");
        put("DEFAULT_ON", "Pre-checking consent boxes that should require active opt-in");
    }};

    // Permitted purposes per DPDP Act Section 4
    private static final Set<String> DPDP_PERMITTED_PURPOSES = Set.of(
        "SERVICE_DELIVERY", "LEGAL_OBLIGATION", "MEDICAL_EMERGENCY",
        "EMPLOYMENT", "PUBLIC_INTEREST", "COURT_ORDER", "CREDIT_SCORING",
        "FRAUD_PREVENTION", "REGULATORY_REPORTING", "ACCOUNT_MANAGEMENT",
        "CUSTOMER_SUPPORT", "SECURITY", "CONSENT_MANAGEMENT"
    );

    public PurposeValidationEngine(ConsentRecordRepository consentRepo, DataUsageLogRepository usageRepo) {
        this.consentRepo = consentRepo;
        this.usageRepo = usageRepo;
    }

    /**
     * Validate that a data usage action is within the declared purpose scope
     */
    public Map<String, Object> validatePurpose(String consentId, String usedPurpose, String dataCategory) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("consentId", consentId);
        result.put("usedPurpose", usedPurpose);
        result.put("dataCategory", dataCategory);
        result.put("validatedAt", LocalDateTime.now().toString());

        Optional<ConsentRecord> consentOpt = consentRepo.findByConsentId(consentId);
        if (consentOpt.isEmpty()) {
            result.put("valid", false);
            result.put("violation", "CONSENT_NOT_FOUND");
            result.put("severity", "CRITICAL");
            result.put("recommendation", "Obtain valid consent before processing");
            return result;
        }

        ConsentRecord consent = consentOpt.get();

        // Check if consent is active
        if (!consent.getStatus().isActive()) {
            result.put("valid", false);
            result.put("violation", "CONSENT_INACTIVE");
            result.put("severity", "HIGH");
            result.put("consentStatus", consent.getStatus().name());
            result.put("recommendation", "Re-obtain consent from data principal");
            return result;
        }

        // Validate purpose alignment
        String consentedPurpose = consent.getPurposeId() != null ? consent.getPurposeId().toString() : null;
        boolean purposeAligned = consentedPurpose != null && consentedPurpose.equals(usedPurpose);

        if (!purposeAligned) {
            result.put("valid", false);
            result.put("violation", "PURPOSE_MISMATCH");
            result.put("severity", "HIGH");
            result.put("consentedPurpose", consentedPurpose);
            result.put("recommendation", "Data must only be processed for the declared purpose (DPDP Section 5)");
            return result;
        }

        // Check if purpose is DPDP-permitted
        boolean permitted = DPDP_PERMITTED_PURPOSES.contains(usedPurpose);
        result.put("dpdpPermitted", permitted);
        result.put("valid", true);
        result.put("violation", "NONE");
        result.put("severity", "NONE");
        return result;
    }

    /**
     * Scan all data usage logs for purpose violations
     */
    public Map<String, Object> runPurposeAudit() {
        List<DataUsageLog> allUsage = usageRepo.findAll();
        List<Map<String, Object>> violations = new ArrayList<>();
        int valid = 0, invalid = 0;

        for (DataUsageLog usage : allUsage) {
            Map<String, Object> check = validatePurpose(
                usage.getConsentId(), usage.getPurposeCode(), usage.getDataCategory()
            );
            if (Boolean.TRUE.equals(check.get("valid"))) {
                valid++;
            } else {
                invalid++;
                check.put("usageLogId", usage.getLogId());
                violations.add(check);
            }
        }

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("auditTimestamp", LocalDateTime.now().toString());
        report.put("totalLogsScanned", allUsage.size());
        report.put("validUsage", valid);
        report.put("violations", invalid);
        report.put("complianceRate", allUsage.isEmpty() ? 100.0 : (valid * 100.0 / allUsage.size()));
        report.put("violationDetails", violations.stream().limit(50).collect(Collectors.toList()));
        return report;
    }

    /**
     * Dark Pattern Detection — scans consent form metadata for deceptive patterns
     */
    public Map<String, Object> detectDarkPatterns(Map<String, Object> formMetadata) {
        List<Map<String, Object>> detected = new ArrayList<>();

        // Check pre-selected checkboxes
        if (Boolean.TRUE.equals(formMetadata.get("hasPreCheckedBoxes"))) {
            detected.add(Map.of("pattern", "DEFAULT_ON", "description", DARK_PATTERNS.get("DEFAULT_ON"),
                "severity", "HIGH", "dpdpSection", "Section 18(1)"));
        }

        // Check if withdrawal path length > grant path
        int grantSteps = (int) formMetadata.getOrDefault("grantConsentSteps", 1);
        int withdrawSteps = (int) formMetadata.getOrDefault("withdrawConsentSteps", 1);
        if (withdrawSteps > grantSteps + 1) {
            detected.add(Map.of("pattern", "OBSTRUCTION", "description", DARK_PATTERNS.get("OBSTRUCTION"),
                "severity", "HIGH", "dpdpSection", "Section 6(4)"));
        }

        // Check for repeated consent prompts after denial
        int postDenialPrompts = (int) formMetadata.getOrDefault("postDenialPromptCount", 0);
        if (postDenialPrompts > 2) {
            detected.add(Map.of("pattern", "NAGGING", "description", DARK_PATTERNS.get("NAGGING"),
                "severity", "MEDIUM", "dpdpSection", "Section 18(1)"));
        }

        // Check for bundled consent (forced action)
        if (Boolean.TRUE.equals(formMetadata.get("bundledConsent"))) {
            detected.add(Map.of("pattern", "FORCED_ACTION", "description", DARK_PATTERNS.get("FORCED_ACTION"),
                "severity", "CRITICAL", "dpdpSection", "Section 6(1)"));
        }

        // Check for hidden information
        int noticeReadability = (int) formMetadata.getOrDefault("readabilityScore", 80);
        if (noticeReadability < 40) {
            detected.add(Map.of("pattern", "HIDDEN_INFO", "description", DARK_PATTERNS.get("HIDDEN_INFO"),
                "severity", "MEDIUM", "dpdpSection", "Section 5(1)"));
        }

        // Check double negatives
        if (Boolean.TRUE.equals(formMetadata.get("usesDoubleNegatives"))) {
            detected.add(Map.of("pattern", "TRICK_QUESTION", "description", DARK_PATTERNS.get("TRICK_QUESTION"),
                "severity", "MEDIUM", "dpdpSection", "Section 5(1)"));
        }

        // Check confirm-shaming language
        if (Boolean.TRUE.equals(formMetadata.get("usesGuiltLanguage"))) {
            detected.add(Map.of("pattern", "CONFIRM_SHAMING", "description", DARK_PATTERNS.get("CONFIRM_SHAMING"),
                "severity", "MEDIUM", "dpdpSection", "Section 18(1)"));
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("scanTimestamp", LocalDateTime.now().toString());
        result.put("totalPatternsChecked", DARK_PATTERNS.size());
        result.put("detectedCount", detected.size());
        result.put("complianceScore", Math.max(0, 100 - detected.size() * 15));
        result.put("patterns", detected);
        result.put("allDarkPatterns", DARK_PATTERNS);
        return result;
    }

    /**
     * Consent Fatigue Scoring — measures if a data principal is being over-solicited
     */
    public Map<String, Object> assessConsentFatigue(Long principalId) {
        List<ConsentRecord> consents = consentRepo.findByPrincipalId(principalId);

        int totalConsents = consents.size();
        long activeConsents = consents.stream().filter(c -> c.getStatus().isActive()).count();
        long revokedConsents = consents.stream().filter(c -> c.getStatus().isTerminal()).count();

        // Calculate fatigue indicators
        double revocationRate = totalConsents == 0 ? 0 : (revokedConsents * 100.0 / totalConsents);
        int fatigueScore = 0;

        // High consent volume indicates fatigue
        if (totalConsents > 20) fatigueScore += 25;
        else if (totalConsents > 10) fatigueScore += 15;
        else if (totalConsents > 5) fatigueScore += 5;

        // High revocation rate indicates dissatisfaction
        if (revocationRate > 40) fatigueScore += 30;
        else if (revocationRate > 20) fatigueScore += 15;

        // Multiple sectors indicates complexity fatigue
        long sectorCount = consents.stream().map(ConsentRecord::getSectorId).distinct().count();
        if (sectorCount > 5) fatigueScore += 20;
        else if (sectorCount > 3) fatigueScore += 10;

        String level = fatigueScore >= 60 ? "CRITICAL" : fatigueScore >= 40 ? "HIGH" :
                       fatigueScore >= 20 ? "MEDIUM" : "LOW";

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("principalId", principalId);
        result.put("totalConsents", totalConsents);
        result.put("activeConsents", activeConsents);
        result.put("revokedConsents", revokedConsents);
        result.put("revocationRate", Math.round(revocationRate * 10) / 10.0);
        result.put("sectorCount", sectorCount);
        result.put("fatigueScore", fatigueScore);
        result.put("fatigueLevel", level);
        result.put("recommendations", getFatigueRecommendations(level));
        return result;
    }

    private List<String> getFatigueRecommendations(String level) {
        List<String> recs = new ArrayList<>();
        if ("CRITICAL".equals(level) || "HIGH".equals(level)) {
            recs.add("Consolidate consent requests across purposes");
            recs.add("Implement consent bundles for related processing");
            recs.add("Reduce re-consent frequency by extending validity");
        }
        if ("CRITICAL".equals(level)) {
            recs.add("URGENT: Data principal showing signs of consent exhaustion");
            recs.add("Consider simplified single-consent for essential services");
        }
        recs.add("Review consent form UX for simplification opportunities");
        return recs;
    }

    /** Get all 14 dark pattern definitions */
    public Map<String, String> getDarkPatternCatalog() {
        return DARK_PATTERNS;
    }

    /** Get DPDP permitted purposes list */
    public Set<String> getPermittedPurposes() {
        return DPDP_PERMITTED_PURPOSES;
    }
}
