package com.saju.engine;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

/**
 * 태양 황경으로 절기 시각을 계산한다(Meeus 저정밀 공식, 오차 수 분 수준).
 * 월주는 "절(節)" 12개가 경계이고, 입춘(황경 315도)이 寅월의 시작이자 사주상 새해다.
 */
public final class SolarTerms {
    private SolarTerms() {}

    public static final ZoneId KST = ZoneId.of("Asia/Seoul");
    private static final double J2000 = 2451545.0;
    private static final double MILLIS_PER_DAY = 86_400_000.0;

    /** 태양의 겉보기 황경(도, 0 이상 360 미만). */
    public static double apparentLongitude(Instant t) {
        double jd = t.toEpochMilli() / MILLIS_PER_DAY + 2440587.5;
        double tc = (jd - J2000) / 36525.0;
        double l0 = 280.46646 + 36000.76983 * tc + 0.0003032 * tc * tc;
        double m = Math.toRadians(357.52911 + 35999.05029 * tc - 0.0001537 * tc * tc);
        double c = (1.914602 - 0.004817 * tc - 0.000014 * tc * tc) * Math.sin(m)
                + (0.019993 - 0.000101 * tc) * Math.sin(2 * m)
                + 0.000289 * Math.sin(3 * m);
        double omega = Math.toRadians(125.04 - 1934.136 * tc);
        double lambda = l0 + c - 0.00569 - 0.00478 * Math.sin(omega);
        return normalize(lambda);
    }

    /**
     * 입춘부터 센 절월 순번. 0=寅월(입춘~경칩), 1=卯월 ... 11=丑월(소한~입춘).
     */
    public static int solarMonthIndex(Instant t) {
        double fromIpchun = normalize(apparentLongitude(t) - 315.0);
        return (int) Math.floor(fromIpchun / 30.0);
    }

    /** 해당 양력 연도의 입춘 시각. */
    public static Instant ipchun(int year) {
        return termInstant(year, 0);
    }

    /**
     * 그 해 입춘부터 k번째 절(0=입춘, 1=경칩 ... 11=소한, 소한은 다음 해 1월)의 시각.
     */
    public static Instant termInstant(int year, int k) {
        double target = normalize(315.0 + 30.0 * k);
        Instant guess = LocalDate.of(year, 2, 4).atStartOfDay(KST).toInstant()
                .plusMillis((long) (k * 30.4369 * MILLIS_PER_DAY));
        long lo = guess.toEpochMilli() - (long) (12 * MILLIS_PER_DAY);
        long hi = guess.toEpochMilli() + (long) (12 * MILLIS_PER_DAY);
        // 이 구간에서 (황경 - 목표)는 -180~180 안에서 단조 증가하므로 이분 탐색으로 충분하다.
        for (int i = 0; i < 60 && hi - lo > 1000; i++) {
            long mid = (lo + hi) >>> 1;
            double diff = signedDiff(apparentLongitude(Instant.ofEpochMilli(mid)), target);
            if (diff < 0) lo = mid; else hi = mid;
        }
        return Instant.ofEpochMilli(hi);
    }

    private static double normalize(double deg) {
        double d = deg % 360.0;
        return d < 0 ? d + 360.0 : d;
    }

    private static double signedDiff(double a, double b) {
        double d = normalize(a - b);
        return d > 180 ? d - 360 : d;
    }
}
