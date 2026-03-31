package com.ucm.repository;

import com.ucm.model.Grievance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface GrievanceRepository extends JpaRepository<Grievance, Long> {
    Optional<Grievance> findByGrievanceId(String grievanceId);
    List<Grievance> findByPrincipalId(Long principalId);
    List<Grievance> findByFiduciaryId(Long fiduciaryId);
    List<Grievance> findByStatus(String status);
    List<Grievance> findByCategory(String category);
    List<Grievance> findByPriority(String priority);
}
