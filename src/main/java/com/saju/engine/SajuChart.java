package com.saju.engine;

import java.util.EnumMap;
import java.util.Map;

/** 사주 원국. 시주는 태어난 시각을 모르면 null. */
public record SajuChart(Pillar year, Pillar month, Pillar day, Pillar hour) {

    public boolean hasHour() { return hour != null; }

    /** 일간(나 자신을 뜻하는 일주의 천간) 오행. */
    public Element dayMaster() { return day.stemElement(); }

    public String animal() { return Ganji.ANIMALS[year.branch()]; }

    /** 여덟 글자(시주 없으면 여섯 글자)의 오행 개수. */
    public Map<Element, Integer> elementCounts() {
        Map<Element, Integer> counts = new EnumMap<>(Element.class);
        for (Element e : Element.values()) counts.put(e, 0);
        for (Pillar p : new Pillar[]{year, month, day, hour}) {
            if (p == null) continue;
            counts.merge(p.stemElement(), 1, Integer::sum);
            counts.merge(p.branchElement(), 1, Integer::sum);
        }
        return counts;
    }
}
