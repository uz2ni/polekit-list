# 폴킷리스트 (PoleKit List)

폴댄서가 기술(무브) 단위로 연습 기록을 쌓고 개인 통계를 보는 서비스다. 기술 1개 = 카드 1개, 카드 아래에 기록이 쌓인다.
1인 개발 프로젝트이며, **백엔드 설계·구현 역량을 보여주는 포트폴리오**가 주요 목적이다. 그래서 "왜 이렇게 설계했는지" 근거를 남기는 것이 코드만큼 중요하다.

## 설계 문서 (구현 전 반드시 확인)

| 문서 | 내용 |
| --- | --- |
| `docs/01-requirements.md` | 기능 요구사항, 정책(카드·기술명·기록·통계·회원·토큰), 화면 목록과 흐름 |
| `docs/02-api-design.md` | 엔드포인트, 공통 응답 형식, 에러 코드, 리프레시 토큰 Redis 구조 |
| `docs/03-db-design.md` | PostgreSQL 테이블·인덱스·쿼리, 동시성 처리, 탈퇴 처리 순서 |
| `docs/04-ui-design.md` | UI 디자인 v3: 디자인 토큰, 컴포넌트, 화면별 구성, 성장 단계(화분) 표시, 프론트 구현 시 주의점 |
| `docs/05-git-convention.md` | 브랜치(main·develop·feature/*), 머지 방식, 커밋 메시지, PR 규칙 |

- 문서끼리 다르면 **DB는 `03-db-design.md`, API는 `02-api-design.md`가 우선**이다. `01-requirements.md` 5장 데이터 모델은 초안이라 오래됐다.
- 설계와 다르게 구현해야 할 이유가 생기면, 임의로 바꾸지 말고 사용자에게 먼저 묻는다. 합의되면 해당 문서도 같이 고친다.

## 기술 스택

- **Backend**: Java, Spring Boot, Spring Web / Validation / Data JPA / Security, Flyway, springdoc-openapi, JWT
- **DB**: PostgreSQL (`pg_trgm` 확장 사용), **Cache**: Redis
- **Frontend**: Vue 3 + Vite + TypeScript, Vue Router, Pinia, axios, TanStack Query(vue), Tailwind CSS
- **Local**: Docker Compose (PostgreSQL, Redis)
- **Test**: JUnit 5, Testcontainers (PostgreSQL, Redis)

## 저장소 구조

```
polekit-list/
├── backend/        Spring Boot API (Gradle)
├── frontend/       Vue 3 + Vite
├── docs/           설계 문서
├── docker-compose.yml
└── CLAUDE.md
```

백엔드 패키지는 **도메인형**으로 나눈다: `auth`, `member`, `techname`, `card`, `record`, `stats`, `global`(공통 응답·예외·설정·BaseEntity).

## 핵심 결정과 근거 (요약)

자세한 근거는 설계 문서에 있다. 구현할 때 이 결정을 깨지 않는다.

- **API는 프론트와 분리**, 같은 도메인에서 경로로 나눈다(`/`는 프론트, `/api/*`는 백엔드). 같은 출처라 CORS가 필요 없고, 로컬은 Vite 프록시로 같은 구조를 재현한다.
- **응답 래퍼**: 성공 `{"success": true, "data": ...}`, 실패 `{"success": false, "error": {"code", "message", "fields"}}`. 생성 201, 그 외 성공 200(204 쓰지 않음, 값 없으면 `data: null`).
- **소유권 위반은 404** (`CARD_NOT_FOUND` 등). 존재 여부를 노출하지 않는다.
- **난이도 enum**: API `INTRO / BASIC / MID / HIGH`, DB는 `SMALLINT 1~4`를 `AttributeConverter`로 명시 매핑. `@Enumerated(ORDINAL)` 금지.
- **결과 enum**: `SUCCESS / PARTIAL / FAIL`, DB `VARCHAR(10)` + CHECK.
- **스키마는 Flyway로만 관리**한다. `ddl-auto`는 `validate`. (`lower()` 유니크 인덱스, `pg_trgm` GIN 인덱스, CHECK 제약은 JPA가 만들 수 없다.)
- **시간**: `created_at`·`updated_at`은 `TIMESTAMPTZ`(UTC 저장), 기록 날짜·폴 시작일은 `DATE`. 주간·월간 계산과 "오늘" 판정은 **KST(Asia/Seoul)** 기준.
- **기록에 `user_id` 중복 저장**(통계 쿼리용 의도적 비정규화). 카드 통계는 조회 시 계산.
- **삭제는 애플리케이션에서 순서대로**(FK는 두되 `ON DELETE CASCADE` 안 씀). 탈퇴 시 회원 정보는 `withdrawn_users`로 이관 후 `users` 삭제, 기술명 사용 횟수는 줄이지 않는다.
- **기술명 사용 횟수**는 DB 원자 연산으로 증감한다(엔티티 읽고 수정하는 방식 금지, 갱신 손실). 자동완성은 DB 조회로 먼저 구현하고, 부하 측정 후 Redis Sorted Set으로 개선한다.
- **인증**: 액세스 토큰 30분(프론트 메모리 + `Authorization: Bearer`), 리프레시 토큰 14일 + 로테이션(HttpOnly·Secure·SameSite=Strict·`Path=/api/auth` 쿠키). 리프레시 토큰은 Redis에 `refresh:{userId}` 해시로 기기별 저장(원문 대신 해시). 비밀번호 변경·탈퇴 시 키 전체 삭제.
- **재발급 API는 쿠키 우선, 없으면 요청 본문**에서 리프레시 토큰을 읽는다(추후 앱 대비).
- **앱 클라이언트**(`X-Client-Type: app` 헤더)는 리프레시 토큰을 쿠키 대신 응답·요청 본문으로 주고받는다. 웹은 쿠키 유지. 로직은 한 벌, 전달 통로만 다르다. 앱 출처만 CORS 허용. 앱은 웹 완성 후 Capacitor로 감싼다.
- **성장 단계**(담아둠·도전 중·감 잡는 중·완성)는 카드의 가장 좋은 결과로 정하고 저장하지 않는다. 서버는 `bestResult`만 내려주고 단계 이름·그림은 프론트에서 매핑한다.
- **UI는 `docs/04-ui-design.md`(v3 확정)를 따른다.** 시안: https://claude.ai/artifact/WvP5LUQ7WNiFafbwwpwdNQ (`v3 확정` 페이지)

## 구현 시 주의할 것 (기억해둔 함정)

- **토큰 재발급 동시 요청 문제**: 통계 화면처럼 API를 동시에 여러 개 호출하다 액세스 토큰이 만료되면, 여러 요청이 동시에 재발급을 시도한다. 로테이션 때문에 두 번째부터는 "이미 쓴 토큰 재사용"으로 감지돼 정상 사용자가 강제 로그아웃된다.
  - 프론트: axios 인터셉터에서 재발급은 1회만 보내고 나머지 요청은 대기열에서 기다렸다 새 토큰으로 재시도
  - 서버: 직전에 폐기된 리프레시 토큰은 짧은 유예 시간(예: 10초) 동안 재사용 감지에서 제외
  - **인증/재발급을 구현하는 작업에서는 이 내용을 사용자에게 먼저 상기시키고 시작한다.**
- `TOKEN_EXPIRED`일 때만 재발급을 시도한다. `TOKEN_INVALID`는 재발급하지 않는다.
- `pg_trgm`은 3글자 단위 색인이라 1~2글자·한글 검색은 EXPLAIN과 실제 데이터로 검증한다.
- 탈퇴·카드 삭제 시 Redis 삭제(토큰, 통계 캐시)는 **트랜잭션 커밋 이후**에 한다.

## 아직 정하지 않은 것

- 기술명 등록 방식: 현재 문서는 `INSERT ... ON CONFLICT DO NOTHING` 후 재조회. `ON CONFLICT DO UPDATE SET usage_count = usage_count + 1 ... RETURNING id`로 "없으면 생성, 있으면 +1"을 한 쿼리로 처리하는 안이 있다. 카드 생성 API 구현 전에 사용자와 확정한다.
- 배포 구성: CloudFront 경로 분리까지만 정해졌다. 인프라 작업 때 정한다.

## 작업 방식

- 한 번에 큰 범위를 만들지 말고, 작업 단위(예: 초기 세팅 → 회원·인증 → 카드 → 기록 → 통계)로 나눠 진행한다.
- 새 기능은 테스트와 함께 만든다. 리포지토리·쿼리 테스트는 H2가 아니라 Testcontainers PostgreSQL로 한다(PostgreSQL 전용 문법을 쓰기 때문).
- 설계상 선택을 할 때는 짧게라도 근거를 남긴다(커밋 메시지, 코드 주석, 또는 `docs/`).
- 커밋·푸시는 사용자가 요청할 때만 한다.
- 브랜치·커밋·PR 규칙은 `docs/05-git-convention.md`가 원본이다. `main`·`develop`에 기능 코드를 직접 커밋하지 않는다.
- 코드 작성 규칙은 `.claude/rules/`(backend, backend-test, frontend)에 있다. 해당 경로 파일을 다룰 때 읽힌다.
- **문서 원본은 한 곳**: 설계 결정과 근거는 `docs/`, 작업 함정과 결정 요약은 이 파일, docs에 없는 코드 작성 규칙은 `.claude/rules`. 다른 곳에는 내용을 복사하지 말고 위치만 가리킨다(두 곳에 쓰면 한쪽만 고쳐져 어긋난다).

## 기능 작업 워크플로우

기능 하나(예: 회원·인증)를 아래 순서로 진행한다. **멈춤** 표시가 없는 단계는 사용자 확인 없이 이어서 진행한다.

1. `develop` 최신화 → `feature/{작업명}` 브랜치 생성
2. 설계 확인: 관련 `docs/`와 CLAUDE.md 함정 항목을 읽고, 이번 작업 범위와 구현 계획을 짧게 정리한다.
   - **멈춤**: 계획을 사용자에게 보여주고 시작한다. 인증 작업이면 "토큰 재발급 동시 요청 문제"를 먼저 상기시킨다.
   - **멈춤**: "아직 정하지 않은 것"에 걸리거나 설계와 다르게 구현해야 하면 사용자에게 묻는다.
3. 백엔드 구현 + 테스트(Testcontainers). 작은 단위로 나눠 진행한다.
4. `./gradlew test` 통과 확인. 실패하면 고치고 다시 돌린다.
5. `reviewer` 서브에이전트로 검토 → 지적 사항을 고치고 4로 돌아간다. 고치지 않기로 한 지적은 이유를 남긴다.
6. 구현하며 설계가 바뀌었으면 `docs/`(원본)를 먼저 고치고, 이 파일의 요약이 영향을 받으면 함께 맞춘다.
7. **멈춤**: 결과(변경 요약, 테스트 결과, 리뷰 결과, 문서 변경)를 보고하고 커밋·PR 여부를 묻는다.
8. 승인되면 커밋 → 푸시 → `develop` 대상 PR 생성(`.github/pull_request_template.md` 형식). 머지는 사용자가 한다.
9. PR을 올린 뒤 이어서 **다음 기능의 계획**(2단계 내용: 범위, 구현 순서, 미정 사항·질문)을 세워 PR 결과와 함께 보고한다. 다음 기능의 구현은 PR이 머지되고 사용자가 시작을 승인한 뒤 1단계부터 진행한다.
10. 프론트 화면은 해당 API가 `develop`에 머지된 뒤 별도 세션으로 진행할 수 있다(백엔드 다음 기능과 병렬).

## 명령어

```
cp .env.example .env                       # 최초 1회 (로컬 접속 정보, gitignore 대상)
docker compose up -d                       # PostgreSQL(호스트 5433), Redis(호스트 6380)
docker compose ps                          # healthy 확인

cd backend && ./gradlew bootRun            # local 프로필, :8080 (Flyway 자동 적용)
cd backend && ./gradlew test               # Testcontainers — Docker 실행 필요

cd frontend && nvm use && npm install      # Node 26 (.nvmrc)
cd frontend && npm run dev                 # :5173, /api → :8080 프록시
cd frontend && npm run lint && npm run build
cd frontend && npm run gen:api             # 백엔드 실행 중일 때 OpenAPI → src/types/openapi.d.ts

psql -h localhost -p 5433 -U polekitlist polekitlist   # DB 접속 (비밀번호는 .env)
```

- Swagger UI(local만): http://localhost:8080/api/swagger-ui.html, 명세: `/api/docs`
- 버전: Java 25 (Gradle toolchain 자동 다운로드), Spring Boot 4.1.2, Gradle 9.9.1, PostgreSQL 18.6, Redis 8.10, Node 26
- 호스트에 이미 PostgreSQL(5432)·Redis(6379)가 떠 있을 수 있어 컨테이너는 5433·6380으로 연다.
