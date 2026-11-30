package com.saju.order;

/**
 * PG 승인 호출. 사업자등록 전(2027-03 이전)에는 목업 또는 PG 테스트 키만 쓴다.
 * 실패는 예외 대신 결과로 돌려 호출부가 상태를 되돌리게 한다.
 */
public interface PaymentGateway {

    Result confirm(String paymentKey, String orderId, int amount);

    String provider();

    record Result(boolean approved, String reason) {
        public static Result ok() { return new Result(true, null); }
        public static Result fail(String reason) { return new Result(false, reason); }
    }
}
