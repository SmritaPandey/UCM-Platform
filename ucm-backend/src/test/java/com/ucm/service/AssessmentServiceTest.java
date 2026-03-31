package com.ucm.service;

import com.ucm.model.AssessmentQuestion;
import com.ucm.model.GapReport;
import com.ucm.repository.AssessmentQuestionRepository;
import com.ucm.repository.GapReportRepository;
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
@DisplayName("AssessmentService — Self-Assessment & Gap Analysis")
class AssessmentServiceTest {

    @Mock private AssessmentQuestionRepository questionRepo;
    @Mock private GapReportRepository reportRepo;
    @InjectMocks private AssessmentService assessmentService;

    private AssessmentQuestion sampleQuestion;

    @BeforeEach
    void setUp() {
        sampleQuestion = new AssessmentQuestion();
        sampleQuestion.setQuestionId("AQ-0001");
        sampleQuestion.setSectorCode("ALL");
        sampleQuestion.setCategory("CONSENT");
        sampleQuestion.setDpdpSection("Section 6");
        sampleQuestion.setQuestionText("Does your organization obtain consent?");
        sampleQuestion.setOptions("[\"Yes\",\"Partially\",\"No\",\"Not sure\"]");
        sampleQuestion.setCorrectOption(0);
        sampleQuestion.setImpactLevel("CRITICAL");
        sampleQuestion.setRemediation("Implement consent capture");
        sampleQuestion.setIsoMapping("ISO 27701:7.2.3");
        sampleQuestion.setGdprMapping("GDPR Article 7");
        sampleQuestion.setPenaltyInfo("Up to ₹250 Crore");
    }

    @Nested
    @DisplayName("Question Retrieval")
    class QuestionTests {

        @Test
        @DisplayName("should get questions for a sector (ALL + sector-specific)")
        void shouldGetQuestionsBySector() {
            when(questionRepo.findBySectorCodeAndActiveOrderBySequenceOrder("ALL", 1))
                    .thenReturn(List.of(sampleQuestion));
            when(questionRepo.findBySectorCodeAndActiveOrderBySequenceOrder("BFSI", 1))
                    .thenReturn(List.of());

            List<AssessmentQuestion> questions = assessmentService.getQuestionsBySector("BFSI");
            assertEquals(1, questions.size());
            assertEquals("AQ-0001", questions.get(0).getQuestionId());
        }

        @Test
        @DisplayName("should get single question by ID")
        void shouldGetQuestion() {
            when(questionRepo.findByQuestionId("AQ-0001")).thenReturn(Optional.of(sampleQuestion));
            assertTrue(assessmentService.getQuestion("AQ-0001").isPresent());
        }
    }

    @Nested
    @DisplayName("Gap Report Generation")
    class GapReportTests {

        @Test
        @DisplayName("should generate report with 100% score when all correct")
        void shouldGeneratePerfectReport() {
            when(questionRepo.findBySectorCodeAndActiveOrderBySequenceOrder("ALL", 1))
                    .thenReturn(List.of(sampleQuestion));
            when(questionRepo.findBySectorCodeAndActiveOrderBySequenceOrder("BFSI", 1))
                    .thenReturn(List.of());
            when(reportRepo.save(any(GapReport.class))).thenAnswer(inv -> inv.getArgument(0));

            Map<String, Integer> responses = new HashMap<>();
            responses.put("AQ-0001", 0); // correct answer

            GapReport report = assessmentService.generateGapReport("session-1", "BFSI", 1L, responses);

            assertEquals(100.0, report.getComplianceScore());
            assertEquals("LOW", report.getRiskRating());
            assertEquals("FULLY_COMPLIANT", report.getCertificateLevel());
            assertEquals(1, report.getTotalQuestions());
            assertEquals(1, report.getCorrectAnswers());
        }

        @Test
        @DisplayName("should generate report with 0% score when all wrong")
        void shouldGenerateFailReport() {
            when(questionRepo.findBySectorCodeAndActiveOrderBySequenceOrder("ALL", 1))
                    .thenReturn(List.of(sampleQuestion));
            when(questionRepo.findBySectorCodeAndActiveOrderBySequenceOrder("BFSI", 1))
                    .thenReturn(List.of());
            when(reportRepo.save(any(GapReport.class))).thenAnswer(inv -> inv.getArgument(0));

            Map<String, Integer> responses = new HashMap<>();
            responses.put("AQ-0001", 2); // wrong answer

            GapReport report = assessmentService.generateGapReport("session-2", "BFSI", 1L, responses);

            assertEquals(0.0, report.getComplianceScore());
            assertEquals("CRITICAL", report.getRiskRating());
            assertEquals("NON_COMPLIANT", report.getCertificateLevel());
        }

        @Test
        @DisplayName("should handle missing responses as wrong")
        void shouldHandleMissingResponses() {
            when(questionRepo.findBySectorCodeAndActiveOrderBySequenceOrder("ALL", 1))
                    .thenReturn(List.of(sampleQuestion));
            when(questionRepo.findBySectorCodeAndActiveOrderBySequenceOrder("BFSI", 1))
                    .thenReturn(List.of());
            when(reportRepo.save(any(GapReport.class))).thenAnswer(inv -> inv.getArgument(0));

            Map<String, Integer> responses = new HashMap<>(); // no responses

            GapReport report = assessmentService.generateGapReport("session-3", "BFSI", 1L, responses);
            assertEquals(0.0, report.getComplianceScore());
        }
    }

    @Nested
    @DisplayName("Stats")
    class StatsTests {

        @Test
        @DisplayName("should return assessment stats")
        void shouldReturnStats() {
            when(questionRepo.count()).thenReturn(12L);
            when(reportRepo.count()).thenReturn(5L);
            when(reportRepo.findAll()).thenReturn(List.of());

            Map<String, Object> stats = assessmentService.getStats();
            assertEquals(12L, stats.get("totalQuestions"));
            assertEquals(5L, stats.get("totalReports"));
        }
    }
}
