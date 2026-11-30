package com.saju.order;

import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "fortune_order")
public class FortuneOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 외부에 보이는 주문 번호. 순번 id를 노출하지 않는다. */
    @Column(name = "public_id", nullable = false, unique = true, length = 36)
    private String publicId;

    /** 열람 토큰의 SHA-256 해시. 토큰 원문은 저장하지 않는다. */
    @Column(name = "token_hash", nullable = false, unique = true, length = 64)
    private String tokenHash;

    @Column(name = "product_code", nullable = false, length = 30)
    private String productCode;

    @Column(nullable = false)
    private int amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private OrderStatus status;

    /** 보관 기간이 지나면 null로 지운다. */
    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Column(name = "birth_time")
    private LocalTime birthTime;

    @Column(name = "consented_at", nullable = false)
    private Instant consentedAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "paid_at")
    private Instant paidAt;

    @Version
    private long version;

    protected FortuneOrder() {}

    public FortuneOrder(String publicId, String tokenHash, Product product,
                        LocalDate birthDate, LocalTime birthTime, Instant now) {
        this.publicId = publicId;
        this.tokenHash = tokenHash;
        this.productCode = product.name();
        this.amount = product.price();
        this.status = OrderStatus.READY;
        this.birthDate = birthDate;
        this.birthTime = birthTime;
        this.consentedAt = now;
        this.createdAt = now;
    }

    public void startPaying() {
        if (status != OrderStatus.READY) throw new ApiException(ErrorCode.ORDER_NOT_PAYABLE);
        status = OrderStatus.PAYING;
    }

    public void markPaid(Instant now) {
        if (status != OrderStatus.PAYING) throw new ApiException(ErrorCode.ORDER_NOT_PAYABLE);
        status = OrderStatus.PAID;
        paidAt = now;
    }

    public void revertToReady() {
        if (status == OrderStatus.PAYING) status = OrderStatus.READY;
    }

    public void purgePersonalData() {
        birthDate = null;
        birthTime = null;
        status = OrderStatus.PURGED;
    }

    public Long getId() { return id; }
    public String getPublicId() { return publicId; }
    public String getProductCode() { return productCode; }
    public int getAmount() { return amount; }
    public OrderStatus getStatus() { return status; }
    public LocalDate getBirthDate() { return birthDate; }
    public LocalTime getBirthTime() { return birthTime; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getPaidAt() { return paidAt; }
}
