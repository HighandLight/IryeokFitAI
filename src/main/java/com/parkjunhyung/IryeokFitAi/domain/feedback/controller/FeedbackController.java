package com.parkjunhyung.IryeokFitAi.domain.feedback.controller;

import com.parkjunhyung.IryeokFitAi.domain.feedback.dto.FeedbackDto;
import com.parkjunhyung.IryeokFitAi.domain.feedback.entity.ENUM.FeedbackStatus;
import com.parkjunhyung.IryeokFitAi.domain.feedback.entity.Feedback;
import com.parkjunhyung.IryeokFitAi.domain.feedback.service.FeedbackMetrics;
import com.parkjunhyung.IryeokFitAi.domain.feedback.service.FeedbackService;
import com.parkjunhyung.IryeokFitAi.domain.report.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.User;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/feedbacks")
@RequiredArgsConstructor
public class FeedbackController {
    private final FeedbackService feedbackService;
    private final ReportService reportService; // IRYEOKFIT-020 관련, 리포트 Status 변경 위한 의존성
    private final FeedbackMetrics feedbackMetrics;

    @GetMapping("/{reportId}")
    public ResponseEntity<List<FeedbackDto>> getFeedbacksByReportId(
            @PathVariable Long reportId,
            @AuthenticationPrincipal User principal
    ) {
        reportService.getReportByIdWithCheck(reportId, principal.getUsername());
        List<FeedbackDto> feedbacks = feedbackService.getFeedbackByReport(reportId).stream()
                .map(FeedbackDto::from)
                .toList();
        return ResponseEntity.ok(feedbacks);
    }

    @GetMapping("/report/{reportId}")
    public ResponseEntity<List<Feedback>> getFeedbackByReport(
            @PathVariable Long reportId,
            @AuthenticationPrincipal User principal
    ) {
        reportService.getReportByIdWithCheck(reportId, principal.getUsername());
        return ResponseEntity.ok(feedbackService.getFeedbackByReport(reportId));
    }

    @PatchMapping("/{feedbackId}/status")
    public ResponseEntity<Void> updateFeedbackStatus(@PathVariable Long feedbackId, @RequestParam FeedbackStatus status) {
        feedbackService.updateFeedbackStatus(feedbackId, status);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/generate/{reportId}")
    public ResponseEntity<List<FeedbackDto>> generateFeedbackForReport(
            @PathVariable Long reportId,
            @AuthenticationPrincipal User principal
    ) {
        // 요청 도착 시각: 인가 확인·커넥션 대기보다 먼저 찍어야 E2E에 대기 시간이 모두 포함된다.
        LocalDateTime requestedAt = LocalDateTime.now();
        reportService.getReportByIdWithCheck(reportId, principal.getUsername());

        List<Feedback> newFeedbacks;
        try {
            newFeedbacks = feedbackService.generateFeedback(reportId, requestedAt);
        } catch (RuntimeException e) {
            try {
                feedbackMetrics.failed(reportId, requestedAt, e);
            } catch (RuntimeException recordError) {
                e.addSuppressed(recordError); // 지표 기록 실패가 원래 예외를 가리지 않도록
            }
            throw e;
        }

//        reportService.updateReportStatus(reportId, ReportStatus.COMPLETED); // ReportStatus 변경(IRYEOKFIT-020 이슈)

        List<FeedbackDto> dtoList = newFeedbacks.stream().map(FeedbackDto::from).toList();
        return ResponseEntity.ok(dtoList);
    }
}
