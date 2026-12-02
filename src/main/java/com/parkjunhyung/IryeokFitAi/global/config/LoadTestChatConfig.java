package com.parkjunhyung.IryeokFitAi.global.config;

import com.parkjunhyung.IryeokFitAi.global.loadtest.ChatStubSettings;
import com.parkjunhyung.IryeokFitAi.global.loadtest.FaultInjectableChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

// loadtest 프로파일-> Openai 호출 없이 FeedbackService.generateFeedback 흐름을 끝까지 태우기 위한 스텁.
// 지연·실패율은 /loadtest/chat-stub 으로 실행 중에 바꿀 수 있다 (장애 주입).
@Configuration
@Profile("loadtest")
public class LoadTestChatConfig {

    @Bean
    @Primary // exclude 설정이 환경변수 등으로 무시돼도 loadtest에선 항상 가짜 모델 주입
    public FaultInjectableChatModel fakeChatModel(
            @Value("${loadtest.chat-stub.min-latency-ms:5000}") long minLatencyMs,
            @Value("${loadtest.chat-stub.max-latency-ms:7500}") long maxLatencyMs,
            @Value("${loadtest.chat-stub.error-rate:0.0}") double errorRate,
            @Value("${loadtest.chat-stub.error-latency-ms:500}") long errorLatencyMs
    ) {
        return new FaultInjectableChatModel(
                new ChatStubSettings(minLatencyMs, maxLatencyMs, errorRate, errorLatencyMs));
    }
}
