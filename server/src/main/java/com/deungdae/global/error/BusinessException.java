package com.deungdae.global.error;

import java.util.Map;

import lombok.Getter;

/**
 * 서비스 로직에서 던지는 예외의 부모 클래스.
 * 도메인 예외는 이 클래스를 상속한다. 예) class UserException extends BusinessException
 */
@Getter
public class BusinessException extends RuntimeException {

    private final ErrorCode errorCode;
    private final Map<String, Object> details;

    public BusinessException(ErrorCode errorCode) {
        this(errorCode, Map.of());
    }

    public BusinessException(ErrorCode errorCode, Map<String, Object> details) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
        this.details = details;
    }
}