package com.parkjunhyung.IryeokFitAi.domain.feedback.dto;

import com.parkjunhyung.IryeokFitAi.domain.feedback.entity.ENUM.FeedbackPriority;
import com.parkjunhyung.IryeokFitAi.domain.feedback.entity.ENUM.FeedbackStatus;
import com.parkjunhyung.IryeokFitAi.domain.feedback.entity.Feedback;

import java.time.LocalDateTime;

public record FeedbackDto(
        Long id,
        Long reportId,
        String category,
        FeedbackPriority priority,
        String detailText,
        String suggestionText,
        FeedbackStatus status,
        LocalDateTime createdAt
) {
    public static FeedbackDto from(Feedback feedback) {
        return new FeedbackDto(
                feedback.getId(),
                feedback.getReport().getId(),
                feedback.getCategory(),
                feedback.getPriority(),
                feedback.getDetailText(),
                feedback.getSuggestionText(),
                feedback.getStatus(),
                feedback.getCreatedAt()
        );
    }
}
