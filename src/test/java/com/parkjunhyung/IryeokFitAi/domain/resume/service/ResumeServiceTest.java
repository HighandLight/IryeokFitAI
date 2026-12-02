package com.parkjunhyung.IryeokFitAi.domain.resume.service;

import com.parkjunhyung.IryeokFitAi.domain.resume.dto.CreateResumeRequest;
import com.parkjunhyung.IryeokFitAi.domain.resume.entity.ENUM.ResumeStatus;
import com.parkjunhyung.IryeokFitAi.domain.resume.entity.Resume;
import com.parkjunhyung.IryeokFitAi.domain.resume.repository.ResumeRepository;
import com.parkjunhyung.IryeokFitAi.domain.user.entity.User;
import com.parkjunhyung.IryeokFitAi.domain.user.repository.UserRepository;
import com.parkjunhyung.IryeokFitAi.global.exception.CustomException;
import com.parkjunhyung.IryeokFitAi.global.exception.ErrorCode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ResumeServiceTest {
    private final ResumeRepository resumeRepository = mock(ResumeRepository.class);
    private final UserRepository userRepository = mock(UserRepository.class);
    private final S3Service s3Service = mock(S3Service.class);

    private final ResumeService resumeService = new ResumeService(resumeRepository, userRepository, s3Service);

    private User user() {
        return User.builder().id(1L).name("박준형").email("pjh@gmail.com").phoneNumber("01012345678").password("bestDeveloperEver!").build();
    }

    @Test
    @DisplayName("createResume() should create a new resume and return it")
    void createResume() {
        User user = user();
        CreateResumeRequest request = new CreateResumeRequest(1L, "/uploads/박준형이력서.pdf", ResumeStatus.UPLOADED);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(resumeRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Resume newResume = resumeService.createResume(request);

        assertEquals(user.getId(), newResume.getUser().getId());
        assertEquals(request.originalFilePath(), newResume.getOriginalFilePath());
        assertEquals(request.status(), newResume.getStatus());
        assertTrue(newResume.getImages().isEmpty());
    }

    @Test
    @DisplayName("createResume() should throw an exception if user does not exist")
    void createResumeUserNotFound() {
        CreateResumeRequest request = new CreateResumeRequest(999L, "/uploads/존재하지 않는 이력서.pdf", ResumeStatus.UPLOADED);

        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        CustomException exception = assertThrows(CustomException.class, () -> resumeService.createResume(request));

        assertEquals(ErrorCode.USER_NOT_FOUND, exception.getErrorCode());
    }

    @Test
    @DisplayName("deleteResume() should mark the resume as DELETED")
    void deleteResume() {
        Resume resume = Resume.builder()
                .id(1L)
                .user(user())
                .originalFilePath("/uploads/박준형이력서.pdf")
                .status(ResumeStatus.UPLOADED)
                .build();

        when(resumeRepository.findById(1L)).thenReturn(Optional.of(resume));
        when(resumeRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        resumeService.deleteResume(1L);

        assertEquals(ResumeStatus.DELETED, resume.getStatus());
        verify(resumeRepository).save(resume);
    }

    @Test
    @DisplayName("deleteResume() should throw an exception if resume does not exist")
    void deleteResumeNotFound() {
        when(resumeRepository.findById(999L)).thenReturn(Optional.empty());

        CustomException exception = assertThrows(CustomException.class, () -> resumeService.deleteResume(999L));

        assertEquals(ErrorCode.RESUME_NOT_FOUND, exception.getErrorCode());
    }
}
