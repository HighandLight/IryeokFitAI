package com.parkjunhyung.IryeokFitAi.domain.feedback.repository;

import com.parkjunhyung.IryeokFitAi.domain.feedback.entity.FeedbackCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FeedbackCategoryRepository extends JpaRepository<FeedbackCategory, Long> {
}
