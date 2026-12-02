package com.parkjunhyung.IryeokFitAi.domain.feedback.dto;

import com.parkjunhyung.IryeokFitAi.domain.feedback.entity.FeedbackCategory;

public record FeedbackCategoryDto(Long id, String name) {
    public static FeedbackCategoryDto from(FeedbackCategory category) {
        return new FeedbackCategoryDto(category.getId(), category.getName());
    }
}
