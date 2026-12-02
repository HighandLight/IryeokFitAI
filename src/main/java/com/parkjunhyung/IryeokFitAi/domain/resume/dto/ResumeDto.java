package com.parkjunhyung.IryeokFitAi.domain.resume.dto;

import com.parkjunhyung.IryeokFitAi.domain.resume.entity.ENUM.ResumeStatus;
import com.parkjunhyung.IryeokFitAi.domain.resume.entity.Resume;
import com.parkjunhyung.IryeokFitAi.domain.resume.entity.ResumeImage;

import java.util.Comparator;
import java.util.List;

public record ResumeDto(
        Long id,
        Long userId,
        String originalFilePath,
        List<String> imageUrls,
        String resumeText,
        ResumeStatus status
) {
    public static ResumeDto from(Resume resume) {
        return new ResumeDto(
                resume.getId(),
                resume.getUser().getId(),
                resume.getOriginalFilePath(),
                sortedImageUrls(resume),
                resume.getResumeText(),
                resume.getStatus()
        );
    }

    public static List<String> sortedImageUrls(Resume resume) {
        return resume.getImages().stream()
                .sorted(Comparator.comparingInt(ResumeImage::getPageNumber))
                .map(ResumeImage::getImageUrl)
                .toList();
    }
}
