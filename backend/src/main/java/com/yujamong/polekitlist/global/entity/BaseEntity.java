package com.yujamong.polekitlist.global.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import java.time.Instant;
import lombok.Getter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

/**
 * 모든 테이블 공통 컬럼 created_at, updated_at (03-db-design.md 3장).
 * <p>
 * 타입은 {@link Instant}: 시간대 없는 "절대 시각"이라 DB의 TIMESTAMPTZ(UTC 저장)와 의미가 정확히 맞는다.
 * LocalDateTime은 시간대 정보가 없어 JVM 시간대에 따라 값이 어긋날 수 있어 쓰지 않는다.
 * 응답에서 KST 오프셋(+09:00)으로 보여주는 것은 DTO 변환/Jackson 설정에서 처리한다.
 * <p>
 * id는 테이블마다 따로 선언한다 (IDENTITY 전략을 엔티티에서 명시적으로 보이게).
 */
@Getter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseEntity {

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
