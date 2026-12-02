package com.parkjunhyung.IryeokFitAi.domain.report.dto;

import com.parkjunhyung.IryeokFitAi.domain.report.entity.Report;
import com.parkjunhyung.IryeokFitAi.domain.resume.entity.Resume;
import com.parkjunhyung.IryeokFitAi.domain.user.entity.User;

public record CreateReportRequest(
        Long resumeId,
        long userId,
        String jobPostingUrl,
        String title,
        String responsibilities,
        String requirements,
        String preferred,
        String skills
) {
    public Report toReport(Resume resume, User user) {
        return Report.builder()
                .resume(resume)
                .user(user)
                .jobPostingUrl(jobPostingUrl)
                .title(title != null ? title : "AI 분석 중...")
                .responsibilities(responsibilities)
                .requirements(requirements)
                .preferred(preferred)
                .skills(skills)
                .build();
    }
}
