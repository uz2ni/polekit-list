# 폴킷리스트 (PoleKit List)

폴댄서가 기술(무브) 단위로 연습 기록을 쌓고 개인 통계를 보는 서비스입니다. 기술 1개가 카드 1개이고, 카드 아래에 날짜·결과·메모로 기록이 쌓이며, 주간 출석률·출석 달력·가장 많이 시도한 기술 같은 개인 통계를 보여줍니다. 백엔드 설계·구현 역량을 보여주는 1인 포트폴리오 프로젝트이며, 설계 근거는 [`docs/`](docs/)에 정리되어 있습니다.

| 문서 | 내용 |
| --- | --- |
| [01-requirements.md](docs/01-requirements.md) | 기능 요구사항, 정책, 화면 목록 |
| [02-api-design.md](docs/02-api-design.md) | 엔드포인트, 공통 응답 형식, 에러 코드, 리프레시 토큰 구조 |
| [03-db-design.md](docs/03-db-design.md) | 테이블·인덱스·쿼리, 동시성 처리 |
| [04-ui-design.md](docs/04-ui-design.md) | UI 디자인(토큰, 컴포넌트, 화면 구성, 성장 단계) |
| [05-git-convention.md](docs/05-git-convention.md) | 브랜치·커밋·PR 규칙 |

## 기술 스택

| 영역 | 사용 기술 |
| --- | --- |
| Backend | Java 25, Spring Boot 4.1 (Web MVC, Validation, Data JPA, Security, Data Redis), Flyway, springdoc-openapi, jjwt |
| DB / Cache | PostgreSQL 18 (`pg_trgm`), Redis 8 |
| Frontend | Vue 3, Vite 8, TypeScript, Vue Router, Pinia, TanStack Query, axios, Tailwind CSS 4 |
| Test | JUnit 5, Testcontainers (PostgreSQL, Redis) |
| Local | Docker Compose |

## 저장소 구조

```
polekit-list/
├── backend/            Spring Boot API (Gradle)
│   └── src/main/java/com/yujamong/polekitlist/
│       ├── auth, member, techname, card, record, stats   도메인 패키지
│       └── global/     공통 응답·예외·보안·설정·BaseEntity·시간 유틸
├── frontend/           Vue 3 + Vite
│   └── src/{api,components,pages,router,stores,types}
├── docs/               설계 문서
└── docker-compose.yml  로컬 PostgreSQL + Redis
```

## 사전 준비물

- **Docker** (Docker Desktop 등) — PostgreSQL·Redis 컨테이너, 테스트용 Testcontainers
- **JDK** — 아무 버전이나 Gradle 실행용으로 있으면 됩니다. 빌드에 쓰는 JDK 25는 Gradle toolchain이 없으면 자동으로 내려받습니다.
- **Node.js 26 (LTS)** — `nvm use` 로 `.nvmrc` 버전 사용

## 로컬 실행

```bash
# 1. 환경변수 파일 준비 (최초 1회) — POSTGRES_PASSWORD를 원하는 값으로 바꾼다
cp .env.example .env

# 2. PostgreSQL, Redis 실행 (호스트 포트 5433, 6380)
docker compose up -d
docker compose ps            # 둘 다 (healthy) 확인

# 3. 백엔드 실행 (local 프로필, http://localhost:8080) — 시작 시 Flyway가 스키마를 만든다
cd backend && ./gradlew bootRun

# 4. 프론트엔드 실행 (http://localhost:5173, /api 는 8080으로 프록시)
cd frontend && nvm use && npm install && npm run dev
```

브라우저에서 http://localhost:5173 을 열면 메인 화면에 백엔드 연결 상태(DB·Redis)가 표시됩니다.

## 테스트

```bash
cd backend && ./gradlew test          # Docker 실행 중이어야 함 (Testcontainers)
cd frontend && npm run lint && npm run build
```

## API 문서

- Swagger UI (local 프로필에서만): http://localhost:8080/api/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/api/docs
- 프론트 타입 생성: 백엔드 실행 중에 `cd frontend && npm run gen:api` → `src/types/openapi.d.ts`

## 프로필과 환경변수

| 프로필 | 용도 | 접속 정보 |
| --- | --- | --- |
| `local` | 로컬 개발 (`bootRun` 기본) | 루트 `.env` (`POSTGRES_*`, `REDIS_PORT`) |
| `test` | 테스트 | Testcontainers가 자동 주입 |
| `prod` | 운영 | `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `REDIS_HOST`, `REDIS_PORT`, `REDIS_PASSWORD`, `REDIS_SSL_ENABLED` |

비밀값은 코드와 저장소에 넣지 않습니다. `.env`는 gitignore 대상이고 `.env.example`만 커밋합니다.
