package com.deungdae.global.error;

import org.springframework.http.HttpStatusCode;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.Map;

/** 모든 에러 응답의 공통 형식 (노션 컨벤션: Custom Error Response) */
public record ErrorResponse(
        OffsetDateTime timestamp,
        String code,
        String message,
        Map<String, Object> details,
        String exceptionType,
        int status
) {

    private static final ZoneId KST = ZoneId.of("Asia/Seoul");

    public static ErrorResponse of(ErrorCode errorCode, Map<String, Object> details, Exception e) {
        return new ErrorResponse(
                OffsetDateTime.now(KST),           // 2027-01-03T14:25:14.921+09:00 형태
                errorCode.getCode(),
                errorCode.getMessage(),
                details,
                e.getClass().getSimpleName(),
                errorCode.getStatus().value()
        );
    }

    /** 응답 상태를 에러 코드와 다르게 지정해야 할 때 (Spring MVC 예외) */
    public static ErrorResponse of(ErrorCode errorCode, HttpStatusCode status,
                                   Map<String, Object> details, Exception e) {
        return new ErrorResponse(
                OffsetDateTime.now(KST),
                errorCode.getCode(),
                errorCode.getMessage(),
                details,
                e.getClass().getSimpleName(),
                status.value()
        );
    }
}