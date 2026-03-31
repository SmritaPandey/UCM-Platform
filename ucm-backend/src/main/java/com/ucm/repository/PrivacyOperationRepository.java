package com.ucm.repository;
import com.ucm.model.PrivacyOperation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface PrivacyOperationRepository extends JpaRepository<PrivacyOperation, Long> {
    List<PrivacyOperation> findByOperationType(String operationType);
    List<PrivacyOperation> findByStatus(String status);
}
