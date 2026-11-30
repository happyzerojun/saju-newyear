package com.saju.report;

import com.saju.engine.Element;
import com.saju.engine.Ganji;
import com.saju.engine.Pillar;
import com.saju.engine.SajuCalculator;
import com.saju.engine.SajuChart;
import com.saju.engine.SolarTerms;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 2027 정미년 신년운세 리포트를 만든다.
 * 월 점수 = 월운 천간 관계 가중치 + 월운 지지 관계 가중치 (가정: 단순화한 규칙).
 */
public final class ReportGenerator {

    public static final int TARGET_YEAR = 2027;
    public static final String DISCLAIMER =
            "재미로 보는 참고용 운세입니다. 투자·대출·계약·건강에 관한 결정을 권하지 않으며, 중요한 결정은 전문가와 상의하세요.";

    private final int targetYear;

    public ReportGenerator() { this(TARGET_YEAR); }

    public ReportGenerator(int targetYear) { this.targetYear = targetYear; }

    public YearReport.Preview preview(LocalDate birthDate, LocalTime birthTime) {
        SajuChart chart = SajuCalculator.calculate(birthDate, birthTime);
        List<YearReport.MonthFortune> months = months(chart);
        int good = (int) months.stream().filter(m -> m.grade().equals("좋음")).count();
        return buildPreview(chart, good);
    }

    public YearReport generate(LocalDate birthDate, LocalTime birthTime) {
        SajuChart chart = SajuCalculator.calculate(birthDate, birthTime);
        List<YearReport.MonthFortune> months = months(chart);
        int good = (int) months.stream().filter(m -> m.grade().equals("좋음")).count();

        List<String> best = months.stream()
                .sorted(Comparator.comparingInt(YearReport.MonthFortune::score).reversed())
                .limit(3).map(YearReport.MonthFortune::label).toList();
        List<String> caution = months.stream().filter(m -> m.grade().equals("조심"))
                .map(YearReport.MonthFortune::label).toList();

        Element weakest = chart.elementCounts().entrySet().stream()
                .min(Map.Entry.comparingByValue()).orElseThrow().getKey();

        return new YearReport(targetYear, yearPillar().korean(), buildPreview(chart, good), months,
                best, caution, FortuneTexts.BALANCE_TIP.get(weakest), DISCLAIMER);
    }

    private Pillar yearPillar() { return Ganji.fromSexagenary(targetYear - 4); }

    private YearReport.Preview buildPreview(SajuChart chart, int goodMonthCount) {
        Map<String, Integer> elements = new LinkedHashMap<>();
        chart.elementCounts().forEach((e, n) -> elements.put(e.korean(), n));
        Pillar yp = yearPillar();
        Relation yearRel = Relation.of(chart.dayMaster(), yp.stemElement());
        String overview = "올해(" + yp.korean() + "년)의 기운은 나에게 '" + yearRel.label() + "', 곧 "
                + yearRel.meaning() + "입니다.";
        return new YearReport.Preview(chart.animal(), chart.dayMaster().korean(),
                FortuneTexts.DAY_MASTER.get(chart.dayMaster()), elements, chart.hasHour(),
                yp.korean(), overview, goodMonthCount);
    }

    private List<YearReport.MonthFortune> months(SajuChart chart) {
        Element me = chart.dayMaster();
        int yearStem = yearPillar().stem();
        List<YearReport.MonthFortune> out = new ArrayList<>(12);
        for (int k = 0; k < 12; k++) {
            Pillar mp = SajuCalculator.monthPillarByIndex(yearStem, k);
            Relation stemRel = Relation.of(me, mp.stemElement());
            Relation branchRel = Relation.of(me, mp.branchElement());
            int score = stemRel.wealthWeight() + branchRel.wealthWeight();
            String grade = score >= 2 ? "좋음" : score <= -1 ? "조심" : "보통";
            LocalDate start = SolarTerms.termInstant(targetYear, k).atZone(SolarTerms.KST).toLocalDate();
            String label = start.getYear() + "년 " + start.getMonthValue() + "월";
            out.add(new YearReport.MonthFortune(label, start.toString(), mp.korean() + "월",
                    stemRel.label(), score, grade, FortuneTexts.MONTH_MONEY.get(stemRel) + " " + FortuneTexts.GRADE_NOTE.get(grade)));
        }
        return out;
    }
}
