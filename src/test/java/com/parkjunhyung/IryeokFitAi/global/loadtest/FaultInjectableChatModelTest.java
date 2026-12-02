package com.parkjunhyung.IryeokFitAi.global.loadtest;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.retry.TransientAiException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FaultInjectableChatModelTest {

    @Test
    void 정상_설정이면_피드백_1건짜리_JSON을_돌려준다() {
        var model = new FaultInjectableChatModel(new ChatStubSettings(0, 0, 0.0, 0));

        String content = model.call(new Prompt("prompt")).getResult().getOutput().getText();

        assertThat(content).isEqualTo(FaultInjectableChatModel.STUB_JSON);
    }

    @Test
    void 실패율_1이면_항상_TransientAiException() {
        var model = new FaultInjectableChatModel(new ChatStubSettings(0, 0, 1.0, 0));

        assertThatThrownBy(() -> model.call(new Prompt("prompt")))
                .isInstanceOf(TransientAiException.class);
    }

    @Test
    void 실행_중에_설정을_바꾸면_다음_호출부터_반영된다() {
        var model = new FaultInjectableChatModel(new ChatStubSettings(0, 0, 1.0, 0));

        model.updateSettings(new ChatStubSettings(0, 0, 0.0, 0));

        assertThat(model.call(new Prompt("prompt")).getResult()).isNotNull();
    }

    @Test
    void 지연은_설정한_범위_안이다() {
        var model = new FaultInjectableChatModel(new ChatStubSettings(30, 60, 0.0, 0));

        long start = System.nanoTime();
        model.call(new Prompt("prompt"));
        long elapsedMs = (System.nanoTime() - start) / 1_000_000;

        assertThat(elapsedMs).isGreaterThanOrEqualTo(30);
    }

    @Test
    void 잘못된_설정은_거부한다() {
        assertThatThrownBy(() -> new ChatStubSettings(100, 50, 0.0, 0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new ChatStubSettings(0, 0, 1.5, 0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new ChatStubSettings(0, 0, 0.0, -1))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
