package com.deungdae.global.error;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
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
                .contentType(MediaType.APPLICATION_JSON)   // 에러 응답은 항상 JSON
                .body(ErrorResponse.of(errorCode, e.getDetails(), e));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception e) {
        log.error("처리하지 못한 예외", e);
        CommonErrorCode errorCode = CommonErrorCode.INTERNAL_ERROR;
        return ResponseEntity.status(errorCode.getStatus())
                .contentType(MediaType.APPLICATION_JSON)
                .body(ErrorResponse.of(errorCode, Map.of(), e));
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers,
                                                             HttpStatusCode statusCode, WebRequest request) {
        if (statusCode.is5xxServerError()) {
            log.error("요청 처리 중 서버 오류", ex);
        } else {
            log.debug("잘못된 요청: {}", ex.getMessage());
        }
        CommonErrorCode errorCode = CommonErrorCode.from(statusCode);
        // details는 클라이언트가 고칠 수 있는 4xx에만 담는다. 5xx(서버 버그)의 내부 검증 내용은 노출하지 않음
        Map<String, Object> details = statusCode.is4xxClientError() ? extractDetails(ex) : Map.of();
        return ResponseEntity.status(statusCode)
                .headers(headers)
                // Content-Type을 미리 정하면 Accept 협상을 건너뛰어, XML만 받겠다는 요청(406)에도 JSON 본문을 쓸 수 있다
                .contentType(MediaType.APPLICATION_JSON)
                .body(ErrorResponse.of(errorCode, statusCode, details, ex));
    }

    private Map<String, Object> extractDetails(Exception ex) {
        Map<String, Object> details = new LinkedHashMap<>();
        if (ex instanceof MethodArgumentNotValidException e) {
            for (FieldError fieldError : e.getBindingResult().getFieldErrors()) {
                details.put(fieldError.getField(), fieldError.getDefaultMessage());
            }
        } else if (ex instanceof HandlerMethodValidationException e) {
            for (ParameterValidationResult result : e.getParameterValidationResults()) {
                String name = result.getMethodParameter().getParameterName();
                if (name == null) {
                    continue;   // 반환값 등 이름이 없는 결과는 JSON 키로 쓸 수 없어 제외
                }
                result.getResolvableErrors().forEach(error -> details.put(name, error.getDefaultMessage()));
            }
        }
        return details;
    }
}