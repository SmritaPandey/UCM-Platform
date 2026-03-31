package com.ucm.service;

import com.ucm.model.PerformanceMetric;
import com.ucm.repository.PerformanceMetricRepository;
import org.springframework.stereotype.Service;
import java.lang.management.ManagementFactory;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Performance & Scale Service — System metrics collection and SLA monitoring.
 * Designed for 100M+ users with <200ms response time target.
 */
@Service
public class PerformanceService {

    private final PerformanceMetricRepository metricRepo;

    public PerformanceService(PerformanceMetricRepository metricRepo) { this.metricRepo = metricRepo; }

    /** Record a performance measurement */
    public PerformanceMetric recordMetric(String metricType, String endpoint, double responseTime,
                                          double throughput, double errorRate, int concurrentUsers) {
        Runtime rt = Runtime.getRuntime();
        PerformanceMetric m = new PerformanceMetric();
        m.setMetricId("PERF-" + UUID.randomUUID().toString().substring(0, 8));
        m.setMetricType(metricType);
        m.setEndpoint(endpoint);
        m.setResponseTime(responseTime);
        m.setThroughput(throughput);
        m.setErrorRate(errorRate);
        m.setConcurrentUsers(concurrentUsers);
        m.setCpuUsage(ManagementFactory.getOperatingSystemMXBean().getSystemLoadAverage());
        m.setMemoryUsage((double)(rt.totalMemory() - rt.freeMemory()) / rt.maxMemory() * 100);
        m.setRecordedAt(LocalDateTime.now().toString());
        return metricRepo.save(m);
    }

    /** Get current system health */
    public Map<String, Object> getSystemHealth() {
        Runtime rt = Runtime.getRuntime();
        Map<String, Object> health = new LinkedHashMap<>();
        health.put("status", "UP");
        health.put("memoryUsed", (rt.totalMemory() - rt.freeMemory()) / 1024 / 1024 + " MB");
        health.put("memoryMax", rt.maxMemory() / 1024 / 1024 + " MB");
        health.put("memoryPercent", Math.round((double)(rt.totalMemory() - rt.freeMemory()) / rt.maxMemory() * 100) + "%");
        health.put("availableProcessors", rt.availableProcessors());
        health.put("jvmUptime", ManagementFactory.getRuntimeMXBean().getUptime() / 1000 + "s");
        health.put("timestamp", LocalDateTime.now().toString());
        return health;
    }

    /** Get SLA compliance report */
    public Map<String, Object> getSLAReport() {
        List<PerformanceMetric> recent = metricRepo.findTop100ByOrderByRecordedAtDesc();
        Map<String, Object> sla = new LinkedHashMap<>();
        if (recent.isEmpty()) { sla.put("data", "No metrics recorded yet"); return sla; }
        double avgResponse = recent.stream().mapToDouble(PerformanceMetric::getResponseTime).average().orElse(0);
        double p99 = recent.stream().mapToDouble(PerformanceMetric::getResponseTime).sorted().skip((long)(recent.size() * 0.99)).findFirst().orElse(0);
        sla.put("averageResponseMs", Math.round(avgResponse * 100.0) / 100.0);
        sla.put("p99ResponseMs", Math.round(p99 * 100.0) / 100.0);
        sla.put("slaTarget", "200ms");
        sla.put("slaCompliant", avgResponse < 200);
        sla.put("samplesAnalyzed", recent.size());
        return sla;
    }

    public List<PerformanceMetric> getRecentMetrics() { return metricRepo.findTop100ByOrderByRecordedAtDesc(); }
    public Map<String, Object> getStats() {
        Map<String, Object> s = new LinkedHashMap<>();
        s.put("totalMetrics", metricRepo.count());
        return s;
    }
}
