package com.parkjunhyung.IryeokFitAi.domain.resume.dto;

import java.util.Objects;

import com.parkjunhyung.IryeokFitAi.domain.resume.entity.ENUM.ResumeStatus;
import com.parkjunhyung.IryeokFitAi.domain.resume.entity.Resume;
import com.parkjunhyung.IryeokFitAi.domain.user.entity.User;

public record CreateResumeRequest(long userId, String originalFilePath, ResumeStatus status) {
    public CreateResumeRequest {
        Objects.requireNonNull(originalFilePath, "originalFilePath");
        Objects.requireNonNull(status, "status");
    }

    public Resume toResume(User user) {
        return Resume.builder()
                .user(user)
                .originalFilePath(originalFilePath)
                .status(status)
                .build();
    }
}
