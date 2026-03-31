package com.ucm.model.enums;

public enum ConsentStatus {
    DRAFT,
    NOTICE_PRESENTED,
    VOICE_CAPTURED,
    EXPLICIT_GRANTED,
    PARTIAL_GRANTED,
    DENIED,
    REVOKED,
    EXPIRED,
    DISPUTED,
    RE_CONSENT_REQUIRED;

    public boolean isActive() {
        return this == EXPLICIT_GRANTED || this == PARTIAL_GRANTED;
    }

    public boolean isTerminal() {
        return this == DENIED || this == REVOKED || this == EXPIRED;
    }

    public boolean canTransitionTo(ConsentStatus target) {
        return switch (this) {
            case DRAFT -> target == NOTICE_PRESENTED;
            case NOTICE_PRESENTED -> target == VOICE_CAPTURED || target == EXPLICIT_GRANTED
                    || target == PARTIAL_GRANTED || target == DENIED;
            case VOICE_CAPTURED -> target == EXPLICIT_GRANTED || target == PARTIAL_GRANTED
                    || target == DENIED;
            case EXPLICIT_GRANTED -> target == REVOKED || target == EXPIRED
                    || target == DISPUTED || target == RE_CONSENT_REQUIRED;
            case PARTIAL_GRANTED -> target == EXPLICIT_GRANTED || target == REVOKED
                    || target == EXPIRED || target == DISPUTED || target == RE_CONSENT_REQUIRED;
            case DENIED -> target == DRAFT || target == RE_CONSENT_REQUIRED;
            case REVOKED -> target == RE_CONSENT_REQUIRED;
            case EXPIRED -> target == RE_CONSENT_REQUIRED;
            case DISPUTED -> target == EXPLICIT_GRANTED || target == REVOKED;
            case RE_CONSENT_REQUIRED -> target == DRAFT || target == NOTICE_PRESENTED;
        };
    }
}
