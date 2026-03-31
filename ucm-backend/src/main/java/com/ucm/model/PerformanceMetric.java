package com.ucm.model;
import jakarta.persistence.*;
@Entity @Table(name = "performance_metrics")
public class PerformanceMetric {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "metric_id", unique = true) private String metricId;
    @Column(name = "metric_type") private String metricType;
    private String endpoint;
    @Column(name = "response_time") private Double responseTime;
    private Double throughput;
    @Column(name = "error_rate") private Double errorRate;
    @Column(name = "concurrent_users") private Integer concurrentUsers = 0;
    @Column(name = "cpu_usage") private Double cpuUsage;
    @Column(name = "memory_usage") private Double memoryUsage;
    @Column(name = "recorded_at") private String recordedAt;
    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getMetricId() { return metricId; } public void setMetricId(String v) { this.metricId = v; }
    public String getMetricType() { return metricType; } public void setMetricType(String v) { this.metricType = v; }
    public String getEndpoint() { return endpoint; } public void setEndpoint(String v) { this.endpoint = v; }
    public Double getResponseTime() { return responseTime; } public void setResponseTime(Double v) { this.responseTime = v; }
    public Double getThroughput() { return throughput; } public void setThroughput(Double v) { this.throughput = v; }
    public Double getErrorRate() { return errorRate; } public void setErrorRate(Double v) { this.errorRate = v; }
    public Integer getConcurrentUsers() { return concurrentUsers; } public void setConcurrentUsers(Integer v) { this.concurrentUsers = v; }
    public Double getCpuUsage() { return cpuUsage; } public void setCpuUsage(Double v) { this.cpuUsage = v; }
    public Double getMemoryUsage() { return memoryUsage; } public void setMemoryUsage(Double v) { this.memoryUsage = v; }
    public String getRecordedAt() { return recordedAt; } public void setRecordedAt(String v) { this.recordedAt = v; }
}
