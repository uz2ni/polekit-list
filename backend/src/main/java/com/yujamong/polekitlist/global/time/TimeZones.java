package com.yujamong.polekitlist.global.time;

import java.time.ZoneId;
import java.time.ZoneOffset;

/**
 * 시간대 상수.
 * <ul>
 *   <li>저장: created_at·updated_at은 TIMESTAMPTZ(UTC)</li>
 *   <li>계산: 기록 날짜의 "오늘", 이번 주(월~일), 이번 달은 KST 기준 (01-requirements.md 4.3, 4.4)</li>
 * </ul>
 */
public final class TimeZones {

    public static final ZoneId UTC = ZoneOffset.UTC;
    public static final ZoneId KST = ZoneId.of("Asia/Seoul");

    private TimeZones() {
    }
}
