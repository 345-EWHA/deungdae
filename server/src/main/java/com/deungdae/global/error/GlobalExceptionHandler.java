package com.deungdae.global.error;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import lombok.extern.slf4j.Slf4j;

/**
 * 컨트롤러에서 올라온 예외를 ErrorResponse 한 형식으로 바꿔 응답한다.
 * 처리 순서: 우리가 던진 예외 → 입력값 검증 실패 → 없는 주소 → 그 밖의 모든 예외(500)
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 1. 서비스 로직에서 던진 예외: 에러 코드에 적힌 상태와 메시지를 그대로 쓴다
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusiness(BusinessException e) {
        ErrorCode errorCode = e.getErrorCode();
        return ResponseEntity.status(errorCode.getStatus())
                .body(ErrorResponse.of(errorCode, e.getDetails(), e));
    }

    // 2. @Valid 검증 실패 (MethodArgumentNotValidException도 BindException의 하위 클래스)
    //    details에 "필드명: 실패 이유"를 담는다
    @ExceptionHandler(BindException.class)
    public ResponseEntity<ErrorResponse> handleValidation(BindException e) {
        Map<String, Object> details = new LinkedHashMap<>();
        for (FieldError fieldError : e.getBindingResult().getFieldErrors()) {
            details.put(fieldError.getField(), fieldError.getDefaultMessage());
        }
        return toResponse(CommonErrorCode.INVALID_INPUT, details, e);
    }

    // 3. 존재하지 않는 주소: 이게 없으면 아래 4번에 걸려 404가 아니라 500으로 응답함
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(NoResourceFoundException e) {
        return toResponse(CommonErrorCode.NOT_FOUND, Map.of(), e);
    }

    // 4. 요청 자체가 잘못된 경우 → 400
    //    - 본문이 깨진 JSON이거나 타입이 안 맞음 (HttpMessageNotReadableException)
    //    - 필수 쿼리 파라미터 누락 (MissingServletRequestParameterException)
    //    - 경로·파라미터 타입 불일치, 예) /users/abc 에 숫자 id 기대 (MethodArgumentTypeMismatchException)
    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MissingServletRequestParameterException.class,
            MethodArgumentTypeMismatchException.class
    })
    public ResponseEntity<ErrorResponse> handleBadRequest(Exception e) {
        log.debug("잘못된 요청: {}", e.getMessage());   // 클라이언트 실수라 ERROR로 남기지 않음
        return toResponse(CommonErrorCode.INVALID_INPUT, Map.of(), e);
    }

    // 5. 지원하지 않는 HTTP 메서드 → 405 (Allow 헤더에 가능한 메서드를 알려 줌)
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotAllowed(HttpRequestMethodNotSupportedException e) {
        CommonErrorCode errorCode = CommonErrorCode.METHOD_NOT_ALLOWED;
        ResponseEntity.BodyBuilder builder = ResponseEntity.status(errorCode.getStatus());
        if (e.getSupportedHttpMethods() != null) {
            builder.allow(e.getSupportedHttpMethods().toArray(HttpMethod[]::new));
        }
        return builder.body(ErrorResponse.of(errorCode, Map.of(), e));
    }

    // 6. 지원하지 않는 Content-Type, 예) JSON API에 form 형식으로 보냄 → 415
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleUnsupportedMediaType(HttpMediaTypeNotSupportedException e) {
        return toResponse(CommonErrorCode.UNSUPPORTED_MEDIA_TYPE, Map.of(), e);
    }

    // 4. 예상하지 못한 예외: 내부 내용은 로그에만 남기고 응답에는 공통 메시지만 보낸다
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception e) {
        log.error("처리하지 못한 예외", e);
        return toResponse(CommonErrorCode.INTERNAL_ERROR, Map.of(), e);
    }

    private ResponseEntity<ErrorResponse> toResponse(ErrorCode errorCode, Map<String, Object> details, Exception e) {
        return ResponseEntity.status(errorCode.getStatus())
                .body(ErrorResponse.of(errorCode, details, e));
    }
}