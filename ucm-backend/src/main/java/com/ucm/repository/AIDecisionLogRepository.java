package com.ucm.repository;
import com.ucm.model.AIDecisionLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface AIDecisionLogRepository extends JpaRepository<AIDecisionLog, Long> {
    List<AIDecisionLog> findByModelId(String modelId);
}
