package com.yujamong.polekitlist;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

/**
 * JPA가 만들 수 없는 DB 제약(lower() 유니크 인덱스, CHECK)이 실제로 동작하는지 SQL로 직접 검증한다.
 * 각 테스트는 트랜잭션 안에서 실행되고 끝나면 롤백된다.
 */
@IntegrationTest
@Transactional
class SchemaConstraintTest {

    @Autowired
    JdbcTemplate jdbc;

    @Test
    @DisplayName("대소문자만 다른 이메일은 유니크 위반으로 막힌다")
    void emailUniqueIgnoringCase() {
        insertUser("user1", "User@Mail.com");

        assertThatThrownBy(() -> insertUser("user2", "user@mail.com"))
                .isInstanceOf(DuplicateKeyException.class)
                .hasMessageContaining("uk_users_email_lower");
    }

    @Test
    @DisplayName("대소문자만 다른 닉네임은 유니크 위반으로 막힌다")
    void nicknameUniqueIgnoringCase() {
        insertUser("PoleKim", "a@mail.com");

        assertThatThrownBy(() -> insertUser("polekim", "b@mail.com"))
                .isInstanceOf(DuplicateKeyException.class)
                .hasMessageContaining("uk_users_nickname_lower");
    }

    @ParameterizedTest(name = "difficulty = {0} 은 거부된다")
    @ValueSource(ints = {0, 5, -1})
    @DisplayName("난이도 CHECK(1~4) 범위 밖 값은 막힌다")
    void difficultyOutOfRange(int difficulty) {
        long userId = insertUser("user1", "user1@mail.com");
        long techNameId = insertTechName("아이샤");

        assertThatThrownBy(() -> insertCard(userId, techNameId, difficulty))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("ck_tech_card_difficulty");
    }

    @ParameterizedTest(name = "difficulty = {0} 은 허용된다")
    @ValueSource(ints = {1, 2, 3, 4})
    @DisplayName("난이도 1~4는 저장된다")
    void difficultyInRange(int difficulty) {
        long userId = insertUser("user1", "user1@mail.com");
        long techNameId = insertTechName("아이샤");

        assertThatCode(() -> insertCard(userId, techNameId, difficulty)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("결과 CHECK: SUCCESS/PARTIAL/FAIL 외의 값은 막힌다")
    void resultCheck() {
        long userId = insertUser("user1", "user1@mail.com");
        long cardId = insertCard(userId, insertTechName("아이샤"), 3);

        assertThatThrownBy(() -> jdbc.update("""
                INSERT INTO practice_record (card_id, user_id, practice_date, result, created_at, updated_at)
                VALUES (?, ?, CURRENT_DATE, 'WIN', now(), now())
                """, cardId, userId))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("ck_practice_record_result");
    }

    @Test
    @DisplayName("주간 출석 목표 CHECK(1~7) 범위 밖 값은 막힌다")
    void weeklyGoalCheck() {
        assertThatThrownBy(() -> jdbc.update("""
                INSERT INTO users (nickname, email, weekly_goal, terms_agreed_at, privacy_agreed_at, created_at, updated_at)
                VALUES ('user1', 'user1@mail.com', 8, now(), now(), now(), now())
                """))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("ck_users_weekly_goal");
    }

    private long insertUser(String nickname, String email) {
        return jdbc.queryForObject("""
                INSERT INTO users (nickname, email, terms_agreed_at, privacy_agreed_at, created_at, updated_at)
                VALUES (?, ?, now(), now(), now(), now())
                RETURNING id
                """, Long.class, nickname, email);
    }

    private long insertTechName(String name) {
        return jdbc.queryForObject("""
                INSERT INTO tech_name (name, normalized_name, created_at, updated_at)
                VALUES (?, lower(?), now(), now())
                RETURNING id
                """, Long.class, name, name);
    }

    private long insertCard(long userId, long techNameId, int difficulty) {
        return jdbc.queryForObject("""
                INSERT INTO tech_card (user_id, tech_name_id, difficulty, created_at, updated_at)
                VALUES (?, ?, ?, now(), now())
                RETURNING id
                """, Long.class, userId, techNameId, difficulty);
    }
}
