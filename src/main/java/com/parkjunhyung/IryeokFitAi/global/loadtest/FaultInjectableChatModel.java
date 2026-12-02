package com.parkjunhyung.IryeokFitAi.global.loadtest;

import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.retry.TransientAiException;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicReference;

/**
 * OpenAI 대신 쓰는 부하테스트용 ChatModel. 지연·실패율을 실행 중에 바꿀 수 있어
 * "AI가 느려지거나 죽었을 때 나머지 시스템이 버티는가"를 재현한다.
 * <p>
 * 응답은 항상 피드백 1건짜리 JSON이므로, 리포트당 저장된 피드백 수 = 커밋된 AI 호출 수다.
 */
public class FaultInjectableChatModel implements ChatModel {

    static final String STUB_JSON = """
            [{"category":"부하테스트 측정용 피드백","priority":"LOW","detailText":"백엔드 개발자","suggestionText":"박준형"}]""";

    private final AtomicReference<ChatStubSettings> settings;

    public FaultInjectableChatModel(ChatStubSettings initial) {
        this.settings = new AtomicReference<>(initial);
    }

    public ChatStubSettings getSettings() {
        return settings.get();
    }

    public void updateSettings(ChatStubSettings next) {
        settings.set(next);
    }

    @Override
    public ChatResponse call(Prompt prompt) {
        ChatStubSettings s = settings.get(); // 호출 시작 시점의 설정으로 고정
        ThreadLocalRandom random = ThreadLocalRandom.current();

        if (s.errorRate() > 0 && random.nextDouble() < s.errorRate()) {
            sleep(s.errorLatencyMs());
            throw new TransientAiException("loadtest stub: simulated AI failure");
        }

        sleep(s.minLatencyMs() == s.maxLatencyMs()
                ? s.minLatencyMs()
                : random.nextLong(s.minLatencyMs(), s.maxLatencyMs() + 1));
        return new ChatResponse(List.of(new Generation(new AssistantMessage(STUB_JSON))));
    }

    private static void sleep(long ms) {
        if (ms <= 0) return;
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new TransientAiException("loadtest stub: interrupted");
        }
    }
}
