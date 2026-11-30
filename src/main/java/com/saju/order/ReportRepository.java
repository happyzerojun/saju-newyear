package com.saju.order;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface ReportRepository extends JpaRepository<Report, Long> {

    @Query("select r from Report r where r.order = :order")
    Optional<Report> findByOrder(FortuneOrder order);

    @Modifying
    @Query("delete from Report r where r.order = :order")
    int deleteByOrder(FortuneOrder order);
}
