package com.saju.report;

import com.saju.engine.Element;

/** 일간(나)과 다른 오행의 관계. 십신을 다섯 묶음으로 단순화했다. */
public enum Relation {
    PEER("비겁", "나와 같은 기운", -1),
    OUTPUT("식상", "내가 만들어 내는 기운", 1),
    WEALTH("재성", "내가 다스리는 기운(재물)", 2),
    POWER("관성", "나를 누르는 기운(책임·압박)", -1),
    RESOURCE("인성", "나를 돕는 기운(문서·도움)", 0);

    private final String label;
    private final String meaning;
    /** 재물 흐름 점수에 더하는 가중치(가정: 명리 일반론을 단순화). */
    private final int wealthWeight;

    Relation(String label, String meaning, int wealthWeight) {
        this.label = label;
        this.meaning = meaning;
        this.wealthWeight = wealthWeight;
    }

    public String label() { return label; }
    public String meaning() { return meaning; }
    public int wealthWeight() { return wealthWeight; }

    public static Relation of(Element me, Element other) {
        if (me == other) return PEER;
        if (me.generates() == other) return OUTPUT;
        if (me.controls() == other) return WEALTH;
        if (other.controls() == me) return POWER;
        return RESOURCE;
    }
}
