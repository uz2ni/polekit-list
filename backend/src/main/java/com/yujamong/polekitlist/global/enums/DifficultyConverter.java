package com.yujamong.polekitlist.global.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Difficulty ↔ SMALLINT(1~4) 명시적 매핑.
 * autoApply = true 라서 엔티티 필드에 {@code @Convert}를 따로 달지 않아도 적용된다.
 */
@Converter(autoApply = true)
public class DifficultyConverter implements AttributeConverter<Difficulty, Short> {

    @Override
    public Short convertToDatabaseColumn(Difficulty attribute) {
        return attribute == null ? null : attribute.getCode();
    }

    @Override
    public Difficulty convertToEntityAttribute(Short dbData) {
        return dbData == null ? null : Difficulty.fromCode(dbData);
    }
}
