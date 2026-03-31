package com.ucm.model;

import com.ucm.model.enums.ConsentStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ConsentStatus — State Machine Validation")
class ConsentStatusTest {

    // === Valid transitions ===
    static Stream<Arguments> validTransitions() {
        return Stream.of(
            Arguments.of(ConsentStatus.DRAFT, ConsentStatus.NOTICE_PRESENTED),
            Arguments.of(ConsentStatus.NOTICE_PRESENTED, ConsentStatus.VOICE_CAPTURED),
            Arguments.of(ConsentStatus.NOTICE_PRESENTED, ConsentStatus.EXPLICIT_GRANTED),
            Arguments.of(ConsentStatus.NOTICE_PRESENTED, ConsentStatus.PARTIAL_GRANTED),
            Arguments.of(ConsentStatus.NOTICE_PRESENTED, ConsentStatus.DENIED),
            Arguments.of(ConsentStatus.VOICE_CAPTURED, ConsentStatus.EXPLICIT_GRANTED),
            Arguments.of(ConsentStatus.VOICE_CAPTURED, ConsentStatus.DENIED),
            Arguments.of(ConsentStatus.EXPLICIT_GRANTED, ConsentStatus.REVOKED),
            Arguments.of(ConsentStatus.EXPLICIT_GRANTED, ConsentStatus.EXPIRED),
            Arguments.of(ConsentStatus.EXPLICIT_GRANTED, ConsentStatus.DISPUTED),
            Arguments.of(ConsentStatus.DENIED, ConsentStatus.DRAFT),
            Arguments.of(ConsentStatus.REVOKED, ConsentStatus.RE_CONSENT_REQUIRED),
            Arguments.of(ConsentStatus.RE_CONSENT_REQUIRED, ConsentStatus.DRAFT)
        );
    }

    @ParameterizedTest(name = "{0} → {1}")
    @MethodSource("validTransitions")
    @DisplayName("should allow valid transitions")
    void shouldAllowValidTransitions(ConsentStatus from, ConsentStatus to) {
        assertTrue(from.canTransitionTo(to));
    }

    // === Invalid transitions ===
    static Stream<Arguments> invalidTransitions() {
        return Stream.of(
            Arguments.of(ConsentStatus.DRAFT, ConsentStatus.EXPLICIT_GRANTED),
            Arguments.of(ConsentStatus.DRAFT, ConsentStatus.REVOKED),
            Arguments.of(ConsentStatus.EXPLICIT_GRANTED, ConsentStatus.DRAFT),
            Arguments.of(ConsentStatus.REVOKED, ConsentStatus.EXPLICIT_GRANTED),
            Arguments.of(ConsentStatus.DENIED, ConsentStatus.EXPLICIT_GRANTED)
        );
    }

    @ParameterizedTest(name = "{0} → {1}")
    @MethodSource("invalidTransitions")
    @DisplayName("should reject invalid transitions")
    void shouldRejectInvalidTransitions(ConsentStatus from, ConsentStatus to) {
        assertFalse(from.canTransitionTo(to));
    }

    @Test
    @DisplayName("isActive should be true only for GRANTED statuses")
    void shouldIdentifyActiveStatuses() {
        assertTrue(ConsentStatus.EXPLICIT_GRANTED.isActive());
        assertTrue(ConsentStatus.PARTIAL_GRANTED.isActive());
        assertFalse(ConsentStatus.DRAFT.isActive());
        assertFalse(ConsentStatus.REVOKED.isActive());
    }

    @Test
    @DisplayName("isTerminal should be true for DENIED, REVOKED, EXPIRED")
    void shouldIdentifyTerminalStatuses() {
        assertTrue(ConsentStatus.DENIED.isTerminal());
        assertTrue(ConsentStatus.REVOKED.isTerminal());
        assertTrue(ConsentStatus.EXPIRED.isTerminal());
        assertFalse(ConsentStatus.EXPLICIT_GRANTED.isTerminal());
        assertFalse(ConsentStatus.DRAFT.isTerminal());
    }
}
