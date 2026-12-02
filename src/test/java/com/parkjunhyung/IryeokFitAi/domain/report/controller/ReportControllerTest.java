package com.parkjunhyung.IryeokFitAi.domain.report.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.parkjunhyung.IryeokFitAi.domain.report.dto.CreateReportRequest;
import com.parkjunhyung.IryeokFitAi.domain.report.entity.ENUM.ReportStatus;
import com.parkjunhyung.IryeokFitAi.domain.report.entity.Report;
import com.parkjunhyung.IryeokFitAi.domain.report.service.ReportService;
import com.parkjunhyung.IryeokFitAi.domain.resume.entity.Resume;
import com.parkjunhyung.IryeokFitAi.domain.user.entity.User;
import com.parkjunhyung.IryeokFitAi.domain.user.service.CustomUserDetailsService;
import com.parkjunhyung.IryeokFitAi.global.util.JwtUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = ReportController.class)
class ReportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReportService reportService;

    @MockitoBean
    JwtUtil jwtUtil;

    @MockitoBean
    CustomUserDetailsService customUserDetailsService;

    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    private Report report(Long id, String title, String url) {
        return Report.builder()
                .id(id)
                .resume(mock(Resume.class))
                .user(mock(User.class))
                .title(title)
                .jobPostingUrl(url)
                .status(ReportStatus.SAVED)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("createReport() should return created report")
    void createReport() throws Exception {
        CreateReportRequest createRequest = new CreateReportRequest(
                1L, 1L, "https://naver.com", "테스트 Report", null, null, null, null);

        Report report = report(1L, createRequest.title(), createRequest.jobPostingUrl());

        when(reportService.createReport(any())).thenReturn(report);

        mockMvc.perform(
                        post("/api/reports").with(user("test@example.com"))
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(createRequest))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.title").value("테스트 Report"));

        verify(reportService).createReport(any());
    }

    @Test
    @DisplayName("getReportById() should return report if found")
    void getReportById() throws Exception {
        Report report = report(1L, "테스트 Report", "https://naver.com");

        when(reportService.getReportByIdWithCheck(1L, "test@example.com")).thenReturn(report);

        mockMvc.perform(get("/api/reports/1").with(user("test@example.com")).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("테스트 Report"));

        verify(reportService).getReportByIdWithCheck(1L, "test@example.com");
    }

    @Test
    @DisplayName("getReportsByUser() should return reports list")
    void getReportsByUser() throws Exception {
        List<Report> reportList = List.of(
                report(1L, "1번 리포트", "https://naver.com"),
                report(2L, "2번 리포트", "https://google.com")
        );

        when(reportService.getReportByUser(1L, "test@example.com")).thenReturn(reportList);

        mockMvc.perform(get("/api/reports/user/1").with(user("test@example.com")).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(2))
                .andExpect(jsonPath("$[0].title").value("1번 리포트"))
                .andExpect(jsonPath("$[1].title").value("2번 리포트"));

        verify(reportService).getReportByUser(1L, "test@example.com");
    }

    @Test
    @DisplayName("updateReportStatus() should update report status")
    void updateReportStatus() throws Exception {
        doNothing().when(reportService).updateReportStatus(1L, ReportStatus.SAVED, "test@example.com");

        mockMvc.perform(
                        patch("/api/reports/1/status").with(user("test@example.com"))
                                .param("status", "SAVED")
                                .with(csrf())
                )
                .andExpect(status().isNoContent());

        verify(reportService).updateReportStatus(1L, ReportStatus.SAVED, "test@example.com");
    }

    @Test
    @DisplayName("deleteReport() should soft delete report")
    void deleteReport() throws Exception {
        doNothing().when(reportService).deleteReport(1L, "test@example.com");

        mockMvc.perform(delete("/api/reports/1").with(user("test@example.com")).with(csrf()))
                .andExpect(status().isNoContent());

        verify(reportService).deleteReport(1L, "test@example.com");
    }

    @Test
    @DisplayName("getReportById() should return 404 when report not found")
    void getReportByIdNotFound() throws Exception {
        when(reportService.getReportByIdWithCheck(1L, "test@example.com"))
                .thenThrow(new IllegalArgumentException("Report not found: 1"));

        mockMvc.perform(get("/api/reports/1").with(user("test@example.com")).with(csrf()))
                .andExpect(status().isBadRequest());

        verify(reportService).getReportByIdWithCheck(1L, "test@example.com");
    }
}
