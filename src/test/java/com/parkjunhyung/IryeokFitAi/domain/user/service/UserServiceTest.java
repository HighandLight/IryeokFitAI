package com.parkjunhyung.IryeokFitAi.domain.user.service;

import com.parkjunhyung.IryeokFitAi.domain.user.dto.CreateUserRequest;
import com.parkjunhyung.IryeokFitAi.domain.user.entity.ENUM.UserStatus;
import com.parkjunhyung.IryeokFitAi.domain.user.entity.User;
import com.parkjunhyung.IryeokFitAi.domain.user.repository.UserRepository;
import com.parkjunhyung.IryeokFitAi.global.util.JwtUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class UserServiceTest {
    private final UserRepository userRepository = mock(UserRepository.class);
    private final BCryptPasswordEncoder passwordEncoder = mock(BCryptPasswordEncoder.class);
    private final JwtUtil jwtUtil = mock(JwtUtil.class);

    private final UserService userService = new UserService(userRepository, passwordEncoder, jwtUtil);

    @Test
    @DisplayName("createUser() should create a new user and return it")
    void createUser() {
        CreateUserRequest createUserRequest = new CreateUserRequest(
                "Kyle", "kyle@gmail.com", "whenInDoubtChooseChange!", "01012345678");

        String hashedPassword = "hashedPassword123";
        when(passwordEncoder.encode(createUserRequest.password())).thenReturn(hashedPassword);
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        User newUser = userService.createUser(createUserRequest);

        assertEquals(createUserRequest.name(), newUser.getName());
        assertEquals(createUserRequest.email(), newUser.getEmail());
        assertEquals(createUserRequest.phoneNumber(), newUser.getPhoneNumber());
        assertEquals(UserStatus.ACTIVATE, newUser.getStatus());
        assertEquals(hashedPassword, newUser.getPassword());
    }
}
