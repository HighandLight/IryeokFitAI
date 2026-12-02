package com.parkjunhyung.IryeokFitAi.global.exception;

import lombok.Getter;

@Getter
public class CustomException extends RuntimeException {

    private final ErrorCode errorCode;

    public CustomException(ErrorCode errorCode) {
        this(errorCode, null);
    }

    public CustomException(ErrorCode errorCode, String detail) {
        super(detail != null ? errorCode.getMessage() + " (" + detail + ")" : errorCode.getMessage());
        this.errorCode = errorCode;
    }
}
