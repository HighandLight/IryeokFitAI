package com.parkjunhyung.IryeokFitAi.domain.report.service;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class ReportStatusNotifier {
    private final SimpMessagingTemplate messagingTemplate;

    public void notifyStatusCompleted(Long reportId) {
        messagingTemplate.convertAndSend("/topic/reports/" + reportId, Map.of("status", "COMPLETED"));
    }
}
