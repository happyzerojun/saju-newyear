package com.saju.order;

import org.springframework.stereotype.Component;

/** 실제 돈이 오가지 않는 목업. "mock_"으로 시작하는 키는 승인, "mock_fail"로 시작하면 거절. */
@Component
public class MockPaymentGateway implements PaymentGateway {

    @Override
    public Result confirm(String paymentKey, String orderId, int amount) {
        if (paymentKey == null || !paymentKey.startsWith("mock_")) return Result.fail("목업 결제 키가 아닙니다.");
        if (paymentKey.startsWith("mock_fail")) return Result.fail("목업 결제 거절");
        return Result.ok();
    }

    @Override
    public String provider() { return "MOCK"; }
}
