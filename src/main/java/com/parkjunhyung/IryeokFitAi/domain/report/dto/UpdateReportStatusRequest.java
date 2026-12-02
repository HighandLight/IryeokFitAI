package com.parkjunhyung.IryeokFitAi.domain.report.dto;

import java.util.Objects;

import com.parkjunhyung.IryeokFitAi.domain.report.entity.ENUM.ReportStatus;

public record UpdateReportStatusRequest(ReportStatus status) {
    public UpdateReportStatusRequest {
        Objects.requireNonNull(status, "status");
    }
}
