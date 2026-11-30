package com.saju.web;

import com.saju.order.ApiException;
import com.saju.order.ErrorCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<Dtos.ErrorResponse> api(ApiException e) {
        return body(e.code(), e.code().message());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Dtos.ErrorResponse> invalid(MethodArgumentNotValidException e) {
        boolean consent = e.getBindingResult().getFieldErrors().stream()
                .anyMatch(f -> f.getField().equals("consentPrivacy"));
        ErrorCode code = consent ? ErrorCode.CONSENT_REQUIRED : ErrorCode.INVALID_INPUT;
        return body(code, code.message());
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, IllegalArgumentException.class})
    public ResponseEntity<Dtos.ErrorResponse> unreadable(Exception e) {
        String msg = e instanceof IllegalArgumentException ? e.getMessage() : ErrorCode.INVALID_INPUT.message();
        return body(ErrorCode.INVALID_INPUT, msg);
    }

    private ResponseEntity<Dtos.ErrorResponse> body(ErrorCode code, String message) {
        return ResponseEntity.status(code.status()).body(new Dtos.ErrorResponse(code.name(), message));
    }
}
