package com.teamon5.livepick.shop.exception;

import com.msa.common.core.error.CommonErrorCode;
import com.msa.common.web.response.ApiResponse;
import com.msa.common.web.response.FieldErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

// 공통 GlobalExceptionHandler가 처리하지 않는 예외만 쇼핑몰 서비스에서 처리
// 공통 핸들러의 Exception 처리(500)보다 먼저 실행되도록 우선순위를 가장 높게 둠
@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice
public class ShopWebExceptionHandler {

    private static final String ACCOUNT_ID_HEADER = "X-Account-Id";

    // 필수 요청 헤더 누락 → 400 (공통 응답 형식, COMMON4000)
    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<ApiResponse<Void>> handleMissingHeader(MissingRequestHeaderException e, HttpServletRequest request) {
        CommonErrorCode errorCode = CommonErrorCode.INVALID_INPUT;
        String headerName = e.getHeaderName();
        String message = ACCOUNT_ID_HEADER.equalsIgnoreCase(headerName)
                ? "필수 계정 식별 헤더(X-Account-Id)가 누락되었습니다."
                : "필수 요청 헤더(" + headerName + ")가 누락되었습니다.";

        log.warn("[{}] {} {} - missing header {}", errorCode.code(), request.getMethod(), request.getRequestURI(), headerName);

        ApiResponse<Void> body = new ApiResponse<>(
                errorCode.status().value(),
                errorCode.code(),
                message,
                null,
                List.of(FieldErrorResponse.of(headerName, null, "필수 헤더입니다.")),
                Instant.now().truncatedTo(ChronoUnit.MILLIS)
        );

        return ResponseEntity.status(errorCode.status()).body(body);
    }
}
