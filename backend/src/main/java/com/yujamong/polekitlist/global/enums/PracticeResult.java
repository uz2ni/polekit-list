package com.yujamong.polekitlist.global.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 기록 결과. API·DB 모두 이름 그대로 쓴다 (DB: VARCHAR(10) + CHECK).
 * 엔티티에서는 {@code @Enumerated(EnumType.STRING)}으로 매핑한다.
 * <p>
 * 클래스 이름을 Result가 아닌 PracticeResult로 한 이유: 범용 이름이라 다른 Result 타입과 import 충돌이 잦다.
 */
@Getter
@RequiredArgsConstructor
public enum PracticeResult {

    SUCCESS("성공"),
    PARTIAL("부분 성공"),
    FAIL("실패");

    private final String label;
}
