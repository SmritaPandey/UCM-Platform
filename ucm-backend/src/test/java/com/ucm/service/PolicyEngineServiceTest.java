package com.ucm.service;

import com.ucm.model.Policy;
import com.ucm.repository.PolicyRepository;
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
@DisplayName("PolicyEngineService — ISO Lifecycle Management")
class PolicyEngineServiceTest {

    @Mock private PolicyRepository policyRepo;
    @InjectMocks private PolicyEngineService policyService;

    private Policy draftPolicy;

    @BeforeEach
    void setUp() {
        draftPolicy = new Policy();
        draftPolicy.setId(1L);
        draftPolicy.setPolicyId("POL-test-001");
        draftPolicy.setTitle("Test Policy");
        draftPolicy.setCategory("CONSENT");
        draftPolicy.setSectorCode("ALL");
        draftPolicy.setStatus("DRAFT");
        draftPolicy.setVersion(1);
    }

    @Nested
    @DisplayName("CRUD Operations")
    class CrudTests {

        @Test
        @DisplayName("should create policy with DRAFT status and generated ID")
        void shouldCreatePolicy() {
            Policy input = new Policy();
            input.setTitle("New Policy");
            input.setCategory("CONSENT");
            input.setSectorCode("BFSI");

            when(policyRepo.save(any(Policy.class))).thenAnswer(inv -> {
                Policy saved = inv.getArgument(0);
                saved.setId(1L);
                return saved;
            });

            Policy result = policyService.create(input);

            assertNotNull(result.getPolicyId());
            assertTrue(result.getPolicyId().startsWith("POL-"));
            assertEquals("DRAFT", result.getStatus());
            assertEquals(1, result.getVersion());
            assertNotNull(result.getCreatedAt());
        }

        @Test
        @DisplayName("should update policy fields selectively")
        void shouldUpdatePolicy() {
            when(policyRepo.findByPolicyId("POL-test-001")).thenReturn(Optional.of(draftPolicy));
            when(policyRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

            Policy updates = new Policy();
            updates.setTitle("Updated Title");
            updates.setDescription("Updated desc");

            Policy result = policyService.update("POL-test-001", updates);
            assertEquals("Updated Title", result.getTitle());
            assertEquals("Updated desc", result.getDescription());
        }

        @Test
        @DisplayName("should archive policy on delete (soft delete)")
        void shouldArchivePolicy() {
            when(policyRepo.findByPolicyId("POL-test-001")).thenReturn(Optional.of(draftPolicy));
            when(policyRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

            policyService.delete("POL-test-001");
            assertEquals("ARCHIVED", draftPolicy.getStatus());
        }

        @Test
        @DisplayName("should throw for non-existent policy")
        void shouldThrowForMissing() {
            when(policyRepo.findByPolicyId("non-existent")).thenReturn(Optional.empty());
            assertThrows(RuntimeException.class, () ->
                policyService.update("non-existent", new Policy())
            );
        }
    }

    @Nested
    @DisplayName("Lifecycle Transitions")
    class LifecycleTests {

        @Test
        @DisplayName("DRAFT → REVIEW")
        void shouldSubmitForReview() {
            when(policyRepo.findByPolicyId("POL-test-001")).thenReturn(Optional.of(draftPolicy));
            when(policyRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

            Policy result = policyService.submitForReview("POL-test-001");
            assertEquals("REVIEW", result.getStatus());
        }

        @Test
        @DisplayName("REVIEW → APPROVED with approver")
        void shouldApprovePolicy() {
            draftPolicy.setStatus("REVIEW");
            when(policyRepo.findByPolicyId("POL-test-001")).thenReturn(Optional.of(draftPolicy));
            when(policyRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

            Policy result = policyService.approve("POL-test-001", "CTO");
            assertEquals("APPROVED", result.getStatus());
            assertEquals("CTO", result.getApprovedBy());
        }

        @Test
        @DisplayName("APPROVED → PUBLISHED with effective date")
        void shouldPublishPolicy() {
            draftPolicy.setStatus("APPROVED");
            when(policyRepo.findByPolicyId("POL-test-001")).thenReturn(Optional.of(draftPolicy));
            when(policyRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

            Policy result = policyService.publish("POL-test-001");
            assertEquals("PUBLISHED", result.getStatus());
            assertNotNull(result.getEffectiveDate());
        }

        @Test
        @DisplayName("PUBLISHED → RETIRED")
        void shouldRetirePolicy() {
            draftPolicy.setStatus("PUBLISHED");
            when(policyRepo.findByPolicyId("POL-test-001")).thenReturn(Optional.of(draftPolicy));
            when(policyRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

            Policy result = policyService.retire("POL-test-001");
            assertEquals("RETIRED", result.getStatus());
        }
    }

    @Nested
    @DisplayName("Queries")
    class QueryTests {

        @Test
        @DisplayName("should get applicable policies for a sector (ALL + sector-specific)")
        void shouldGetApplicablePolicies() {
            Policy allPolicy = new Policy();
            allPolicy.setPolicyId("POL-all");
            allPolicy.setSectorCode("ALL");
            allPolicy.setStatus("PUBLISHED");

            Policy bfsiPolicy = new Policy();
            bfsiPolicy.setPolicyId("POL-bfsi");
            bfsiPolicy.setSectorCode("BFSI");
            bfsiPolicy.setStatus("PUBLISHED");

            when(policyRepo.findBySectorCodeAndStatus("ALL", "PUBLISHED")).thenReturn(List.of(allPolicy));
            when(policyRepo.findBySectorCodeAndStatus("BFSI", "PUBLISHED")).thenReturn(List.of(bfsiPolicy));

            List<Policy> results = policyService.getApplicablePolicies("BFSI");
            assertEquals(2, results.size());
        }

        @Test
        @DisplayName("should return stats")
        void shouldReturnStats() {
            when(policyRepo.count()).thenReturn(14L);
            when(policyRepo.findByStatus("PUBLISHED")).thenReturn(List.of(draftPolicy));
            when(policyRepo.findByStatus("DRAFT")).thenReturn(List.of());
            when(policyRepo.findByStatus("REVIEW")).thenReturn(List.of());
            when(policyRepo.findByStatus("RETIRED")).thenReturn(List.of());

            Map<String, Object> stats = policyService.getStats();
            assertEquals(14L, stats.get("totalPolicies"));
        }
    }
}
