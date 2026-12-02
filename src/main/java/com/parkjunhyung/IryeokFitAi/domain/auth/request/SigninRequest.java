package com.parkjunhyung.IryeokFitAi.domain.auth.request;

import java.util.Objects;

public record SigninRequest(String email, String password) {
    public SigninRequest {
        Objects.requireNonNull(email, "email");
        Objects.requireNonNull(password, "password");
    }
}
