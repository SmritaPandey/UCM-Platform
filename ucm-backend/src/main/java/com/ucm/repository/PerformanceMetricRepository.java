package com.ucm.repository;
import com.ucm.model.PerformanceMetric;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface PerformanceMetricRepository extends JpaRepository<PerformanceMetric, Long> {
    List<PerformanceMetric> findByMetricType(String metricType);
    List<PerformanceMetric> findTop100ByOrderByRecordedAtDesc();
}
