package com.yujamong.polekitlist.global.time;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.TemporalAdjusters;
import org.springframework.stereotype.Component;

/**
 * KST 기준 날짜 계산.
 * <p>
 * {@link Clock}을 주입받아 테스트에서 "오늘"을 고정할 수 있게 한다.
 * 서버 JVM은 UTC로 돌기 때문에 {@code LocalDate.now()}를 직접 쓰면
 * 한국 시간 00:00~09:00 사이에 "어제"로 판정되는 문제가 생긴다. 반드시 이 클래스를 거친다.
 */
@Component
public class KstDates {

    private final Clock clock;

    public KstDates(Clock clock) {
        this.clock = clock;
    }

    /** KST 기준 오늘 */
    public LocalDate today() {
        return LocalDate.now(clock.withZone(TimeZones.KST));
    }

    /** 미래 날짜인지 (기록 날짜 검증: 오늘까지 허용) */
    public boolean isFuture(LocalDate date) {
        return date.isAfter(today());
    }

    /** 이번 주 월요일 (주간 출석률 기준: 월~일) */
    public LocalDate startOfThisWeek() {
        return today().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    /** 이번 주 일요일 */
    public LocalDate endOfThisWeek() {
        return today().with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
    }

    /** 이번 달 (출석 달력 month 생략 시 기본값) */
    public YearMonth thisMonth() {
        return YearMonth.from(today());
    }
}
