package com.yujamong.polekitlist.global.enums;

import java.util.Arrays;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 카드 난이도. API에는 이름(INTRO...)으로, DB에는 SMALLINT 1~4로 저장한다.
 * <p>
 * 숫자로 저장하는 이유: "가장 잘하는 기술" 선정처럼 난이도 순 정렬이 ORDER BY 한 번으로 끝난다.
 * {@code @Enumerated(ORDINAL)}을 쓰지 않는 이유: enum 선언 순서가 바뀌면 기존 데이터 의미가 조용히 바뀐다.
 * 그래서 {@link #code}를 명시하고 {@link DifficultyConverter}로 매핑한다. code 값은 절대 바꾸지 않는다.
 */
@Getter
@RequiredArgsConstructor
public enum Difficulty {

    INTRO((short) 1, "입문"),
    BASIC((short) 2, "초급"),
    MID((short) 3, "중급"),
    HIGH((short) 4, "고급");

    private final short code;
    private final String label;

    public static Difficulty fromCode(short code) {
        return Arrays.stream(values())
                .filter(d -> d.code == code)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown difficulty code: " + code));
    }
}
