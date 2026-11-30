package com.saju.engine;

/** 오행. 순서가 상생 순서(목→화→토→금→수)라서 관계 계산에 그대로 쓴다. */
public enum Element {
    WOOD("목"), FIRE("화"), EARTH("토"), METAL("금"), WATER("수");

    private final String korean;

    Element(String korean) { this.korean = korean; }

    public String korean() { return korean; }

    /** 내가 생(生)하는 오행. */
    public Element generates() { return values()[(ordinal() + 1) % 5]; }

    /** 내가 극(剋)하는 오행. */
    public Element controls() { return values()[(ordinal() + 2) % 5]; }
}
