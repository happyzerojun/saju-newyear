package com.saju.web;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

/** 요청 본문. 생년월일은 URL에 싣지 않으려고 모두 POST 본문으로 받는다. */
public final class Dtos {
    private Dtos() {}

    public record BirthRequest(@NotNull LocalDate birthDate, LocalTime birthTime) {}

    public record OrderRequest(@NotNull LocalDate birthDate, LocalTime birthTime,
                               @AssertTrue(message = "개인정보 수집·이용 동의가 필요합니다.") boolean consentPrivacy) {}

    public record ConfirmRequest(@NotBlank String paymentKey, @Min(1) int amount) {}

    public record ErrorResponse(String code, String message) {}
}
