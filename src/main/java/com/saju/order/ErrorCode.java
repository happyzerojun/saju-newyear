package com.saju.order;

import org.springframework.http.HttpStatus;

public enum ErrorCode {
    INVALID_INPUT(HttpStatus.BAD_REQUEST, "입력값을 확인해 주세요."),
    CONSENT_REQUIRED(HttpStatus.BAD_REQUEST, "개인정보 수집·이용에 동의해야 주문할 수 있습니다."),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "열람 링크가 올바르지 않습니다."),
    ORDER_NOT_FOUND(HttpStatus.NOT_FOUND, "주문을 찾을 수 없습니다."),
    AMOUNT_MISMATCH(HttpStatus.BAD_REQUEST, "결제 금액이 주문 금액과 다릅니다."),
    ORDER_NOT_PAYABLE(HttpStatus.CONFLICT, "이미 결제했거나 결제할 수 없는 주문입니다."),
    PAYMENT_IN_PROGRESS(HttpStatus.CONFLICT, "결제가 진행 중입니다. 잠시 후 다시 확인해 주세요."),
    PAYMENT_FAILED(HttpStatus.PAYMENT_REQUIRED, "결제 승인에 실패했습니다."),
    REPORT_NOT_READY(HttpStatus.NOT_FOUND, "리포트가 아직 없습니다. 결제를 먼저 완료해 주세요."),
    DATA_PURGED(HttpStatus.GONE, "보관 기간이 지나 개인정보와 리포트를 삭제했습니다.");

    private final HttpStatus status;
    private final String message;

    ErrorCode(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
    }

    public HttpStatus status() { return status; }
    public String message() { return message; }
}
