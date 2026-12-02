package com.parkjunhyung.IryeokFitAi.domain.auth.controller;

import com.parkjunhyung.IryeokFitAi.domain.user.entity.User;
import com.parkjunhyung.IryeokFitAi.domain.user.service.UserService;
import com.parkjunhyung.IryeokFitAi.global.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserService userService;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        String password = request.get("password");

        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "이메일 또는 비밀번호가 없습니다."));
        }

        User user = userService.findByEmail(email);
        if (user == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "이메일 또는 비밀번호가 올바르지 않습니다."));
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            return ResponseEntity.badRequest().body(Map.of("error", "이메일 또는 비밀번호가 올바르지 않습니다."));
        }

        String role = user.getRole().name();
        String token = jwtUtil.generateToken(user.getEmail(), role);

        return ResponseEntity.ok(Map.of(
                "token", token,
                "username", user.getName(),
                "userId", String.valueOf(user.getId())
        ));
    }
}
