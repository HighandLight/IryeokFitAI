package com.parkjunhyung.IryeokFitAi.domain.feedback.entity;

import com.parkjunhyung.IryeokFitAi.domain.feedback.entity.ENUM.FeedbackPriority;
import com.parkjunhyung.IryeokFitAi.domain.feedback.entity.ENUM.FeedbackStatus;
import com.parkjunhyung.IryeokFitAi.domain.report.entity.Report;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Table(name = "feedback")
@Entity
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
// final: Kotlin 원본과 동일하게 Hibernate 프록시를 막아 LAZY 연관이 실제 객체로 로딩되도록 유지
public final class Feedback {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "report_id", nullable = false)
    private Report report;

    @Setter
    @Column(name = "category", nullable = false, length = 100)
    private String category;

    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false)
    private FeedbackPriority priority;

    @Column(name = "detail_text", nullable = false, columnDefinition = "TEXT")
    private String detailText;

    @Column(name = "suggestion_text", nullable = false, columnDefinition = "TEXT")
    private String suggestionText;

    @Setter
    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private FeedbackStatus status = FeedbackStatus.PENDING;

    @Builder.Default
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
