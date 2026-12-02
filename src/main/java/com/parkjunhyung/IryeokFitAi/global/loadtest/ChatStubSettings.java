package com.parkjunhyung.IryeokFitAi.global.loadtest;

/**
 * 부하테스트용 가짜 ChatModel의 동작 설정.
 *
 * @param minLatencyMs   정상 응답 지연 하한
 * @param maxLatencyMs   정상 응답 지연 상한 (min=max=60000 이면 "무응답(hang)" 장애)
 * @param errorRate      0.0~1.0, 이 확률로 AI 호출이 실패한다 (TransientAiException)
 * @param errorLatencyMs 실패 응답이 오기까지의 지연
 */
public record ChatStubSettings(long minLatencyMs, long maxLatencyMs, double errorRate, long errorLatencyMs) {

    // AOP 기반 측정 평균(6s)을 반영한 기본값
    public static final ChatStubSettings NORMAL = new ChatStubSettings(5000, 7500, 0.0, 500);

    public ChatStubSettings {
        if (minLatencyMs < 0 || maxLatencyMs < minLatencyMs) {
            throw new IllegalArgumentException("0 <= minLatencyMs <= maxLatencyMs 이어야 합니다.");
        }
        if (errorRate < 0.0 || errorRate > 1.0) {
            throw new IllegalArgumentException("errorRate는 0.0~1.0 사이여야 합니다.");
        }
        if (errorLatencyMs < 0) {
            throw new IllegalArgumentException("errorLatencyMs는 0 이상이어야 합니다.");
        }
    }
}
