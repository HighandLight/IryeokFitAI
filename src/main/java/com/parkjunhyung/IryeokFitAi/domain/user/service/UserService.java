package com.parkjunhyung.IryeokFitAi.domain.user.service;

import com.parkjunhyung.IryeokFitAi.domain.auth.request.SigninRequest;
import com.parkjunhyung.IryeokFitAi.domain.user.dto.CreateUserRequest;
import com.parkjunhyung.IryeokFitAi.domain.user.entity.ENUM.UserRole;
import com.parkjunhyung.IryeokFitAi.domain.user.entity.ENUM.UserStatus;
import com.parkjunhyung.IryeokFitAi.domain.user.entity.User;
import com.parkjunhyung.IryeokFitAi.domain.user.repository.UserRepository;
import com.parkjunhyung.IryeokFitAi.global.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public User createUser(CreateUserRequest createUserRequest) {
        String hashedPassword = passwordEncoder.encode(createUserRequest.password());

        User user = User.builder()
                .name(createUserRequest.name())
                .email(createUserRequest.email())
                .password(hashedPassword)
                .phoneNumber(createUserRequest.phoneNumber())
                .status(UserStatus.ACTIVATE)
                .role(UserRole.USER)
                .build();

        return userRepository.save(user);
    }

    public String authenticateUser(SigninRequest signinRequest) {
        User user = userRepository.findByEmail(signinRequest.email());
        if (user == null) return null;

        if (passwordEncoder.matches(signinRequest.password(), user.getPassword())) {
            return jwtUtil.generateToken(user.getEmail(), user.getRole().name());
        }
        return null;
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email);
    }
}
