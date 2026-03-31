package com.ucm.service;

import com.ucm.model.ConsentRecord;
import com.ucm.model.enums.ConsentStatus;
import com.ucm.repository.ConsentRecordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ConsentService — DPDP Consent Lifecycle")
class ConsentServiceTest {

    @Mock private ConsentRecordRepository consentRepo;
    @Mock private AuditService auditService;
    @InjectMocks private ConsentService consentService;

    private ConsentRecord draftRecord;

    @BeforeEach
    void setUp() {
        draftRecord = new ConsentRecord();
        draftRecord.setId(1L);
        draftRecord.setConsentId("test-consent-001");
        draftRecord.setPrincipalId(100L);
        draftRecord.setSectorId(1L);
        draftRecord.setStatus(ConsentStatus.DRAFT);
        draftRecord.setVersion(1);
        draftRecord.setLanguage("en");
    }

    @Nested
    @DisplayName("Create Consent")
    class CreateConsentTests {

        @Test
        @DisplayName("should create a new consent record with DRAFT status")
        void shouldCreateConsentWithDraftStatus() {
            ConsentRecord input = new ConsentRecord();
            input.setPrincipalId(100L);
            input.setSectorId(1L);
            input.setConsentText("I consent to processing");

            when(consentRepo.save(any(ConsentRecord.class))).thenAnswer(inv -> {
                ConsentRecord saved = inv.getArgument(0);
                saved.setId(1L);
                return saved;
            });

            ConsentRecord result = consentService.createConsent(input);

            assertNotNull(result.getConsentId(), "UUID should be generated");
            assertEquals(ConsentStatus.DRAFT, result.getStatus());
            assertEquals(1, result.getVersion());
            assertNotNull(result.getCreatedAt());
            verify(auditService).log(eq("CONSENT"), anyString(), eq("CREATED"), eq("SYSTEM"), isNull(), anyString());
        }
    }

    @Nested
    @DisplayName("Consent Lifecycle Transitions")
    class LifecycleTests {

        @Test
        @DisplayName("DRAFT → NOTICE_PRESENTED")
        void shouldPresentNotice() {
            when(consentRepo.findByConsentId("test-consent-001")).thenReturn(Optional.of(draftRecord));
            when(consentRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

            ConsentRecord result = consentService.presentNotice("test-consent-001");
            assertEquals(ConsentStatus.NOTICE_PRESENTED, result.getStatus());
        }

        @Test
        @DisplayName("NOTICE_PRESENTED → EXPLICIT_GRANTED")
        void shouldGrantConsent() {
            draftRecord.setStatus(ConsentStatus.NOTICE_PRESENTED);
            when(consentRepo.findByConsentId("test-consent-001")).thenReturn(Optional.of(draftRecord));
            when(consentRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

            ConsentRecord result = consentService.grantConsent("test-consent-001");
            assertEquals(ConsentStatus.EXPLICIT_GRANTED, result.getStatus());
            assertNotNull(result.getGrantedAt());
        }

        @Test
        @DisplayName("NOTICE_PRESENTED → PARTIAL_GRANTED")
        void shouldPartialGrant() {
            draftRecord.setStatus(ConsentStatus.NOTICE_PRESENTED);
            when(consentRepo.findByConsentId("test-consent-001")).thenReturn(Optional.of(draftRecord));
            when(consentRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

            ConsentRecord result = consentService.partialGrant("test-consent-001");
            assertEquals(ConsentStatus.PARTIAL_GRANTED, result.getStatus());
        }

        @Test
        @DisplayName("NOTICE_PRESENTED → DENIED")
        void shouldDenyConsent() {
            draftRecord.setStatus(ConsentStatus.NOTICE_PRESENTED);
            when(consentRepo.findByConsentId("test-consent-001")).thenReturn(Optional.of(draftRecord));
            when(consentRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

            ConsentRecord result = consentService.denyConsent("test-consent-001");
            assertEquals(ConsentStatus.DENIED, result.getStatus());
        }

        @Test
        @DisplayName("EXPLICIT_GRANTED → REVOKED")
        void shouldRevokeConsent() {
            draftRecord.setStatus(ConsentStatus.EXPLICIT_GRANTED);
            when(consentRepo.findByConsentId("test-consent-001")).thenReturn(Optional.of(draftRecord));
            when(consentRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

            ConsentRecord result = consentService.revokeConsent("test-consent-001");
            assertEquals(ConsentStatus.REVOKED, result.getStatus());
            assertNotNull(result.getRevokedAt());
        }

        @Test
        @DisplayName("EXPLICIT_GRANTED → DISPUTED")
        void shouldDisputeConsent() {
            draftRecord.setStatus(ConsentStatus.EXPLICIT_GRANTED);
            when(consentRepo.findByConsentId("test-consent-001")).thenReturn(Optional.of(draftRecord));
            when(consentRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

            ConsentRecord result = consentService.dispute("test-consent-001");
            assertEquals(ConsentStatus.DISPUTED, result.getStatus());
        }

        @Test
        @DisplayName("should reject invalid state transitions")
        void shouldRejectInvalidTransition() {
            // DRAFT → EXPLICIT_GRANTED is not allowed (must go through NOTICE_PRESENTED)
            when(consentRepo.findByConsentId("test-consent-001")).thenReturn(Optional.of(draftRecord));

            assertThrows(IllegalStateException.class, () ->
                consentService.grantConsent("test-consent-001")
            );
        }

        @Test
        @DisplayName("should throw for non-existent consent")
        void shouldThrowForMissingConsent() {
            when(consentRepo.findByConsentId("non-existent")).thenReturn(Optional.empty());

            assertThrows(IllegalArgumentException.class, () ->
                consentService.presentNotice("non-existent")
            );
        }
    }

    @Nested
    @DisplayName("CRUD Operations")
    class CrudTests {

        @Test
        @DisplayName("should update consent text and increment version")
        void shouldUpdateConsent() {
            when(consentRepo.findByConsentId("test-consent-001")).thenReturn(Optional.of(draftRecord));
            when(consentRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

            ConsentRecord updates = new ConsentRecord();
            updates.setConsentText("Updated consent text");
            updates.setLanguage("hi");

            ConsentRecord result = consentService.updateConsent("test-consent-001", updates);
            assertEquals("Updated consent text", result.getConsentText());
            assertEquals("hi", result.getLanguage());
            assertEquals(2, result.getVersion());
        }

        @Test
        @DisplayName("should delete consent and log audit")
        void shouldDeleteConsent() {
            when(consentRepo.findByConsentId("test-consent-001")).thenReturn(Optional.of(draftRecord));

            consentService.deleteConsent("test-consent-001");

            verify(consentRepo).delete(draftRecord);
            verify(auditService).log(eq("CONSENT"), eq("test-consent-001"), eq("DELETED"), anyString(), isNull(), anyString());
        }

        @Test
        @DisplayName("should get all consents")
        void shouldGetAllConsents() {
            when(consentRepo.findAll()).thenReturn(List.of(draftRecord));
            assertEquals(1, consentService.getAllConsents().size());
        }

        @Test
        @DisplayName("should get consents by principal")
        void shouldGetByPrincipal() {
            when(consentRepo.findByPrincipalId(100L)).thenReturn(List.of(draftRecord));
            assertEquals(1, consentService.getByPrincipal(100L).size());
        }
    }

    @Nested
    @DisplayName("Dashboard Stats")
    class DashboardTests {

        @Test
        @DisplayName("should return dashboard statistics")
        void shouldReturnDashboardStats() {
            when(consentRepo.count()).thenReturn(42L);
            when(consentRepo.countGroupByStatus()).thenReturn(List.of(
                new Object[]{"DRAFT", 10L}, new Object[]{"EXPLICIT_GRANTED", 32L}
            ));
            when(consentRepo.countGroupBySector()).thenReturn(List.of(
                new Object[]{1L, 20L}, new Object[]{2L, 22L}
            ));

            Map<String, Object> stats = consentService.getDashboardStats();
            assertEquals(42L, stats.get("total"));
            assertNotNull(stats.get("byStatus"));
            assertNotNull(stats.get("bySector"));
        }
    }
}
