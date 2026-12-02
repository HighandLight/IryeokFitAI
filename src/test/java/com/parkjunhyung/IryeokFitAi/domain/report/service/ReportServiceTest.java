package com.parkjunhyung.IryeokFitAi.domain.report.service;

import com.parkjunhyung.IryeokFitAi.domain.report.dto.CreateReportRequest;
import com.parkjunhyung.IryeokFitAi.domain.report.entity.ENUM.ReportStatus;
import com.parkjunhyung.IryeokFitAi.domain.report.entity.Report;
import com.parkjunhyung.IryeokFitAi.domain.report.repository.ReportRepository;
import com.parkjunhyung.IryeokFitAi.domain.resume.entity.Resume;
import com.parkjunhyung.IryeokFitAi.domain.resume.repository.ResumeRepository;
import com.parkjunhyung.IryeokFitAi.domain.user.entity.User;
import com.parkjunhyung.IryeokFitAi.domain.user.repository.UserRepository;
import com.parkjunhyung.IryeokFitAi.global.exception.CustomException;
import com.parkjunhyung.IryeokFitAi.global.exception.ErrorCode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ReportServiceTest {

    private ReportRepository reportRepository;
    private ResumeRepository resumeRepository;
    private UserRepository userRepository;
    private ReportService reportService;

    @BeforeEach
    void setup() {
        reportRepository = mock(ReportRepository.class);
        resumeRepository = mock(ResumeRepository.class);
        userRepository = mock(UserRepository.class);
        reportService = new ReportService(reportRepository, resumeRepository, userRepository);
    }

    private CreateReportRequest newReportRequest() {
        return new CreateReportRequest(1L, 1L, "https://example.com/job", "New Report", null, null, null, null);
    }

    private Report reportOwnedBy(String email) {
        User owner = User.builder().id(1L).name("Test").email(email).password("test").phoneNumber("01012345678").build();
        return Report.builder().id(1L).user(owner).title("Test").status(ReportStatus.COMPLETED).build();
    }

    @Test
    @DisplayName("createReport() should create a new report")
    void createReport() {
        Report report = mock(Report.class);

        when(resumeRepository.findById(1L)).thenReturn(Optional.of(mock(Resume.class)));
        when(userRepository.findById(1L)).thenReturn(Optional.of(mock(User.class)));
        when(reportRepository.save(any())).thenReturn(report);

        Report createdReport = reportService.createReport(newReportRequest());
        assertNotNull(createdReport);
        verify(reportRepository).save(any());
    }

    @Test
    @DisplayName("createReport() should throw CustomException when resume not found")
    void createReportResumeNotFound() {
        when(resumeRepository.findById(1L)).thenReturn(Optional.empty());

        CustomException exception = assertThrows(CustomException.class,
                () -> reportService.createReport(newReportRequest()));
        assertEquals(ErrorCode.RESUME_NOT_FOUND, exception.getErrorCode());
    }

    @Test
    @DisplayName("getReportById() should return a report")
    void getReportById() {
        when(reportRepository.findById(1L)).thenReturn(Optional.of(mock(Report.class)));

        assertNotNull(reportService.getReportById(1L));
    }

    @Test
    @DisplayName("getReportById() should throw CustomException when report not found")
    void getReportByIdNotFound() {
        when(reportRepository.findById(1L)).thenReturn(Optional.empty());

        CustomException exception = assertThrows(CustomException.class, () -> reportService.getReportById(1L));
        assertEquals(ErrorCode.REPORT_NOT_FOUND, exception.getErrorCode());
    }

    @Test
    @DisplayName("getReportByUser() should filter out DELETED reports")
    void getReportByUserFiltersDeleted() {
        User user = mock(User.class);
        when(user.getId()).thenReturn(1L);
        when(user.getEmail()).thenReturn("test@example.com");
        Report activeReport = mock(Report.class);
        when(activeReport.getStatus()).thenReturn(ReportStatus.SAVED);
        Report deletedReport = mock(Report.class);
        when(deletedReport.getStatus()).thenReturn(ReportStatus.DELETED);

        when(userRepository.findByEmail("test@example.com")).thenReturn(user);
        when(reportRepository.findByUserId(1L)).thenReturn(List.of(activeReport, deletedReport));

        List<Report> reports = reportService.getReportByUser(1L, "test@example.com");

        assertEquals(1, reports.size());
        assertTrue(reports.stream().allMatch(r -> r.getStatus() != ReportStatus.DELETED));
    }

    @Test
    @DisplayName("getReportByUser() should throw CustomException when user email not found")
    void getReportByUserEmailNotFound() {
        when(userRepository.findByEmail("test@example.com")).thenReturn(null);

        CustomException exception = assertThrows(CustomException.class,
                () -> reportService.getReportByUser(1L, "test@example.com"));
        assertEquals(ErrorCode.ACCESS_DENIED, exception.getErrorCode());
    }

    @Test
    @DisplayName("getReportByUser() should throw CustomException when userId mismatch")
    void getReportByUserIdMismatch() {
        User user = mock(User.class);
        when(user.getId()).thenReturn(2L);

        when(userRepository.findByEmail("test@example.com")).thenReturn(user);

        CustomException exception = assertThrows(CustomException.class,
                () -> reportService.getReportByUser(1L, "test@example.com"));
        assertEquals(ErrorCode.ACCESS_DENIED, exception.getErrorCode());
    }

    @Test
    @DisplayName("updateReportStatus() should update status of a report")
    void updateReportStatus() {
        Report report = reportOwnedBy("test@example.com");
        when(reportRepository.findById(1L)).thenReturn(Optional.of(report));
        when(reportRepository.save(any())).thenReturn(report);

        reportService.updateReportStatus(1L, ReportStatus.SAVED, "test@example.com");

        assertEquals(ReportStatus.SAVED, report.getStatus());
        verify(reportRepository).save(report);
    }

    @Test
    @DisplayName("updateReportStatus() should throw CustomException when user email mismatch")
    void updateReportStatusEmailMismatch() {
        when(reportRepository.findById(1L)).thenReturn(Optional.of(reportOwnedBy("other@example.com")));

        CustomException exception = assertThrows(CustomException.class,
                () -> reportService.updateReportStatus(1L, ReportStatus.SAVED, "test@example.com"));
        assertEquals(ErrorCode.ACCESS_DENIED, exception.getErrorCode());
    }

    @Test
    @DisplayName("deleteReport() should mark the report as DELETED")
    void deleteReport() {
        Report report = reportOwnedBy("test@example.com");
        when(reportRepository.findById(1L)).thenReturn(Optional.of(report));
        when(reportRepository.save(any())).thenReturn(report);

        reportService.deleteReport(1L, "test@example.com");

        assertEquals(ReportStatus.DELETED, report.getStatus());
        verify(reportRepository).save(report);
    }

    @Test
    @DisplayName("deleteReport() should throw CustomException when user email mismatch")
    void deleteReportEmailMismatch() {
        when(reportRepository.findById(1L)).thenReturn(Optional.of(reportOwnedBy("other@example.com")));

        CustomException exception = assertThrows(CustomException.class,
                () -> reportService.deleteReport(1L, "test@example.com"));
        assertEquals(ErrorCode.ACCESS_DENIED, exception.getErrorCode());
    }

    @Test
    @DisplayName("getReportByIdWithCheck() should return report when user email matches")
    void getReportByIdWithCheck() {
        Report report = reportOwnedBy("test@example.com");
        when(reportRepository.findById(1L)).thenReturn(Optional.of(report));

        Report result = reportService.getReportByIdWithCheck(1L, "test@example.com");

        assertNotNull(result);
        assertEquals(report, result);
    }

    @Test
    @DisplayName("getReportByIdWithCheck() should throw CustomException when user email mismatch")
    void getReportByIdWithCheckEmailMismatch() {
        when(reportRepository.findById(1L)).thenReturn(Optional.of(reportOwnedBy("other@example.com")));

        CustomException exception = assertThrows(CustomException.class,
                () -> reportService.getReportByIdWithCheck(1L, "test@example.com"));
        assertEquals(ErrorCode.ACCESS_DENIED, exception.getErrorCode());
    }

    @Test
    @DisplayName("getReportByIdWithCheck() should throw CustomException when report not found")
    void getReportByIdWithCheckNotFound() {
        when(reportRepository.findById(1L)).thenReturn(Optional.empty());

        CustomException exception = assertThrows(CustomException.class,
                () -> reportService.getReportByIdWithCheck(1L, "test@example.com"));
        assertEquals(ErrorCode.REPORT_NOT_FOUND, exception.getErrorCode());
    }
}
