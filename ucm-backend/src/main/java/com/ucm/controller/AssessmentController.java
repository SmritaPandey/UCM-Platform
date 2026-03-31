package com.ucm.controller;

import com.ucm.model.AssessmentQuestion;
import com.ucm.model.GapReport;
import com.ucm.service.AssessmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/assessment")
@CrossOrigin(origins = "*")
public class AssessmentController {

    private final AssessmentService service;

    public AssessmentController(AssessmentService service) {
        this.service = service;
    }

    // --- Questions ---
    @GetMapping("/questions")
    public ResponseEntity<List<AssessmentQuestion>> getAllQuestions() {
        return ResponseEntity.ok(service.getAllActiveQuestions());
    }

    @GetMapping("/questions/sector/{sectorCode}")
    public ResponseEntity<List<AssessmentQuestion>> getQuestionsBySector(@PathVariable String sectorCode) {
        return ResponseEntity.ok(service.getQuestionsBySector(sectorCode));
    }

    @GetMapping("/questions/{questionId}")
    public ResponseEntity<AssessmentQuestion> getQuestion(@PathVariable String questionId) {
        return service.getQuestion(questionId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // --- Gap Analysis ---
    @PostMapping("/gap-analysis")
    public ResponseEntity<GapReport> generateGapReport(@RequestBody Map<String, Object> body) {
        String sessionId = (String) body.get("sessionId");
        String sectorCode = (String) body.get("sectorCode");
        Long fiduciaryId = body.get("fiduciaryId") != null ? Long.valueOf(body.get("fiduciaryId").toString()) : null;

        @SuppressWarnings("unchecked")
        Map<String, Integer> responses = (Map<String, Integer>) body.get("responses");

        return ResponseEntity.ok(service.generateGapReport(sessionId, sectorCode, fiduciaryId, responses));
    }

    @GetMapping("/reports/{reportId}")
    public ResponseEntity<GapReport> getReport(@PathVariable String reportId) {
        return service.getReport(reportId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/reports/sector/{sectorCode}")
    public ResponseEntity<List<GapReport>> getReportsBySector(@PathVariable String sectorCode) {
        return ResponseEntity.ok(service.getReportsBySector(sectorCode));
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        return ResponseEntity.ok(service.getStats());
    }
}
