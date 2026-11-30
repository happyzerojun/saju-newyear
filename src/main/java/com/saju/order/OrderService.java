package com.saju.order;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.saju.report.ReportGenerator;
import com.saju.report.YearReport;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

/**
 * 주문·결제·리포트 흐름.
 *
 * 결제 승인은 트랜잭션을 둘로 나눈다.
 * 1) 주문을 PAYING으로 선점(낙관적 락) → 커밋
 * 2) 트랜잭션 밖에서 PG 승인 호출(외부 호출 동안 DB 커넥션을 잡지 않는다)
 * 3) 결제 기록 + PAID + 리포트 저장을 한 트랜잭션으로 커밋, 실패하면 READY로 되돌림
 */
@Service
public class OrderService {

    private final OrderRepository orders;
    private final PaymentRepository payments;
    private final ReportRepository reports;
    private final PaymentGateway gateway;
    private final ReportGenerator generator = new ReportGenerator();
    private final ObjectMapper mapper;
    private final TransactionTemplate tx;
    private final Clock clock;

    public OrderService(OrderRepository orders, PaymentRepository payments, ReportRepository reports,
                        PaymentGateway gateway, ObjectMapper mapper, PlatformTransactionManager txManager,
                        Clock clock) {
        this.orders = orders;
        this.payments = payments;
        this.reports = reports;
        this.gateway = gateway;
        this.mapper = mapper;
        this.tx = new TransactionTemplate(txManager);
        this.clock = clock;
    }

    public YearReport.Preview preview(LocalDate birthDate, LocalTime birthTime) {
        return generator.preview(birthDate, birthTime);
    }

    public record Created(String orderId, String accessToken, int amount, String productTitle) {}

    public Created create(LocalDate birthDate, LocalTime birthTime, boolean consent) {
        if (!consent) throw new ApiException(ErrorCode.CONSENT_REQUIRED);
        generator.preview(birthDate, birthTime); // 계산 가능한 날짜인지 먼저 검증
        String token = TokenHasher.newToken();
        Product product = Product.NEWYEAR_2027;
        FortuneOrder order = new FortuneOrder(UUID.randomUUID().toString(), TokenHasher.hash(token),
                product, birthDate, birthTime, Instant.now(clock));
        tx.executeWithoutResult(s -> orders.save(order));
        return new Created(order.getPublicId(), token, order.getAmount(), product.title());
    }

    public record Confirmed(String orderId, String status) {}

    public Confirmed confirm(String publicId, String token, String paymentKey, int amount) {
        // 같은 결제 키로 다시 들어오면(새로고침·재시도) 이미 끝난 결과를 그대로 돌려준다(멱등).
        if (paymentKey == null || paymentKey.isBlank()) throw new ApiException(ErrorCode.INVALID_INPUT);
        Confirmed replay = tx.execute(s -> payments.findByPaymentKey(paymentKey).map(p -> {
            FortuneOrder order = authorize(publicId, token);
            if (!p.getOrder().getId().equals(order.getId())) throw new ApiException(ErrorCode.ORDER_NOT_PAYABLE);
            return new Confirmed(publicId, order.getStatus().name());
        }).orElse(null));
        if (replay != null) return replay;

        try {
            tx.executeWithoutResult(s -> {
                FortuneOrder order = authorize(publicId, token);
                if (order.getAmount() != amount) throw new ApiException(ErrorCode.AMOUNT_MISMATCH);
                order.startPaying();
            });
        } catch (ObjectOptimisticLockingFailureException e) {
            throw new ApiException(ErrorCode.PAYMENT_IN_PROGRESS);
        }

        PaymentGateway.Result result = gateway.confirm(paymentKey, publicId, amount);
        if (!result.approved()) {
            tx.executeWithoutResult(s -> authorize(publicId, token).revertToReady());
            throw new ApiException(ErrorCode.PAYMENT_FAILED);
        }

        return tx.execute(s -> {
            FortuneOrder order = authorize(publicId, token);
            Instant now = Instant.now(clock);
            order.markPaid(now);
            payments.save(new Payment(order, paymentKey, gateway.provider(), amount, now));
            YearReport report = generator.generate(order.getBirthDate(), order.getBirthTime());
            reports.save(new Report(order, toJson(report), now));
            return new Confirmed(publicId, order.getStatus().name());
        });
    }

    public String reportJson(String token) {
        return tx.execute(s -> {
            FortuneOrder order = byToken(token);
            if (order.getStatus() == OrderStatus.PURGED) throw new ApiException(ErrorCode.DATA_PURGED);
            return reports.findByOrder(order).map(Report::getContentJson)
                    .orElseThrow(() -> new ApiException(ErrorCode.REPORT_NOT_READY));
        });
    }

    /** 이용자가 직접 요청하는 즉시 삭제. 결제 기록은 법정 보관을 위해 남기되 생년월일은 지운다. */
    public void deleteMyData(String token) {
        tx.executeWithoutResult(s -> {
            FortuneOrder order = byToken(token);
            reports.deleteByOrder(order);
            if (order.getStatus() == OrderStatus.READY) {
                orders.delete(order);
            } else {
                order.purgePersonalData();
            }
        });
    }

    private FortuneOrder authorize(String publicId, String token) {
        FortuneOrder order = byToken(token);
        // 토큰은 맞지만 다른 주문 번호를 대면 남의 주문을 건드리려는 것으로 보고 막는다.
        if (!order.getPublicId().equals(publicId)) throw new ApiException(ErrorCode.ORDER_NOT_FOUND);
        return order;
    }

    private FortuneOrder byToken(String token) {
        if (token == null || token.isBlank()) throw new ApiException(ErrorCode.UNAUTHORIZED);
        return orders.findByTokenHash(TokenHasher.hash(token))
                .orElseThrow(() -> new ApiException(ErrorCode.UNAUTHORIZED));
    }

    private String toJson(YearReport report) {
        try {
            return mapper.writeValueAsString(report);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
    }
}
