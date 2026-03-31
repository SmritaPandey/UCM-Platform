package com.ucm.controller;

import com.ucm.service.PerformanceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController @RequestMapping("/api/v1/performance")
public class PerformanceController {

    private final PerformanceService service;
    public PerformanceController(PerformanceService service) { this.service = service; }

    @PostMapping("/record")
    public ResponseEntity<?> record(@RequestBody Map<String, Object> req) {
        return ResponseEntity.ok(service.recordMetric(
            (String) req.getOrDefault("metricType", "API"),
            (String) req.getOrDefault("endpoint", "/"),
            Double.parseDouble(req.getOrDefault("responseTime", 50).toString()),
            Double.parseDouble(req.getOrDefault("throughput", 1000).toString()),
            Double.parseDouble(req.getOrDefault("errorRate", 0.1).toString()),
            Integer.parseInt(req.getOrDefault("concurrentUsers", 100).toString())));
    }

    @GetMapping("/health")
    public ResponseEntity<?> health() { return ResponseEntity.ok(service.getSystemHealth()); }

    @GetMapping("/sla")
    public ResponseEntity<?> sla() { return ResponseEntity.ok(service.getSLAReport()); }

    @GetMapping("/metrics")
    public ResponseEntity<?> metrics() { return ResponseEntity.ok(service.getRecentMetrics()); }

    @GetMapping("/stats")
    public ResponseEntity<?> getStats() { return ResponseEntity.ok(service.getStats()); }
}
