package com.saju.engine;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

/**
 * 양력 생년월일시(한국 표준시)로 사주 네 기둥을 계산한다.
 *
 * 가정(PRD 8.가정 참고):
 * - 입력은 양력만 받는다. 음력 변환은 이번 MVP에서 제외.
 * - 진태양시 보정(서울 약 -32분)은 하지 않고 표준시 그대로 쓴다.
 * - 23시 이후 출생은 다음 날의 일주로 본다(자시 일괄 적용).
 * - 시각을 모르면 연·월 경계 판단에 정오(12:00)를 쓰고 시주는 비운다.
 */
public final class SajuCalculator {
    private SajuCalculator() {}

    private static final LocalDate DAY_EPOCH = LocalDate.of(1900, 1, 1);
    /** 1900-01-01은 갑술일(60갑자 순번 10). */
    private static final int DAY_EPOCH_INDEX = 10;

    public static SajuChart calculate(LocalDate birthDate, LocalTime birthTime) {
        if (birthDate.isBefore(LocalDate.of(1920, 1, 1)) || birthDate.isAfter(LocalDate.of(2050, 12, 31))) {
            throw new IllegalArgumentException("1920~2050년 사이 날짜만 계산할 수 있습니다.");
        }
        LocalTime clock = birthTime == null ? LocalTime.NOON : birthTime;
        Instant moment = LocalDateTime.of(birthDate, clock).atZone(SolarTerms.KST).toInstant();

        Pillar year = yearPillar(birthDate.getYear(), moment);
        Pillar month = monthPillar(year.stem(), moment);
        LocalDate dayBase = (birthTime != null && birthTime.getHour() >= 23) ? birthDate.plusDays(1) : birthDate;
        Pillar day = dayPillar(dayBase);
        Pillar hour = birthTime == null ? null : hourPillar(day.stem(), birthTime);
        return new SajuChart(year, month, day, hour);
    }

    static Pillar yearPillar(int gregorianYear, Instant moment) {
        int sajuYear = moment.isBefore(SolarTerms.ipchun(gregorianYear)) ? gregorianYear - 1 : gregorianYear;
        return Ganji.fromSexagenary(sajuYear - 4);
    }

    static Pillar monthPillar(int yearStem, Instant moment) {
        int idx = SolarTerms.solarMonthIndex(moment);
        return monthPillarByIndex(yearStem, idx);
    }

    /** 연간에서 寅월 천간을 정하는 규칙(갑기년 병인월, 을경년 무인월 ...). */
    public static Pillar monthPillarByIndex(int yearStem, int solarMonthIndex) {
        int firstStem = ((yearStem % 5) * 2 + 2) % 10;
        return new Pillar((firstStem + solarMonthIndex) % 10, (2 + solarMonthIndex) % 12);
    }

    static Pillar dayPillar(LocalDate date) {
        long days = ChronoUnit.DAYS.between(DAY_EPOCH, date);
        return Ganji.fromSexagenary((int) Math.floorMod(days + DAY_EPOCH_INDEX, 60L));
    }

    static Pillar hourPillar(int dayStem, LocalTime time) {
        int branch = ((time.getHour() + 1) / 2) % 12;
        int stem = ((dayStem % 5) * 2 + branch) % 10;
        return new Pillar(stem, branch);
    }
}
