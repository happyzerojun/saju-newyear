package com.saju.report;

import java.util.List;
import java.util.Map;

/** 유료 리포트 본문. JSON으로 저장해 같은 내용을 다시 보여 준다(재계산하지 않음). */
public record YearReport(
        int targetYear,
        String yearPillar,
        Preview preview,
        List<MonthFortune> months,
        List<String> bestMonths,
        List<String> cautionMonths,
        String balanceTip,
        String disclaimer) {

    public record MonthFortune(String label, String startDate, String pillar, String relation,
                               int score, String grade, String text) {}

    public record Preview(String animal, String dayMaster, String dayMasterText,
                          Map<String, Integer> elements, boolean hourKnown,
                          String yearPillar, String yearOverview, int goodMonthCount) {}
}
