package com.parkjunhyung.IryeokFitAi.domain.resume.controller;

import com.parkjunhyung.IryeokFitAi.domain.report.entity.Report;
import com.parkjunhyung.IryeokFitAi.domain.report.service.ReportService;
import com.parkjunhyung.IryeokFitAi.domain.resume.dto.CreateResumeRequest;
import com.parkjunhyung.IryeokFitAi.domain.resume.dto.ResumeDto;
import com.parkjunhyung.IryeokFitAi.domain.resume.entity.Resume;
import com.parkjunhyung.IryeokFitAi.domain.resume.service.ResumeService;
import com.parkjunhyung.IryeokFitAi.global.exception.CustomException;
import com.parkjunhyung.IryeokFitAi.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.User;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/resumes")
@RequiredArgsConstructor
public class ResumeController {
    private final ResumeService resumeService;
    private final ReportService reportService;

    @GetMapping("/{resumeId}")
    public ResponseEntity<ResumeDto> getResumeById(@PathVariable Long resumeId) {
        Resume resume = resumeService.getResumeById(resumeId);
        return ResponseEntity.ok(ResumeDto.from(resume));
    }

    @GetMapping("/images/{reportId}")
    public ResponseEntity<Map<String, List<String>>> getResumeImageByReportId(
            @PathVariable Long reportId,
            @AuthenticationPrincipal User principal
    ) {
        Report report = reportService.getReportByIdWithCheck(reportId, principal.getUsername());

        if (report.getResume() == null) {
            throw new CustomException(ErrorCode.REPORT_RESUME_NOT_LINKED);
        }
        // report.getResume()의 images는 초기화되지 않은 LAZY 컬렉션이라 OSIV OFF에서 읽을 수 없다 → images와 함께 다시 조회
        Resume resume = resumeService.getResumeById(report.getResume().getId());
        List<String> imageUrls = ResumeDto.sortedImageUrls(resume);
        return ResponseEntity.ok(Map.of("imageUrls", imageUrls));
    }

    @PostMapping
    public ResponseEntity<ResumeDto> createResume(@RequestBody CreateResumeRequest createResumeRequest) {
        Resume resume = resumeService.createResume(createResumeRequest);
        return ResponseEntity.ok(ResumeDto.from(resume));
    }

    @DeleteMapping("/{resumeId}")
    public ResponseEntity<Void> deleteResume(@PathVariable Long resumeId) {
        resumeService.deleteResume(resumeId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/upload")
    public ResponseEntity<ResumeDto> uploadResume(
            @RequestParam("userId") Long userId,
            @RequestParam("file") MultipartFile file
    ) {
        // 파일 비어있는지 체크
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        try {
            Resume resume = resumeService.uploadResume(userId, file);
            return ResponseEntity.ok(ResumeDto.from(resume));
        } catch (CustomException e) {
            // ex, 존재하지 않는 사용자 ID
            return ResponseEntity.status(e.getErrorCode().getStatus()).build();
        } catch (Exception e) {
            // 예기치 않은 서버 오류(S3 업로드 실패 등) - 원인 파악을 위해 반드시 로그 남기기
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
