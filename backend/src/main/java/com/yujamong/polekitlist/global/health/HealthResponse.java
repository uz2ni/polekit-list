package com.yujamong.polekitlist.global.health;

/**
 * @param status 전체 상태. 구성 요소가 하나라도 DOWN이면 DOWN
 * @param db     PostgreSQL 연결 상태
 * @param redis  Redis 연결 상태
 */
public record HealthResponse(Status status, Status db, Status redis) {

    public enum Status { UP, DOWN }

    public static HealthResponse of(Status db, Status redis) {
        Status overall = (db == Status.UP && redis == Status.UP) ? Status.UP : Status.DOWN;
        return new HealthResponse(overall, db, redis);
    }
}
