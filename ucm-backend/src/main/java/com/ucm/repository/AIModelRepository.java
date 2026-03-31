package com.ucm.repository;
import com.ucm.model.AIModel;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;
public interface AIModelRepository extends JpaRepository<AIModel, Long> {
    Optional<AIModel> findByModelId(String modelId);
    List<AIModel> findByStatus(String status);
    List<AIModel> findByRiskLevel(String riskLevel);
}
