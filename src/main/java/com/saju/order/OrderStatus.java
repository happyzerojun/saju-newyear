package com.saju.order;

/** READY → PAYING → PAID, 실패 시 PAYING → READY. 보관 기간이 지나면 PURGED. */
public enum OrderStatus { READY, PAYING, PAID, PURGED }
