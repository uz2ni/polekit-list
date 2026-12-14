package com.yujamong.polekitlist.global.config;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TimeConfig {

    /** 현재 시각의 단일 출처. 테스트에서는 Clock.fixed로 바꿔 끼운다. */
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
