package com.ucm.repository;
import com.ucm.model.ConsentMarketplace;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ConsentMarketplaceRepository extends JpaRepository<ConsentMarketplace, Long> {
    List<ConsentMarketplace> findByStatus(String status);
    List<ConsentMarketplace> findBySectorCode(String sectorCode);
}
