---
paths:
  - "backend/**"
---

# 백엔드 코드 규칙

이 파일은 설계 문서와 CLAUDE.md에 **없는** 코드 작성 규칙만 둔다. 설계 결정과 그 금지 사항(ORDINAL, CASCADE, `ddl-auto`, 사용 횟수 원자 연산, 소유권 404, 시간대 등)은 CLAUDE.md "핵심 결정"이 원본이며 여기서 반복하지 않는다. 근거는 `docs/02`·`docs/03`. 처음엔 핵심만 두고, 같은 설명을 반복하게 되면 추가한다.

## 구조

- 도메인 패키지(`auth`, `member`, `techname`, `card`, `record`, `stats`) 안에 `controller`·`service`·`repository`·`domain`(엔티티)·`dto`를 둔다. 공통 코드는 `global`.
- Controller는 Service만 호출한다. Repository를 직접 부르지 않는다.
- 트랜잭션은 Service에 건다. 조회 전용 메서드는 `@Transactional(readOnly = true)`.

## 작성 규칙

- DTO는 `record`로 만들고, 검증 어노테이션(`@NotBlank`, `@Size` 등)은 요청 DTO에 단다.
- 응답은 항상 `ApiResponse.ok(...)`로 감싼다. 생성은 `ResponseEntity.status(201)`, 그 외 200.
- 비즈니스 오류는 `throw new BusinessException(ErrorCode.XXX)`. 새 코드가 필요하면 `ErrorCode`에 추가하고 `docs/02` 9장도 고친다.
- 메서드 이름은 동사 + 목적어(`createCard`, `findCardById`), boolean은 `is`/`has`/`can`으로 시작한다.
- Lombok은 `@Getter`, `@RequiredArgsConstructor`, 엔티티의 `@NoArgsConstructor(access = PROTECTED)`, `@Slf4j`만 쓴다.
- 날짜 계산은 `KstDates`(주입된 `Clock` 사용)를 쓴다. `LocalDate.now()`를 직접 부르지 않는다(테스트에서 시간을 고정할 수 없다).
- 설계상 선택을 한 코드에는 왜 그렇게 했는지 짧은 주석을 남긴다.

## 금지

- `@Autowired` 필드 주입 (생성자 주입만)
- 엔티티를 API 응답으로 그대로 반환
- 엔티티에 `@Setter`, `@Data`, `@Builder` (상태 변경은 의미 있는 메서드로)
- `Optional`을 필드나 메서드 파라미터로 사용
- 비밀값을 코드·설정 파일에 직접 작성 (환경변수만)

## Spring Boot 4 주의 (헷갈리기 쉬운 것)

- Jackson 3: 직렬화 클래스는 `tools.jackson.*`(`JsonMapper` 등). 어노테이션만 `com.fasterxml.jackson.annotation.*`에 남아 있다.
- 웹 스타터는 `spring-boot-starter-webmvc`. 테스트 자동 설정은 `org.springframework.boot.webmvc.test.autoconfigure.*`(예: `AutoConfigureMockMvc`).
- Testcontainers 2: `org.testcontainers.postgresql.PostgreSQLContainer`, 의존성 `testcontainers-postgresql`.
- 목 빈은 `@MockitoBean`(`@MockBean`은 제거됨).
- Security 7: 람다 DSL만 쓴다(`http.csrf(c -> c.disable())`). `WebSecurityConfigurerAdapter`, `and()` 체이닝은 없다.
- 확실하지 않은 API는 추측하지 말고 의존성 소스나 공식 문서로 확인한다.
