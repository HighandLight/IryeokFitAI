package com.parkjunhyung.IryeokFitAi.domain.feedback.service;

import com.parkjunhyung.IryeokFitAi.domain.report.repository.ReportRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;

import static net.logstash.logback.argument.StructuredArguments.kv;

/**
 * AI 피드백 생성의 서버 측 지표 기록기.
 * <p>
 * - DB: report.feedback_*_at 컬럼 (사후 SQL 분석용, scripts/loadtest/sql/analyze-run.sql)
 * - 로그: metricType=feedback / ai-call 구조화 로그 (ELK 실시간 분석용)
 * <p>
 * 동기·비동기 구조 어디서든 같은 정의로 비교할 수 있도록 측정 책임을 한곳에 모은다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class FeedbackMetrics {
    private final ReportRepository reportRepository;

    /** AI 호출 직전. 같은 reportId로 2번 이상 찍히면 중복 호출(멱등성 실패)이다. */
    public void aiCallStarted(Long reportId) {
        log.info("feedback ai call started: {}, {}",
                kv("metricType", "ai-call"),
                kv("reportId", reportId));
    }

    public void completed(Long reportId, LocalDateTime requestedAt, LocalDateTime startedAt,
                          LocalDateTime completedAt, long aiMs) {
        log.info("feedback completed: {}, {}, {}, {}, {}, {}, {}",
                kv("metricType", "feedback"),
                kv("outcome", "COMPLETED"),
                kv("reportId", reportId),
                kv("waitMs", millis(requestedAt, startedAt)),
                kv("processingMs", millis(startedAt, completedAt)),
                kv("e2eMs", millis(requestedAt, completedAt)),
                kv("aiMs", aiMs));
    }

    /**
     * 실패 기록. 호출자(생성 트랜잭션)가 롤백된 뒤에 불리므로 별도 트랜잭션으로 남긴다.
     * 엔티티를 다시 merge하지 않도록 UPDATE 쿼리로 해당 컬럼만 갱신한다.
     */
    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public void failed(Long reportId, LocalDateTime requestedAt, Throwable cause) {
        LocalDateTime failedAt = LocalDateTime.now();
        reportRepository.recordFeedbackFailure(reportId, requestedAt, failedAt);
        log.warn("feedback failed: {}, {}, {}, {}, {}",
                kv("metricType", "feedback"),
                kv("outcome", "FAILED"),
                kv("reportId", reportId),
                kv("e2eMs", millis(requestedAt, failedAt)),
                kv("errorType", cause.getClass().getSimpleName()));
    }

    private static long millis(LocalDateTime from, LocalDateTime to) {
        if (from == null || to == null) return -1;
        return Duration.between(from, to).toMillis();
    }
}
