-- 주문: 회원 없이 열람 토큰(해시)으로 접근한다.
CREATE TABLE fortune_order (
    id            BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    public_id     VARCHAR(36)  NOT NULL,
    token_hash    VARCHAR(64)     NOT NULL,
    product_code  VARCHAR(30)  NOT NULL,
    amount        INT          NOT NULL,
    status        VARCHAR(10)  NOT NULL,
    birth_date    DATE         NULL,
    birth_time    TIME         NULL,
    consented_at  TIMESTAMP(6) NOT NULL,
    created_at    TIMESTAMP(6) NOT NULL,
    paid_at       TIMESTAMP(6) NULL,
    version       BIGINT       NOT NULL DEFAULT 0,
    CONSTRAINT uk_order_public_id UNIQUE (public_id),
    CONSTRAINT uk_order_token_hash UNIQUE (token_hash),
    CONSTRAINT ck_order_amount CHECK (amount > 0)
);
-- 파기 배치가 상태 + 생성 시각으로 찾는다.
CREATE INDEX ix_order_status_created ON fortune_order (status, created_at);

-- 결제: 개인정보 파기 후에도 거래 기록으로 남긴다.
CREATE TABLE payment (
    id           BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    order_id     BIGINT       NOT NULL,
    payment_key  VARCHAR(200) NOT NULL,
    provider     VARCHAR(20)  NOT NULL,
    amount       INT          NOT NULL,
    approved_at  TIMESTAMP(6) NOT NULL,
    CONSTRAINT uk_payment_order UNIQUE (order_id),
    CONSTRAINT uk_payment_key UNIQUE (payment_key),
    CONSTRAINT fk_payment_order FOREIGN KEY (order_id) REFERENCES fortune_order (id)
);

-- 리포트: 결제 시점 결과를 저장해 다시 열어도 같은 내용이 나온다.
CREATE TABLE report (
    id            BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    order_id      BIGINT       NOT NULL,
    content_json  LONGTEXT     NOT NULL,
    created_at    TIMESTAMP(6) NOT NULL,
    CONSTRAINT uk_report_order UNIQUE (order_id),
    CONSTRAINT fk_report_order FOREIGN KEY (order_id) REFERENCES fortune_order (id) ON DELETE CASCADE
);
