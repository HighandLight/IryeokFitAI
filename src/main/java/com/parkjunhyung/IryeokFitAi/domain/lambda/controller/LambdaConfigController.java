package com.parkjunhyung.IryeokFitAi.domain.lambda.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/config")
public class LambdaConfigController {
    private final String lambdaFunctionUrl;

    public LambdaConfigController(@Value("${spring.lambda.function.url}") String lambdaFunctionUrl) {
        this.lambdaFunctionUrl = lambdaFunctionUrl;
    }

    @GetMapping("/lambda-url")
    public Map<String, String> getLambdUrl() {
        return Map.of("lambdaFunctionUrl", lambdaFunctionUrl);
    }
}
