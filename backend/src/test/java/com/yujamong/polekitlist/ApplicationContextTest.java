package com.yujamong.polekitlist;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;
import org.flywaydb.core.api.MigrationState;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * 컨텍스트 로딩 + Flyway 마이그레이션 + JPA validate가 함께 성공하는지 확인한다.
 */
@IntegrationTest
class ApplicationContextTest {

    @Autowired
    Flyway flyway;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Test
    @DisplayName("컨텍스트가 뜨고 모든 마이그레이션이 성공 상태다")
    void migrationsApplied() {
        MigrationInfo[] applied = flyway.info().applied();

        assertThat(applied).isNotEmpty();
        assertThat(applied).allMatch(m -> m.getState() == MigrationState.SUCCESS);
        assertThat(flyway.info().pending()).isEmpty();
    }

    @Test
    @DisplayName("설계 문서의 테이블 6개가 생성된다")
    void tablesCreated() {
        List<String> tables = jdbcTemplate.queryForList("""
                SELECT table_name FROM information_schema.tables
                WHERE table_schema = 'public' AND table_type = 'BASE TABLE'
                  AND table_name <> 'flyway_schema_history'
                """, String.class);

        assertThat(tables).containsExactlyInAnyOrder(
                "users", "user_auth", "tech_name", "tech_card", "practice_record", "withdrawn_users");
    }

    @Test
    @DisplayName("설계 문서 4장의 인덱스와 pg_trgm 확장이 생성된다")
    void indexesCreated() {
        List<String> indexes = jdbcTemplate.queryForList(
                "SELECT indexname FROM pg_indexes WHERE schemaname = 'public'", String.class);

        assertThat(indexes).contains(
                "idx_record_card_date",
                "idx_record_user_date",
                "idx_tech_name_trgm",
                "uk_users_email_lower",
                "uk_users_nickname_lower");

        Integer trgm = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM pg_extension WHERE extname = 'pg_trgm'", Integer.class);
        assertThat(trgm).isEqualTo(1);
    }
}
