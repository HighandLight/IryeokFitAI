package com.parkjunhyung.IryeokFitAi.domain.feedback.dto;

import java.util.Objects;

import com.parkjunhyung.IryeokFitAi.domain.feedback.entity.ENUM.FeedbackPriority;
import com.parkjunhyung.IryeokFitAi.domain.feedback.entity.Feedback;
import com.parkjunhyung.IryeokFitAi.domain.report.entity.Report;

public record CreateFeedbackRequest(
        long reportId,
        String category,
        FeedbackPriority priority,
        String detailText,
        String suggestionText
) {
    public CreateFeedbackRequest {
        Objects.requireNonNull(category, "category");
        Objects.requireNonNull(priority, "priority");
        Objects.requireNonNull(detailText, "detailText");
        Objects.requireNonNull(suggestionText, "suggestionText");
    }

    public Feedback toFeedback(Report report) {
        return Feedback.builder()
                .report(report)
                .category(category)
                .priority(priority)
                .detailText(detailText)
                .suggestionText(suggestionText)
                .build();
    }
}
