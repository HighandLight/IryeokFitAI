package com.parkjunhyung.IryeokFitAi.domain.feedback.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.parkjunhyung.IryeokFitAi.domain.feedback.entity.ENUM.FeedbackPriority;
import com.parkjunhyung.IryeokFitAi.domain.feedback.entity.ENUM.FeedbackStatus;
import com.parkjunhyung.IryeokFitAi.domain.feedback.entity.Feedback;
import com.parkjunhyung.IryeokFitAi.domain.feedback.repository.FeedbackCategoryRepository;
import com.parkjunhyung.IryeokFitAi.domain.feedback.repository.FeedbackRepository;
import com.parkjunhyung.IryeokFitAi.domain.report.entity.ENUM.ReportStatus;
import com.parkjunhyung.IryeokFitAi.domain.report.entity.Report;
import com.parkjunhyung.IryeokFitAi.domain.report.repository.ReportRepository;
import com.parkjunhyung.IryeokFitAi.domain.report.service.ReportService;
import com.parkjunhyung.IryeokFitAi.global.exception.CustomException;
import com.parkjunhyung.IryeokFitAi.global.exception.ErrorCode;
import io.awspring.cloud.s3.S3Template;
import jakarta.transaction.Transactional;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@Service
public class FeedbackService {
    private final FeedbackRepository feedbackRepository;
    private final ReportRepository reportRepository;
    private final FeedbackCategoryRepository feedbackCategoryRepository;
    private final ReportService reportService;
    private final S3Template s3Template;
    private final String bucketName;
    private final String promptKey;
    private final ChatClient chatClient;
    private final FeedbackMetrics feedbackMetrics;

    // 짧은 트랜잭션을 여러 번 명시적으로 여닫기 위한 템플릿.
    // self-invocation 문제 없이 메서드 중간에서도 트랜잭션 경계를 잡을 수 있다.
    private final TransactionTemplate transactionTemplate;

    public FeedbackService(
            FeedbackRepository feedbackRepository,
            ReportRepository reportRepository,
            FeedbackCategoryRepository feedbackCategoryRepository,
            ReportService reportService,
            ChatModel chatModel,
            S3Template s3Template,
            PlatformTransactionManager transactionManager,
            FeedbackMetrics feedbackMetrics,
            @Value("${spring.cloud.aws.s3.bucket}") String bucketName,
            @Value("${spring.cloud.aws.s3.prompt-key:prompts/feedback-prompt.txt}") String promptKey
    ) {
        this.feedbackRepository = feedbackRepository;
        this.reportRepository = reportRepository;
        this.feedbackCategoryRepository = feedbackCategoryRepository;
        this.reportService = reportService;
        this.s3Template = s3Template;
        this.bucketName = bucketName;
        this.promptKey = promptKey;
        this.chatClient = ChatClient.create(chatModel);
        this.transactionTemplate = new TransactionTemplate(transactionManager);
        this.feedbackMetrics = feedbackMetrics;
    }

    // 전체 메서드에는 @Transactional을 붙이지 않는다 -> 외부 I/O 구간엔 DB 커넥션이 물려있지 않다.
    public List<Feedback> generateFeedback(Long reportId, LocalDateTime requestedAt) {
        ReportContext context = loadReportContext(reportId);
        Report report = context.report();

        String prompt = buildPrompt(context.jobPostingText(), context.resumeText());

        feedbackMetrics.aiCallStarted(reportId);
        long aiStart = System.nanoTime();
        String rawResponse = Objects.requireNonNullElse(
                chatClient.prompt(prompt).call().content(), "");
        long aiMs = (System.nanoTime() - aiStart) / 1_000_000;

        String cleanedResponse = rawResponse
                .replace("```json", "")
                .replace("```", "")
                .trim();

        List<Feedback> newFeedbacks = parseFeedbackJson(cleanedResponse, report);

        List<Feedback> saved = Objects.requireNonNull(transactionTemplate.execute(status -> {
            reportService.markAsCompleted(report.getId());
            report.setStatus(ReportStatus.COMPLETED);
            report.setFeedbackRequestedAt(requestedAt);
            report.setFeedbackStartedAt(context.startedAt());
            report.setFeedbackCompletedAt(LocalDateTime.now());
            reportRepository.save(report);
            return feedbackRepository.saveAll(newFeedbacks);
        }));
        feedbackMetrics.completed(reportId, requestedAt, context.startedAt(), report.getFeedbackCompletedAt(), aiMs);
        return saved;
    }

    private record ReportContext(Report report, String jobPostingText, String resumeText, LocalDateTime startedAt) {
    }

    // report 조회 + LAZY resume 해석까지만 트랜잭션 안에서 끝낸다.
    private ReportContext loadReportContext(Long reportId) {
        return Objects.requireNonNull(transactionTemplate.execute(status -> {
            // 첫 트랜잭션(= 커넥션 획득) 시작 시각. requested→started 차이 = 처리 시작 전 대기 시간.
            LocalDateTime startedAt = LocalDateTime.now();
            Report report = reportRepository.findById(reportId)
                    .orElseThrow(() -> new CustomException(ErrorCode.REPORT_NOT_FOUND, "report_id=" + reportId));

            // 세션이 열려있는 지금 LAZY 프록시를 강제로 해석해둔다.
            String resumeText = report.getResume() != null && report.getResume().getResumeText() != null
                    ? report.getResume().getResumeText()
                    : "(이력서 텍스트 없음)";
            String jobPostingText = """
                    Title: %s
                    URL: %s
                    RESPONSIBILITIES: %s
                    REQUIREMENTS: %s
                    PREFERRED: %s
                    SKILLS: %s""".formatted(
                    report.getTitle(),
                    report.getJobPostingUrl(),
                    report.getResponsibilities(),
                    report.getRequirements(),
                    report.getPreferred(),
                    report.getSkills());

            return new ReportContext(report, jobPostingText, resumeText, startedAt);
        }));
    }

    private String buildPrompt(String jobPostingText, String resumeText) {
        return loadPromptTemplate()
                .replace("{{jobPosting}}", jobPostingText)
                .replace("{{resume}}", resumeText);
    }

    private String loadPromptTemplate() {
        try (InputStream in = s3Template.download(bucketName, promptKey).getInputStream()) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new CustomException(ErrorCode.PROMPT_LOAD_FAILED, "key=" + promptKey);
        }
    }

    private record FeedbackJson(String category, String priority, String detailText, String suggestionText) {
        FeedbackJson {
            Objects.requireNonNull(category, "category");
            Objects.requireNonNull(priority, "priority");
            Objects.requireNonNull(detailText, "detailText");
            Objects.requireNonNull(suggestionText, "suggestionText");
        }
    }

    private List<Feedback> parseFeedbackJson(String jsonString, Report report) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            List<FeedbackJson> feedbackItems = mapper.readValue(jsonString, new TypeReference<>() {
            });

            return feedbackItems.stream().map(item -> {
                FeedbackPriority priority = Arrays.stream(FeedbackPriority.values())
                        .filter(p -> p.name().equalsIgnoreCase(item.priority()))
                        .findFirst()
                        .orElse(FeedbackPriority.LOW);

                return Feedback.builder()
                        .report(report)
                        .category(item.category())
                        .priority(priority)
                        .detailText(item.detailText())
                        .suggestionText(item.suggestionText())
                        .status(FeedbackStatus.PENDING)
                        .createdAt(LocalDateTime.now())
                        .build();
            }).toList();
        } catch (Exception e) {
            System.out.println("Jackson 파싱 중 예외 발생: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

    public List<Feedback> getFeedbackByReport(Long reportId) {
        return feedbackRepository.findByReportId(reportId);
    }

    @Transactional
    public void updateFeedbackStatus(Long feedbackId, FeedbackStatus status) {
        Feedback feedback = feedbackRepository.findById(feedbackId)
                .orElseThrow(() -> new CustomException(ErrorCode.FEEDBACK_NOT_FOUND, "feedback_id=" + feedbackId));
        feedback.setStatus(status);
        feedbackRepository.save(feedback);
    }
}
