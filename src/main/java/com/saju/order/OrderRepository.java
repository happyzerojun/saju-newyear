package com.saju.order;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<FortuneOrder, Long> {

    Optional<FortuneOrder> findByPublicId(String publicId);

    Optional<FortuneOrder> findByTokenHash(String tokenHash);

    /** 파기 대상: 결제 완료 후 보관 기간이 지난 주문. (status, created_at) 인덱스를 탄다. */
    List<FortuneOrder> findTop500ByStatusAndCreatedAtBefore(OrderStatus status, Instant before);

    /** 결제하지 않고 버려진 주문은 통째로 지운다. */
    @Modifying
    @Query("delete from FortuneOrder o where o.status = com.saju.order.OrderStatus.READY and o.createdAt < :before")
    int deleteAbandoned(Instant before);
}
