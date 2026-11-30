package com.saju.engine;

/** 기둥 하나(천간 + 지지). */
public record Pillar(int stem, int branch) {

    public Pillar {
        if (stem < 0 || stem > 9 || branch < 0 || branch > 11 || stem % 2 != branch % 2) {
            throw new IllegalArgumentException("존재하지 않는 간지: " + stem + "," + branch);
        }
    }

    public String korean() { return Ganji.STEMS[stem] + Ganji.BRANCHES[branch]; }

    public String hanja() { return Ganji.STEMS_HANJA[stem] + Ganji.BRANCHES_HANJA[branch]; }

    public Element stemElement() { return Ganji.stemElement(stem); }

    public Element branchElement() { return Ganji.branchElement(branch); }
}
