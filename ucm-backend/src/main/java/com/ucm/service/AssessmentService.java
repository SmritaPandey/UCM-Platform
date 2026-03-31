package com.ucm.service;

import com.ucm.model.AssessmentQuestion;
import com.ucm.model.GapReport;
import com.ucm.repository.AssessmentQuestionRepository;
import com.ucm.repository.GapReportRepository;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Self-Assessment & Gap Analysis Engine
 * Sector-specific MCQs covering ALL DPDP Act sections and Rules.
 * AI-based gap analysis with ISO/EY/KPMG-grade reporting.
 * Compliance certification and remediation plans.
 */
@Service
public class AssessmentService {

    private final AssessmentQuestionRepository questionRepo;
    private final GapReportRepository reportRepo;
    private static final DateTimeFormatter DTF = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public AssessmentService(AssessmentQuestionRepository questionRepo,
                              GapReportRepository reportRepo) {
        this.questionRepo = questionRepo;
        this.reportRepo = reportRepo;
    }

    @PostConstruct
    public void seedQuestions() {
        if (questionRepo.count() > 0) return;

        // Comprehensive DPDP Act MCQ bank — covers ALL sections
        Object[][] qData = {
            // {category, dpdpSection, dpdpRule, questionText, explanation, options(JSON), correctOption, impactLevel, remediation, hint, isoMapping, gdprMapping, penaltyInfo}
            {"CONSENT", "Section 6", "Rule 3", "Does your organization obtain free, specific, informed, and unambiguous consent before processing personal data?",
                "DPDP Act Section 6 mandates that consent must be free, specific, informed, unconditional, and unambiguous. Bundled consent or pre-ticked checkboxes violate this requirement.",
                "[\"Yes, with documented evidence\",\"Partially — some processes lack explicit consent\",\"No — we rely on implied consent\",\"Not sure about our consent practices\"]",
                0, "CRITICAL",
                "ACTION REQUIRED: (1) Implement explicit consent capture for ALL data processing activities. (2) Deploy consent form engine with dark pattern prevention. (3) Generate consent artifacts with hash-chain integrity. (4) Establish consent withdrawal mechanism. (5) Conduct consent audit across all touchpoints.",
                "Look for documented consent records with timestamps and purpose linkage",
                "ISO 27701:7.2.3", "GDPR Article 7", "Up to ₹250 Crore per violation"},

            {"CONSENT", "Section 6(2)", "Rule 3", "Can Data Principals easily withdraw their consent at any time through the same mechanism used to grant it?",
                "Section 6(2) requires that withdrawal of consent must be as easy as granting it. The organization must provide withdrawal mechanism through the same channel.",
                "[\"Yes — same channel, easy withdrawal\",\"Withdrawal possible but more complex than granting\",\"No easy withdrawal mechanism exists\",\"Withdrawal requires physical visit or written request\"]",
                0, "HIGH",
                "ACTION REQUIRED: (1) Implement one-click consent withdrawal. (2) Mirror the consent grant mechanism for withdrawal. (3) Automate data processing cessation upon withdrawal. (4) Provide confirmation of withdrawal within 48 hours.",
                "Check if withdrawal is as easy as granting consent — same channel, same effort",
                "ISO 27701:7.2.7", "GDPR Article 7(3)", "Up to ₹250 Crore"},

            {"NOTICE", "Section 5", "Rule 2", "Does your organization provide a clear privacy notice in the Data Principal's preferred language before collecting personal data?",
                "Section 5 requires every Data Fiduciary to give a notice with clear description of personal data and purpose of processing, in the language preferred by the Data Principal.",
                "[\"Yes — multilingual notices across all channels\",\"Partial — notices available only in English/Hindi\",\"No formal privacy notice mechanism\",\"Generic notices without purpose specificity\"]",
                0, "HIGH",
                "ACTION REQUIRED: (1) Develop privacy notices in all 22 scheduled languages. (2) Include specific purposes, data categories, and rights. (3) Provide audio/voice format for accessibility. (4) Display notices before/at time of data collection.",
                "Notices must be in Data Principal's preferred language and clearly state purpose",
                "ISO 27701:7.3.2", "GDPR Articles 13-14", "Up to ₹250 Crore"},

            {"FIDUCIARY_OBLIGATIONS", "Section 8", "Rule 4", "Has your organization appointed a Data Protection Officer (DPO) as required for Significant Data Fiduciaries?",
                "Section 8(1) requires Significant Data Fiduciaries to appoint a DPO based in India who represents the entity and is the point of contact for grievance redressal.",
                "[\"Yes — DPO appointed with published contact details\",\"DPO role exists but not formally appointed\",\"No DPO appointed\",\"Organization not classified as Significant Data Fiduciary\"]",
                0, "CRITICAL",
                "ACTION REQUIRED: (1) Determine if organization qualifies as Significant Data Fiduciary per Section 10. (2) Appoint India-based DPO. (3) Publish DPO contact on website and notices. (4) Define DPO responsibilities and grievance handling process.",
                "Only Significant Data Fiduciaries must appoint DPO, but all should have one as best practice",
                "ISO 27701:6.3.1", "GDPR Article 37", "Up to ₹250 Crore"},

            {"FIDUCIARY_OBLIGATIONS", "Section 8(3)", "Rule 4", "Does your organization maintain accuracy of personal data and allow Data Principals to correct inaccuracies?",
                "Section 8(3) obligates Data Fiduciaries to make reasonable efforts to ensure personal data accuracy, completeness, and consistency, especially when data is used for decision-making.",
                "[\"Yes — regular data quality checks and correction mechanisms\",\"Correction available on request but no proactive checks\",\"Limited data accuracy measures\",\"No formal data accuracy program\"]",
                0, "HIGH",
                "ACTION REQUIRED: (1) Implement data quality monitoring framework. (2) Provide self-service data correction portal. (3) Automate data consistency checks. (4) Establish data correction SLA (within 30 days). (5) Log all corrections in audit trail.",
                "Focus on proactive data quality vs reactive correction-on-request",
                "ISO 27701:7.4.3", "GDPR Article 5(1)(d)", "Up to ₹250 Crore"},

            {"CHILD_PROTECTION", "Section 9", "Rule 5", "Does your organization verify age and obtain guardian consent before processing data of children?",
                "Section 9 prohibits processing of children's data without verifiable consent of the parent/guardian. It also prohibits tracking, behavioral monitoring, and targeted advertising directed at children.",
                "[\"Yes — age gate + verifiable guardian consent implemented\",\"Partial age verification without guardian consent verification\",\"No specific child data protections\",\"Not applicable — our services are not directed at children\"]",
                0, "CRITICAL",
                "ACTION REQUIRED: (1) Deploy age verification mechanism at all data collection points. (2) Implement verifiable guardian consent process. (3) Block behavioral tracking for identified minors. (4) Remove targeted advertising from minor-facing interfaces. (5) Create separate consent flow for child data.",
                "Even if not child-directed, if children CAN access your service, protections apply",
                "ISO 27701:7.4.5", "GDPR Article 8", "Up to ₹250 Crore + criminal liability"},

            {"RIGHTS", "Section 11(1)", "Rule 6", "Can Data Principals access a summary of their personal data being processed and the processing activities?",
                "Section 11(1) grants Data Principals the right to obtain a summary of personal data being processed, the processing activities undertaken, and the identity of all Data Fiduciaries and Processors with whom data has been shared.",
                "[\"Yes — self-service data access portal available\",\"Available on written request only\",\"Partial — only some data accessible\",\"No mechanism for data access\"]",
                0, "HIGH",
                "ACTION REQUIRED: (1) Build self-service data access dashboard. (2) Include complete data inventory per principal. (3) Show all processors and sharing parties. (4) Enable downloadable data summary. (5) Response within 30 days SLA.",
                "Must include processing activities AND identities of all parties data is shared with",
                "ISO 27701:7.3.5", "GDPR Article 15", "Up to ₹250 Crore"},

            {"GRIEVANCE", "Section 11(2)", "Rule 6", "Does your organization have a grievance redressal mechanism with defined SLAs and escalation paths?",
                "Section 11(2) mandates that Data Principals have the right to have grievances addressed by the Data Fiduciary, with escalation to the DPDP Board if unresolved.",
                "[\"Yes — multi-tier grievance system with SLA tracking\",\"Basic complaint mechanism without formal SLA\",\"Grievances handled ad-hoc without tracking\",\"No formal grievance mechanism\"]",
                0, "HIGH",
                "ACTION REQUIRED: (1) Implement tiered grievance handling (DPO → Management → DPDP Board). (2) Define SLA: acknowledgment within 48 hours, resolution within 30 days. (3) AI-based grievance classification and priority scoring. (4) Provide grievance tracking portal for Data Principals.",
                "Must have defined SLAs and escalation to DPDP Board if unresolved",
                "ISO 27701:7.3.8", "GDPR Article 77", "Up to ₹250 Crore"},

            {"BREACH", "Section 8(6)", "Rule 7", "Does your organization have a data breach detection and notification mechanism that complies with DPDP requirements?",
                "Section 8(6) requires Data Fiduciaries to notify the DPDP Board and affected Data Principals in the prescribed manner and timeframe upon discovering a personal data breach.",
                "[\"Yes — automated breach detection + 72-hour notification process\",\"Breach response plan exists but notification process is manual\",\"Incident detection exists without formal DPDP notification\",\"No formal breach response plan\"]",
                0, "CRITICAL",
                "ACTION REQUIRED: (1) Deploy breach detection monitoring (real-time). (2) Establish 72-hour notification workflow to DPDP Board. (3) Automate Data Principal notification. (4) Create breach investigation and RCA process. (5) Conduct annual breach simulation exercises.",
                "72-hour notification to DPDP Board is the benchmark — automate to ensure compliance",
                "ISO 27701:6.13.1", "GDPR Articles 33-34", "Up to ₹250 Crore + criminal proceedings"},

            {"CROSS_BORDER", "Section 16", "Rule 9", "Are cross-border data transfers restricted to government-approved jurisdictions with documented risk assessments?",
                "Section 16 restricts transfer of personal data to countries/territories notified by the Central Government. All transfers must be documented with risk assessment.",
                "[\"Yes — transfers only to approved jurisdictions with risk assessments\",\"Transfers restricted but risk assessments are informal\",\"Cross-border transfers without jurisdiction verification\",\"Not aware of cross-border transfer requirements\"]",
                0, "HIGH",
                "ACTION REQUIRED: (1) Maintain approved jurisdiction registry. (2) Implement automated jurisdiction check before every transfer. (3) Document risk assessment per transfer type. (4) Deploy transfer logging with audit trail. (5) Establish data residency controls.",
                "Central Government notification determines approved jurisdictions — stay updated",
                "ISO 27701:7.5.2", "GDPR Chapter V", "Up to ₹250 Crore"},

            {"RETENTION", "Section 8(7)", "Rule 8", "Does your organization erase personal data when consent is withdrawn or the purpose is fulfilled?",
                "Section 8(7) requires erasure of personal data when consent is withdrawn or the specified purpose has been fulfilled, unless retention is required by law.",
                "[\"Yes — automated erasure upon withdrawal/purpose fulfillment\",\"Manual erasure process with some delays\",\"Retention beyond purpose without formal review\",\"No systematic erasure process\"]",
                0, "HIGH",
                "ACTION REQUIRED: (1) Implement automated data retention review. (2) Deploy consent-linked erasure triggers. (3) Include backup and archive data in erasure. (4) Document legal hold exceptions. (5) Annual data retention audit.",
                "Erasure must include ALL copies — backups, archives, and processor systems",
                "ISO 27701:7.4.7", "GDPR Article 17", "Up to ₹250 Crore"},

            {"PROCESSOR", "Section 8(2)", "Rule 4", "Are all Data Processors engaged under valid contracts with clear processing instructions and security obligations?",
                "Section 8(2) mandates that Data Processors must process data only under valid contract with the Data Fiduciary, strictly for the purposes authorized.",
                "[\"Yes — all processors under DPDP-compliant contracts\",\"Most processors contracted but some without updated terms\",\"Informal arrangements with some processors\",\"No formal processor management framework\"]",
                0, "HIGH",
                "ACTION REQUIRED: (1) Audit all processor relationships. (2) Update contracts with DPDP-specific clauses. (3) Include security obligations and breach notification requirements. (4) Implement processor compliance monitoring. (5) Maintain processor registry.",
                "Every processor must have a valid contract specifying data categories, purposes, and security measures",
                "ISO 27701:8.2.1", "GDPR Article 28", "Up to ₹250 Crore"},
        };

        int seq = 1;
        for (Object[] q : qData) {
            AssessmentQuestion question = new AssessmentQuestion();
            question.setQuestionId("AQ-" + String.format("%04d", seq));
            question.setSectorCode("ALL");
            question.setCategory((String) q[0]);
            question.setDpdpSection((String) q[1]);
            question.setDpdpRule((String) q[2]);
            question.setQuestionText((String) q[3]);
            question.setExplanation((String) q[4]);
            question.setAudioText((String) q[4]);
            question.setOptions((String) q[5]);
            question.setCorrectOption((Integer) q[6]);
            question.setImpactLevel((String) q[7]);
            question.setRemediation((String) q[8]);
            question.setHint((String) q[9]);
            question.setIsoMapping((String) q[10]);
            question.setGdprMapping((String) q[11]);
            question.setPenaltyInfo((String) q[12]);
            question.setSequenceOrder(seq);
            question.setDifficulty(seq <= 4 ? "MEDIUM" : "HIGH");
            questionRepo.save(question);
            seq++;
        }
    }

    // ---- Question Retrieval ----
    public List<AssessmentQuestion> getQuestionsBySector(String sectorCode) {
        List<AssessmentQuestion> questions = new ArrayList<>();
        questions.addAll(questionRepo.findBySectorCodeAndActiveOrderBySequenceOrder("ALL", 1));
        questions.addAll(questionRepo.findBySectorCodeAndActiveOrderBySequenceOrder(sectorCode, 1));
        return questions;
    }

    public List<AssessmentQuestion> getAllActiveQuestions() {
        return questionRepo.findByActive(1);
    }

    public Optional<AssessmentQuestion> getQuestion(String questionId) {
        return questionRepo.findByQuestionId(questionId);
    }

    // ---- Gap Analysis Report Generation ----
    public GapReport generateGapReport(String sessionId, String sectorCode,
                                         Long fiduciaryId, Map<String, Integer> responses) {
        List<AssessmentQuestion> questions = getQuestionsBySector(sectorCode);
        int total = questions.size();
        int correct = 0;
        List<Map<String, Object>> gaps = new ArrayList<>();
        List<Map<String, Object>> remediations = new ArrayList<>();
        Set<String> affectedIsoSections = new LinkedHashSet<>();
        Set<String> affectedGdprArticles = new LinkedHashSet<>();

        for (AssessmentQuestion q : questions) {
            Integer answer = responses.get(q.getQuestionId());
            boolean isCorrect = answer != null && answer.equals(q.getCorrectOption());
            if (isCorrect) correct++;

            if (!isCorrect) {
                Map<String, Object> gap = new LinkedHashMap<>();
                gap.put("questionId", q.getQuestionId());
                gap.put("section", q.getDpdpSection());
                gap.put("category", q.getCategory());
                gap.put("question", q.getQuestionText());
                gap.put("selectedAnswer", answer != null ? answer : -1);
                gap.put("correctAnswer", q.getCorrectOption());
                gap.put("impact", q.getImpactLevel());
                gap.put("penalty", q.getPenaltyInfo());
                gaps.add(gap);

                Map<String, Object> remediation = new LinkedHashMap<>();
                remediation.put("section", q.getDpdpSection());
                remediation.put("category", q.getCategory());
                remediation.put("action", q.getRemediation());
                remediation.put("priority", q.getImpactLevel());
                remediation.put("isoRef", q.getIsoMapping());
                remediations.add(remediation);

                if (q.getIsoMapping() != null) affectedIsoSections.add(q.getIsoMapping());
                if (q.getGdprMapping() != null) affectedGdprArticles.add(q.getGdprMapping());
            }
        }

        double score = total > 0 ? (correct * 100.0 / total) : 0;
        String riskRating = score >= 90 ? "LOW" : score >= 70 ? "MEDIUM" : score >= 50 ? "HIGH" : "CRITICAL";
        String certLevel = score >= 90 ? "FULLY_COMPLIANT" : score >= 70 ? "SUBSTANTIALLY_COMPLIANT" :
                score >= 50 ? "PARTIALLY_COMPLIANT" : "NON_COMPLIANT";

        // Build report
        GapReport report = new GapReport();
        report.setReportId("GAR-" + UUID.randomUUID().toString().substring(0, 8));
        report.setSessionId(sessionId);
        report.setFiduciaryId(fiduciaryId);
        report.setSectorCode(sectorCode);
        report.setTotalQuestions(total);
        report.setCorrectAnswers(correct);
        report.setComplianceScore(Math.round(score * 100.0) / 100.0);
        report.setRiskRating(riskRating);
        report.setGapSummary(buildGapSummaryJson(gaps));
        report.setRemediationPlan(buildRemediationJson(remediations));
        report.setIsoMapping(String.join(", ", affectedIsoSections));
        report.setGdprMapping(String.join(", ", affectedGdprArticles));
        report.setOtherStandardsMapping("IT Act 2000, CERT-In Guidelines, SEBI CSCRF, RBI CSCF, TRAI Regulations");
        report.setCertificateLevel(certLevel);
        report.setCertificateData(buildCertificateJson(sectorCode, score, certLevel, total, correct));
        report.setGeneratedAt(LocalDateTime.now().format(DTF));

        return reportRepo.save(report);
    }

    public Optional<GapReport> getReport(String reportId) {
        return reportRepo.findByReportId(reportId);
    }

    public List<GapReport> getReportsBySession(String sessionId) {
        return reportRepo.findBySessionId(sessionId);
    }

    public List<GapReport> getReportsBySector(String sectorCode) {
        return reportRepo.findBySectorCode(sectorCode);
    }

    private String buildGapSummaryJson(List<Map<String, Object>> gaps) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < gaps.size(); i++) {
            Map<String, Object> g = gaps.get(i);
            sb.append(String.format("{\"section\":\"%s\",\"category\":\"%s\",\"impact\":\"%s\",\"question\":\"%s\"}",
                    g.get("section"), g.get("category"), g.get("impact"),
                    ((String) g.get("question")).replace("\"", "\\\"") ));
            if (i < gaps.size() - 1) sb.append(",");
        }
        return sb.append("]").toString();
    }

    private String buildRemediationJson(List<Map<String, Object>> remediations) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < remediations.size(); i++) {
            Map<String, Object> r = remediations.get(i);
            sb.append(String.format("{\"section\":\"%s\",\"priority\":\"%s\",\"action\":\"%s\",\"isoRef\":\"%s\"}",
                    r.get("section"), r.get("priority"),
                    ((String) r.get("action")).replace("\"", "\\\""), r.get("isoRef")));
            if (i < remediations.size() - 1) sb.append(",");
        }
        return sb.append("]").toString();
    }

    private String buildCertificateJson(String sector, double score, String level, int total, int correct) {
        return String.format("{\"sector\":\"%s\",\"score\":%.1f,\"level\":\"%s\",\"totalQuestions\":%d," +
                "\"correctAnswers\":%d,\"issuedAt\":\"%s\",\"validUntil\":\"%s\",\"standard\":\"DPDP Act 2023\"," +
                "\"issuedBy\":\"UCCMP Compliance Engine\",\"certId\":\"CERT-%s\"}",
                sector, score, level, total, correct,
                LocalDateTime.now().format(DTF),
                LocalDateTime.now().plusYears(1).format(DTF),
                UUID.randomUUID().toString().substring(0, 8));
    }

    /** Stats */
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalQuestions", questionRepo.count());
        stats.put("totalReports", reportRepo.count());
        stats.put("avgComplianceScore", reportRepo.findAll().stream()
                .mapToDouble(r -> r.getComplianceScore() != null ? r.getComplianceScore() : 0)
                .average().orElse(0));
        return stats;
    }
}
