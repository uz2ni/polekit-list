package com.yujamong.polekitlist.global.time;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class KstDatesTest {

    private KstDates at(String utcInstant) {
        return new KstDates(Clock.fixed(Instant.parse(utcInstant), TimeZones.UTC));
    }

    @Test
    @DisplayName("UTC로는 전날이어도 KST 기준 날짜로 '오늘'을 판정한다")
    void todayIsKst() {
        // UTC 2026-11-01 15:30 = KST 2026-11-02 00:30
        KstDates dates = at("2026-11-01T15:30:00Z");

        assertThat(dates.today()).isEqualTo(LocalDate.of(2026, 11, 2));
        assertThat(dates.isFuture(LocalDate.of(2026, 11, 2))).isFalse();
        assertThat(dates.isFuture(LocalDate.of(2026, 11, 3))).isTrue();
    }

    @Test
    @DisplayName("이번 주는 월요일~일요일이다")
    void thisWeekMondayToSunday() {
        // KST 2026-11-04(수)
        KstDates dates = at("2026-11-04T03:00:00Z");

        assertThat(dates.startOfThisWeek()).isEqualTo(LocalDate.of(2026, 11, 2));
        assertThat(dates.endOfThisWeek()).isEqualTo(LocalDate.of(2026, 11, 8));
    }

    @Test
    @DisplayName("일요일에도 그 주 월요일부터 계산한다")
    void sundayBelongsToCurrentWeek() {
        // KST 2026-11-08(일) 23:00
        KstDates dates = at("2026-11-08T14:00:00Z");

        assertThat(dates.startOfThisWeek()).isEqualTo(LocalDate.of(2026, 11, 2));
        assertThat(dates.endOfThisWeek()).isEqualTo(LocalDate.of(2026, 11, 8));
    }

    @Test
    @DisplayName("이번 달도 KST 기준이다")
    void thisMonthIsKst() {
        // UTC 2026-10-31 16:00 = KST 2026-11-01 01:00
        assertThat(at("2026-10-31T16:00:00Z").thisMonth()).isEqualTo(YearMonth.of(2026, 11));
    }
}
