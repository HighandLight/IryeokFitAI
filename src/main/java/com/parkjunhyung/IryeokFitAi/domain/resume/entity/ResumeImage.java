package com.parkjunhyung.IryeokFitAi.domain.resume.entity;

import jakarta.persistence.*;
import lombok.*;

@Table(name = "resume_image")
@Entity
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
// final: Kotlin 원본과 동일하게 Hibernate 프록시를 막아 LAZY 연관이 실제 객체로 로딩되도록 유지
public final class ResumeImage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resume_id", nullable = false)
    private Resume resume;

    @Column(name = "page_number", nullable = false)
    private int pageNumber;

    @Column(name = "image_url", nullable = false, length = 500)
    private String imageUrl;
}
