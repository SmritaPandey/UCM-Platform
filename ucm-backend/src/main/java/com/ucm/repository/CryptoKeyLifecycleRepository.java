package com.ucm.repository;
import com.ucm.model.CryptoKeyLifecycle;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;
public interface CryptoKeyLifecycleRepository extends JpaRepository<CryptoKeyLifecycle, Long> {
    Optional<CryptoKeyLifecycle> findByKeyId(String keyId);
    List<CryptoKeyLifecycle> findByKeyTypeAndStatus(String keyType, String status);
    List<CryptoKeyLifecycle> findByStatus(String status);
}
