package com.yujamong.polekitlist;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * 테스트용 PostgreSQL·Redis 컨테이너. 로컬 docker-compose와 같은 이미지 버전을 쓴다.
 * {@code @ServiceConnection}이 접속 정보를 스프링 설정으로 자동 주입한다.
 * <p>
 * H2를 쓰지 않는 이유: lower() 유니크 인덱스, pg_trgm, 행 비교 커서 같은 PostgreSQL 전용 문법을 검증해야 한다.
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    static final String POSTGRES_IMAGE = "postgres:18.6-alpine";
    static final String REDIS_IMAGE = "redis:8.10-alpine";

    @Bean
    @ServiceConnection
    PostgreSQLContainer postgresContainer() {
        return new PostgreSQLContainer(DockerImageName.parse(POSTGRES_IMAGE));
    }

    @Bean
    @ServiceConnection(name = "redis")
    GenericContainer<?> redisContainer() {
        return new GenericContainer<>(DockerImageName.parse(REDIS_IMAGE)).withExposedPorts(6379);
    }
}
