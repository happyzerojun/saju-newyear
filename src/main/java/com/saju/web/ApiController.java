package com.saju.web;

import com.saju.order.OrderService;
import com.saju.report.YearReport;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 열람 권한은 X-Access-Token 헤더로 받는다. 토큰은 화면 주소의 # 뒤에만 두어
 * 서버 접근 로그나 다른 사이트로 가는 Referer에 남지 않게 한다.
 */
@RestController
@RequestMapping("/api")
public class ApiController {
    private static final String TOKEN_HEADER = "X-Access-Token";

    private final OrderService service;

    public ApiController(OrderService service) { this.service = service; }

    @PostMapping("/preview")
    public YearReport.Preview preview(@Valid @RequestBody Dtos.BirthRequest req) {
        return service.preview(req.birthDate(), req.birthTime());
    }

    @PostMapping("/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderService.Created create(@Valid @RequestBody Dtos.OrderRequest req) {
        return service.create(req.birthDate(), req.birthTime(), req.consentPrivacy());
    }

    @PostMapping("/orders/{orderId}/payments/confirm")
    public OrderService.Confirmed confirm(@PathVariable String orderId,
                                          @RequestHeader(value = TOKEN_HEADER, required = false) String token,
                                          @Valid @RequestBody Dtos.ConfirmRequest req) {
        return service.confirm(orderId, token, req.paymentKey(), req.amount());
    }

    @GetMapping(value = "/reports/me", produces = MediaType.APPLICATION_JSON_VALUE)
    public String myReport(@RequestHeader(value = TOKEN_HEADER, required = false) String token) {
        return service.reportJson(token);
    }

    @DeleteMapping("/me")
    public ResponseEntity<Void> deleteMe(@RequestHeader(value = TOKEN_HEADER, required = false) String token) {
        service.deleteMyData(token);
        return ResponseEntity.noContent().build();
    }
}
