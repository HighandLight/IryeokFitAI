package com.parkjunhyung.IryeokFitAi.domain.resume.entity;

import com.parkjunhyung.IryeokFitAi.domain.resume.entity.ENUM.ResumeStatus;
import com.parkjunhyung.IryeokFitAi.domain.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Table(name = "resume")
@Entity
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
// final: Kotlin 원본과 동일하게 Hibernate 프록시를 막아 LAZY 연관이 실제 객체로 로딩되도록 유지
public final class Resume {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "original_file_path", nullable = false)
    private String originalFilePath;

    @Setter
    @Column(name = "resume_text", columnDefinition = "TEXT")
    private String resumeText;

    @Setter
    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private ResumeStatus status;

    @Builder.Default
    @OneToMany(mappedBy = "resume", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ResumeImage> images = new ArrayList<>();

    public void markAsDeleted() {
        this.status = ResumeStatus.DELETED;
    }
}
