package com.parkjunhyung.IryeokFitAi.domain.user.dto;

import com.parkjunhyung.IryeokFitAi.domain.user.entity.ENUM.UserRole;
import com.parkjunhyung.IryeokFitAi.domain.user.entity.ENUM.UserStatus;
import com.parkjunhyung.IryeokFitAi.domain.user.entity.User;

public record UserDto(String name, String email, String phoneNumber, UserStatus status, UserRole role) {
    public static UserDto from(User user) {
        return new UserDto(user.getName(), user.getEmail(), user.getPhoneNumber(), user.getStatus(), user.getRole());
    }
}
