package com.saju.engine;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SajuCalculatorTest {

    @Test
    void 입춘_시각은_천문대_발표와_10분_안쪽으로_맞는다() {
        // 2024년 입춘: 2월 4일 17시 27분(한국 표준시)
        Instant expected = LocalDateTime.of(2024, 2, 4, 17, 27).atZone(SolarTerms.KST).toInstant();
        Duration diff = Duration.between(expected, SolarTerms.ipchun(2024)).abs();
        assertThat(diff).isLessThan(Duration.ofMinutes(10));
    }

    @Test
    void 일주_기준점_2000년_1월_1일은_무오일() {
        assertThat(SajuCalculator.dayPillar(LocalDate.of(2000, 1, 1)).korean()).isEqualTo("무오");
        assertThat(SajuCalculator.dayPillar(LocalDate.of(1900, 1, 1)).korean()).isEqualTo("갑술");
    }

    @Test
    void 입춘_전에_태어나면_전년도_띠() {
        SajuChart before = SajuCalculator.calculate(LocalDate.of(2024, 2, 4), LocalTime.of(10, 0));
        SajuChart after = SajuCalculator.calculate(LocalDate.of(2024, 2, 4), LocalTime.of(18, 0));
        assertThat(before.year().korean()).isEqualTo("계묘");
        assertThat(before.animal()).isEqualTo("토끼");
        assertThat(after.year().korean()).isEqualTo("갑진");
        assertThat(after.month().korean()).isEqualTo("병인");
    }

    @Test
    void 갑년_묘월은_정묘월() {
        SajuChart chart = SajuCalculator.calculate(LocalDate.of(2024, 3, 10), LocalTime.of(12, 0));
        assertThat(chart.month().korean()).isEqualTo("정묘");
    }

    @Test
    void 시주는_일간을_따라간다() {
        // 2000-01-01 무오일: 무계일의 자시는 임자시, 오시(11~13시)는 무오시
        assertThat(SajuCalculator.hourPillar(4, LocalTime.of(0, 30)).korean()).isEqualTo("임자");
        assertThat(SajuCalculator.hourPillar(4, LocalTime.of(12, 0)).korean()).isEqualTo("무오");
    }

    @Test
    void 밤_11시_이후는_다음날_일주로_본다() {
        SajuChart chart = SajuCalculator.calculate(LocalDate.of(1999, 12, 31), LocalTime.of(23, 30));
        assertThat(chart.day().korean()).isEqualTo("무오");
        assertThat(chart.hour().korean()).isEqualTo("임자");
    }

    @Test
    void 시각을_모르면_시주가_없고_오행은_여섯_글자() {
        SajuChart chart = SajuCalculator.calculate(LocalDate.of(1975, 5, 20), null);
        assertThat(chart.hasHour()).isFalse();
        assertThat(chart.elementCounts().values().stream().mapToInt(Integer::intValue).sum()).isEqualTo(6);
    }

    @Test
    void 지원_범위_밖은_거절() {
        assertThatThrownBy(() -> SajuCalculator.calculate(LocalDate.of(1900, 1, 1), null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void 이천이십칠년은_정미년() {
        assertThat(Ganji.fromSexagenary(2027 - 4).korean()).isEqualTo("정미");
    }
}
