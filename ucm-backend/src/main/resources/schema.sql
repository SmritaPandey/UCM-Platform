-- ============================================================
-- UCM Platform Database Schema — DPDP Act 2023 Compliant
-- SQLite Compatible
-- ============================================================

-- Supported languages
CREATE TABLE IF NOT EXISTS languages (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    code            TEXT NOT NULL UNIQUE,
    name            TEXT NOT NULL,
    native_name     TEXT NOT NULL,
    script          TEXT,
    rtl             INTEGER DEFAULT 0,
    active          INTEGER DEFAULT 1
);

-- Sector master registry
CREATE TABLE IF NOT EXISTS sectors (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    code            TEXT NOT NULL UNIQUE,
    name            TEXT NOT NULL,
    description     TEXT,
    risk_level      TEXT NOT NULL CHECK(risk_level IN ('LOW','MEDIUM','HIGH')),
    regulatory_body TEXT,
    icon            TEXT,
    active          INTEGER DEFAULT 1,
    created_at      TEXT DEFAULT (datetime('now')),
    updated_at      TEXT DEFAULT (datetime('now'))
);

-- Sector-specific configuration
CREATE TABLE IF NOT EXISTS sector_configurations (
    id                  INTEGER PRIMARY KEY AUTOINCREMENT,
    sector_id           INTEGER NOT NULL REFERENCES sectors(id),
    consent_methods     TEXT NOT NULL,  -- JSON array: ["TEXT","VOICE","OTP","DIGITAL_SIGNATURE"]
    required_fields     TEXT NOT NULL,  -- JSON array of mandatory field definitions
    optional_fields     TEXT,           -- JSON array of optional field definitions
    regulatory_refs     TEXT,           -- JSON array of regulation references
    template_config     TEXT,           -- JSON: form layout, conditional logic rules
    data_retention_days INTEGER DEFAULT 365,
    created_at          TEXT DEFAULT (datetime('now')),
    updated_at          TEXT DEFAULT (datetime('now'))
);

-- Consent capture mode enum table
CREATE TABLE IF NOT EXISTS consent_capture_modes (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    code        TEXT NOT NULL UNIQUE,
    name        TEXT NOT NULL,
    description TEXT,
    active      INTEGER DEFAULT 1
);

-- Consent purpose definitions per sector
CREATE TABLE IF NOT EXISTS consent_purposes (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    sector_id   INTEGER NOT NULL REFERENCES sectors(id),
    code        TEXT NOT NULL,
    name        TEXT NOT NULL,
    description TEXT,
    mandatory   INTEGER DEFAULT 0,
    active      INTEGER DEFAULT 1,
    UNIQUE(sector_id, code)
);

-- Consent templates (dynamic form schemas)
CREATE TABLE IF NOT EXISTS consent_templates (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    sector_id       INTEGER NOT NULL REFERENCES sectors(id),
    purpose_id      INTEGER REFERENCES consent_purposes(id),
    name            TEXT NOT NULL,
    version         INTEGER DEFAULT 1,
    form_schema     TEXT NOT NULL,   -- JSON: full form definition with fields, validations, conditions
    translations    TEXT,            -- JSON: { "hi": { ... }, "bn": { ... } }
    active          INTEGER DEFAULT 1,
    created_at      TEXT DEFAULT (datetime('now')),
    updated_at      TEXT DEFAULT (datetime('now'))
);

-- Data principals (citizens / users)
CREATE TABLE IF NOT EXISTS data_principals (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    external_id     TEXT UNIQUE,
    name_token      TEXT,            -- Tokenized name
    email_token     TEXT,            -- Tokenized email
    phone_token     TEXT,            -- Tokenized phone
    preferred_lang  TEXT DEFAULT 'en',
    accessibility   TEXT,            -- JSON: { "low_literacy": false, "voice_first": false }
    created_at      TEXT DEFAULT (datetime('now')),
    updated_at      TEXT DEFAULT (datetime('now'))
);

-- Data fiduciaries (organizations)
CREATE TABLE IF NOT EXISTS data_fiduciaries (
    id                  INTEGER PRIMARY KEY AUTOINCREMENT,
    name                TEXT NOT NULL,
    registration_number TEXT UNIQUE,
    sector_id           INTEGER REFERENCES sectors(id),
    dpo_name            TEXT,
    dpo_email           TEXT,
    active              INTEGER DEFAULT 1,
    created_at          TEXT DEFAULT (datetime('now')),
    updated_at          TEXT DEFAULT (datetime('now'))
);

-- Master consent records — full lifecycle
CREATE TABLE IF NOT EXISTS consent_records (
    id                  INTEGER PRIMARY KEY AUTOINCREMENT,
    consent_id          TEXT NOT NULL UNIQUE,    -- UUID
    principal_id        INTEGER NOT NULL REFERENCES data_principals(id),
    fiduciary_id        INTEGER REFERENCES data_fiduciaries(id),
    sector_id           INTEGER NOT NULL REFERENCES sectors(id),
    purpose_id          INTEGER REFERENCES consent_purposes(id),
    status              TEXT NOT NULL DEFAULT 'DRAFT'
                        CHECK(status IN (
                            'DRAFT','NOTICE_PRESENTED','VOICE_CAPTURED',
                            'EXPLICIT_GRANTED','PARTIAL_GRANTED','DENIED',
                            'REVOKED','EXPIRED','DISPUTED','RE_CONSENT_REQUIRED'
                        )),
    capture_mode        TEXT NOT NULL DEFAULT 'TEXT',
    data_categories     TEXT,            -- JSON array
    consent_text        TEXT,
    language            TEXT DEFAULT 'en',
    ip_address          TEXT,
    device_info         TEXT,
    channel             TEXT,            -- WEB, MOBILE, VOICE, KIOSK
    granted_at          TEXT,
    revoked_at          TEXT,
    expires_at          TEXT,
    version             INTEGER DEFAULT 1,
    created_at          TEXT DEFAULT (datetime('now')),
    updated_at          TEXT DEFAULT (datetime('now'))
);

-- Immutable consent artifacts (proof)
CREATE TABLE IF NOT EXISTS consent_artifacts (
    id                  INTEGER PRIMARY KEY AUTOINCREMENT,
    artifact_id         TEXT NOT NULL UNIQUE,  -- UUID
    consent_id          TEXT NOT NULL REFERENCES consent_records(consent_id),
    sector_code         TEXT NOT NULL,
    purpose_code        TEXT,
    data_categories     TEXT,
    consent_text        TEXT NOT NULL,
    language            TEXT NOT NULL,
    capture_mode        TEXT NOT NULL,
    voice_record_id     INTEGER REFERENCES voice_records(id),
    transcript_id       INTEGER REFERENCES transcripts(id),
    timestamp           TEXT NOT NULL,
    hash                TEXT NOT NULL,         -- SHA-256 from C module
    previous_hash       TEXT,                  -- Audit chain link
    version             INTEGER DEFAULT 1,
    device_info         TEXT,
    channel             TEXT,
    signature           TEXT,                  -- Digital signature if applicable
    created_at          TEXT DEFAULT (datetime('now'))
);

-- Voice recordings
CREATE TABLE IF NOT EXISTS voice_records (
    id                  INTEGER PRIMARY KEY AUTOINCREMENT,
    record_id           TEXT NOT NULL UNIQUE,  -- UUID
    consent_id          TEXT REFERENCES consent_records(consent_id),
    file_path           TEXT NOT NULL,
    file_format         TEXT NOT NULL,
    duration_seconds    REAL,
    file_size_bytes     INTEGER,
    language_detected   TEXT,
    language_confidence REAL,
    sample_rate         INTEGER,
    hash                TEXT NOT NULL,         -- SHA-256 from C module
    created_at          TEXT DEFAULT (datetime('now'))
);

-- Speech-to-text transcripts
CREATE TABLE IF NOT EXISTS transcripts (
    id                  INTEGER PRIMARY KEY AUTOINCREMENT,
    transcript_id       TEXT NOT NULL UNIQUE,  -- UUID
    voice_record_id     INTEGER NOT NULL REFERENCES voice_records(id),
    raw_text            TEXT NOT NULL,
    normalized_text     TEXT,
    language            TEXT NOT NULL,
    confidence          REAL,
    intent              TEXT CHECK(intent IN ('GRANT','REVOKE','AMBIGUOUS','UNKNOWN')),
    intent_confidence   REAL,
    processing_engine   TEXT DEFAULT 'VOSK',
    processing_time_ms  INTEGER,
    created_at          TEXT DEFAULT (datetime('now'))
);

-- Breach incidents
CREATE TABLE IF NOT EXISTS breach_incidents (
    id                  INTEGER PRIMARY KEY AUTOINCREMENT,
    incident_id         TEXT NOT NULL UNIQUE,
    fiduciary_id        INTEGER NOT NULL REFERENCES data_fiduciaries(id),
    sector_id           INTEGER NOT NULL REFERENCES sectors(id),
    severity            TEXT NOT NULL CHECK(severity IN ('LOW','MEDIUM','HIGH','CRITICAL')),
    description         TEXT NOT NULL,
    data_categories     TEXT,
    affected_count      INTEGER,
    detected_at         TEXT NOT NULL,
    reported_at         TEXT,
    resolved_at         TEXT,
    status              TEXT DEFAULT 'DETECTED'
                        CHECK(status IN ('DETECTED','INVESTIGATING','NOTIFIED','RESOLVED','CLOSED')),
    notification_sent   INTEGER DEFAULT 0,
    notification_lang   TEXT,
    notification_mode   TEXT,    -- TEXT, VOICE, BOTH
    created_at          TEXT DEFAULT (datetime('now')),
    updated_at          TEXT DEFAULT (datetime('now'))
);

-- Immutable audit log
CREATE TABLE IF NOT EXISTS audit_log (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    event_id        TEXT NOT NULL UNIQUE,
    entity_type     TEXT NOT NULL,
    entity_id       TEXT NOT NULL,
    action          TEXT NOT NULL,
    actor_type      TEXT,      -- PRINCIPAL, FIDUCIARY, SYSTEM, DPO
    actor_id        TEXT,
    details         TEXT,      -- JSON
    hash            TEXT,      -- Chain hash from C module
    previous_hash   TEXT,
    ip_address      TEXT,
    timestamp       TEXT DEFAULT (datetime('now'))
);

-- ============================================================
-- EXTENDED TABLES — Revised DPDP Requirements
-- ============================================================

-- Legal compliance mapping (action → DPDP section)
CREATE TABLE IF NOT EXISTS compliance_mappings (
    id                      INTEGER PRIMARY KEY AUTOINCREMENT,
    compliance_ref_id       TEXT NOT NULL UNIQUE,
    feature_module          TEXT NOT NULL,           -- e.g., 'CONSENT', 'BREACH', 'RIGHTS'
    system_action           TEXT NOT NULL,           -- e.g., 'CONSENT_GRANTED', 'DATA_ERASED'
    dpdp_section            TEXT NOT NULL,           -- e.g., 'Section 6', 'Section 11(3)'
    dpdp_clause             TEXT,                    -- Specific clause text
    legal_justification     TEXT NOT NULL,           -- Why this action is compliant
    gdpr_mapping            TEXT,                    -- GDPR equivalent article
    machine_readable        TEXT,                    -- JSON: structured legal mapping
    active                  INTEGER DEFAULT 1,
    created_at              TEXT DEFAULT (datetime('now'))
);

-- Data Principal Rights Requests
CREATE TABLE IF NOT EXISTS rights_requests (
    id                      INTEGER PRIMARY KEY AUTOINCREMENT,
    request_id              TEXT NOT NULL UNIQUE,    -- UUID
    principal_id            INTEGER NOT NULL REFERENCES data_principals(id),
    fiduciary_id            INTEGER REFERENCES data_fiduciaries(id),
    right_type              TEXT NOT NULL CHECK(right_type IN (
        'ACCESS', 'CORRECTION', 'ERASURE', 'WITHDRAW_CONSENT',
        'DATA_PORTABILITY', 'RESTRICT_PROCESSING'
    )),
    status                  TEXT DEFAULT 'SUBMITTED' CHECK(status IN (
        'SUBMITTED', 'ACKNOWLEDGED', 'IN_PROGRESS', 'COMPLETED',
        'REJECTED', 'ESCALATED'
    )),
    description             TEXT,
    response                TEXT,
    sla_deadline            TEXT,                    -- ISO timestamp
    completed_at            TEXT,
    created_at              TEXT DEFAULT (datetime('now')),
    updated_at              TEXT DEFAULT (datetime('now'))
);

-- Grievance Redressal System
CREATE TABLE IF NOT EXISTS grievances (
    id                      INTEGER PRIMARY KEY AUTOINCREMENT,
    grievance_id            TEXT NOT NULL UNIQUE,    -- UUID
    principal_id            INTEGER NOT NULL REFERENCES data_principals(id),
    fiduciary_id            INTEGER REFERENCES data_fiduciaries(id),
    category                TEXT NOT NULL CHECK(category IN (
        'CONSENT_VIOLATION', 'DATA_BREACH', 'UNAUTHORIZED_PROCESSING',
        'DENIAL_OF_RIGHTS', 'DARK_PATTERN', 'OTHER'
    )),
    description             TEXT NOT NULL,
    ai_classification       TEXT,                    -- AI-assigned category
    ai_confidence           REAL,
    priority                TEXT DEFAULT 'MEDIUM' CHECK(priority IN ('LOW','MEDIUM','HIGH','CRITICAL')),
    status                  TEXT DEFAULT 'OPEN' CHECK(status IN (
        'OPEN', 'ACKNOWLEDGED', 'INVESTIGATING', 'RESOLVED',
        'ESCALATED_DPO', 'ESCALATED_REGULATOR', 'CLOSED'
    )),
    sla_deadline            TEXT,
    resolution              TEXT,
    escalation_reason       TEXT,
    resolved_at             TEXT,
    created_at              TEXT DEFAULT (datetime('now')),
    updated_at              TEXT DEFAULT (datetime('now'))
);

-- Data Usage Logs
CREATE TABLE IF NOT EXISTS data_usage_logs (
    id                      INTEGER PRIMARY KEY AUTOINCREMENT,
    log_id                  TEXT NOT NULL UNIQUE,    -- UUID
    consent_id              TEXT REFERENCES consent_records(consent_id),
    principal_id            INTEGER REFERENCES data_principals(id),
    fiduciary_id            INTEGER REFERENCES data_fiduciaries(id),
    processor_id            TEXT,                    -- External processor ID
    data_category           TEXT NOT NULL,
    purpose_code            TEXT NOT NULL,
    action_type             TEXT NOT NULL CHECK(action_type IN (
        'COLLECTION', 'STORAGE', 'PROCESSING', 'SHARING',
        'TRANSFER', 'DELETION', 'ANONYMIZATION'
    )),
    classification          TEXT DEFAULT 'VALID' CHECK(classification IN (
        'VALID', 'OVERUSE', 'MISUSE', 'UNAUTHORIZED'
    )),
    destination             TEXT,                    -- For sharing/transfer
    justification           TEXT,
    flagged                 INTEGER DEFAULT 0,
    created_at              TEXT DEFAULT (datetime('now'))
);

-- Data Lineage Records
CREATE TABLE IF NOT EXISTS lineage_records (
    id                      INTEGER PRIMARY KEY AUTOINCREMENT,
    lineage_id              TEXT NOT NULL UNIQUE,    -- UUID
    data_category           TEXT NOT NULL,
    principal_id            INTEGER REFERENCES data_principals(id),
    source_system           TEXT NOT NULL,
    source_entity           TEXT,
    processing_step         TEXT NOT NULL,
    destination_system      TEXT,
    destination_entity      TEXT,
    transformation          TEXT,                    -- Description of transformation
    consent_id              TEXT REFERENCES consent_records(consent_id),
    timestamp               TEXT DEFAULT (datetime('now')),
    sequence_number         INTEGER DEFAULT 1
);

-- Cross-Border Data Transfers
CREATE TABLE IF NOT EXISTS cross_border_transfers (
    id                      INTEGER PRIMARY KEY AUTOINCREMENT,
    transfer_id             TEXT NOT NULL UNIQUE,    -- UUID
    consent_id              TEXT REFERENCES consent_records(consent_id),
    fiduciary_id            INTEGER NOT NULL REFERENCES data_fiduciaries(id),
    principal_id            INTEGER NOT NULL REFERENCES data_principals(id),
    source_country          TEXT NOT NULL DEFAULT 'IN',
    destination_country     TEXT NOT NULL,
    data_categories         TEXT NOT NULL,           -- JSON array
    legal_basis             TEXT NOT NULL,
    risk_score              INTEGER,                 -- 0-100
    approved_jurisdiction   INTEGER DEFAULT 0,       -- Boolean
    transfer_mechanism      TEXT,                    -- e.g., 'ADEQUACY_DECISION', 'SCC', 'GOVERNMENT_APPROVAL'
    status                  TEXT DEFAULT 'PENDING' CHECK(status IN (
        'PENDING', 'APPROVED', 'REJECTED', 'IN_PROGRESS', 'COMPLETED', 'FLAGGED'
    )),
    created_at              TEXT DEFAULT (datetime('now')),
    updated_at              TEXT DEFAULT (datetime('now'))
);

-- Child Data Protection
CREATE TABLE IF NOT EXISTS child_data_protections (
    id                      INTEGER PRIMARY KEY AUTOINCREMENT,
    protection_id           TEXT NOT NULL UNIQUE,    -- UUID
    principal_id            INTEGER NOT NULL REFERENCES data_principals(id),
    is_minor                INTEGER DEFAULT 0,
    date_of_birth           TEXT,
    age_verified            INTEGER DEFAULT 0,
    verification_method     TEXT,                    -- 'AADHAAR', 'GUARDIAN_DECLARATION', 'DOCUMENT'
    guardian_principal_id   INTEGER REFERENCES data_principals(id),
    guardian_consent_id     TEXT REFERENCES consent_records(consent_id),
    guardian_verified       INTEGER DEFAULT 0,
    restricted_categories   TEXT,                    -- JSON: categories that cannot be processed
    enhanced_safeguards     TEXT,                    -- JSON: additional protection measures
    created_at              TEXT DEFAULT (datetime('now')),
    updated_at              TEXT DEFAULT (datetime('now'))
);

-- Consent Interoperability Registry
CREATE TABLE IF NOT EXISTS consent_interop_registry (
    id                      INTEGER PRIMARY KEY AUTOINCREMENT,
    interop_id              TEXT NOT NULL UNIQUE,    -- Globally unique consent ID
    consent_id              TEXT NOT NULL REFERENCES consent_records(consent_id),
    source_system           TEXT NOT NULL,
    target_system           TEXT,
    portable_format         TEXT NOT NULL,           -- JSON: portable consent representation
    exchange_protocol       TEXT DEFAULT 'UCM_V1',
    status                  TEXT DEFAULT 'ACTIVE' CHECK(status IN ('ACTIVE', 'TRANSFERRED', 'REVOKED', 'EXPIRED')),
    exported_at             TEXT,
    imported_at             TEXT,
    created_at              TEXT DEFAULT (datetime('now'))
);

-- Digital Evidence Vault
CREATE TABLE IF NOT EXISTS evidence_records (
    id                      INTEGER PRIMARY KEY AUTOINCREMENT,
    evidence_id             TEXT NOT NULL UNIQUE,    -- UUID
    entity_type             TEXT NOT NULL,           -- CONSENT, BREACH, GRIEVANCE, RIGHTS_REQUEST
    entity_id               TEXT NOT NULL,
    evidence_type           TEXT NOT NULL,           -- ARTIFACT, AUDIO, TRANSCRIPT, LOG, DOCUMENT
    file_path               TEXT,
    content_hash            TEXT NOT NULL,           -- SHA-256
    metadata                TEXT,                    -- JSON: additional context
    chain_hash              TEXT,                    -- Audit chain link
    previous_chain_hash     TEXT,
    legal_admissible        INTEGER DEFAULT 1,
    retention_until         TEXT,
    created_at              TEXT DEFAULT (datetime('now'))
);

-- Fiduciary Obligation Tracker
CREATE TABLE IF NOT EXISTS obligation_tracker (
    id                      INTEGER PRIMARY KEY AUTOINCREMENT,
    tracker_id              TEXT NOT NULL UNIQUE,    -- UUID
    fiduciary_id            INTEGER NOT NULL REFERENCES data_fiduciaries(id),
    obligation_type         TEXT NOT NULL CHECK(obligation_type IN (
        'PURPOSE_LIMITATION', 'DATA_MINIMIZATION', 'STORAGE_LIMITATION',
        'SECURITY_SAFEGUARDS', 'ACCURACY_MAINTENANCE', 'CONSENT_MANAGEMENT',
        'BREACH_NOTIFICATION', 'RIGHTS_FULFILLMENT'
    )),
    compliance_score        INTEGER,                 -- 0-100
    status                  TEXT DEFAULT 'COMPLIANT' CHECK(status IN (
        'COMPLIANT', 'AT_RISK', 'NON_COMPLIANT', 'UNDER_REVIEW'
    )),
    last_assessed           TEXT,
    violations_count        INTEGER DEFAULT 0,
    details                 TEXT,                    -- JSON: assessment details
    created_at              TEXT DEFAULT (datetime('now')),
    updated_at              TEXT DEFAULT (datetime('now'))
);

-- Consent auto-expiry/renewal configuration
CREATE TABLE IF NOT EXISTS consent_lifecycle_rules (
    id                      INTEGER PRIMARY KEY AUTOINCREMENT,
    sector_id               INTEGER REFERENCES sectors(id),
    purpose_id              INTEGER REFERENCES consent_purposes(id),
    auto_expiry_days        INTEGER,
    auto_renewal            INTEGER DEFAULT 0,       -- Boolean
    renewal_notice_days     INTEGER DEFAULT 30,      -- Days before expiry to send notice
    re_consent_required     INTEGER DEFAULT 0,       -- Boolean
    created_at              TEXT DEFAULT (datetime('now'))
);

-- ============================================================
-- POLICY ENGINE — ISO Lifecycle Management
-- ============================================================

CREATE TABLE IF NOT EXISTS policies (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    policy_id       TEXT NOT NULL UNIQUE,
    sector_code     TEXT,
    title           TEXT NOT NULL,
    description     TEXT,
    category        TEXT NOT NULL,
    dpdp_section    TEXT,
    iso_reference   TEXT,
    status          TEXT NOT NULL DEFAULT 'DRAFT' CHECK(status IN ('DRAFT','REVIEW','APPROVED','PUBLISHED','RETIRED','ARCHIVED')),
    version         INTEGER DEFAULT 1,
    content_parameterized TEXT,
    content_formatted TEXT,
    policy_procedures TEXT,
    policy_controls TEXT,
    policy_metrics  TEXT,
    risk_level      TEXT DEFAULT 'MEDIUM',
    owner           TEXT,
    reviewer        TEXT,
    approved_by     TEXT,
    effective_date  TEXT,
    review_date     TEXT,
    expiry_date     TEXT,
    tags            TEXT,
    created_at      TEXT DEFAULT (datetime('now')),
    updated_at      TEXT DEFAULT (datetime('now'))
);

CREATE TABLE IF NOT EXISTS policy_controls (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    control_id      TEXT NOT NULL UNIQUE,
    policy_id       TEXT NOT NULL,
    sector_code     TEXT,
    control_name    TEXT NOT NULL,
    control_type    TEXT NOT NULL,
    description     TEXT,
    dpdp_section    TEXT,
    measurement_metric TEXT,
    target_value    REAL,
    current_value   REAL,
    compliance_pct  REAL DEFAULT 0,
    evidence_required TEXT,
    frequency       TEXT DEFAULT 'QUARTERLY',
    last_assessed   TEXT,
    status          TEXT DEFAULT 'NOT_ASSESSED',
    created_at      TEXT DEFAULT (datetime('now'))
);

-- ============================================================
-- SELF-ASSESSMENT & GAP ANALYSIS
-- ============================================================

CREATE TABLE IF NOT EXISTS assessment_questions (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    question_id     TEXT NOT NULL UNIQUE,
    sector_code     TEXT,
    category        TEXT NOT NULL,
    dpdp_section    TEXT NOT NULL,
    dpdp_rule       TEXT,
    question_text   TEXT NOT NULL,
    explanation     TEXT,
    audio_text      TEXT,
    options         TEXT NOT NULL,
    correct_option  INTEGER NOT NULL,
    difficulty      TEXT DEFAULT 'MEDIUM',
    impact_level    TEXT DEFAULT 'HIGH',
    remediation     TEXT,
    hint            TEXT,
    iso_mapping     TEXT,
    gdpr_mapping    TEXT,
    other_standards TEXT,
    penalty_info    TEXT,
    sequence_order  INTEGER DEFAULT 0,
    active          INTEGER DEFAULT 1
);

CREATE TABLE IF NOT EXISTS assessment_responses (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    response_id     TEXT NOT NULL UNIQUE,
    session_id      TEXT NOT NULL,
    principal_id    BIGINT,
    fiduciary_id    BIGINT,
    sector_code     TEXT NOT NULL,
    question_id     TEXT NOT NULL,
    selected_option INTEGER NOT NULL,
    is_correct      INTEGER DEFAULT 0,
    time_taken_secs INTEGER,
    created_at      TEXT DEFAULT (datetime('now'))
);

CREATE TABLE IF NOT EXISTS gap_reports (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    report_id       TEXT NOT NULL UNIQUE,
    session_id      TEXT NOT NULL,
    fiduciary_id    BIGINT,
    sector_code     TEXT NOT NULL,
    total_questions INTEGER,
    correct_answers INTEGER,
    compliance_score REAL,
    risk_rating     TEXT,
    gap_summary     TEXT,
    remediation_plan TEXT,
    iso_mapping     TEXT,
    gdpr_mapping    TEXT,
    other_standards_mapping TEXT,
    certificate_level TEXT,
    certificate_data TEXT,
    report_format   TEXT DEFAULT 'JSON',
    generated_at    TEXT DEFAULT (datetime('now'))
);

-- ============================================================
-- PII DISCOVERY & REGISTRY
-- ============================================================

CREATE TABLE IF NOT EXISTS pii_registry (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    registry_id     TEXT NOT NULL UNIQUE,
    principal_id    BIGINT,
    source_system   TEXT NOT NULL,
    source_table    TEXT,
    source_field    TEXT,
    data_category   TEXT NOT NULL,
    sensitivity     TEXT DEFAULT 'PERSONAL' CHECK(sensitivity IN ('PERSONAL','SENSITIVE','CRITICAL')),
    pii_type        TEXT,
    consent_id      TEXT,
    consent_status  TEXT DEFAULT 'UNKNOWN',
    compliance_status TEXT DEFAULT 'UNVALIDATED',
    fiduciary_id    BIGINT,
    detected_at     TEXT DEFAULT (datetime('now')),
    last_validated  TEXT,
    flagged         INTEGER DEFAULT 0
);

-- ============================================================
-- ABAC ACCESS CONTROL
-- ============================================================

CREATE TABLE IF NOT EXISTS access_policies (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    policy_ref      TEXT NOT NULL UNIQUE,
    resource_type   TEXT NOT NULL,
    action          TEXT NOT NULL,
    role            TEXT,
    purpose         TEXT,
    sector_code     TEXT,
    attributes      TEXT,
    condition_expr  TEXT,
    effect          TEXT DEFAULT 'DENY' CHECK(effect IN ('ALLOW','DENY')),
    priority        INTEGER DEFAULT 0,
    active          INTEGER DEFAULT 1,
    created_at      TEXT DEFAULT (datetime('now'))
);

-- ============================================================
-- PRESET ITEMS (Sector-specific dropdowns)
-- ============================================================

CREATE TABLE IF NOT EXISTS preset_items (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    preset_type     TEXT NOT NULL,
    sector_code     TEXT,
    code            TEXT NOT NULL,
    label           TEXT NOT NULL,
    description     TEXT,
    metadata        TEXT,
    sequence_order  INTEGER DEFAULT 0,
    active          INTEGER DEFAULT 1
);

-- ============================================================
-- GRC CORE — Risk Register
-- ============================================================

CREATE TABLE IF NOT EXISTS risk_register (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    risk_id         TEXT NOT NULL UNIQUE,
    sector_code     TEXT,
    category        TEXT NOT NULL,
    title           TEXT NOT NULL,
    description     TEXT,
    risk_source     TEXT,
    likelihood      INTEGER DEFAULT 3 CHECK(likelihood BETWEEN 1 AND 5),
    impact          INTEGER DEFAULT 3 CHECK(impact BETWEEN 1 AND 5),
    risk_score      REAL,
    risk_level      TEXT DEFAULT 'MEDIUM',
    dpdp_section    TEXT,
    control_ids     TEXT,
    owner           TEXT,
    mitigation      TEXT,
    status          TEXT DEFAULT 'OPEN' CHECK(status IN ('OPEN','MITIGATING','ACCEPTED','CLOSED')),
    residual_score  REAL,
    review_date     TEXT,
    created_at      TEXT DEFAULT (datetime('now')),
    updated_at      TEXT DEFAULT (datetime('now'))
);

-- ============================================================
-- COMPLIANCE FRAMEWORKS (DPDP, ISO, GDPR tracking)
-- ============================================================

CREATE TABLE IF NOT EXISTS compliance_frameworks (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    framework_id    TEXT NOT NULL UNIQUE,
    name            TEXT NOT NULL,
    version         TEXT,
    standard        TEXT NOT NULL,
    sector_code     TEXT,
    total_controls  INTEGER DEFAULT 0,
    compliant_controls INTEGER DEFAULT 0,
    compliance_pct  REAL DEFAULT 0,
    maturity_level  TEXT DEFAULT 'INITIAL',
    last_assessed   TEXT,
    created_at      TEXT DEFAULT (datetime('now'))
);

-- ============================================================
-- DIGITAL CERTIFICATES (QR-verifiable)
-- ============================================================

CREATE TABLE IF NOT EXISTS certificates (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    cert_id         TEXT NOT NULL UNIQUE,
    fiduciary_id    BIGINT,
    sector_code     TEXT NOT NULL,
    cert_type       TEXT DEFAULT 'COMPLIANCE',
    compliance_score REAL,
    cert_level      TEXT,
    scope           TEXT,
    limitations     TEXT,
    valid_from      TEXT,
    valid_until     TEXT,
    qr_data         TEXT,
    issued_by       TEXT DEFAULT 'UCCMP Compliance Engine',
    report_id       TEXT,
    created_at      TEXT DEFAULT (datetime('now'))
);

-- ============================================================
-- PLATFORM SETTINGS — Centralized Configuration
-- ============================================================

CREATE TABLE IF NOT EXISTS platform_settings (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    setting_key     TEXT NOT NULL UNIQUE,
    setting_value   TEXT NOT NULL,
    category        TEXT NOT NULL CHECK(category IN ('GENERAL','DISPLAY','DATABASE','COMPLIANCE','SECURITY')),
    description     TEXT,
    updated_by      TEXT,
    updated_at      TEXT DEFAULT (datetime('now'))
);

CREATE INDEX IF NOT EXISTS idx_platform_settings_key ON platform_settings(setting_key);
CREATE INDEX IF NOT EXISTS idx_platform_settings_category ON platform_settings(category);

-- ============================================================
-- INDEXES
-- ============================================================

CREATE INDEX IF NOT EXISTS idx_consent_records_principal ON consent_records(principal_id);
CREATE INDEX IF NOT EXISTS idx_consent_records_sector ON consent_records(sector_id);
CREATE INDEX IF NOT EXISTS idx_consent_records_status ON consent_records(status);
CREATE INDEX IF NOT EXISTS idx_consent_records_consent_id ON consent_records(consent_id);
CREATE INDEX IF NOT EXISTS idx_consent_artifacts_consent ON consent_artifacts(consent_id);
CREATE INDEX IF NOT EXISTS idx_voice_records_consent ON voice_records(consent_id);
CREATE INDEX IF NOT EXISTS idx_transcripts_voice ON transcripts(voice_record_id);
CREATE INDEX IF NOT EXISTS idx_breach_incidents_fiduciary ON breach_incidents(fiduciary_id);
CREATE INDEX IF NOT EXISTS idx_audit_log_entity ON audit_log(entity_type, entity_id);
CREATE INDEX IF NOT EXISTS idx_audit_log_timestamp ON audit_log(timestamp);
CREATE INDEX IF NOT EXISTS idx_rights_requests_principal ON rights_requests(principal_id);
CREATE INDEX IF NOT EXISTS idx_grievances_principal ON grievances(principal_id);
CREATE INDEX IF NOT EXISTS idx_data_usage_logs_consent ON data_usage_logs(consent_id);
CREATE INDEX IF NOT EXISTS idx_data_usage_logs_principal ON data_usage_logs(principal_id);
CREATE INDEX IF NOT EXISTS idx_lineage_records_principal ON lineage_records(principal_id);
CREATE INDEX IF NOT EXISTS idx_cross_border_fiduciary ON cross_border_transfers(fiduciary_id);
CREATE INDEX IF NOT EXISTS idx_child_data_principal ON child_data_protections(principal_id);
CREATE INDEX IF NOT EXISTS idx_evidence_entity ON evidence_records(entity_type, entity_id);
CREATE INDEX IF NOT EXISTS idx_obligation_fiduciary ON obligation_tracker(fiduciary_id);
CREATE INDEX IF NOT EXISTS idx_policies_sector ON policies(sector_code);
CREATE INDEX IF NOT EXISTS idx_policies_status ON policies(status);
CREATE INDEX IF NOT EXISTS idx_policy_controls_policy ON policy_controls(policy_id);
CREATE INDEX IF NOT EXISTS idx_assessment_questions_sector ON assessment_questions(sector_code);
CREATE INDEX IF NOT EXISTS idx_assessment_responses_session ON assessment_responses(session_id);
CREATE INDEX IF NOT EXISTS idx_gap_reports_session ON gap_reports(session_id);
CREATE INDEX IF NOT EXISTS idx_pii_registry_principal ON pii_registry(principal_id);
CREATE INDEX IF NOT EXISTS idx_pii_registry_source ON pii_registry(source_system);
CREATE INDEX IF NOT EXISTS idx_access_policies_resource ON access_policies(resource_type);
CREATE INDEX IF NOT EXISTS idx_preset_items_type ON preset_items(preset_type, sector_code);

-- ============================================================
-- QS-IDAM — Quantum Safe Identity & Access Management
-- ============================================================

CREATE TABLE IF NOT EXISTS users (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    username        TEXT NOT NULL UNIQUE,
    email           TEXT NOT NULL UNIQUE,
    password_hash   TEXT NOT NULL,
    full_name       TEXT,
    role            TEXT NOT NULL DEFAULT 'VIEWER' CHECK(role IN ('SUPER_ADMIN','DPO','REGULATOR','AUDITOR','DATA_PRINCIPAL','OPERATOR','VIEWER')),
    mfa_enabled     INTEGER DEFAULT 0,
    last_login      TEXT,
    active          INTEGER DEFAULT 1,
    created_at      TEXT DEFAULT (datetime('now')),
    updated_at      TEXT DEFAULT (datetime('now'))
);

CREATE TABLE IF NOT EXISTS user_sessions (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id         INTEGER NOT NULL,
    token_hash      TEXT NOT NULL,
    ip_address      TEXT,
    user_agent      TEXT,
    expires_at      TEXT,
    active          INTEGER DEFAULT 1,
    created_at      TEXT DEFAULT (datetime('now')),
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE INDEX IF NOT EXISTS idx_users_username ON users(username);
CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);
CREATE INDEX IF NOT EXISTS idx_users_role ON users(role);
CREATE INDEX IF NOT EXISTS idx_user_sessions_user ON user_sessions(user_id);

-- ========================================================
-- MODULE 1: CONSENT LEDGER NETWORK (CLN)
-- ========================================================

CREATE TABLE IF NOT EXISTS ledger_blocks (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    block_id        TEXT UNIQUE NOT NULL,
    block_number    INTEGER NOT NULL,
    prev_hash       TEXT NOT NULL,
    merkle_root     TEXT NOT NULL,
    hash            TEXT NOT NULL,
    entry_count     INTEGER DEFAULT 0,
    nonce           INTEGER DEFAULT 0,
    created_by      TEXT,
    created_at      TEXT DEFAULT (datetime('now'))
);

CREATE TABLE IF NOT EXISTS ledger_entries (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    entry_id        TEXT UNIQUE NOT NULL,
    block_id        TEXT NOT NULL,
    consent_id      TEXT NOT NULL,
    principal_id    TEXT,
    fiduciary_id    TEXT,
    action          TEXT NOT NULL,
    data_hash       TEXT NOT NULL,
    entry_hash      TEXT NOT NULL,
    created_at      TEXT DEFAULT (datetime('now')),
    FOREIGN KEY (block_id) REFERENCES ledger_blocks(block_id)
);

CREATE TABLE IF NOT EXISTS merkle_proofs (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    proof_id        TEXT UNIQUE NOT NULL,
    consent_id      TEXT NOT NULL,
    block_id        TEXT NOT NULL,
    leaf_hash       TEXT NOT NULL,
    merkle_root     TEXT NOT NULL,
    proof_path      TEXT,
    proof_dirs      TEXT,
    proof_length    INTEGER,
    verified        INTEGER DEFAULT 0,
    created_at      TEXT DEFAULT (datetime('now'))
);

CREATE INDEX IF NOT EXISTS idx_ledger_blocks_hash ON ledger_blocks(hash);
CREATE INDEX IF NOT EXISTS idx_ledger_entries_block ON ledger_entries(block_id);
CREATE INDEX IF NOT EXISTS idx_ledger_entries_consent ON ledger_entries(consent_id);

-- ========================================================
-- MODULE 2: CONSENT CREDIT SCORE (CCS)
-- ========================================================

CREATE TABLE IF NOT EXISTS consent_credit_scores (
    id                  INTEGER PRIMARY KEY AUTOINCREMENT,
    score_id            TEXT UNIQUE NOT NULL,
    fiduciary_id        INTEGER,
    organization_name   TEXT,
    sector_code         TEXT,
    overall_score       REAL DEFAULT 0,
    consent_coverage    REAL DEFAULT 0,
    misuse_penalty      REAL DEFAULT 0,
    breach_penalty      REAL DEFAULT 0,
    grievance_score     REAL DEFAULT 0,
    vendor_risk_score   REAL DEFAULT 0,
    retention_score     REAL DEFAULT 0,
    risk_level          TEXT DEFAULT 'MEDIUM',
    trust_index         TEXT DEFAULT 'STANDARD',
    certificate_level   TEXT,
    valid_from          TEXT,
    valid_until         TEXT,
    calculated_at       TEXT DEFAULT (datetime('now'))
);

CREATE TABLE IF NOT EXISTS credit_score_history (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    history_id      TEXT UNIQUE NOT NULL,
    score_id        TEXT NOT NULL,
    fiduciary_id    INTEGER,
    score_value     REAL,
    risk_level      TEXT,
    change_reason   TEXT,
    recorded_at     TEXT DEFAULT (datetime('now')),
    FOREIGN KEY (score_id) REFERENCES consent_credit_scores(score_id)
);

CREATE INDEX IF NOT EXISTS idx_ccs_fiduciary ON consent_credit_scores(fiduciary_id);
CREATE INDEX IF NOT EXISTS idx_ccs_sector ON consent_credit_scores(sector_code);

-- ========================================================
-- MODULE 3: NATIONAL DPDP COMPLIANCE EXCHANGE (NDCE)
-- ========================================================

CREATE TABLE IF NOT EXISTS exchange_transactions (
    id                  INTEGER PRIMARY KEY AUTOINCREMENT,
    transaction_id      TEXT UNIQUE NOT NULL,
    source_org_id       TEXT NOT NULL,
    target_org_id       TEXT NOT NULL,
    consent_id          TEXT,
    transaction_type    TEXT NOT NULL,
    status              TEXT DEFAULT 'PENDING',
    request_payload     TEXT,
    response_payload    TEXT,
    digital_signature   TEXT,
    latency_ms          INTEGER,
    created_at          TEXT DEFAULT (datetime('now')),
    completed_at        TEXT
);

CREATE TABLE IF NOT EXISTS trust_framework (
    id                  INTEGER PRIMARY KEY AUTOINCREMENT,
    org_id              TEXT UNIQUE NOT NULL,
    org_name            TEXT NOT NULL,
    org_type            TEXT,
    sector_code         TEXT,
    trust_level         TEXT DEFAULT 'STANDARD',
    public_key          TEXT,
    api_endpoint        TEXT,
    registered_at       TEXT DEFAULT (datetime('now')),
    last_verified       TEXT,
    active              INTEGER DEFAULT 1
);

CREATE TABLE IF NOT EXISTS exchange_signatures (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    signature_id    TEXT UNIQUE NOT NULL,
    transaction_id  TEXT NOT NULL,
    signer_org_id   TEXT NOT NULL,
    signature_data  TEXT NOT NULL,
    algorithm       TEXT DEFAULT 'SHA256-HYBRID-PQC',
    verified        INTEGER DEFAULT 0,
    created_at      TEXT DEFAULT (datetime('now')),
    FOREIGN KEY (transaction_id) REFERENCES exchange_transactions(transaction_id)
);

CREATE INDEX IF NOT EXISTS idx_exchange_tx_source ON exchange_transactions(source_org_id);
CREATE INDEX IF NOT EXISTS idx_exchange_tx_target ON exchange_transactions(target_org_id);
CREATE INDEX IF NOT EXISTS idx_trust_org ON trust_framework(org_id);

-- ========================================================
-- MODULE 4: PRIVACY ENHANCING TECHNOLOGY (PET)
-- ========================================================

CREATE TABLE IF NOT EXISTS privacy_operations (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    operation_id    TEXT UNIQUE NOT NULL,
    operation_type  TEXT NOT NULL,
    dataset_id      TEXT,
    input_summary   TEXT,
    output_summary  TEXT,
    privacy_budget  REAL,
    epsilon         REAL,
    noise_type      TEXT,
    participants    INTEGER DEFAULT 1,
    status          TEXT DEFAULT 'COMPLETED',
    performed_by    TEXT,
    created_at      TEXT DEFAULT (datetime('now'))
);

CREATE INDEX IF NOT EXISTS idx_pet_type ON privacy_operations(operation_type);

-- ========================================================
-- MODULE 5: AI GOVERNANCE ENGINE
-- ========================================================

CREATE TABLE IF NOT EXISTS ai_models (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    model_id        TEXT UNIQUE NOT NULL,
    model_name      TEXT NOT NULL,
    model_version   TEXT,
    model_type      TEXT,
    purpose         TEXT,
    dataset_info    TEXT,
    risk_level      TEXT DEFAULT 'MEDIUM',
    owner           TEXT,
    status          TEXT DEFAULT 'REGISTERED',
    accuracy        REAL,
    fairness_score  REAL,
    created_at      TEXT DEFAULT (datetime('now')),
    updated_at      TEXT
);

CREATE TABLE IF NOT EXISTS ai_decision_logs (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    decision_id     TEXT UNIQUE NOT NULL,
    model_id        TEXT NOT NULL,
    input_summary   TEXT,
    output_summary  TEXT,
    confidence      REAL,
    explanation     TEXT,
    risk_impact     TEXT,
    data_subjects   INTEGER DEFAULT 0,
    decision_at     TEXT DEFAULT (datetime('now')),
    FOREIGN KEY (model_id) REFERENCES ai_models(model_id)
);

CREATE TABLE IF NOT EXISTS bias_reports (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    report_id       TEXT UNIQUE NOT NULL,
    model_id        TEXT NOT NULL,
    bias_type       TEXT,
    affected_group  TEXT,
    disparity_score REAL,
    severity        TEXT DEFAULT 'MEDIUM',
    remediation     TEXT,
    status          TEXT DEFAULT 'DETECTED',
    detected_at     TEXT DEFAULT (datetime('now')),
    FOREIGN KEY (model_id) REFERENCES ai_models(model_id)
);

CREATE INDEX IF NOT EXISTS idx_ai_models_status ON ai_models(status);
CREATE INDEX IF NOT EXISTS idx_ai_decisions_model ON ai_decision_logs(model_id);
CREATE INDEX IF NOT EXISTS idx_bias_model ON bias_reports(model_id);

-- ========================================================
-- MODULE 6: CONSENT ECONOMY
-- ========================================================

CREATE TABLE IF NOT EXISTS consent_wallets (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    wallet_id       TEXT UNIQUE NOT NULL,
    principal_id    INTEGER NOT NULL,
    principal_name  TEXT,
    total_consents  INTEGER DEFAULT 0,
    active_consents INTEGER DEFAULT 0,
    revoked_count   INTEGER DEFAULT 0,
    breached_count  INTEGER DEFAULT 0,
    last_activity   TEXT,
    created_at      TEXT DEFAULT (datetime('now'))
);

CREATE TABLE IF NOT EXISTS consent_notifications (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    notification_id TEXT UNIQUE NOT NULL,
    principal_id    INTEGER,
    fiduciary_id    INTEGER,
    consent_id      TEXT,
    event_type      TEXT NOT NULL,
    title           TEXT,
    message         TEXT,
    severity        TEXT DEFAULT 'INFO',
    read_status     INTEGER DEFAULT 0,
    created_at      TEXT DEFAULT (datetime('now'))
);

CREATE TABLE IF NOT EXISTS consent_marketplace (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    listing_id      TEXT UNIQUE NOT NULL,
    fiduciary_id    INTEGER,
    purpose         TEXT,
    data_categories TEXT,
    compensation    TEXT,
    sector_code     TEXT,
    status          TEXT DEFAULT 'ACTIVE',
    opt_in_count    INTEGER DEFAULT 0,
    created_at      TEXT DEFAULT (datetime('now'))
);

CREATE INDEX IF NOT EXISTS idx_wallet_principal ON consent_wallets(principal_id);
CREATE INDEX IF NOT EXISTS idx_notification_principal ON consent_notifications(principal_id);

-- ========================================================
-- MODULE 7: GLOBAL INTEROPERABILITY
-- ========================================================

CREATE TABLE IF NOT EXISTS cross_border_consents (
    id                  INTEGER PRIMARY KEY AUTOINCREMENT,
    transfer_id         TEXT UNIQUE NOT NULL,
    consent_id          TEXT NOT NULL,
    source_jurisdiction TEXT NOT NULL,
    target_jurisdiction TEXT NOT NULL,
    legal_basis         TEXT,
    risk_assessment     TEXT,
    standard_artifact   TEXT,
    status              TEXT DEFAULT 'PENDING',
    approved_by         TEXT,
    created_at          TEXT DEFAULT (datetime('now'))
);

CREATE TABLE IF NOT EXISTS standard_mappings (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    mapping_id      TEXT UNIQUE NOT NULL,
    source_standard TEXT NOT NULL,
    source_section  TEXT NOT NULL,
    target_standard TEXT NOT NULL,
    target_section  TEXT NOT NULL,
    equivalence     TEXT DEFAULT 'EQUIVALENT',
    notes           TEXT,
    created_at      TEXT DEFAULT (datetime('now'))
);

CREATE INDEX IF NOT EXISTS idx_xborder_consent ON cross_border_consents(consent_id);
CREATE INDEX IF NOT EXISTS idx_std_mappings ON standard_mappings(source_standard, target_standard);

-- ========================================================
-- MODULE 8: QUANTUM-SAFE SECURITY
-- ========================================================

CREATE TABLE IF NOT EXISTS crypto_key_lifecycle (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    key_id          TEXT UNIQUE NOT NULL,
    key_type        TEXT NOT NULL,
    algorithm       TEXT NOT NULL,
    key_size        INTEGER,
    purpose         TEXT,
    owner           TEXT,
    status          TEXT DEFAULT 'ACTIVE',
    public_key_hex  TEXT,
    created_at      TEXT DEFAULT (datetime('now')),
    rotated_at      TEXT,
    expires_at      TEXT,
    revoked_at      TEXT
);

CREATE INDEX IF NOT EXISTS idx_crypto_keys ON crypto_key_lifecycle(key_type, status);

-- ========================================================
-- MODULE 9: PERFORMANCE & SCALE
-- ========================================================

CREATE TABLE IF NOT EXISTS performance_metrics (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    metric_id       TEXT UNIQUE NOT NULL,
    metric_type     TEXT NOT NULL,
    endpoint        TEXT,
    response_time   REAL,
    throughput      REAL,
    error_rate      REAL,
    concurrent_users INTEGER DEFAULT 0,
    cpu_usage       REAL,
    memory_usage    REAL,
    recorded_at     TEXT DEFAULT (datetime('now'))
);

CREATE INDEX IF NOT EXISTS idx_perf_type ON performance_metrics(metric_type);
CREATE INDEX IF NOT EXISTS idx_perf_time ON performance_metrics(recorded_at);

-- ============================================================
-- Phase 2: API Connectors
-- ============================================================
CREATE TABLE IF NOT EXISTS api_connectors (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    connector_id    TEXT NOT NULL UNIQUE,
    name            TEXT NOT NULL,
    sector_code     TEXT NOT NULL,
    connector_type  TEXT NOT NULL DEFAULT 'REST',
    base_url        TEXT,
    api_key_hash    TEXT,
    auth_type       TEXT DEFAULT 'NONE',
    config_json     TEXT,
    health_status   TEXT DEFAULT 'UNKNOWN',
    last_sync_at    TEXT,
    sync_count      INTEGER DEFAULT 0,
    status          TEXT DEFAULT 'ACTIVE',
    created_at      TEXT DEFAULT (datetime('now')),
    updated_at      TEXT DEFAULT (datetime('now'))
);

CREATE INDEX IF NOT EXISTS idx_connector_sector ON api_connectors(sector_code);
CREATE INDEX IF NOT EXISTS idx_connector_status ON api_connectors(status);

-- ============================================================
-- Phase 3: PII Scan Results
-- ============================================================
CREATE TABLE IF NOT EXISTS pii_scan_results (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    scan_id         TEXT NOT NULL,
    source_type     TEXT NOT NULL,
    source_name     TEXT NOT NULL,
    field_name      TEXT,
    pii_type        TEXT NOT NULL,
    pattern_matched TEXT,
    sample_masked   TEXT,
    classification  TEXT DEFAULT 'NORMAL',
    record_count    INTEGER DEFAULT 0,
    status          TEXT DEFAULT 'ACTIVE',
    created_at      TEXT DEFAULT (datetime('now'))
);

CREATE INDEX IF NOT EXISTS idx_pii_scan ON pii_scan_results(scan_id);
CREATE INDEX IF NOT EXISTS idx_pii_type ON pii_scan_results(pii_type);
CREATE INDEX IF NOT EXISTS idx_pii_class ON pii_scan_results(classification);

-- ============================================================
-- Phase 4: Validation Alerts
-- ============================================================
CREATE TABLE IF NOT EXISTS validation_alerts (
    id                INTEGER PRIMARY KEY AUTOINCREMENT,
    alert_id          TEXT NOT NULL UNIQUE,
    consent_id        TEXT,
    usage_log_id      TEXT,
    classification    TEXT NOT NULL,
    severity          TEXT DEFAULT 'MEDIUM',
    description       TEXT,
    purpose_consented TEXT,
    purpose_used      TEXT,
    data_category     TEXT,
    status            TEXT DEFAULT 'OPEN',
    resolved_at       TEXT,
    resolved_by       TEXT,
    created_at        TEXT DEFAULT (datetime('now'))
);

CREATE INDEX IF NOT EXISTS idx_valert_status ON validation_alerts(status);
CREATE INDEX IF NOT EXISTS idx_valert_class ON validation_alerts(classification);
CREATE INDEX IF NOT EXISTS idx_valert_consent ON validation_alerts(consent_id);

-- ============================================================
-- Phase 5: RBI Compliance Domains
-- ============================================================
CREATE TABLE IF NOT EXISTS rbi_domains (
    id                 INTEGER PRIMARY KEY AUTOINCREMENT,
    domain_code        TEXT NOT NULL UNIQUE,
    name               TEXT NOT NULL,
    description        TEXT,
    compliance_score   REAL DEFAULT 0.0,
    maturity_level     TEXT DEFAULT 'INITIAL',
    control_count      INTEGER DEFAULT 0,
    implemented_count  INTEGER DEFAULT 0,
    raci_responsible   TEXT,
    raci_accountable   TEXT,
    raci_consulted     TEXT,
    raci_informed      TEXT,
    last_assessed_at   TEXT,
    created_at         TEXT DEFAULT (datetime('now')),
    updated_at         TEXT DEFAULT (datetime('now'))
);

CREATE INDEX IF NOT EXISTS idx_rbi_code ON rbi_domains(domain_code);
