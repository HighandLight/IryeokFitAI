package com.parkjunhyung.IryeokFitAi.domain.resume.service;

import com.parkjunhyung.IryeokFitAi.domain.resume.dto.CreateResumeRequest;
import com.parkjunhyung.IryeokFitAi.domain.resume.entity.ENUM.ResumeStatus;
import com.parkjunhyung.IryeokFitAi.domain.resume.entity.Resume;
import com.parkjunhyung.IryeokFitAi.domain.resume.entity.ResumeImage;
import com.parkjunhyung.IryeokFitAi.domain.resume.repository.ResumeRepository;
import com.parkjunhyung.IryeokFitAi.domain.user.entity.User;
import com.parkjunhyung.IryeokFitAi.domain.user.repository.UserRepository;
import com.parkjunhyung.IryeokFitAi.global.exception.CustomException;
import com.parkjunhyung.IryeokFitAi.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

import static com.parkjunhyung.IryeokFitAi.domain.resume.util.PdfUtils.extractTextFromPdf;

@Service
@RequiredArgsConstructor
public class ResumeService {
    private final ResumeRepository resumeRepository;
    private final UserRepository userRepository;
    private final S3Service s3Service;

    // images까지 로딩된 Resume을 반환한다 (ResumeDto 변환이 트랜잭션 밖에서 images를 읽음)
    public Resume getResumeById(Long resumeId) {
        return resumeRepository.findWithImagesById(resumeId)
                .orElseThrow(() -> new CustomException(ErrorCode.RESUME_NOT_FOUND, "resume_id=" + resumeId));
    }

    public Resume createResume(CreateResumeRequest request) {
        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND, "user_id=" + request.userId()));
        Resume resume = request.toResume(user);
        return resumeRepository.save(resume);
    }

    public void deleteResume(Long resumeId) {
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new CustomException(ErrorCode.RESUME_NOT_FOUND, "resume_id=" + resumeId));

        resume.markAsDeleted();
        resumeRepository.save(resume);
    }

    public Resume uploadResume(Long userId, MultipartFile file) throws IOException {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND, "user_id=" + userId));

        long resumeId = System.currentTimeMillis();
        String pdfUrl = s3Service.uploadPdf(userId, resumeId, file);
        List<String> imageUrls = s3Service.pdfToJpg(userId, resumeId, file);
        String extractedText = extractTextFromPdf(file.getInputStream());

        Resume resume = Resume.builder()
                .user(user)
                .originalFilePath(pdfUrl)
                .resumeText(extractedText)
                .status(ResumeStatus.UPLOADED)
                .build();
        for (int index = 0; index < imageUrls.size(); index++) {
            resume.getImages().add(ResumeImage.builder()
                    .resume(resume)
                    .pageNumber(index + 1)
                    .imageUrl(imageUrls.get(index))
                    .build());
        }

        return resumeRepository.save(resume);
    }
}
