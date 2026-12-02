package com.parkjunhyung.IryeokFitAi.domain.report.controller;

import com.parkjunhyung.IryeokFitAi.domain.report.dto.CreateReportRequest;
import com.parkjunhyung.IryeokFitAi.domain.report.dto.ReportDto;
import com.parkjunhyung.IryeokFitAi.domain.report.dto.UpdateReportRequest;
import com.parkjunhyung.IryeokFitAi.domain.report.entity.ENUM.ReportStatus;
import com.parkjunhyung.IryeokFitAi.domain.report.entity.Report;
import com.parkjunhyung.IryeokFitAi.domain.report.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.User;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {
    private final ReportService reportService;

    @PostMapping
    public ResponseEntity<ReportDto> createReport(@RequestBody CreateReportRequest request) {
        Report report = reportService.createReport(request);
        return ResponseEntity.ok(ReportDto.from(report));
    }

    @GetMapping("/{reportId}")
    public ResponseEntity<ReportDto> getReportById(
            @PathVariable Long reportId,
            @AuthenticationPrincipal User principal
    ) {
        Report report = reportService.getReportByIdWithCheck(reportId, principal.getUsername());
        return ResponseEntity.ok(ReportDto.from(report));
    }

    @GetMapping("/{reportId}/mark-as-read")
    public ResponseEntity<Void> markAsRead(
            @PathVariable Long reportId,
            @AuthenticationPrincipal User principal
    ) {
        reportService.markAsRead(reportId, principal.getUsername());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{reportId}/wait-complete")
    public ResponseEntity<ReportDto> waitUntilComplete(
            @PathVariable Long reportId,
            @AuthenticationPrincipal User principal
    ) {
        Report report = reportService.waitUntilCompleted(reportId, principal.getUsername());
        return ResponseEntity.ok(ReportDto.from(report));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ReportDto>> getReportsByUser(
            @PathVariable Long userId,
            @AuthenticationPrincipal User principal
    ) {
        List<ReportDto> reports = reportService.getReportByUser(userId, principal.getUsername()).stream()
                .map(ReportDto::from)
                .toList();
        return ResponseEntity.ok(reports);
    }

    @PatchMapping("/{reportId}/status")
    public ResponseEntity<Void> updateReportStatus(
            @PathVariable Long reportId,
            @RequestParam ReportStatus status,
            @AuthenticationPrincipal User principal
    ) {
        reportService.updateReportStatus(reportId, status, principal.getUsername());
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{reportId}")
    public ResponseEntity<ReportDto> updateReport(
            @PathVariable Long reportId,
            @RequestBody UpdateReportRequest request,
            @AuthenticationPrincipal User principal
    ) {
        Report updated = reportService.updateReport(reportId, request, principal.getUsername());
        return ResponseEntity.ok(ReportDto.from(updated));
    }

    @DeleteMapping("/{reportId}")
    public ResponseEntity<Void> deleteReport(
            @PathVariable Long reportId,
            @AuthenticationPrincipal User principal
    ) {
        reportService.deleteReport(reportId, principal.getUsername());
        return ResponseEntity.noContent().build();
    }
}
