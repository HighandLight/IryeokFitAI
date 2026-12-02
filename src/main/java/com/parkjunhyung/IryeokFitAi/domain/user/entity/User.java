package com.parkjunhyung.IryeokFitAi.domain.user.entity;

import com.parkjunhyung.IryeokFitAi.domain.user.entity.ENUM.UserRole;
import com.parkjunhyung.IryeokFitAi.domain.user.entity.ENUM.UserStatus;
import jakarta.persistence.*;
import lombok.*;

@Table(name = "user")
@Entity
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
// final: Kotlin 원본과 동일하게 Hibernate 프록시를 막아 LAZY 연관이 실제 객체로 로딩되도록 유지
public final class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String email;
    private String phoneNumber;
    private String password;

    @Setter
    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserStatus status = UserStatus.UNVERIFIED;

    @Setter
    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role = UserRole.USER;
}
