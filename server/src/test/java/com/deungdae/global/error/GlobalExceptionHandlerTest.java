package com.deungdae.global.error;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    @DisplayName("BusinessException은 에러 코드의 상태·코드·메시지와 details를 그대로 담는다")
    void handleBusiness() {
        BusinessException e = new BusinessException(CommonErrorCode.NOT_FOUND, Map.of("userId", 1L));

        ResponseEntity<ErrorResponse> response = handler.handleBusiness(e);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        ErrorResponse body = response.getBody();
        assertThat(body).isNotNull();
        assertThat(body.code()).isEqualTo("common02");
        assertThat(body.details()).containsEntry("userId", 1L);
        assertThat(body.exceptionType()).isEqualTo("BusinessException");
        assertThat(body.timestamp().getOffset().getTotalSeconds()).isEqualTo(9 * 60 * 60);  // +09:00
    }

    @Test
    @DisplayName("details 없이 만든 BusinessException은 빈 details를 가진다")
    void handleBusinessWithoutDetails() {
        ResponseEntity<ErrorResponse> response =
                handler.handleBusiness(new BusinessException(CommonErrorCode.INVALID_INPUT));

        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().details()).isEmpty();
    }

    @Test
    @DisplayName("검증 실패는 400과 필드별 실패 이유를 돌려준다")
    void handleValidation() {
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "request");
        bindingResult.addError(new FieldError("request", "email", "이메일 형식이 아닙니다."));

        ResponseEntity<ErrorResponse> response = handler.handleValidation(new BindException(bindingResult));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().details()).containsEntry("email", "이메일 형식이 아닙니다.");
    }

    @Test
    @DisplayName("예상하지 못한 예외는 500과 공통 메시지만 돌려준다")
    void handleUnexpected() {
        ResponseEntity<ErrorResponse> response = handler.handleUnexpected(new IllegalStateException("내부 정보"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().message()).isEqualTo("서버 내부 오류가 발생했습니다.");
    }
}