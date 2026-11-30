package com.saju.order;

/** 판매 상품. 가격은 가정(PRD 11): 크몽 리포트형 하단 가격대보다 낮게. */
public enum Product {
    NEWYEAR_2027(9_900, "2027 정미년 신년운세 리포트");

    private final int price;
    private final String title;

    Product(int price, String title) {
        this.price = price;
        this.title = title;
    }

    public int price() { return price; }
    public String title() { return title; }
}
