package com.ucm.repository;

import com.ucm.model.RightsRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface RightsRequestRepository extends JpaRepository<RightsRequest, Long> {
    Optional<RightsRequest> findByRequestId(String requestId);
    List<RightsRequest> findByPrincipalId(Long principalId);
    List<RightsRequest> findByFiduciaryId(Long fiduciaryId);
    List<RightsRequest> findByStatus(String status);
    List<RightsRequest> findByRightType(String rightType);
}
