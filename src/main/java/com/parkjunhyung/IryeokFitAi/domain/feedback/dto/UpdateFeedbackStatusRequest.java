package com.parkjunhyung.IryeokFitAi.domain.feedback.dto;

import java.util.Objects;

import com.parkjunhyung.IryeokFitAi.domain.feedback.entity.ENUM.FeedbackStatus;

public record UpdateFeedbackStatusRequest(FeedbackStatus status) {
    public UpdateFeedbackStatusRequest {
        Objects.requireNonNull(status, "status");
    }
}
