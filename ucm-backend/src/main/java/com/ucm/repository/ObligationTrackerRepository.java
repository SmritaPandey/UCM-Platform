package com.ucm.repository;

import com.ucm.model.ObligationTracker;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ObligationTrackerRepository extends JpaRepository<ObligationTracker, Long> {
    Optional<ObligationTracker> findByTrackerId(String trackerId);
    List<ObligationTracker> findByFiduciaryId(Long fiduciaryId);
    List<ObligationTracker> findByStatus(String status);
    List<ObligationTracker> findByObligationType(String obligationType);
}
