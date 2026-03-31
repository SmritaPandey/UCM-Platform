package com.ucm.repository;

import com.ucm.model.GapReport;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface GapReportRepository extends JpaRepository<GapReport, Long> {
    Optional<GapReport> findByReportId(String reportId);
    List<GapReport> findBySessionId(String sessionId);
    List<GapReport> findBySectorCode(String sectorCode);
    List<GapReport> findByFiduciaryId(Long fiduciaryId);
}
