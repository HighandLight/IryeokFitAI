package com.parkjunhyung.IryeokFitAi.global.loadtest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * 장애 주입 스위치. loadtest 프로파일에서만 등록되고,
 * loadtest.admin-token(LOADTEST_ADMIN_TOKEN)이 설정되지 않으면 항상 404로 닫혀 있다.
 * <pre>
 * curl -H "X-Loadtest-Token: $TOKEN" $TARGET/loadtest/chat-stub
 * curl -X PUT -H "X-Loadtest-Token: $TOKEN" -H 'Content-Type: application/json' \
 *      -d '{"minLatencyMs":5000,"maxLatencyMs":7500,"errorRate":0.5,"errorLatencyMs":500}' $TARGET/loadtest/chat-stub
 * curl -X DELETE -H "X-Loadtest-Token: $TOKEN" $TARGET/loadtest/chat-stub   # 정상 상태로 복구
 * </pre>
 */
@RestController
@Profile("loadtest")
@RequestMapping("/loadtest/chat-stub")
public class ChatStubController {
    private static final String TOKEN_HEADER = "X-Loadtest-Token";

    private final FaultInjectableChatModel chatModel;
    private final byte[] adminToken;

    public ChatStubController(
            FaultInjectableChatModel chatModel,
            @Value("${loadtest.admin-token:}") String adminToken
    ) {
        this.chatModel = chatModel;
        this.adminToken = adminToken.getBytes(StandardCharsets.UTF_8);
    }

    @GetMapping
    public ResponseEntity<ChatStubSettings> get(@RequestHeader(value = TOKEN_HEADER, required = false) String token) {
        if (!authorized(token)) return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        return ResponseEntity.ok(chatModel.getSettings());
    }

    @PutMapping
    public ResponseEntity<ChatStubSettings> update(
            @RequestHeader(value = TOKEN_HEADER, required = false) String token,
            @RequestBody ChatStubSettings next
    ) {
        if (!authorized(token)) return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        chatModel.updateSettings(next);
        return ResponseEntity.ok(chatModel.getSettings());
    }

    @DeleteMapping
    public ResponseEntity<ChatStubSettings> reset(@RequestHeader(value = TOKEN_HEADER, required = false) String token) {
        if (!authorized(token)) return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        chatModel.updateSettings(ChatStubSettings.NORMAL);
        return ResponseEntity.ok(chatModel.getSettings());
    }

    private boolean authorized(String token) {
        if (adminToken.length == 0 || token == null) return false;
        return MessageDigest.isEqual(adminToken, token.getBytes(StandardCharsets.UTF_8));
    }
}
