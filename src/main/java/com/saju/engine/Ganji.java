package com.saju.engine;

/** 천간·지지 표와 60갑자 인덱스 계산. */
public final class Ganji {
    private Ganji() {}

    public static final String[] STEMS = {"갑", "을", "병", "정", "무", "기", "경", "신", "임", "계"};
    public static final String[] STEMS_HANJA = {"甲", "乙", "丙", "丁", "戊", "己", "庚", "辛", "壬", "癸"};
    public static final String[] BRANCHES = {"자", "축", "인", "묘", "진", "사", "오", "미", "신", "유", "술", "해"};
    public static final String[] BRANCHES_HANJA = {"子", "丑", "寅", "卯", "辰", "巳", "午", "未", "申", "酉", "戌", "亥"};
    public static final String[] ANIMALS = {"쥐", "소", "호랑이", "토끼", "용", "뱀", "말", "양", "원숭이", "닭", "개", "돼지"};

    private static final Element[] BRANCH_ELEMENTS = {
            Element.WATER, Element.EARTH, Element.WOOD, Element.WOOD, Element.EARTH, Element.FIRE,
            Element.FIRE, Element.EARTH, Element.METAL, Element.METAL, Element.EARTH, Element.WATER
    };

    public static Element stemElement(int stem) { return Element.values()[stem / 2]; }

    public static Element branchElement(int branch) { return BRANCH_ELEMENTS[branch]; }

    public static boolean isYang(int stem) { return stem % 2 == 0; }

    /** 60갑자 순번(0=갑자)에서 천간·지지를 꺼낸다. */
    public static Pillar fromSexagenary(int index) {
        int i = Math.floorMod(index, 60);
        return new Pillar(i % 10, i % 12);
    }
}
