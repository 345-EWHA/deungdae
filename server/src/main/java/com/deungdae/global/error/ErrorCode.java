package com.deungdae.global.error;

import org.springframework.http.HttpStatus;

/**
 * 도메인별 에러 코드 enum이 구현하는 인터페이스.
 * 예) UserErrorCode.DUPLICATE_EMAIL("user01", HttpStatus.CONFLICT, "중복된 이메일입니다.")
 */
public interface ErrorCode {

    String getCode();

    HttpStatus getStatus();

    String getMessage();
}