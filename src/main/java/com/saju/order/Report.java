package com.saju.order;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "report")
public class Report {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false, unique = true)
    private FortuneOrder order;

    @Column(name = "content_json", nullable = false, columnDefinition = "LONGTEXT")
    private String contentJson;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected Report() {}

    public Report(FortuneOrder order, String contentJson, Instant createdAt) {
        this.order = order;
        this.contentJson = contentJson;
        this.createdAt = createdAt;
    }

    public String getContentJson() { return contentJson; }
}
