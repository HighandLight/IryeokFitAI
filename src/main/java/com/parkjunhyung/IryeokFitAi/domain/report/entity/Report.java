package com.parkjunhyung.IryeokFitAi.domain.report.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.parkjunhyung.IryeokFitAi.domain.report.entity.ENUM.ReportStatus;
import com.parkjunhyung.IryeokFitAi.domain.resume.entity.Resume;
import com.parkjunhyung.IryeokFitAi.domain.user.entity.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Table(name = "report")
@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
// final: Kotlin 원본과 동일하게 Hibernate 프록시를 막아 LAZY 연관이 실제 객체로 로딩되도록 유지
public final class Report {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resume_id", nullable = true)
    private Resume resume;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @Setter(AccessLevel.NONE)
    private User user;

    @Column(name = "title", nullable = true, length = 255)
    private String title;

    @Column(name = "job_posting_url", nullable = true, length = 500)
    private String jobPostingUrl;

    @Column(name = "responsibilities", columnDefinition = "TEXT")
    private String responsibilities;

    @Column(name = "requirements", columnDefinition = "TEXT")
    private String requirements;

    @Column(name = "preferred", columnDefinition = "TEXT")
    private String preferred;

    @Column(name = "skills", columnDefinition = "TEXT")
    private String skills;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ReportStatus status = ReportStatus.WAITING;

    @Builder.Default
    @CreationTimestamp
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    // ---- AI 피드백 생성 타이밍 (부하테스트/운영 지표) ----
    // 동기·비동기 어떤 구조에서도 같은 기준으로 비교하기 위해 서버 시각으로 기록한다.
    //   대기 = started - requested, 처리 = completed - started, E2E = completed - requested
    @Column(name = "feedback_requested_at")
    private LocalDateTime feedbackRequestedAt; // generate 요청이 컨트롤러에 도착한 시각

    @Column(name = "feedback_started_at")
    private LocalDateTime feedbackStartedAt;   // 실제 처리 시작 시각(동기: 트랜잭션·커넥션 획득 후, 비동기: 워커 픽업)

    @Column(name = "feedback_completed_at")
    private LocalDateTime feedbackCompletedAt;

    @Column(name = "feedback_failed_at")
    private LocalDateTime feedbackFailedAt;

    @PrePersist
    public void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
