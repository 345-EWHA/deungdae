package com.deungdae.global.error;

import org.springframework.http.HttpStatus;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatusCode;

/**
 * 여러 도메인에서 함께 쓰는 에러 코드.
 * 도메인 전용 에러는 각 패키지에 XxxErrorCode enum을 만들어 ErrorCode를 구현한다.
 */
@Getter
@RequiredArgsConstructor
public enum CommonErrorCode implements ErrorCode {

    INVALID_INPUT("common01", HttpStatus.BAD_REQUEST, "입력값이 올바르지 않습니다."),
    NOT_FOUND("common02", HttpStatus.NOT_FOUND, "요청한 자원을 찾을 수 없습니다."),
    METHOD_NOT_ALLOWED("common03", HttpStatus.METHOD_NOT_ALLOWED, "지원하지 않는 HTTP 메서드입니다."),
    UNSUPPORTED_MEDIA_TYPE("common04", HttpStatus.UNSUPPORTED_MEDIA_TYPE, "지원하지 않는 요청 형식입니다."),
    NOT_ACCEPTABLE("common05", HttpStatus.NOT_ACCEPTABLE, "요청한 응답 형식을 제공할 수 없습니다."),
    INTERNAL_ERROR("common99", HttpStatus.INTERNAL_SERVER_ERROR, "서버 내부 오류가 발생했습니다.");

    private final String code;
    private final HttpStatus status;
    private final String message;

    /**
     * Spring MVC가 정한 상태 코드에 맞는 공통 에러 코드를 찾는다.
     * 딱 맞는 게 없으면 4xx는 INVALID_INPUT, 5xx는 INTERNAL_ERROR로 대신한다.
     */
    public static CommonErrorCode from(HttpStatusCode status) {
        for (CommonErrorCode errorCode : values()) {
            if (errorCode.status.value() == status.value()) {
                return errorCode;
            }
        }
        return status.is4xxClientError() ? INVALID_INPUT : INTERNAL_ERROR;
    }
}