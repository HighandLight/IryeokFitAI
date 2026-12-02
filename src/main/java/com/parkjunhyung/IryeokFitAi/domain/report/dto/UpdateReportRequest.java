package com.parkjunhyung.IryeokFitAi.domain.report.dto;

import com.parkjunhyung.IryeokFitAi.domain.report.entity.ENUM.ReportStatus;

public record UpdateReportRequest(
        Long resumeId,
        String title,
        String jobPostingUrl,
        String responsibilities,
        String requirements,
        String preferred,
        String skills,
        ReportStatus status
) {
}
