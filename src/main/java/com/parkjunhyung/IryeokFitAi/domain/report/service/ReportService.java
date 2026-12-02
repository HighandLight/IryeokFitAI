package com.parkjunhyung.IryeokFitAi.domain.report.service;

import com.parkjunhyung.IryeokFitAi.domain.report.dto.CreateReportRequest;
import com.parkjunhyung.IryeokFitAi.domain.report.dto.UpdateReportRequest;
import com.parkjunhyung.IryeokFitAi.domain.report.entity.ENUM.ReportStatus;
import com.parkjunhyung.IryeokFitAi.domain.report.entity.Report;
import com.parkjunhyung.IryeokFitAi.domain.report.repository.ReportRepository;
import com.parkjunhyung.IryeokFitAi.domain.resume.entity.Resume;
import com.parkjunhyung.IryeokFitAi.domain.resume.repository.ResumeRepository;
import com.parkjunhyung.IryeokFitAi.domain.user.entity.User;
import com.parkjunhyung.IryeokFitAi.domain.user.repository.UserRepository;
import com.parkjunhyung.IryeokFitAi.global.exception.CustomException;
import com.parkjunhyung.IryeokFitAi.global.exception.ErrorCode;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ReportService {
    private final ReportRepository reportRepository;
    private final ResumeRepository resumeRepository;
    private final UserRepository userRepository;

    @Autowired
    ReportStatusNotifier reportStatusNotifier;

    @Transactional
    public Report createReport(CreateReportRequest request) {
        Resume resume = null; // resume가 null일 수 있도록 바꿈(polling - report 선 생성)
        if (request.resumeId() != null) {
            resume = resumeRepository.findById(request.resumeId())
                    .orElseThrow(() -> new CustomException(ErrorCode.RESUME_NOT_FOUND, "resume_id=" + request.resumeId()));
        }

        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND, "user_id=" + request.userId()));

        Report report = request.toReport(resume, user);
        return reportRepository.save(report);
    }

    public Report getReportById(Long reportId) {
        return reportRepository.findById(reportId)
                .orElseThrow(() -> new CustomException(ErrorCode.REPORT_NOT_FOUND, "report_id=" + reportId));
    }

    public List<Report> getReportByUser(Long userId, String userEmail) {
        User user = userRepository.findByEmail(userEmail);
        if (user == null) {
            throw new CustomException(ErrorCode.ACCESS_DENIED);
        }

        if (!Objects.equals(user.getId(), userId)) {
            throw new CustomException(ErrorCode.ACCESS_DENIED);
        }

        return reportRepository.findByUserId(userId).stream()
                .filter(r -> r.getStatus() != ReportStatus.DELETED)
                .sorted(Comparator.comparing(Report::getId, Comparator.nullsLast(Comparator.reverseOrder()))) // 최신 report 순으로 오도록(내림차순)
                .toList();
    }

    @Transactional
    public void updateReportStatus(Long reportId, ReportStatus status, String userEmail) {
        Report report = getReportByIdWithCheck(reportId, userEmail);
        report.setStatus(status);
        reportRepository.save(report);
    }

    @Transactional
    public Report updateReport(Long reportId, UpdateReportRequest req, String userEmail) {
        Report report = getReportByIdWithCheck(reportId, userEmail);

        if (req.title() != null) report.setTitle(req.title());
        if (req.jobPostingUrl() != null) report.setJobPostingUrl(req.jobPostingUrl());
        if (req.responsibilities() != null) report.setResponsibilities(req.responsibilities());
        if (req.requirements() != null) report.setRequirements(req.requirements());
        if (req.preferred() != null) report.setPreferred(req.preferred());
        if (req.skills() != null) report.setSkills(req.skills());
        if (req.status() != null) report.setStatus(req.status());

        if (req.resumeId() != null) {
            Resume resume = resumeRepository.findById(req.resumeId())
                    .orElseThrow(() -> new CustomException(ErrorCode.RESUME_NOT_FOUND));
            report.setResume(resume);
        }

        return reportRepository.save(report);
    }

    @Transactional
    public void markAsRead(Long reportId, String userEmail) { // 피드백 생성 완료 후, 유저가 확인(열람)한 report 구분하기 위함(UX)
        Report report = getReportByIdWithCheck(reportId, userEmail);
        if (report.getStatus() == ReportStatus.COMPLETED) {
            report.setStatus(ReportStatus.SAVED);
            reportRepository.save(report);
        }
    }

    @Transactional
    public Report waitUntilCompleted(Long reportId, String userEmail) {
        return waitUntilCompleted(reportId, userEmail, 30_000, 2000);
    }

    @Transactional
    public Report waitUntilCompleted(Long reportId, String userEmail, long timeoutMs, long intervalMs) {
        getReportByIdWithCheck(reportId, userEmail);
        long start = System.currentTimeMillis();

        while (System.currentTimeMillis() - start < timeoutMs) {
            Report report = getReportById(reportId);
            if (report.getStatus() == ReportStatus.COMPLETED) {
                return report;
            }
            try {
                Thread.sleep(intervalMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }

        return getReportById(reportId); // timeout 후에도 미완료면 현재 상태 반환
    }

    @Transactional
    public void deleteReport(Long reportId, String userEmail) {
        Report report = getReportByIdWithCheck(reportId, userEmail);
        report.setStatus(ReportStatus.DELETED);
        reportRepository.save(report);
    }

    public Report getReportByIdWithCheck(Long reportId, String userEmail) {
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new CustomException(ErrorCode.REPORT_NOT_FOUND, "report_id=" + reportId));

        if (!Objects.equals(report.getUser().getEmail(), userEmail)) {
            throw new CustomException(ErrorCode.ACCESS_DENIED);
        }

        return report;
    }

    public void markAsCompleted(Long reportId) {
        Report report = getReportById(reportId);
        report.setStatus(ReportStatus.COMPLETED);
        reportRepository.save(report);
        reportStatusNotifier.notifyStatusCompleted(report.getId());
    }
}
