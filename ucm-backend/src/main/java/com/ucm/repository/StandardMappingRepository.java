package com.ucm.repository;
import com.ucm.model.StandardMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface StandardMappingRepository extends JpaRepository<StandardMapping, Long> {
    List<StandardMapping> findBySourceStandard(String sourceStandard);
    List<StandardMapping> findBySourceStandardAndTargetStandard(String source, String target);
}
