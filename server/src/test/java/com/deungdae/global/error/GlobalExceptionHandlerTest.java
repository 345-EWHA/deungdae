package com.deungdae.global.error;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.validation.method.ParameterValidationResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import lombok.extern.slf4j.Slf4j;

/**
 * 모든 예외를 ErrorResponse 한 형식으로 바꿔 응답한다.
 *
 * 1. BusinessException (우리가 던진 예외) → 에러 코드에 적힌 상태
 * 2. Spring MVC 예외 (잘못된 JSON, 없는 주소, 지원하지 않는 메서드, 헤더 누락, 검증 실패 등)
 *    → 부모 클래스 ResponseEntityExceptionHandler가 알맞은 상태(400/404/405/406/415...)를 정하고,
 *      handleExceptionInternal에서 본문만 ErrorResponse로 바꾼다
 * 3. 그 밖의 예외 → 500, 내부 내용은 로그에만
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusiness(BusinessException e) {
        ErrorCode errorCode = e.getErrorCode();
        return ResponseEntity.status(errorCode.getStatus())
                .body(ErrorResponse.of(errorCode, e.getDetails(), e));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception e) {
        log.error("처리하지 못한 예외", e);
        CommonErrorCode errorCode = CommonErrorCode.INTERNAL_ERROR;
        return ResponseEntity.status(errorCode.getStatus())
                .body(ErrorResponse.of(errorCode, Map.of(), e));
    }

    // Spring MVC 예외의 마지막 단계: 부모가 만든 기본 본문(ProblemDetail) 대신 ErrorResponse로 응답
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers,
                                                             HttpStatusCode statusCode, WebRequest request) {
        if (statusCode.is5xxServerError()) {
            log.error("요청 처리 중 서버 오류", ex);
        } else {
            log.debug("잘못된 요청: {}", ex.getMessage());   // 클라이언트 실수는 ERROR로 남기지 않음
        }
        CommonErrorCode errorCode = CommonErrorCode.from(statusCode);
        return ResponseEntity.status(statusCode)
                .headers(headers)   // 405의 Allow 헤더 등 부모가 정한 헤더 유지
                .body(ErrorResponse.of(errorCode, statusCode, extractDetails(ex), ex));
    }

    // 검증 실패면 "필드(파라미터)명: 실패 이유"를 details에 담는다
    private Map<String, Object> extractDetails(Exception ex) {
        Map<String, Object> details = new LinkedHashMap<>();
        if (ex instanceof MethodArgumentNotValidException e) {          // @RequestBody @Valid 실패
            for (FieldError fieldError : e.getBindingResult().getFieldErrors()) {
                details.put(fieldError.getField(), fieldError.getDefaultMessage());
            }
        } else if (ex instanceof HandlerMethodValidationException e) {  // @RequestParam @Min 등 실패
            for (ParameterValidationResult result : e.getParameterValidationResults()) {
                String name = result.getMethodParameter().getParameterName();
                result.getResolvableErrors().forEach(error -> details.put(name, error.getDefaultMessage()));
            }
        }
        return details;
    }
}