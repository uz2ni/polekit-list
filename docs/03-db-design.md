# 폴킷리스트 DB 설계

Nov 2, 2026 · @유자

## 1. 설계 결정

PostgreSQL 기준이다 (AWS RDS가 지원하는 최신 메이저 버전).

**DBMS 선정 근거**

1순위 이유는 **PostgreSQL을 새로 익히는 것**이다. 국내 채용 시장은 MySQL이 더 많고, 이 서비스의 기능은 MySQL로도 모두 구현할 수 있다. 아래 기능 면의 이점은 "MySQL로는 안 된다"가 아니라 "같은 일을 더 단순하게 할 수 있어 이 서비스에 무리 없이 맞는다"는 수준이다.

| 쿼리 요구 | PostgreSQL | MySQL 대안 | 차이 |
| --- | --- | --- | --- |
| 기술명 중간 글자 검색 (기술명을 일부만 기억하는 사용자가 많다는 조사 결과) | `pg_trgm` GIN 인덱스. 평소 쓰는 `LIKE`/`ILIKE '%…%'`가 그대로 인덱스를 탄다. `similarity()`로 오타 허용·유사도 정렬로 넓힐 수 있다 | InnoDB `FULLTEXT` + `ngram` 파서 (5.7.6+) | MySQL은 `MATCH … AGAINST` 전용 문법을 써야 하고, `ngram_token_size`(기본 2)보다 짧은 검색어는 따로 조정해야 한다. 오타 허용 검색은 없다 |

`DISTINCT ON`(카드별 최신 기록)과 커서 페이징의 행 비교 조건도 검토했지만, MySQL 8의 윈도우 함수와 OR 조건으로 같은 결과·성능을 낼 수 있어 근거에서 뺐다.

결정적인 기능 차이는 "오타가 있어도 기술명을 찾아준다"를 요구사항으로 잡을 때뿐이다. 그래서 면접 등에서 설명할 때도 "학습 목표 + 이 서비스 쿼리에 잘 맞음"으로 설명하고, 기능 우위를 과장하지 않는다.

| 항목 | 결정 | 근거 |
| --- | --- | --- |
| 기록에 user\_id 중복 저장 | 저장한다 | 출석률, 출석 달력, 최근 기록은 모두 "내 기록 전체"를 날짜로 묶는 쿼리다. 기록 → 카드 → 사용자 조인 없이 (user\_id, practice\_date) 인덱스만으로 끝난다. 카드의 소유자는 바뀌지 않아 값이 어긋날 위험이 없고, 탈퇴 시 기록 일괄 삭제도 단순해진다. |
| 카드 통계(시도 횟수 등) | 조회 시 계산 | 카드당 기록은 많아야 수백 건이라 인덱스로 바로 집계된다. 카드에 집계 컬럼을 두면 기록 작성·수정·삭제마다 동기화가 필요하다. 측정 후 느리면 그때 집계 컬럼을 추가한다. |
| 삭제 방식 | 물리 삭제 | 카드·기록은 복구 요구가 없어 삭제 여부 컬럼 없이 지운다. 회원 정보는 탈퇴 시 withdrawn\_users로 옮겨 탈퇴일과 함께 보관하고 users 행은 삭제한다. users에 남기지 않으므로 email·nickname 유니크 제약과 재가입 정책이 그대로 유지된다. |
| FK 제약 | 둔다, 연쇄 삭제는 애플리케이션에서 | FK로 고아 데이터를 막는다. 삭제는 사용 횟수 감소 같은 후처리가 필요해 DB의 ON DELETE CASCADE 대신 서비스 코드에서 순서대로 지운다. |
| PK | BIGINT GENERATED ALWAYS AS IDENTITY | SQL 표준 방식의 자동 증가 키다. 단일 DB에서 가장 단순하고 인덱스 효율이 좋다. |
| 대소문자 비교 | 기본은 대소문자 구분, email·nickname만 lower() 유니크 인덱스 | PostgreSQL의 기본 비교는 대소문자를 구분한다. 이메일과 닉네임은 `lower()` 결과에 유니크 인덱스를 걸어 "User@Mail.com"과 "user@mail.com"을 같은 값으로 막는다. 기술명은 애플리케이션에서 정규화한 값을 그대로 비교한다. |
| 시간 | created\_at·updated\_at은 TIMESTAMPTZ, 기록 날짜·폴 시작일은 DATE | TIMESTAMPTZ는 UTC로 저장되고 조회 시 세션 시간대로 바뀐다. 기록 날짜는 "그날"이라는 의미라 시각 없이 DATE로 둔다. |
| enum 저장 | 난이도 SMALLINT(1\~4), 결과 VARCHAR(10), 둘 다 CHECK 제약 | 난이도는 정렬이 필요해 숫자로, 결과는 읽기 쉬운 문자열로 둔다. CHECK로 허용 값 외 입력을 DB에서도 막는다. |
| 확장 | pg\_trgm | 기술명 자동완성에서 중간 글자 검색(`LIKE '%…%'`)도 인덱스를 쓰기 위해서다. 동작 방식과 주의점은 4장. |

## 2. 테이블 관계

```
users 1 ──── N user_auth          로그인 수단 (LOCAL, 추후 KAKAO)
users 1 ──── N tech_card          내 기술 카드
tech_name 1 ─ N tech_card         여러 사용자의 카드가 기술명 하나를 공유
tech_card 1 ─ N practice_record   카드 아래 기록
users 1 ──── N practice_record    중복 저장한 user_id (통계용)
```

withdrawn\_users(탈퇴 회원 보관)는 다른 테이블과 FK 없이 독립적으로 둔다. 리프레시 토큰과 통계 캐시는 Redis에 두며 DB 테이블은 없다.

## 3. 테이블 정의

모든 테이블은 `id BIGINT GENERATED ALWAYS AS IDENTITY PK`, `created_at TIMESTAMPTZ NOT NULL`, `updated_at TIMESTAMPTZ NOT NULL`을 가진다. 아래에는 그 외 컬럼만 적는다.

### users

| 컬럼 | 타입 | NULL | 제약·설명 |
| --- | --- | --- | --- |
| nickname | VARCHAR(12) | N | UNIQUE (lower(nickname)) |
| email | VARCHAR(255) | N | UNIQUE (lower(email)), 로그인 ID |
| weekly\_goal | SMALLINT | N | CHECK 1\~7, 기본 2 |
| pole\_start\_date | DATE | Y |  |
| terms\_agreed\_at | TIMESTAMPTZ | N | 이용약관 동의 시각 |
| privacy\_agreed\_at | TIMESTAMPTZ | N | 개인정보 동의 시각 |

### user\_auth

| 컬럼 | 타입 | NULL | 제약·설명 |
| --- | --- | --- | --- |
| user\_id | BIGINT | N | FK users |
| provider | VARCHAR(20) | N | LOCAL, KAKAO |
| provider\_user\_id | VARCHAR(255) | Y | 소셜 로그인 식별자. LOCAL은 NULL |
| password\_hash | VARCHAR(100) | Y | BCrypt. LOCAL만 |

- UNIQUE (user\_id, provider): 한 사용자는 수단별로 하나만 연결
- UNIQUE (provider, provider\_user\_id): 같은 카카오 계정이 두 회원에 연결되지 않게

### tech\_name

| 컬럼 | 타입 | NULL | 제약·설명 |
| --- | --- | --- | --- |
| name | VARCHAR(50) | N | 처음 등록된 표시용 이름 |
| normalized\_name | VARCHAR(50) | N | UNIQUE, 공백 정리·영문 소문자화한 값. pg\_trgm GIN 인덱스 |
| usage\_count | INT | N | 이 기술명으로 카드를 만든 사용자 수, 기본 0. 카드 삭제 시에만 감소하고 탈퇴 시에는 유지 |

### tech\_card

| 컬럼 | 타입 | NULL | 제약·설명 |
| --- | --- | --- | --- |
| user\_id | BIGINT | N | FK users |
| tech\_name\_id | BIGINT | N | FK tech\_name |
| difficulty | SMALLINT | N | CHECK 1\~4 (1 입문 \~ 4 고급) |
| pinned\_memo | VARCHAR(1000) | Y |  |

- UNIQUE (user\_id, tech\_name\_id): 같은 기술명 카드 중복 방지

### practice\_record

| 컬럼 | 타입 | NULL | 제약·설명 |
| --- | --- | --- | --- |
| card\_id | BIGINT | N | FK tech\_card |
| user\_id | BIGINT | N | FK users, 카드 소유자를 중복 저장 |
| practice\_date | DATE | N | 사용자가 지정한 기록 날짜 |
| result | VARCHAR(10) | N | CHECK (SUCCESS, PARTIAL, FAIL) |
| memo | VARCHAR(1000) | Y |  |

### withdrawn\_users

탈퇴 시 users 정보를 옮겨 보관한다.

| 컬럼 | 타입 | NULL | 제약·설명 |
| --- | --- | --- | --- |
| original\_user\_id | BIGINT | N | UNIQUE, 탈퇴 전 users.id |
| nickname | VARCHAR(12) | N |  |
| email | VARCHAR(255) | N |  |
| weekly\_goal | SMALLINT | N |  |
| pole\_start\_date | DATE | Y |  |
| terms\_agreed\_at | TIMESTAMPTZ | N |  |
| privacy\_agreed\_at | TIMESTAMPTZ | N |  |
| joined\_at | TIMESTAMPTZ | N | 가입 시각 (users.created\_at) |
| withdrawn\_at | TIMESTAMPTZ | N | 탈퇴 시각 |

- 비밀번호 해시와 로그인 수단(user\_auth)은 보관하지 않는다. 로그인에 다시 쓰일 일이 없는 인증 정보라 남길 이유가 없다.
- email, nickname은 UNIQUE가 아니다. 같은 이메일로 재가입 후 다시 탈퇴할 수 있기 때문이다.

* 보관 기간은 탈퇴 후 1년이다. 기간이 지난 행은 매일 배치로 삭제한다. 개인정보 처리방침에 보관 목적과 기간을 적는다.

## 4. 주요 쿼리와 인덱스

인덱스는 화면별 쿼리에서 거꾸로 정했다. UNIQUE 제약이 만드는 인덱스는 3장에 있다.

| 인덱스 | 컬럼 |
| --- | --- |
| idx\_record\_card\_date | practice\_record (card\_id, practice\_date, id) |
| idx\_record\_user\_date | practice\_record (user\_id, practice\_date) |
| idx\_tech\_name\_trgm | tech\_name USING GIN (normalized\_name gin\_trgm\_ops) |
| uk\_users\_email\_lower | users (lower(email)) UNIQUE |
| uk\_users\_nickname\_lower | users (lower(nickname)) UNIQUE |

| 화면·API | 쿼리 요지 | 쓰는 인덱스 |
| --- | --- | --- |
| 기록 목록 (커서) | `WHERE card_id = ? AND (practice_date, id) < (?, ?) ORDER BY practice_date DESC, id DESC LIMIT 21` | idx\_record\_card\_date |
| 카드 상세 통계, 첫 기록일, 첫 성공일 | `WHERE card_id = ?` 결과별 COUNT, MIN(practice\_date), `MIN(practice_date) FILTER (WHERE result = 'SUCCESS')` | idx\_record\_card\_date |
| 카드 목록 | 내 기록을 card\_id로 묶어 시도 횟수·최근 기록일·가장 좋은 결과(`bool_or(result = 'SUCCESS')`, `bool_or(result = 'PARTIAL')`) 집계 후 카드와 조인 | idx\_record\_user\_date |
| 주간 출석률 | `COUNT(DISTINCT practice_date) WHERE user_id = ? AND practice_date BETWEEN 월요일 AND 일요일` | idx\_record\_user\_date |
| 출석 달력 | `SELECT DISTINCT practice_date WHERE user_id = ? AND 해당 월` | idx\_record\_user\_date |
| 최근 시도한 기술 | `SELECT DISTINCT ON (card_id) ... ORDER BY card_id, practice_date DESC, id DESC`로 카드별 최신 기록을 뽑은 뒤 날짜순 상위 5개 | idx\_record\_user\_date |
| 기술명 자동완성 | `WHERE normalized_name LIKE '%아이%' AND usage_count > 0 ORDER BY (접두어 일치 우선), usage_count DESC LIMIT 10` | idx\_tech\_name\_trgm |
| 로그인·중복 확인 | `WHERE lower(email) = lower(?)` | uk\_users\_email\_lower |
| 카드 중복 확인 | `WHERE user_id = ? AND tech_name_id = ?` | (user\_id, tech\_name\_id) UNIQUE |

- 카드의 가장 좋은 결과(`bestResult`, 성장 단계 계산용)는 컬럼으로 저장하지 않고 카드 목록 집계에 함께 구한다. 같은 GROUP BY에서 `bool_or`를 두 번 더 계산할 뿐이라 쿼리가 늘지 않고, 기록 작성·수정·삭제 때 카드 값을 동기화할 필요도 없다(1장 "카드 통계는 조회 시 계산"과 같은 근거). `CASE WHEN bool_or(result = 'SUCCESS') THEN 'SUCCESS' WHEN bool_or(result = 'PARTIAL') THEN 'PARTIAL' WHEN count(*) > 0 THEN 'FAIL' END`로 정하고, 기록이 없는 카드는 LEFT JOIN 결과가 없어 `null`이 된다.
- 기록 목록은 20건이 아니라 21건을 조회해, 21번째가 있으면 `hasNext = true`로 판단한다. 다음 페이지 존재 여부를 COUNT 쿼리 없이 알 수 있다.
- 커서 조건은 날짜가 같은 기록을 id로 구분하기 위해 (practice\_date, id)를 함께 비교한다. PostgreSQL은 이 행 비교를 인덱스 범위 검색으로 처리한다.
- 자동완성은 접두어 일치 결과를 먼저, 중간 일치 결과를 뒤에 보여준다. pg\_trgm은 3글자 단위로 색인하므로 1\~2글자 입력과 한글 처리는 구현 시 EXPLAIN과 실제 데이터로 검증한다. 필요하면 짧은 입력은 접두어 검색만 쓴다.

**pg\_trgm 인덱스가 동작하는 방식**

컬럼에 일반 B-tree 인덱스만 걸면 `LIKE '%아이%'`는 인덱스를 못 탄다(MySQL도 같다). B-tree는 값을 사전순으로 정렬한 구조라 `'아이%'`(접두어)는 범위를 찾으면 되지만, 중간 일치는 시작 위치를 알 수 없어 전체를 훑는다. 그래서 `gin_trgm_ops` 연산자 클래스로 GIN 인덱스(`idx_tech_name_trgm`)를 따로 만든다.

1. **저장**: 값을 3글자 조각(trigram)으로 쪼갠다. 앞에 공백 2개, 뒤에 1개를 붙이고 소문자로 바꾼다. `'spin'` → `"  s"`, `" sp"`, `"spi"`, `"pin"`, `"in "`.
2. **GIN = 역색인**: 조각마다 그 조각을 가진 행 목록을 저장한다. `"spi" → [3, 7, 12]`, `"pin" → [3, 9, 12]`.
3. **검색** `LIKE '%spin%'`: 검색어에서 조각(`spi`, `pin`)을 뽑아 각 행 목록의 교집합으로 후보를 좁힌다(Bitmap Index Scan). 조각이 다 있어도 순서·위치가 다를 수 있으므로, 후보 행을 읽어 실제 `LIKE` 조건을 다시 확인한다(Recheck).

```
Bitmap Heap Scan on tech_name
  Recheck Cond: (normalized_name ~~ '%spin%')
  -> Bitmap Index Scan on idx_tech_name_trgm
```

주의할 점 (구현 시 EXPLAIN과 실제 데이터로 확인):

- **1\~2글자 검색어**는 3글자 조각을 만들 수 없어 인덱스로 후보를 좁히지 못한다. 플래너가 Seq Scan을 고르거나 인덱스 전체를 훑게 된다. 한글 기술명은 "턴", "핸드"처럼 짧은 경우가 많아 특히 중요하다. 대안: 짧은 입력은 접두어 검색(B-tree, `text_pattern_ops`)만 쓰고 3글자 이상부터 중간 일치를 쓴다.
- **한글 처리**: pg\_trgm은 DB 로케일이 문자·숫자로 인정하는 글자만 조각에 넣는다. 로케일 설정에 따라 한글이 구분자로 취급될 수 있으므로 `show_trgm('아이샤')`로 실제 조각을 확인한다. 로컬 DB(`en_US.utf8`)에서 확인한 결과 `show_trgm('아이샤')`는 조각 4개, `show_trgm('턴')`은 2개가 나와 한글이 정상적으로 조각난다(멀티바이트 조각은 해시값으로 표시된다). 운영 DB를 만들 때도 같은 로케일인지 확인한다.

## 5. 동시성과 정합성

**기술명 사용 횟수**

- `UPDATE tech_name SET usage_count = usage_count + 1 WHERE id = ?`처럼 DB에서 바로 증감한다.
- JPA로 엔티티를 읽어 값을 바꾸고 저장하면, 두 사용자가 동시에 같은 기술명으로 카드를 만들 때 한쪽 증가가 사라진다(갱신 손실). DB 원자 연산은 이 문제가 없다.

**같은 기술명이 동시에 처음 등록될 때**

- 두 사용자가 동시에 새 기술명 "아이샤"를 입력하면 둘 다 "없음"을 확인하고 INSERT를 시도할 수 있다.
- `INSERT ... ON CONFLICT (normalized_name) DO NOTHING`으로 넣고, 이미 있으면 기존 행을 조회해서 쓴다. 예외 처리 없이 경합을 DB가 해결한다.

**카드 중복 생성**

- 버튼을 두 번 누르는 경우도 (user\_id, tech\_name\_id) UNIQUE가 막고, 409 `DUPLICATE_CARD`로 응답한다.

**탈퇴 처리 순서** (한 트랜잭션)

1. practice\_record를 user\_id로 일괄 삭제
2. tech\_card를 user\_id로 일괄 삭제
3. users 정보를 withdrawn\_users에 INSERT (탈퇴 시각 포함)
4. user\_auth 삭제
5. users 삭제
6. 커밋 후 Redis의 리프레시 토큰 키와 통계 캐시 삭제

탈퇴 시에는 기술명 사용 횟수를 줄이지 않는다. 사용 횟수는 자동완성 순위에 쓰이는 값이라, 탈퇴자가 쓴 이름도 많이 쓰인 이름으로 계속 추천되는 편이 낫기 때문이다. 카드를 직접 삭제할 때만 줄인다.

- FK 때문에 자식 테이블부터 지운다. 기록에 user\_id를 중복 저장했기 때문에 2번을 카드 조인 없이 한 번에 지울 수 있다.
- Redis 삭제는 커밋 이후에 한다. 트랜잭션이 롤백됐는데 토큰만 지워져 로그아웃되는 상황을 막기 위해서다.

**카드 삭제**도 같은 방식이다: 기술명 사용 횟수 감소 → 기록 삭제 → 카드 삭제 → 커밋 후 통계 캐시 삭제.

## 6. 미정 사항

현재 미정 사항은 없다.
