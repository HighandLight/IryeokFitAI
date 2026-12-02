package com.parkjunhyung.IryeokFitAi.domain.user.controller;

import com.parkjunhyung.IryeokFitAi.domain.auth.request.SigninRequest;
import com.parkjunhyung.IryeokFitAi.domain.user.dto.CreateUserRequest;
import com.parkjunhyung.IryeokFitAi.domain.user.dto.UserDto;
import com.parkjunhyung.IryeokFitAi.domain.user.entity.User;
import com.parkjunhyung.IryeokFitAi.domain.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @PostMapping
    public UserDto createUser(@RequestBody CreateUserRequest createUserRequest) {
        User user = userService.createUser(createUserRequest);
        return UserDto.from(user);
    }

    @PostMapping("/login")
    public ResponseEntity<Object> login(@RequestBody SigninRequest signinRequest) {
        String token = userService.authenticateUser(signinRequest);
        if (token != null) {
            return ResponseEntity.ok(Map.of("token", token));
        }
        return ResponseEntity.status(401).body(Map.of("message", "로그인 실패: 이메일 또는 비밀번호가 잘못되었습니다."));
    }
}
