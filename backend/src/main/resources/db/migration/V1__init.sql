-- =====================================================================
-- V1: 초기 스키마 (docs/03-db-design.md 3장·4장)
--
-- 원칙
--  * PK는 BIGINT GENERATED ALWAYS AS IDENTITY (SQL 표준 자동 증가)
--  * created_at·updated_at은 TIMESTAMPTZ(UTC 저장), 기록 날짜·폴 시작일은 DATE
--  * FK는 두되 ON DELETE CASCADE는 쓰지 않는다. 삭제는 사용 횟수 감소 같은 후처리가 필요해
--    애플리케이션에서 자식 → 부모 순서로 지운다 (03-db-design.md 5장)
--  * 난이도 SMALLINT(1~4), 결과 VARCHAR(10), 둘 다 CHECK로 허용 값 외 입력을 DB에서도 막는다
-- =====================================================================

-- 기술명 자동완성에서 중간 글자 검색(LIKE '%아이%')도 인덱스를 쓰기 위한 확장
CREATE EXTENSION IF NOT EXISTS pg_trgm;

-- ---------------------------------------------------------------------
-- users: 회원
-- ---------------------------------------------------------------------
CREATE TABLE users (
    id                BIGINT GENERATED ALWAYS AS IDENTITY,
    nickname          VARCHAR(12)  NOT NULL,
    email             VARCHAR(255) NOT NULL,
    weekly_goal       SMALLINT     NOT NULL DEFAULT 2,
    pole_start_date   DATE,
    terms_agreed_at   TIMESTAMPTZ  NOT NULL,
    privacy_agreed_at TIMESTAMPTZ  NOT NULL,
    created_at        TIMESTAMPTZ  NOT NULL,
    updated_at        TIMESTAMPTZ  NOT NULL,
    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT ck_users_weekly_goal CHECK (weekly_goal BETWEEN 1 AND 7)
);

-- 대소문자만 다른 이메일·닉네임을 같은 값으로 막는다 ("User@Mail.com" = "user@mail.com")
-- 로그인·중복 확인 쿼리는 WHERE lower(email) = lower(?) 로 이 인덱스를 탄다
CREATE UNIQUE INDEX uk_users_email_lower ON users (lower(email));
CREATE UNIQUE INDEX uk_users_nickname_lower ON users (lower(nickname));

-- ---------------------------------------------------------------------
-- user_auth: 로그인 수단 (LOCAL, 추후 KAKAO). 회원 정보와 분리해 소셜 로그인을 행 추가로 붙인다
-- ---------------------------------------------------------------------
CREATE TABLE user_auth (
    id               BIGINT GENERATED ALWAYS AS IDENTITY,
    user_id          BIGINT       NOT NULL,
    provider         VARCHAR(20)  NOT NULL,
    provider_user_id VARCHAR(255),           -- 소셜 로그인 식별자. LOCAL은 NULL
    password_hash    VARCHAR(100),           -- BCrypt. LOCAL만
    created_at       TIMESTAMPTZ  NOT NULL,
    updated_at       TIMESTAMPTZ  NOT NULL,
    CONSTRAINT pk_user_auth PRIMARY KEY (id),
    CONSTRAINT fk_user_auth_user FOREIGN KEY (user_id) REFERENCES users (id),
    -- 한 사용자는 수단별로 하나만 연결
    CONSTRAINT uk_user_auth_user_provider UNIQUE (user_id, provider),
    -- 같은 카카오 계정이 두 회원에 연결되지 않게 (LOCAL의 NULL끼리는 PostgreSQL 기본 동작상 중복 허용)
    CONSTRAINT uk_user_auth_provider_user UNIQUE (provider, provider_user_id)
);

-- ---------------------------------------------------------------------
-- tech_name: 기술명 (전체 사용자 공유)
-- ---------------------------------------------------------------------
CREATE TABLE tech_name (
    id              BIGINT GENERATED ALWAYS AS IDENTITY,
    name            VARCHAR(50) NOT NULL,      -- 처음 등록된 표시용 이름
    normalized_name VARCHAR(50) NOT NULL,      -- 공백 정리·영문 소문자화 (애플리케이션에서 정규화)
    usage_count     INT         NOT NULL DEFAULT 0, -- 카드를 만든 사용자 수. 카드 삭제 시에만 감소, 탈퇴 시 유지
    created_at      TIMESTAMPTZ NOT NULL,
    updated_at      TIMESTAMPTZ NOT NULL,
    CONSTRAINT pk_tech_name PRIMARY KEY (id),
    -- 동시 첫 등록 경합은 INSERT ... ON CONFLICT (normalized_name) 로 DB가 해결한다
    CONSTRAINT uk_tech_name_normalized_name UNIQUE (normalized_name)
);

-- 자동완성: WHERE normalized_name LIKE '%아이%' (3글자 미만·한글은 구현 시 EXPLAIN으로 검증)
CREATE INDEX idx_tech_name_trgm ON tech_name USING GIN (normalized_name gin_trgm_ops);

-- ---------------------------------------------------------------------
-- tech_card: 기술 카드 (기술명 1개 = 카드 1개)
-- ---------------------------------------------------------------------
CREATE TABLE tech_card (
    id           BIGINT GENERATED ALWAYS AS IDENTITY,
    user_id      BIGINT        NOT NULL,
    tech_name_id BIGINT        NOT NULL,
    difficulty   SMALLINT      NOT NULL,     -- 1 입문(INTRO) ~ 4 고급(HIGH)
    pinned_memo  VARCHAR(1000),
    created_at   TIMESTAMPTZ   NOT NULL,
    updated_at   TIMESTAMPTZ   NOT NULL,
    CONSTRAINT pk_tech_card PRIMARY KEY (id),
    CONSTRAINT fk_tech_card_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_tech_card_tech_name FOREIGN KEY (tech_name_id) REFERENCES tech_name (id),
    CONSTRAINT ck_tech_card_difficulty CHECK (difficulty BETWEEN 1 AND 4),
    -- 같은 기술명 카드 중복 방지 (버튼 두 번 누르기 포함) → 409 DUPLICATE_CARD
    CONSTRAINT uk_tech_card_user_tech_name UNIQUE (user_id, tech_name_id)
);

-- ---------------------------------------------------------------------
-- practice_record: 연습 기록
-- user_id는 카드 소유자를 의도적으로 중복 저장한다 (통계 쿼리를 카드 조인 없이 처리)
-- ---------------------------------------------------------------------
CREATE TABLE practice_record (
    id            BIGINT GENERATED ALWAYS AS IDENTITY,
    card_id       BIGINT        NOT NULL,
    user_id       BIGINT        NOT NULL,
    practice_date DATE          NOT NULL,    -- 사용자가 지정한 기록 날짜 (KST 기준 오늘 이전)
    result        VARCHAR(10)   NOT NULL,
    memo          VARCHAR(1000),
    created_at    TIMESTAMPTZ   NOT NULL,
    updated_at    TIMESTAMPTZ   NOT NULL,
    CONSTRAINT pk_practice_record PRIMARY KEY (id),
    CONSTRAINT fk_practice_record_card FOREIGN KEY (card_id) REFERENCES tech_card (id),
    CONSTRAINT fk_practice_record_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT ck_practice_record_result CHECK (result IN ('SUCCESS', 'PARTIAL', 'FAIL'))
);

-- 기록 목록 커서 페이징: WHERE card_id = ? AND (practice_date, id) < (?, ?) ORDER BY practice_date DESC, id DESC
-- 카드 상세 통계·첫 기록일도 이 인덱스를 쓴다
CREATE INDEX idx_record_card_date ON practice_record (card_id, practice_date, id);
-- 주간 출석률, 출석 달력, 최근 시도한 기술, 카드 목록 집계
CREATE INDEX idx_record_user_date ON practice_record (user_id, practice_date);

-- ---------------------------------------------------------------------
-- withdrawn_users: 탈퇴 회원 보관 (1년 후 배치 파기). 다른 테이블과 FK 없음
-- 비밀번호 해시·로그인 수단은 보관하지 않는다. email·nickname은 재가입 후 재탈퇴를 위해 UNIQUE가 아니다
-- ---------------------------------------------------------------------
CREATE TABLE withdrawn_users (
    id                BIGINT GENERATED ALWAYS AS IDENTITY,
    original_user_id  BIGINT       NOT NULL,     -- 탈퇴 전 users.id
    nickname          VARCHAR(12)  NOT NULL,
    email             VARCHAR(255) NOT NULL,
    weekly_goal       SMALLINT     NOT NULL,
    pole_start_date   DATE,
    terms_agreed_at   TIMESTAMPTZ  NOT NULL,
    privacy_agreed_at TIMESTAMPTZ  NOT NULL,
    joined_at         TIMESTAMPTZ  NOT NULL,     -- 가입 시각 (users.created_at)
    withdrawn_at      TIMESTAMPTZ  NOT NULL,     -- 탈퇴 시각
    created_at        TIMESTAMPTZ  NOT NULL,
    updated_at        TIMESTAMPTZ  NOT NULL,
    CONSTRAINT pk_withdrawn_users PRIMARY KEY (id),
    CONSTRAINT uk_withdrawn_users_original_user_id UNIQUE (original_user_id)
);
