package com.parkjunhyung.IryeokFitAi.domain.resume.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.parkjunhyung.IryeokFitAi.domain.report.service.ReportService;
import com.parkjunhyung.IryeokFitAi.domain.resume.dto.CreateResumeRequest;
import com.parkjunhyung.IryeokFitAi.domain.resume.entity.ENUM.ResumeStatus;
import com.parkjunhyung.IryeokFitAi.domain.resume.entity.Resume;
import com.parkjunhyung.IryeokFitAi.domain.resume.service.ResumeService;
import com.parkjunhyung.IryeokFitAi.domain.user.entity.User;
import com.parkjunhyung.IryeokFitAi.domain.user.service.CustomUserDetailsService;
import com.parkjunhyung.IryeokFitAi.global.config.SecurityConfig;
import com.parkjunhyung.IryeokFitAi.global.exception.CustomException;
import com.parkjunhyung.IryeokFitAi.global.exception.ErrorCode;
import com.parkjunhyung.IryeokFitAi.global.util.JwtUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ResumeController.class)
@Import(SecurityConfig.class)
@WithMockUser
class ResumeControllerTest {
    @MockitoBean ReportService reportService;
    @MockitoBean JwtUtil jwtUtil;
    @MockitoBean CustomUserDetailsService customUserDetailsService;
    @MockitoBean ResumeService resumeService;

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @Test
    @DisplayName("createResume() should create and return the resume")
    void createResume() throws Exception {
        CreateResumeRequest createResumeRequest = new CreateResumeRequest(1L, "/uploads/박준형이력서.pdf", ResumeStatus.UPLOADED);

        String jsonString = objectMapper.writeValueAsString(createResumeRequest);

        Resume mockResume = Resume.builder()
                .id(1L)
                .user(User.builder().id(1L).name("박준형").email("parkjunhyung@gmail.com").phoneNumber("01012345678").password("bestSoftwareEngineer!").build())
                .originalFilePath("/uploads/박준형이력서.pdf")
                .status(ResumeStatus.UPLOADED)
                .build();

        when(resumeService.createResume(any())).thenReturn(mockResume);

        mockMvc.perform(post("/resumes").contentType(MediaType.APPLICATION_JSON).content(jsonString))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(mockResume.getId()))
                .andExpect(jsonPath("$.userId").value(mockResume.getUser().getId()))
                .andExpect(jsonPath("$.originalFilePath").value(mockResume.getOriginalFilePath()))
                .andExpect(jsonPath("$.imageUrls").isEmpty())
                .andExpect(jsonPath("$.status").value(mockResume.getStatus().toString()));
    }

    @Test
    @DisplayName("deleteResume() should return 204 No Content")
    void deleteResume() throws Exception {
        doNothing().when(resumeService).deleteResume(1L);

        mockMvc.perform(delete("/resumes/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("deleteResume() should return 404 if resume not found")
    void deleteResumeNotFound() throws Exception {
        doThrow(new CustomException(ErrorCode.RESUME_NOT_FOUND)).when(resumeService).deleteResume(any());

        mockMvc.perform(delete("/resumes/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
