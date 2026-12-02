package com.parkjunhyung.IryeokFitAi.global.config;

import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

// loadtest 프로파일-> Openai 호출 없이 FeedbackService.generateFeedback 흐름을 끝까지 태우기 위한 스텁.
@Configuration
@Profile("loadtest")
public class LoadTestChatConfig {

    @Bean
    @Primary // exclude 설정이 환경변수 등으로 무시돼도 loadtest에선 항상 가짜 모델 주입
    public ChatModel fakeChatModel() {
        return prompt -> {
            try {
                Thread.sleep(ThreadLocalRandom.current().nextLong(5000, 7501)); // AOP 기반 측정 평균(6s) 반영
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            String stubJson = """
                    [{"category":"부하테스트 측정용 피드백","priority":"LOW","detailText":"백엔드 개발자","suggestionText":"박준형"}]""";
            return new ChatResponse(List.of(new Generation(new AssistantMessage(stubJson))));
        };
    }
}
