package com.saju.report;

import com.saju.engine.Element;

import java.util.Map;

/** 규칙 기반 풀이 문구. 유료 API(LLM) 없이 문구 조합으로 만든다. */
final class FortuneTexts {
    private FortuneTexts() {}

    static final Map<Element, String> DAY_MASTER = Map.of(
            Element.WOOD, "곧게 자라는 나무의 기운이에요. 시작하는 힘과 사람을 키우는 마음이 강합니다.",
            Element.FIRE, "밝게 타오르는 불의 기운이에요. 표현력이 좋고 주변을 환하게 만듭니다.",
            Element.EARTH, "넓은 땅의 기운이에요. 믿음직하고 사람과 살림을 품는 힘이 있습니다.",
            Element.METAL, "단단한 쇠의 기운이에요. 맺고 끊음이 분명하고 결단력이 있습니다.",
            Element.WATER, "흐르는 물의 기운이에요. 생각이 깊고 상황에 맞춰 길을 찾습니다.");

    static final Map<Relation, String> MONTH_MONEY = Map.of(
            Relation.WEALTH, "재물의 기운이 직접 들어오는 달이에요. 미뤄 둔 정산이나 받을 돈을 챙기기 좋습니다.",
            Relation.OUTPUT, "내가 움직인 만큼 수입이 생기는 달이에요. 부업이나 새 일을 시작해 보기 좋습니다.",
            Relation.RESOURCE, "돈보다 문서와 도움이 들어오는 달이에요. 계약서·서류를 정리해 두면 나중에 힘이 됩니다.",
            Relation.PEER, "나가는 돈이 늘기 쉬운 달이에요. 빌려주거나 함께 투자하자는 제안은 한 번 더 생각하세요.",
            Relation.POWER, "책임질 일이 많아 지출이 생기기 쉬운 달이에요. 큰 결정은 다음 달로 미루는 편이 마음 편합니다.");

    /** 천간(겉 기운)과 지지(속 기운)를 합친 달 전체 판정에 붙이는 한 줄. */
    static final Map<String, String> GRADE_NOTE = Map.of(
            "좋음", "달 전체 흐름도 좋으니 계획한 일을 실행해 보세요.",
            "보통", "달 전체 흐름은 무난합니다.",
            "조심", "다만 달 전체 흐름은 조심 쪽이라 큰 지출과 보증은 미루는 편이 좋습니다.");

    static final Map<Element, String> BALANCE_TIP = Map.of(
            Element.WOOD, "목(나무) 기운이 적어요. 아침 산책, 초록 식물처럼 새로 시작하는 기운을 가까이 두세요.",
            Element.FIRE, "화(불) 기운이 적어요. 밝은 색 옷과 사람 만나는 자리가 기운을 채워 줍니다.",
            Element.EARTH, "토(흙) 기운이 적어요. 규칙적인 식사와 정리 정돈이 균형을 잡아 줍니다.",
            Element.METAL, "금(쇠) 기운이 적어요. 계획을 적고 끝맺음을 분명히 하는 습관이 도움이 됩니다.",
            Element.WATER, "수(물) 기운이 적어요. 충분한 휴식과 혼자 생각하는 시간을 가지세요.");
}
