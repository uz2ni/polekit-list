package com.yujamong.polekitlist;

import com.yujamong.polekitlist.global.time.TimeZones;
import java.util.TimeZone;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class PolekitlistApplication {

    public static void main(String[] args) {
        // JVM 기본 시간대를 UTC로 고정한다. 서버 위치(로컬 KST, AWS UTC)에 따라 동작이 달라지지 않게 하고,
        // "오늘"·주간·월간 계산처럼 KST가 필요한 곳은 TimeZones.KST를 명시해서 쓴다.
        TimeZone.setDefault(TimeZone.getTimeZone(TimeZones.UTC));
        SpringApplication.run(PolekitlistApplication.class, args);
    }
}
