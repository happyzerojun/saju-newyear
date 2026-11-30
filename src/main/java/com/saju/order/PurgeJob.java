package com.saju.order;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

/**
 * 개인정보 파기. 결제 완료 주문은 보관 기간(기본 90일)이 지나면 생년월일·리포트를 지우고,
 * 결제하지 않은 주문은 하루 뒤 통째로 지운다. 한 번에 500건씩 나눠 긴 트랜잭션을 피한다.
 */
@Component
public class PurgeJob {
    private static final Logger log = LoggerFactory.getLogger(PurgeJob.class);

    private final OrderRepository orders;
    private final ReportRepository reports;
    private final Clock clock;
    private final Duration retention;

    public PurgeJob(OrderRepository orders, ReportRepository reports, Clock clock,
                    @Value("${saju.retention-days:90}") long retentionDays) {
        this.orders = orders;
        this.reports = reports;
        this.clock = clock;
        this.retention = Duration.ofDays(retentionDays);
    }

    @Scheduled(cron = "${saju.purge-cron:0 30 4 * * *}", zone = "Asia/Seoul")
    @Transactional
    public int run() {
        Instant now = Instant.now(clock);
        int abandoned = orders.deleteAbandoned(now.minus(Duration.ofDays(1)));
        List<FortuneOrder> expired = orders.findTop500ByStatusAndCreatedAtBefore(OrderStatus.PAID, now.minus(retention));
        for (FortuneOrder o : expired) {
            reports.deleteByOrder(o);
            o.purgePersonalData();
        }
        log.info("purge done: abandoned={}, expired={}", abandoned, expired.size());
        return abandoned + expired.size();
    }
}
