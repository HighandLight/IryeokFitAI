package com.parkjunhyung.IryeokFitAi.domain.user.dto;

import java.util.Objects;

import com.parkjunhyung.IryeokFitAi.domain.user.entity.ENUM.UserRole;
import com.parkjunhyung.IryeokFitAi.domain.user.entity.ENUM.UserStatus;
import com.parkjunhyung.IryeokFitAi.domain.user.entity.User;

public record CreateUserRequest(
        String name,
        String email,
        String password,
        String phoneNumber,
        UserRole role
) {
    public CreateUserRequest {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(email, "email");
        Objects.requireNonNull(password, "password");
        Objects.requireNonNull(phoneNumber, "phoneNumber");
        if (role == null) role = UserRole.USER;
    }

    public CreateUserRequest(String name, String email, String password, String phoneNumber) {
        this(name, email, password, phoneNumber, UserRole.USER);
    }

    public User toUser() {
        return User.builder()
                .name(name)
                .email(email)
                .password(password)
                .phoneNumber(phoneNumber)
                .status(UserStatus.ACTIVATE) // TODO : 인증 구현 후 UNVERIFIED가 기본 default
                .role(role)
                .build();
    }
}
