package com.parkjunhyung.IryeokFitAi.domain.feedback.entity;

import jakarta.persistence.*;
import lombok.*;

@Table(name = "feedback_category")
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
// final: Kotlin 원본과 동일하게 Hibernate 프록시를 막아 LAZY 연관이 실제 객체로 로딩되도록 유지
public final class FeedbackCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 50)
    private String name;
}
