package com.saju.order;

import jakarta.persistence.*;

import java.time.Instant;

/** 결제 승인 기록. 전자상거래 기록 보관을 위해 개인정보 파기 후에도 남긴다(생년월일 없음). */
@Entity
@Table(name = "payment")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false, unique = true)
    private FortuneOrder order;

    /** PG가 준 결제 키. 같은 키로 두 번 승인되지 않게 유니크. */
    @Column(name = "payment_key", nullable = false, unique = true, length = 200)
    private String paymentKey;

    @Column(nullable = false, length = 20)
    private String provider;

    @Column(nullable = false)
    private int amount;

    @Column(name = "approved_at", nullable = false)
    private Instant approvedAt;

    protected Payment() {}

    public Payment(FortuneOrder order, String paymentKey, String provider, int amount, Instant approvedAt) {
        this.order = order;
        this.paymentKey = paymentKey;
        this.provider = provider;
        this.amount = amount;
        this.approvedAt = approvedAt;
    }

    public FortuneOrder getOrder() { return order; }
    public String getPaymentKey() { return paymentKey; }
    public int getAmount() { return amount; }
}
