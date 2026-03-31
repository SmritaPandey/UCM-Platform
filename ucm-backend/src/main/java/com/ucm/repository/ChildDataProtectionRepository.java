package com.ucm.repository;

import com.ucm.model.ChildDataProtection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface ChildDataProtectionRepository extends JpaRepository<ChildDataProtection, Long> {
    Optional<ChildDataProtection> findByProtectionId(String protectionId);
    Optional<ChildDataProtection> findByPrincipalId(Long principalId);
}
