package com.ucm.service;

import com.ucm.model.RiskRegister;
import com.ucm.repository.RiskRegisterRepository;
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
@DisplayName("GRCService — Risk & Compliance Engine")
class GRCServiceTest {

    @Mock private RiskRegisterRepository riskRepo;
    @InjectMocks private GRCService grcService;

    private RiskRegister testRisk;

    @BeforeEach
    void setUp() {
        testRisk = new RiskRegister();
        testRisk.setId(1L);
        testRisk.setRiskId("RISK-test-001");
        testRisk.setSectorCode("ALL");
        testRisk.setCategory("CONSENT");
        testRisk.setTitle("Missing Consent");
        testRisk.setLikelihood(4);
        testRisk.setImpact(5);
        testRisk.setRiskScore(20.0);
        testRisk.setRiskLevel("CRITICAL");
        testRisk.setStatus("OPEN");
    }

    @Nested
    @DisplayName("Risk CRUD")
    class CrudTests {

        @Test
        @DisplayName("should create risk with auto-calculated score and level")
        void shouldCreateRisk() {
            RiskRegister input = new RiskRegister();
            input.setCategory("BREACH");
            input.setTitle("Delayed Notification");
            input.setLikelihood(3);
            input.setImpact(5);

            when(riskRepo.save(any())).thenAnswer(inv -> {
                RiskRegister saved = inv.getArgument(0);
                saved.setId(1L);
                return saved;
            });

            RiskRegister result = grcService.create(input);

            assertNotNull(result.getRiskId());
            assertTrue(result.getRiskId().startsWith("RISK-"));
            assertEquals(15.0, result.getRiskScore());
            assertEquals("HIGH", result.getRiskLevel());
        }

        @Test
        @DisplayName("should update risk and recalculate score")
        void shouldUpdateRisk() {
            when(riskRepo.findByRiskId("RISK-test-001")).thenReturn(Optional.of(testRisk));
            when(riskRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

            RiskRegister updates = new RiskRegister();
            updates.setLikelihood(2);
            updates.setImpact(3);

            RiskRegister result = grcService.update("RISK-test-001", updates);
            assertEquals(6.0, result.getRiskScore());
            assertEquals("MEDIUM", result.getRiskLevel());
        }
    }

    @Nested
    @DisplayName("Risk Scoring")
    class ScoringTests {

        @Test
        @DisplayName("5x5 = CRITICAL (score >= 20)")
        void shouldBeCritical() {
            RiskRegister r = new RiskRegister();
            r.setLikelihood(4); r.setImpact(5);
            when(riskRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));
            RiskRegister result = grcService.create(r);
            assertEquals("CRITICAL", result.getRiskLevel());
        }

        @Test
        @DisplayName("3x4 = HIGH (score >= 12)")
        void shouldBeHigh() {
            RiskRegister r = new RiskRegister();
            r.setLikelihood(3); r.setImpact(4);
            when(riskRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));
            RiskRegister result = grcService.create(r);
            assertEquals("HIGH", result.getRiskLevel());
        }

        @Test
        @DisplayName("2x3 = MEDIUM (score >= 6)")
        void shouldBeMedium() {
            RiskRegister r = new RiskRegister();
            r.setLikelihood(2); r.setImpact(3);
            when(riskRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));
            RiskRegister result = grcService.create(r);
            assertEquals("MEDIUM", result.getRiskLevel());
        }

        @Test
        @DisplayName("1x2 = LOW (score < 6)")
        void shouldBeLow() {
            RiskRegister r = new RiskRegister();
            r.setLikelihood(1); r.setImpact(2);
            when(riskRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));
            RiskRegister result = grcService.create(r);
            assertEquals("LOW", result.getRiskLevel());
        }
    }

    @Nested
    @DisplayName("Queries & Heatmap")
    class QueryTests {

        @Test
        @DisplayName("should get sector risks (ALL + sector-specific)")
        void shouldGetBySector() {
            RiskRegister allRisk = new RiskRegister();
            allRisk.setSectorCode("ALL");
            RiskRegister bfsiRisk = new RiskRegister();
            bfsiRisk.setSectorCode("BFSI");

            when(riskRepo.findBySectorCode("ALL")).thenReturn(List.of(allRisk));
            when(riskRepo.findBySectorCode("BFSI")).thenReturn(List.of(bfsiRisk));

            List<RiskRegister> results = grcService.getBySector("BFSI");
            assertEquals(2, results.size());
        }

        @Test
        @DisplayName("should generate heatmap data")
        void shouldGenerateHeatmap() {
            testRisk.setLikelihood(4); testRisk.setImpact(5);
            when(riskRepo.findAll()).thenReturn(List.of(testRisk));

            Map<String, Object> heatmap = grcService.getHeatmap(null);
            assertNotNull(heatmap.get("matrix"));
            assertEquals(1, heatmap.get("totalRisks"));
        }

        @Test
        @DisplayName("should return dashboard stats")
        void shouldReturnStats() {
            when(riskRepo.findAll()).thenReturn(List.of(testRisk));

            Map<String, Object> stats = grcService.getStats();
            assertEquals(1, stats.get("totalRisks"));
            assertEquals(1L, stats.get("open"));
            assertEquals(1L, stats.get("critical"));
        }
    }
}
