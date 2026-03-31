package com.ucm.repository;
import com.ucm.model.BiasReport;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface BiasReportRepository extends JpaRepository<BiasReport, Long> {
    List<BiasReport> findByModelId(String modelId);
    List<BiasReport> findByStatus(String status);
}
