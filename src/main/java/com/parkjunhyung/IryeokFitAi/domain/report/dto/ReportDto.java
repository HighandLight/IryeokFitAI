package com.parkjunhyung.IryeokFitAi.domain.report.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.parkjunhyung.IryeokFitAi.domain.report.entity.ENUM.ReportStatus;
import com.parkjunhyung.IryeokFitAi.domain.report.entity.Report;

import java.time.LocalDateTime;

public record ReportDto(
        Long id,
        Long resumeId,
        Long userId,
        String title,
        String jobPostingUrl,
        ReportStatus status,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime createdAt
) {
    public static ReportDto from(Report report) {
        return new ReportDto(
                report.getId(),
                report.getResume() != null ? report.getResume().getId() : null,
                report.getUser().getId(),
                report.getTitle() != null ? report.getTitle() : "제목 없음",
                report.getJobPostingUrl() != null ? report.getJobPostingUrl() : "",
                report.getStatus(),
                report.getCreatedAt()
        );
    }
}
