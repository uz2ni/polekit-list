package com.yujamong.polekitlist.global.enums;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DifficultyConverterTest {

    private final DifficultyConverter converter = new DifficultyConverter();

    @ParameterizedTest(name = "{0} ↔ {1}")
    @CsvSource({"INTRO,1", "BASIC,2", "MID,3", "HIGH,4"})
    @DisplayName("난이도 enum과 DB 숫자가 명시적으로 매핑된다 (ORDINAL 아님)")
    void mapping(Difficulty difficulty, short code) {
        assertThat(converter.convertToDatabaseColumn(difficulty)).isEqualTo(code);
        assertThat(converter.convertToEntityAttribute(code)).isEqualTo(difficulty);
    }

    @Test
    @DisplayName("null은 null로 변환된다")
    void nullSafe() {
        assertThat(converter.convertToDatabaseColumn(null)).isNull();
        assertThat(converter.convertToEntityAttribute(null)).isNull();
    }

    @Test
    @DisplayName("정의되지 않은 숫자는 예외")
    void unknownCode() {
        assertThatThrownBy(() -> converter.convertToEntityAttribute((short) 5))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
