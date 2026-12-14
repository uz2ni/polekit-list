---
paths:
  - "backend/src/test/**"
---

# 백엔드 테스트 규칙

- **새 기능은 테스트와 함께** 만든다. 기능 PR에 테스트가 없으면 미완성이다.
- **DB가 닿는 테스트는 Testcontainers PostgreSQL**로 한다. H2 금지(`lower()` 인덱스, `pg_trgm`, `ON CONFLICT` 등 PostgreSQL 문법을 쓴다).
  - 통합 테스트는 `@IntegrationTest`(Testcontainers PostgreSQL·Redis + test 프로필)를 붙인다.
- **단위 테스트**: 외부 의존이 없는 로직(도메인 규칙, 시간 계산, 토큰 파싱)은 Spring 없이 JUnit + Mockito로 빠르게 테스트한다.
- **구조**: Given-When-Then 순서로 쓰고, 구분이 필요하면 `// given` `// when` `// then` 주석을 단다.
- **이름**: `@DisplayName`은 한국어로 "무엇을 하면 어떻게 된다"를 쓴다. 관련 테스트는 `@Nested`로 묶는다.
- **API 테스트는 응답 형식까지 확인**한다: 상태 코드, `success`, `data` 또는 `error.code`. 실패 케이스는 `docs/02`의 에러 코드와 맞는지 본다.
- **꼭 넣을 경계 케이스**: 남의 리소스 접근(404), 인증 없음(401), 검증 실패(400 + `fields`), 중복(409), 시간 경계(KST 자정, 월요일 시작).
- **시간 의존 테스트**는 `Clock`을 고정해서 쓴다. 실제 현재 시각에 따라 결과가 바뀌는 테스트를 만들지 않는다.
- 테스트끼리 데이터가 섞이지 않게 한다(`@Transactional` 롤백 또는 테스트별 데이터 정리).
