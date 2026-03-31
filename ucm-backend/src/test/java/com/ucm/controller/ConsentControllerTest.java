package com.ucm.controller;

import com.ucm.model.ConsentRecord;
import com.ucm.model.enums.ConsentStatus;
import com.ucm.service.ConsentArtifactService;
import com.ucm.service.ConsentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ConsentController — REST API Tests")
class ConsentControllerTest {

    @Mock private ConsentService consentService;
    @Mock private ConsentArtifactService artifactService;
    @InjectMocks private ConsentController consentController;

    private ConsentRecord buildRecord() {
        ConsentRecord r = new ConsentRecord();
        r.setId(1L);
        r.setConsentId("c-001");
        r.setPrincipalId(100L);
        r.setSectorId(1L);
        r.setStatus(ConsentStatus.DRAFT);
        r.setVersion(1);
        r.setLanguage("en");
        return r;
    }

    @Nested
    @DisplayName("POST createConsent")
    class CreateTests {

        @Test
        @DisplayName("should create consent and return 200")
        void shouldCreateConsent() {
            ConsentRecord record = buildRecord();
            when(consentService.createConsent(any())).thenReturn(record);

            ResponseEntity<ConsentRecord> response = consentController.createConsent(record);

            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals("c-001", response.getBody().getConsentId());
            assertEquals(ConsentStatus.DRAFT, response.getBody().getStatus());
        }
    }

    @Nested
    @DisplayName("GET consents")
    class ReadTests {

        @Test
        @DisplayName("should return all consents")
        void shouldGetAll() {
            when(consentService.getAllConsents()).thenReturn(List.of(buildRecord()));

            ResponseEntity<List<ConsentRecord>> response = consentController.getAllConsents();
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(1, response.getBody().size());
        }

        @Test
        @DisplayName("should return consent by ID")
        void shouldGetById() {
            when(consentService.getByConsentId("c-001")).thenReturn(Optional.of(buildRecord()));

            ResponseEntity<ConsentRecord> response = consentController.getConsent("c-001");
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals("c-001", response.getBody().getConsentId());
        }

        @Test
        @DisplayName("should return 404 for missing consent")
        void shouldReturn404() {
            when(consentService.getByConsentId("missing")).thenReturn(Optional.empty());

            ResponseEntity<ConsentRecord> response = consentController.getConsent("missing");
            assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        }
    }

    @Nested
    @DisplayName("Lifecycle Endpoints")
    class LifecycleTests {

        @Test
        @DisplayName("grant should return granted record")
        void shouldGrantConsent() {
            ConsentRecord granted = buildRecord();
            granted.setStatus(ConsentStatus.EXPLICIT_GRANTED);
            when(consentService.grantConsent("c-001")).thenReturn(granted);

            ResponseEntity<ConsentRecord> response = consentController.grantConsent("c-001");
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(ConsentStatus.EXPLICIT_GRANTED, response.getBody().getStatus());
        }

        @Test
        @DisplayName("revoke should return revoked record")
        void shouldRevokeConsent() {
            ConsentRecord revoked = buildRecord();
            revoked.setStatus(ConsentStatus.REVOKED);
            when(consentService.revokeConsent("c-001")).thenReturn(revoked);

            ResponseEntity<ConsentRecord> response = consentController.revokeConsent("c-001");
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(ConsentStatus.REVOKED, response.getBody().getStatus());
        }

        @Test
        @DisplayName("deny should return denied record")
        void shouldDenyConsent() {
            ConsentRecord denied = buildRecord();
            denied.setStatus(ConsentStatus.DENIED);
            when(consentService.denyConsent("c-001")).thenReturn(denied);

            ResponseEntity<ConsentRecord> response = consentController.denyConsent("c-001");
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(ConsentStatus.DENIED, response.getBody().getStatus());
        }

        @Test
        @DisplayName("presentNotice should return notice-presented record")
        void shouldPresentNotice() {
            ConsentRecord presented = buildRecord();
            presented.setStatus(ConsentStatus.NOTICE_PRESENTED);
            when(consentService.presentNotice("c-001")).thenReturn(presented);

            ResponseEntity<ConsentRecord> response = consentController.presentNotice("c-001");
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(ConsentStatus.NOTICE_PRESENTED, response.getBody().getStatus());
        }
    }

    @Nested
    @DisplayName("Dashboard & Queries")
    class DashboardTests {

        @Test
        @DisplayName("dashboard should return stats")
        void shouldReturnDashboard() {
            Map<String, Object> stats = Map.of("total", 42L);
            when(consentService.getDashboardStats()).thenReturn(stats);

            ResponseEntity<Map<String, Object>> response = consentController.getDashboard();
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(42L, response.getBody().get("total"));
        }

        @Test
        @DisplayName("getByPrincipal should return consents")
        void shouldGetByPrincipal() {
            when(consentService.getByPrincipal(100L)).thenReturn(List.of(buildRecord()));

            ResponseEntity<List<ConsentRecord>> response = consentController.getByPrincipal(100L);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(1, response.getBody().size());
        }
    }

    @Nested
    @DisplayName("DELETE consent")
    class DeleteTests {

        @Test
        @DisplayName("should delete consent and return 204")
        void shouldDeleteConsent() {
            ResponseEntity<Void> response = consentController.deleteConsent("c-001");
            assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
            verify(consentService).deleteConsent("c-001");
        }
    }
}
