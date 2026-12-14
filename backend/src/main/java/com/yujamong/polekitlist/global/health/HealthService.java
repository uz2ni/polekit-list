package com.yujamong.polekitlist.global.health;

import com.yujamong.polekitlist.global.health.HealthResponse.Status;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

/**
 * DB·Redis에 실제로 질의해서 연결 상태를 확인한다.
 * <p>
 * 인프라가 내려가도 이 API 자체는 200 + status DOWN으로 응답한다 (프론트에서 연결 상태를 보여주는 용도).
 * 배포 시 로드밸런서 헬스체크용 엔드포인트가 필요해지면 그때 상태코드 정책과 함께 분리한다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class HealthService {

    private final JdbcTemplate jdbcTemplate;
    private final RedisConnectionFactory redisConnectionFactory;

    public HealthResponse check() {
        return HealthResponse.of(checkDb(), checkRedis());
    }

    private Status checkDb() {
        try {
            Integer one = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            return Integer.valueOf(1).equals(one) ? Status.UP : Status.DOWN;
        } catch (Exception e) {
            log.warn("DB health check failed: {}", e.getMessage());
            return Status.DOWN;
        }
    }

    private Status checkRedis() {
        try (RedisConnection connection = redisConnectionFactory.getConnection()) {
            return "PONG".equalsIgnoreCase(connection.ping()) ? Status.UP : Status.DOWN;
        } catch (Exception e) {
            log.warn("Redis health check failed: {}", e.getMessage());
            return Status.DOWN;
        }
    }
}
