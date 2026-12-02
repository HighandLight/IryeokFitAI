package com.parkjunhyung.IryeokFitAi.domain.feedback.service;

import com.parkjunhyung.IryeokFitAi.domain.feedback.entity.FeedbackCategory;
import com.parkjunhyung.IryeokFitAi.domain.feedback.repository.FeedbackCategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FeedbackCategoryService {
    private final FeedbackCategoryRepository feedbackCategoryRepository;

    public List<FeedbackCategory> getAllCategories() {
        return feedbackCategoryRepository.findAll();
    }
}
