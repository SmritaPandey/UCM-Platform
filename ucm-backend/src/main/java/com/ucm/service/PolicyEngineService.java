package com.ucm.service;

import com.ucm.model.Policy;
import com.ucm.repository.PolicyRepository;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Policy Engine — ISO-based Policy Lifecycle Management
 * Auto-seeds DPDP Act 2023 preset policies for all 17+ sectors.
 * Supports Draft→Review→Approved→Published→Retired lifecycle.
 * Policies have parameterized + formatted (Deloitte/EY/KPMG grade) content.
 */
@Service
public class PolicyEngineService {

    private final PolicyRepository policyRepo;
    private static final DateTimeFormatter DTF = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public PolicyEngineService(PolicyRepository policyRepo) {
        this.policyRepo = policyRepo;
    }

    @PostConstruct
    public void seedPolicies() {
        if (policyRepo.count() > 0) return;
        seedAllPolicies();
    }

    private void seedAllPolicies() {
        int seq = 1;
        // 1 — Consent Collection
        seq = seed(seq, "ALL", "CONSENT", "Section 6", "ISO 27701:7.2.3", "Consent Collection Policy",
            "Organization SHALL obtain {CONSENT_TYPE} consent from {DATA_PRINCIPAL} before processing {DATA_CATEGORY} for {PURPOSE}. Consent must be free, specific, informed, unconditional, and unambiguous as per DPDP Act Section 6.",
            "1. PURPOSE\n1.1 This policy establishes the framework for obtaining lawful consent from Data Principals prior to processing their personal data.\n1.2 It ensures compliance with Section 6 of the DPDP Act, 2023.\n\n2. SCOPE\n2.1 Applicable to all business units, departments, and third-party processors.\n\n3. POLICY STATEMENT\n3.1 Consent shall be obtained in clear, plain language.\n3.2 Consent must be specific to each processing purpose.\n3.3 Pre-ticked boxes and bundled consent are prohibited.\n3.4 Consent shall be recorded with timestamp and digital evidence.\n\n4. CONTROLS\n4.1 Multi-channel consent capture (text, voice, digital).\n4.2 Dark pattern prevention mechanisms.\n4.3 Consent artifact generation with hash-chain integrity.",
            "PROC-1: Identify all data processing activities requiring consent.\nPROC-2: Design consent forms in clear, plain language for each processing purpose.\nPROC-3: Implement multi-channel capture (web forms, mobile apps, voice IVR, kiosk).\nPROC-4: Generate SHA-256 hashed consent artifacts with timestamps.\nPROC-5: Store consent records in immutable audit-logged database.\nPROC-6: Implement automated consent expiry notifications (30-day advance).\nPROC-7: Provide single-click consent withdrawal mechanism.\nPROC-8: Conduct quarterly consent process audits.\nPROC-9: Train all staff on consent management procedures annually.\nPROC-10: Report consent metrics to DPO monthly.",
            "CTRL-1: Consent Management Platform (CMP) with role-based access.\nCTRL-2: Dark pattern detection — no pre-ticked boxes, no bundled consent.\nCTRL-3: Digital signature / OTP verification for consent authentication.\nCTRL-4: Consent artifact hash-chain for tamper-evident integrity.\nCTRL-5: Automated consent validity checks before data processing.\nCTRL-6: Real-time consent status dashboard for DPO.\nCTRL-7: Consent withdrawal workflow with SLA tracking.\nCTRL-8: Third-party processor consent propagation mechanism.",
            "MET-1: Consent capture rate — % of data subjects with valid consent ≥ 98%.\nMET-2: Consent artifact integrity — 0 tampered artifacts per audit cycle.\nMET-3: Average consent capture time < 120 seconds.\nMET-4: Consent withdrawal processing time < 48 hours.\nMET-5: Dark pattern incidents — 0 per quarter.\nMET-6: Staff training completion rate ≥ 95%.\nMET-7: Consent audit findings — 0 critical, < 3 medium per quarter.", "HIGH");

        // 2 — Privacy Notice
        seq = seed(seq, "ALL", "NOTICE", "Section 5", "ISO 27701:7.3.2", "Privacy Notice Policy",
            "Organization SHALL provide a clear notice to {DATA_PRINCIPAL} in {LANGUAGE} detailing: purpose of processing, categories of data, rights available, DPO contact, and grievance mechanism before or at the time of collecting {DATA_CATEGORY}.",
            "1. PURPOSE\n1.1 This policy mandates provision of privacy notices compliant with DPDP Section 5.\n\n2. NOTICE REQUIREMENTS\n2.1 Notices must be in clear, plain language available in all 22 scheduled languages.\n2.2 Must include: processing purposes, data categories, retention periods, rights, grievance mechanism.\n2.3 Must be provided before or at the time of data collection.\n\n3. ACCESSIBILITY\n3.1 Notices must be available in text and audio formats.\n3.2 Low-literacy and voice-first modes must be supported.",
            "PROC-1: Draft privacy notices for each processing activity.\nPROC-2: Translate notices into all 22 scheduled Indian languages.\nPROC-3: Implement layered notice approach (short + detailed).\nPROC-4: Integrate notices at all data collection touchpoints.\nPROC-5: Create audio/voice versions for accessibility.\nPROC-6: Review and update notices upon any processing change.\nPROC-7: Obtain legal review before publication.\nPROC-8: Maintain version history of all notice changes.",
            "CTRL-1: Centralized notice management system.\nCTRL-2: Mandatory notice presentation before data collection.\nCTRL-3: Multi-language support with professional translation.\nCTRL-4: Accessibility compliance (WCAG 2.1 AA, audio formats).\nCTRL-5: Notice versioning with change-tracking.\nCTRL-6: User acknowledgment logging.",
            "MET-1: Notice presentation rate ≥ 100% before data collection.\nMET-2: Language coverage — all 22 scheduled languages.\nMET-3: Notice readability score ≥ Grade 8 (Flesch-Kincaid).\nMET-4: Notice update turnaround < 5 business days.\nMET-5: User acknowledgment rate ≥ 99%.", "HIGH");

        // 3 — Data Principal Rights
        seq = seed(seq, "ALL", "RIGHTS", "Section 11", "ISO 27701:7.3.5", "Data Principal Rights Policy",
            "Organization SHALL facilitate {DATA_PRINCIPAL}'s rights to access, correct, erase, and withdraw consent for {DATA_CATEGORY} within {SLA_DAYS} working days per DPDP Section 11.",
            "1. PURPOSE\n1.1 This policy ensures Data Principals can exercise their rights under DPDP Section 11.\n\n2. RIGHTS COVERED\n2.1 Right of Access — obtain summary of personal data processed.\n2.2 Right of Correction — correct inaccurate data.\n2.3 Right of Erasure — request deletion when consent withdrawn.\n2.4 Right to Withdraw Consent — revoke at any time.\n2.5 Right to Grievance — file complaints with DPO.\n\n3. RESPONSE SLA\n3.1 All requests must be acknowledged within 48 hours.\n3.2 Fulfillment within 30 calendar days.",
            "PROC-1: Establish a Data Subject Access Request (DSAR) portal.\nPROC-2: Implement identity verification for requestors.\nPROC-3: Route requests automatically to relevant data custodians.\nPROC-4: Track SLA compliance with automated escalation.\nPROC-5: Generate fulfillment reports for each request.\nPROC-6: Implement secure data delivery mechanisms.\nPROC-7: Log all actions for audit trail.\nPROC-8: Conduct quarterly DSAR process reviews.",
            "CTRL-1: DSAR management system with role-based workflow.\nCTRL-2: Identity verification (KYC/Aadhaar/OTP) before processing.\nCTRL-3: Automated SLA tracking with escalation triggers.\nCTRL-4: Secure data delivery via encrypted channels.\nCTRL-5: Complete audit trail of all DSAR actions.\nCTRL-6: Right to erasure — cascaded deletion across all systems.",
            "MET-1: DSAR acknowledgment within 48 hours — 100%.\nMET-2: DSAR fulfillment within 30 days ≥ 95%.\nMET-3: Average DSAR resolution time < 15 days.\nMET-4: DSAR satisfaction score ≥ 4.0/5.0.\nMET-5: Zero SLA breaches per quarter.", "HIGH");

        // 4 — Data Breach Response
        seq = seed(seq, "ALL", "BREACH", "Section 8(6)", "ISO 27701:6.13", "Data Breach Response Policy",
            "Organization SHALL notify the DPDP Board and affected {DATA_PRINCIPAL}(s) within {NOTIFICATION_HOURS} hours of discovering a personal data breach involving {DATA_CATEGORY} per DPDP Section 8(6).",
            "1. PURPOSE\n1.1 This policy establishes the framework for data breach detection, notification, and response.\n\n2. NOTIFICATION REQUIREMENTS\n2.1 DPDP Board must be notified within 72 hours.\n2.2 Affected Data Principals must be notified without undue delay.\n2.3 Notification must include: nature of breach, data affected, measures taken, remediation steps.\n\n3. INCIDENT RESPONSE\n3.1 Immediate containment of affected systems.\n3.2 Root cause analysis within 7 days.\n3.3 Post-incident report to DPO within 14 days.",
            "PROC-1: Implement 24/7 security monitoring and detection.\nPROC-2: Activate incident response team upon breach detection.\nPROC-3: Contain the breach — isolate affected systems.\nPROC-4: Assess scope — identify affected data and principals.\nPROC-5: Notify DPDP Board within 72 hours.\nPROC-6: Notify affected Data Principals without undue delay.\nPROC-7: Conduct root cause analysis within 7 days.\nPROC-8: Implement remediation measures.\nPROC-9: Prepare post-incident report within 14 days.\nPROC-10: Conduct lessons-learned review and update controls.",
            "CTRL-1: SIEM/SOC for 24/7 monitoring.\nCTRL-2: Incident Response Plan (IRP) with defined roles.\nCTRL-3: Breach notification templates pre-approved by legal.\nCTRL-4: Automated breach severity classification.\nCTRL-5: Forensic investigation capability.\nCTRL-6: Communication channels for stakeholder notification.\nCTRL-7: Annual breach simulation/tabletop exercises.",
            "MET-1: Mean time to detect (MTTD) < 4 hours.\nMET-2: Mean time to contain (MTTC) < 24 hours.\nMET-3: DPDP Board notification within 72 hours — 100%.\nMET-4: Data Principal notification within 96 hours ≥ 95%.\nMET-5: Root cause analysis completion within 7 days ≥ 100%.\nMET-6: Annual tabletop exercises conducted — ≥ 2.", "HIGH");

        // 5 — Child Data Protection
        seq = seed(seq, "ALL", "CHILD_PROTECTION", "Section 9", "ISO 27701:7.4.5", "Child Data Protection Policy",
            "Organization SHALL NOT process personal data of children under {AGE_THRESHOLD} years without verifiable consent from {GUARDIAN}. Behavioral monitoring and targeted advertising directed at children is prohibited per DPDP Section 9.",
            "1. PURPOSE\n1.1 This policy protects the personal data of children as defined under DPDP Section 9.\n\n2. AGE VERIFICATION\n2.1 Mandatory age verification mechanisms before data collection.\n2.2 Verifiable parental/guardian consent for minors under 18 years.\n\n3. PROHIBITIONS\n3.1 No behavioral tracking or profiling of children.\n3.2 No targeted advertising directed at children.\n3.3 No processing that may cause harm to the child.\n\n4. GUARDIAN CONSENT\n4.1 Digital verification of guardian identity.\n4.2 Separate consent record for each child.",
            "PROC-1: Implement age-gate mechanism at all entry points.\nPROC-2: Verify guardian identity via KYC/Aadhaar.\nPROC-3: Obtain separate, verifiable guardian consent per child.\nPROC-4: Flag and isolate all child data in processing systems.\nPROC-5: Disable behavioral tracking for identified minors.\nPROC-6: Block targeted advertising to minor accounts.\nPROC-7: Conduct annual child data audit.\nPROC-8: Provide guardian dashboard for consent management.",
            "CTRL-1: Age verification gateway (mandatory, non-bypassable).\nCTRL-2: Guardian identity verification (multi-factor).\nCTRL-3: Child data classification and tagging system.\nCTRL-4: Behavioral tracking kill-switch for minor accounts.\nCTRL-5: Advertising platform integration to exclude minors.\nCTRL-6: Periodic age re-verification mechanism.",
            "MET-1: Age verification coverage — 100% of new registrations.\nMET-2: Guardian consent verification rate ≥ 100%.\nMET-3: Behavioral tracking incidents on minors — 0.\nMET-4: Targeted ads served to minors — 0.\nMET-5: Annual child data audit completion — 100%.", "HIGH");

        // 6 — Data Retention & Erasure
        seq = seed(seq, "ALL", "RETENTION", "Section 8(7)", "ISO 27701:7.4.7", "Data Retention & Erasure Policy",
            "Organization SHALL retain {DATA_CATEGORY} only for the period necessary to fulfill {PURPOSE}. Data SHALL be erased within {RETENTION_DAYS} days after purpose fulfillment or consent withdrawal.",
            "1. PURPOSE\n1.1 This policy governs retention periods and erasure of personal data per DPDP Section 8(7).\n\n2. RETENTION SCHEDULE\n2.1 Sector-specific retention periods apply.\n2.2 Data shall not be retained longer than necessary for the stated purpose.\n\n3. ERASURE\n3.1 Automatic erasure upon consent withdrawal (within 30 days).\n3.2 Annual review of retained data against active consents.\n3.3 Secure destruction including backups within 90 days.",
            "PROC-1: Define retention schedules per data category and sector.\nPROC-2: Implement automated retention expiry tracking.\nPROC-3: Send 30-day advance deletion warnings to data custodians.\nPROC-4: Execute secure erasure (NIST 800-88 compliant).\nPROC-5: Verify erasure across all systems including backups.\nPROC-6: Generate erasure certificates.\nPROC-7: Conduct annual retention schedule reviews.\nPROC-8: Maintain erasure audit log.",
            "CTRL-1: Automated retention lifecycle management system.\nCTRL-2: Data classification with retention tags.\nCTRL-3: Secure erasure tools (NIST 800-88 compliant).\nCTRL-4: Cross-system erasure verification.\nCTRL-5: Backup erasure within 90-day window.\nCTRL-6: Erasure certificate generation and archival.",
            "MET-1: Data retained beyond schedule — 0 instances.\nMET-2: Erasure completion within 30 days of trigger ≥ 95%.\nMET-3: Backup erasure within 90 days — 100%.\nMET-4: Erasure certificate generation rate — 100%.\nMET-5: Annual retention review completion — 100%.", "HIGH");

        // 7 — Cross-Border Transfer
        seq = seed(seq, "ALL", "CROSS_BORDER", "Section 16", "ISO 27701:7.5.2", "Cross-Border Data Transfer Policy",
            "Organization SHALL transfer personal data of {DATA_PRINCIPAL} outside India only to jurisdictions approved by the Central Government per DPDP Section 16. Risk assessment mandatory for {DATA_CATEGORY}.",
            "1. PURPOSE\n1.1 This policy governs international transfers of personal data under DPDP Section 16.\n\n2. TRANSFER CONDITIONS\n2.1 Transfers only to approved jurisdictions per Central Government notification.\n2.2 Mandatory risk assessment before each transfer.\n2.3 Adequacy evaluation of destination country's data protection framework.\n\n3. SAFEGUARDS\n3.1 Standard contractual clauses required.\n3.2 End-to-end encryption during transfer.\n3.3 Transfer logging with audit trail.",
            "PROC-1: Maintain approved jurisdiction whitelist.\nPROC-2: Conduct Transfer Impact Assessment (TIA) for each transfer.\nPROC-3: Execute Standard Contractual Clauses (SCCs) with recipients.\nPROC-4: Implement end-to-end encryption for cross-border transfers.\nPROC-5: Log all transfers with metadata (source, destination, volume).\nPROC-6: Review SCCs annually for adequacy.\nPROC-7: Monitor jurisdiction approval status changes.\nPROC-8: Report transfer volumes to DPO quarterly.",
            "CTRL-1: Jurisdiction whitelist gateway — blocks unapproved transfers.\nCTRL-2: TIA completion gate — mandatory before first transfer.\nCTRL-3: SCC management system with expiry tracking.\nCTRL-4: End-to-end encryption (TLS 1.3 minimum).\nCTRL-5: Transfer logging and monitoring dashboard.\nCTRL-6: Data localization compliance checks.",
            "MET-1: Transfers to unapproved jurisdictions — 0.\nMET-2: TIA completion rate before transfer — 100%.\nMET-3: SCC coverage for all cross-border recipients — 100%.\nMET-4: Encryption compliance — 100%.\nMET-5: Transfer audit log completeness ≥ 99%.", "HIGH");

        // 8 — Data Fiduciary Obligations
        seq = seed(seq, "ALL", "OBLIGATION", "Section 8", "ISO 27701:6.2", "Data Fiduciary Obligations Policy",
            "Organization as Data Fiduciary SHALL implement appropriate technical and organizational measures to ensure compliance with DPDP Act provisions for processing {DATA_CATEGORY} of {DATA_PRINCIPAL}.",
            "1. PURPOSE\n1.1 This policy ensures fiduciary obligations under DPDP Section 8 are fulfilled.\n\n2. OBLIGATIONS\n2.1 Lawfulness of processing — valid legal basis required.\n2.2 Purpose limitation — process only for stated purposes.\n2.3 Data minimization — collect only necessary data.\n2.4 Accuracy — maintain accurate and up-to-date data.\n2.5 Security — implement appropriate security safeguards.\n\n3. DPO APPOINTMENT\n3.1 Significant Data Fiduciaries must appoint a DPO.\n3.2 DPO contact details must be published.",
            "PROC-1: Maintain Processing Activity Register (ROPA).\nPROC-2: Validate legal basis for each processing activity.\nPROC-3: Implement purpose limitation checks in data pipelines.\nPROC-4: Conduct Data Protection Impact Assessments (DPIAs).\nPROC-5: Appoint DPO and publish contact details.\nPROC-6: Implement data accuracy verification procedures.\nPROC-7: Conduct annual compliance self-assessments.\nPROC-8: Submit compliance reports to DPDP Board as required.",
            "CTRL-1: ROPA — Register of Processing Activities.\nCTRL-2: Legal basis validation engine.\nCTRL-3: Purpose limitation enforcement in ETL/data pipelines.\nCTRL-4: DPIA framework with risk scoring.\nCTRL-5: DPO office with direct board reporting line.\nCTRL-6: Data quality monitoring system.\nCTRL-7: Annual compliance certification process.",
            "MET-1: ROPA completeness — 100% of processing activities documented.\nMET-2: DPIA completion for high-risk processing — 100%.\nMET-3: DPO query resolution within SLA ≥ 95%.\nMET-4: Data accuracy score ≥ 97%.\nMET-5: Annual compliance report submitted on time — 100%.", "HIGH");

        // 9 — BFSI
        seq = seed(seq, "BFSI", "SECTOR_SPECIFIC", "Section 8", "ISO 27701:A.7", "BFSI Data Processing Policy",
            "Financial institutions SHALL process {DATA_CATEGORY} including KYC, transaction, credit data strictly within consent scope. RBI/SEBI/IRDAI regulations apply additionally.",
            "1. PURPOSE\n1.1 Sector-specific policy for Banking, Financial Services & Insurance.\n\n2. ADDITIONAL REQUIREMENTS\n2.1 Compliance with RBI Master Direction on KYC.\n2.2 SEBI circular compliance for capital market data.\n2.3 IRDAI guidelines for insurance policyholder data.\n\n3. DATA CATEGORIES\n3.1 Financial records, KYC data, credit scores, transaction history.\n3.2 Enhanced protection for credit bureau data.",
            "PROC-1: Map all financial data flows against RBI/SEBI/IRDAI mandates.\nPROC-2: Implement granular consent for KYC vs transaction vs credit data.\nPROC-3: Integrate with RBI Account Aggregator framework.\nPROC-4: Implement PCI-DSS compliant payment data handling.\nPROC-5: Restrict credit bureau data access to authorized purposes.\nPROC-6: Conduct quarterly regulatory compliance reviews.\nPROC-7: Train staff on sector-specific data handling requirements.\nPROC-8: Report to regulators per mandated timelines.",
            "CTRL-1: Regulatory compliance mapping matrix (RBI + SEBI + IRDAI + DPDP).\nCTRL-2: Account Aggregator integration with consent flow.\nCTRL-3: PCI-DSS Level 1 certification.\nCTRL-4: Credit bureau access control with purpose validation.\nCTRL-5: Transaction data encryption at rest and in transit.\nCTRL-6: Segregated KYC data storage with enhanced access controls.",
            "MET-1: Regulatory finding count — 0 critical per audit.\nMET-2: PCI-DSS compliance score — 100%.\nMET-3: KYC consent coverage ≥ 99.5%.\nMET-4: Credit data access with valid purpose — 100%.\nMET-5: Regulatory report submission on time — 100%.", "MEDIUM");

        // 10 — Healthcare
        seq = seed(seq, "HEALTHCARE", "SECTOR_SPECIFIC", "Section 8", "ISO 27799", "Healthcare Data Protection Policy",
            "Healthcare providers SHALL process health data of {DATA_PRINCIPAL} with explicit consent. Electronic Health Records subject to DPDP + ABDM guidelines.",
            "1. PURPOSE\n1.1 Policy for protection of health data per DPDP Act and ABDM framework.\n\n2. HEALTH DATA REQUIREMENTS\n2.1 Explicit consent for all health record processing.\n2.2 Integration with ABHA (Ayushman Bharat Health Account).\n2.3 Compliance with NMC telemedicine guidelines.\n\n3. SENSITIVE DATA\n3.1 Medical records, diagnostic reports, treatment history.\n3.2 Genetic data, biometric health markers.\n3.3 Mental health records — enhanced privacy controls.",
            "PROC-1: Obtain explicit consent before accessing health records.\nPROC-2: Integrate with ABHA for health data exchange.\nPROC-3: Implement role-based access for clinical vs administrative staff.\nPROC-4: Encrypt all health records at rest (AES-256).\nPROC-5: Implement break-glass procedure for emergency access.\nPROC-6: Conduct health data privacy impact assessments.\nPROC-7: Train healthcare staff on DPDP + ABDM requirements.\nPROC-8: Implement patient portal for data access requests.",
            "CTRL-1: ABDM Health Information Exchange (HIE) integration.\nCTRL-2: Role-based access with clinical context validation.\nCTRL-3: AES-256 encryption for all health records.\nCTRL-4: Break-glass access with mandatory post-access justification.\nCTRL-5: Health data de-identification for research use.\nCTRL-6: Patient consent preference center.\nCTRL-7: NMC telemedicine compliance checks.",
            "MET-1: Explicit consent for health data — 100%.\nMET-2: ABHA integration coverage ≥ 90%.\nMET-3: Unauthorized health record access — 0 incidents.\nMET-4: Break-glass justification completion — 100%.\nMET-5: Health staff privacy training — 100% annually.", "MEDIUM");

        // 11 — Telecom
        seq = seed(seq, "TELECOM", "SECTOR_SPECIFIC", "Section 8", "ISO 27701:A.7", "Telecom Subscriber Data Policy",
            "Telecom operators SHALL protect subscriber data including CDR, location, usage patterns per DPDP + TRAI regulations.",
            "1. PURPOSE\n1.1 Policy for telecom subscriber data protection.\n\n2. TRAI COMPLIANCE\n2.1 Compliance with TRAI privacy regulations.\n2.2 CDR data handling and retention rules.\n2.3 Location data protection and consent.\n\n3. SUBSCRIBER RIGHTS\n3.1 Data portability for number portability.\n3.2 Consent management for VAS services.\n3.3 Opt-out from promotional communications.",
            "PROC-1: Classify CDR, location, and usage data per TRAI categories.\nPROC-2: Obtain separate consent for VAS services.\nPROC-3: Implement DND/opt-out for promotional communications.\nPROC-4: Restrict location data access to authorized services.\nPROC-5: Support MNP data portability requirements.\nPROC-6: Conduct TRAI compliance audits quarterly.",
            "CTRL-1: CDR data access controls with purpose validation.\nCTRL-2: Location data anonymization for analytics.\nCTRL-3: DND registry integration.\nCTRL-4: VAS consent management system.\nCTRL-5: TRAI compliance monitoring dashboard.\nCTRL-6: Subscriber data portability engine.",
            "MET-1: DND compliance — 100%.\nMET-2: Location data consent coverage ≥ 99%.\nMET-3: CDR access with valid purpose — 100%.\nMET-4: VAS consent rate ≥ 98%.\nMET-5: TRAI audit findings — 0 critical.", "MEDIUM");

        // 12 — E-Commerce
        seq = seed(seq, "ECOMMERCE", "SECTOR_SPECIFIC", "Section 8", "ISO 27701:A.7", "E-Commerce Data Policy",
            "E-commerce platforms SHALL protect consumer data including purchase history, payment data, behavioral data per DPDP + Consumer Protection Act.",
            "1. PURPOSE\n1.1 Policy for e-commerce consumer data protection.\n\n2. REQUIREMENTS\n2.1 Separate consent for marketing vs transactional data.\n2.2 Right to delete purchase history.\n2.3 No dark patterns in consent interfaces.\n\n3. PAYMENT DATA\n3.1 PCI-DSS compliance mandatory.\n3.2 Tokenization of card data.\n3.3 Consent for storing payment instruments.",
            "PROC-1: Implement granular consent for marketing vs transactional data.\nPROC-2: Provide purchase history deletion capability.\nPROC-3: Deploy dark pattern detection on all consent UIs.\nPROC-4: Tokenize payment card data via PCI-DSS gateway.\nPROC-5: Obtain explicit consent for storing payment instruments.\nPROC-6: Conduct CPA compliance reviews quarterly.",
            "CTRL-1: Granular consent management for data categories.\nCTRL-2: Purchase history deletion workflow.\nCTRL-3: Dark pattern detection and prevention system.\nCTRL-4: PCI-DSS Level 1 certified payment gateway.\nCTRL-5: Payment tokenization engine.\nCTRL-6: Consumer Protection Act compliance checks.",
            "MET-1: Marketing consent separate from transactional — 100%.\nMET-2: Purchase deletion requests fulfilled within 30 days ≥ 95%.\nMET-3: Dark pattern incidents — 0.\nMET-4: PCI-DSS compliance — 100%.\nMET-5: Stored payment consent — 100%.", "MEDIUM");

        // 13 — Government
        seq = seed(seq, "GOVERNMENT", "SECTOR_SPECIFIC", "Section 8", "ISO 27701:A.7", "Government Data Processing Policy",
            "Government entities SHALL process citizen data under legitimate state purposes per DPDP Section 7. Aadhaar and welfare data subject to additional protections.",
            "1. PURPOSE\n1.1 Policy for government processing of citizen data.\n\n2. LEGITIMATE STATE PURPOSES\n2.1 Processing permitted under Section 7 for sovereignty, state security.\n2.2 Subsidy/benefit disbursement.\n2.3 License/permit issuance.\n\n3. AADHAAR DATA\n3.1 Aadhaar Act provisions apply additionally.\n3.2 Minimal data collection — virtual ID preferred.\n3.3 Masked Aadhaar for non-essential verifications.",
            "PROC-1: Document legitimate state purpose for each processing activity.\nPROC-2: Implement virtual ID / masked Aadhaar preference.\nPROC-3: Minimize data collection to essential fields only.\nPROC-4: Secure welfare beneficiary data with encryption.\nPROC-5: Implement citizen grievance portal.\nPROC-6: Conduct annual government data audit per CIC guidelines.",
            "CTRL-1: Legitimate purpose documentation and validation.\nCTRL-2: Aadhaar virtual ID gateway preference.\nCTRL-3: Data minimization checks in government forms.\nCTRL-4: Welfare data encryption (AES-256).\nCTRL-5: Citizen data access portal (RTI + DPDP).\nCTRL-6: CIC/CAG audit readiness controls.",
            "MET-1: Legitimate purpose documented — 100% of processing.\nMET-2: Virtual ID usage ≥ 80% of Aadhaar verifications.\nMET-3: Citizen grievance resolution within 30 days ≥ 90%.\nMET-4: Data minimization compliance ≥ 95%.\nMET-5: Annual audit completion — 100%.", "MEDIUM");

        // 14 — Education
        seed(seq, "EDUCATION", "SECTOR_SPECIFIC", "Section 9", "ISO 27701:A.7", "Education Sector Data Policy",
            "Educational institutions SHALL protect student data with special provisions for minors under {AGE_THRESHOLD}. Academic records subject to DPDP + UGC/AICTE guidelines.",
            "1. PURPOSE\n1.1 Policy for protection of student data in educational institutions.\n\n2. STUDENT DATA\n2.1 Academic records, attendance, assessment data.\n2.2 Health records maintained by institutions.\n2.3 Behavioral and disciplinary records.\n\n3. MINOR PROTECTIONS\n3.1 Parental consent for students under 18.\n3.2 No behavioral profiling of minors.\n3.3 Restricted data sharing with third parties.",
            "PROC-1: Obtain parental consent for all students under 18.\nPROC-2: Classify student records per UGC/AICTE categories.\nPROC-3: Restrict behavioral profiling of minor students.\nPROC-4: Implement access controls for student health records.\nPROC-5: Control third-party data sharing agreements.\nPROC-6: Provide parent/guardian dashboard for consent management.\nPROC-7: Train faculty on student data privacy annually.",
            "CTRL-1: Parental consent verification (mandatory for minors).\nCTRL-2: Student data classification system.\nCTRL-3: Behavioral profiling prohibition for minors.\nCTRL-4: Health record enhanced access controls.\nCTRL-5: Third-party data sharing agreement register.\nCTRL-6: Faculty privacy training tracking.",
            "MET-1: Parental consent for minors — 100%.\nMET-2: Student data classification coverage — 100%.\nMET-3: Behavioral profiling of minors — 0 incidents.\nMET-4: Faculty privacy training completion ≥ 95%.\nMET-5: Third-party sharing agreements — 100% coverage.", "MEDIUM");
    }

    private int seed(int seq, String sector, String category, String dpdpSection, String isoRef, String title,
                     String parameterized, String formatted, String procedures, String controls, String metrics, String risk) {
        Policy p = new Policy();
        p.setPolicyId("POL-" + String.format("%04d", seq));
        p.setSectorCode(sector);
        p.setCategory(category);
        p.setDpdpSection(dpdpSection);
        p.setIsoReference(isoRef);
        p.setTitle(title);
        p.setContentParameterized(parameterized);
        p.setContentFormatted(formatted);
        p.setProcedures(procedures);
        p.setControls(controls);
        p.setMetrics(metrics);
        p.setStatus("PUBLISHED");
        p.setVersion(1);
        p.setRiskLevel(risk);
        p.setOwner("DPDP Compliance Team");
        p.setReviewer("DPO");
        p.setApprovedBy("CTO");
        p.setEffectiveDate(LocalDateTime.now().format(DTF));
        p.setReviewDate(LocalDateTime.now().plusYears(1).format(DTF));
        p.setCreatedAt(LocalDateTime.now().format(DTF));
        p.setUpdatedAt(LocalDateTime.now().format(DTF));
        policyRepo.save(p);
        return seq + 1;
    }


    // ---- CRUD ----
    public Policy create(Policy policy) {
        policy.setPolicyId("POL-" + UUID.randomUUID().toString().substring(0, 8));
        policy.setStatus("DRAFT");
        policy.setVersion(1);
        policy.setCreatedAt(LocalDateTime.now().format(DTF));
        policy.setUpdatedAt(policy.getCreatedAt());
        return policyRepo.save(policy);
    }

    public Policy update(String policyId, Policy updates) {
        Policy p = policyRepo.findByPolicyId(policyId)
                .orElseThrow(() -> new RuntimeException("Policy not found: " + policyId));
        if (updates.getTitle() != null) p.setTitle(updates.getTitle());
        if (updates.getDescription() != null) p.setDescription(updates.getDescription());
        if (updates.getContentParameterized() != null) p.setContentParameterized(updates.getContentParameterized());
        if (updates.getContentFormatted() != null) p.setContentFormatted(updates.getContentFormatted());
        if (updates.getProcedures() != null) p.setProcedures(updates.getProcedures());
        if (updates.getControls() != null) p.setControls(updates.getControls());
        if (updates.getMetrics() != null) p.setMetrics(updates.getMetrics());
        if (updates.getTags() != null) p.setTags(updates.getTags());
        p.setUpdatedAt(LocalDateTime.now().format(DTF));
        return policyRepo.save(p);
    }


    public void delete(String policyId) {
        Policy p = policyRepo.findByPolicyId(policyId)
                .orElseThrow(() -> new RuntimeException("Policy not found: " + policyId));
        p.setStatus("ARCHIVED");
        p.setUpdatedAt(LocalDateTime.now().format(DTF));
        policyRepo.save(p);
    }

    // ---- Lifecycle transitions ----
    public Policy submitForReview(String policyId) { return transition(policyId, "REVIEW"); }
    public Policy approve(String policyId, String approver) {
        Policy p = transition(policyId, "APPROVED");
        p.setApprovedBy(approver);
        return policyRepo.save(p);
    }
    public Policy publish(String policyId) {
        Policy p = transition(policyId, "PUBLISHED");
        p.setEffectiveDate(LocalDateTime.now().format(DTF));
        return policyRepo.save(p);
    }
    public Policy retire(String policyId) { return transition(policyId, "RETIRED"); }

    private Policy transition(String policyId, String newStatus) {
        Policy p = policyRepo.findByPolicyId(policyId)
                .orElseThrow(() -> new RuntimeException("Policy not found: " + policyId));
        p.setStatus(newStatus);
        p.setUpdatedAt(LocalDateTime.now().format(DTF));
        return policyRepo.save(p);
    }

    // ---- Queries ----
    public List<Policy> getAll() { return policyRepo.findAll(); }
    public Optional<Policy> getByPolicyId(String policyId) { return policyRepo.findByPolicyId(policyId); }
    public List<Policy> getBySector(String sectorCode) { return policyRepo.findBySectorCode(sectorCode); }
    public List<Policy> getByStatus(String status) { return policyRepo.findByStatus(status); }
    public List<Policy> getBySectorAndStatus(String sector, String status) { return policyRepo.findBySectorCodeAndStatus(sector, status); }
    public List<Policy> getByCategory(String category) { return policyRepo.findByCategory(category); }

    /** Get all applicable policies for a sector (sector-specific + ALL) */
    public List<Policy> getApplicablePolicies(String sectorCode) {
        List<Policy> results = new ArrayList<>();
        results.addAll(policyRepo.findBySectorCodeAndStatus("ALL", "PUBLISHED"));
        results.addAll(policyRepo.findBySectorCodeAndStatus(sectorCode, "PUBLISHED"));
        return results;
    }

    /** Dashboard stats */
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalPolicies", policyRepo.count());
        stats.put("published", policyRepo.findByStatus("PUBLISHED").size());
        stats.put("draft", policyRepo.findByStatus("DRAFT").size());
        stats.put("review", policyRepo.findByStatus("REVIEW").size());
        stats.put("retired", policyRepo.findByStatus("RETIRED").size());
        return stats;
    }
}
