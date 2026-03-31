package com.ucm.repository;

import com.ucm.model.AssessmentQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AssessmentQuestionRepository extends JpaRepository<AssessmentQuestion, Long> {
    Optional<AssessmentQuestion> findByQuestionId(String questionId);
    List<AssessmentQuestion> findBySectorCodeAndActiveOrderBySequenceOrder(String sectorCode, Integer active);
    List<AssessmentQuestion> findByDpdpSectionAndActive(String dpdpSection, Integer active);
    List<AssessmentQuestion> findByCategoryAndActive(String category, Integer active);
    List<AssessmentQuestion> findByActive(Integer active);
}
