package com.yujamong.polekitlist.global.config;

import java.time.Clock;
import java.util.Optional;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.auditing.DateTimeProvider;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * JPA Auditing 설정. 메인 클래스가 아닌 별도 설정으로 둬서 웹 슬라이스 테스트에 JPA가 끌려오지 않게 한다.
 * 감사 시각도 {@link Clock} 빈에서 가져와 테스트에서 시각을 고정할 수 있게 한다.
 */
@Configuration
@EnableJpaAuditing(dateTimeProviderRef = "auditingDateTimeProvider")
public class JpaAuditingConfig {

    @Bean
    public DateTimeProvider auditingDateTimeProvider(Clock clock) {
        return () -> Optional.of(clock.instant());
    }
}
