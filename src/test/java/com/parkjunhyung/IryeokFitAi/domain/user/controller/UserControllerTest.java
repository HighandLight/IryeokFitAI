package com.parkjunhyung.IryeokFitAi.domain.user.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.parkjunhyung.IryeokFitAi.domain.user.dto.CreateUserRequest;
import com.parkjunhyung.IryeokFitAi.domain.user.entity.ENUM.UserStatus;
import com.parkjunhyung.IryeokFitAi.domain.user.entity.User;
import com.parkjunhyung.IryeokFitAi.domain.user.service.CustomUserDetailsService;
import com.parkjunhyung.IryeokFitAi.domain.user.service.UserService;
import com.parkjunhyung.IryeokFitAi.global.config.SecurityConfig;
import com.parkjunhyung.IryeokFitAi.global.util.JwtUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@Import(SecurityConfig.class)
class UserControllerTest {
    @MockitoBean JwtUtil jwtUtil;
    @MockitoBean CustomUserDetailsService customUserDetailsService;
    @MockitoBean UserService userService;

    @Autowired
    MockMvc mockMvc;

    @Test
    @DisplayName("createUser() should create and return the user")
    void createUser() throws Exception {
        ObjectMapper objectMapper = new ObjectMapper();
        CreateUserRequest createUserRequest = new CreateUserRequest(
                "Kyle", "kyle@gmail.com", "whenInDoubtChooseChange!", "01012345678");
        String jsonString = objectMapper.writeValueAsString(createUserRequest);

        User mockUser = User.builder()
                .name("Kyle")
                .email("kyle@gmail.com")
                .password("whenInDoubtChooseChange!")
                .phoneNumber("01012345678")
                .status(UserStatus.UNVERIFIED)
                .build();

        when(userService.createUser(any())).thenReturn(mockUser);

        mockMvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON).content(jsonString))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Kyle"))
                .andExpect(jsonPath("$.email").value("kyle@gmail.com"))
                .andExpect(jsonPath("$.phoneNumber").value("01012345678"))
                .andExpect(jsonPath("$.status").value("UNVERIFIED")); // 상태 확인
    }
}
