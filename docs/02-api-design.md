# 폴킷리스트 API 설계

Nov 2, 2026 · @유자

## 1. 설계 결정

기획 문서에서 미뤄둔 결정은 아래처럼 확정했다.

| 항목 | 제안 | 근거 |
| --- | --- | --- |
| 카드 목록 페이징 | 페이징 없이 전체 반환 | 사용자 1명의 카드는 많아야 수십\~수백 개다. 정렬 기준(최근 기록일)이 기록할 때마다 바뀌어 페이지 경계가 흔들린다. |
| 기록 목록 페이징 | 커서 기반, 20건씩 | 오프셋 방식은 스크롤 중 새 기록이 추가되면 중복·누락이 생긴다. 커서(기록 날짜, id)는 인덱스를 그대로 타서 기록이 쌓여도 느려지지 않는다. |
| 통계 API 구성 | 요약 1개 + 출석 달력 1개 | 주간 출석률·잘하는 기술·많이 시도한·최근 시도한 기술은 화면 진입 시 함께 필요하므로 한 번에 내려준다. 달력만 월 이동이 있어 분리한다. 동시 요청 수가 줄어 토큰 재발급 경합도 줄어든다. |
| 기술명 사용 횟수 원본 | DB가 원본. 자동완성은 DB 조회로 먼저 구현하고, 측정 후 Redis로 개선 | 카드 생성·삭제와 같은 트랜잭션에서 DB 값을 바꿔 정합성을 보장한다. 자동완성은 글자 입력마다 호출돼 호출량이 가장 많은 API지만, 이 규모에서는 접두어 LIKE + 사용 횟수 정렬 조회로 충분하다. 그래서 DB로 먼저 구현하고 부하 테스트로 응답 시간을 측정한 뒤, 접두어별 Redis Sorted Set(점수 = 사용 횟수)으로 바꿔 개선 수치를 비교한다. Redis 값이 유실되면 DB에서 다시 만든다. |

## 2. 공통 규칙

- **경로**: 모든 API는 `/api`로 시작한다. 프론트와 같은 도메인에서 CloudFront가 `/api/*`를 백엔드로 보낸다.
- **인증**: 인증이 필요한 API는 `Authorization: Bearer {accessToken}` 헤더로 받는다. 표의 "인증" 열이 O인 API가 대상이다.
- **소유권**: 다른 사용자의 카드나 기록에 접근하면 403이 아니라 404를 돌려준다. 존재 여부 자체를 노출하지 않기 위해서다.
- **성공 응답**: 모든 응답을 `{"success": true, "data": {...}}` 형태로 감싼다. 생성은 201, 그 외 성공은 200이며, 돌려줄 값이 없으면 `data`는 `null`이다. 아래 API별 응답 예시는 `data` 안의 내용만 적는다.
- **에러 응답**: `{"success": false, "error": {"code": "CARD_NOT_FOUND", "message": "카드를 찾을 수 없어요.", "fields": [...]}}` 형식. `fields`는 입력값 검증 실패 시에만 담는다.
- **날짜**: 기록 날짜, 폴 시작일처럼 날짜만 있는 값은 `YYYY-MM-DD`. 생성·수정 시각은 ISO-8601 오프셋 포함(`2026-11-02T00:10:00+09:00`). 주간·월간 계산은 KST 기준.
- **Enum**
  - 난이도 `difficulty`: `INTRO`(입문), `BASIC`(초급), `MID`(중급), `HIGH`(고급). DB에는 1\~4 숫자로 저장하고 AttributeConverter로 명시적으로 매핑한다. 숫자로 저장해야 난이도 순 정렬이 그대로 되고, ORDINAL 방식은 enum 순서가 바뀌면 기존 데이터 의미가 틀어져 쓰지 않는다.
  - 결과 `result`: `SUCCESS`(성공), `PARTIAL`(부분 성공), `FAIL`(실패)
- **문서화**: springdoc으로 OpenAPI 명세를 자동 생성하고, 프론트는 이를 기준으로 TS 타입을 생성한다.

## 3. 인증 API

| 메서드 | 경로 | 인증 | 설명 |
| --- | --- | --- | --- |
| POST | /api/auth/signup | X | 회원가입. 성공 시 바로 로그인 상태로 토큰 발급 |
| POST | /api/auth/login | X | 로그인 |
| POST | /api/auth/refresh | X | 액세스 토큰 재발급, 리프레시 토큰 로테이션 |
| POST | /api/auth/logout | O | 현재 기기 로그아웃 |

**회원가입 요청**

```json
{
  "nickname": "폴린이",
  "email": "user@example.com",
  "password": "abcd1234",
  "poleStartDate": "2025-03-01",
  "weeklyGoal": 2,
  "termsAgreed": true,
  "privacyAgreed": true
}
```

- `poleStartDate`는 생략 가능, `weeklyGoal` 생략 시 2. 동의 값이 false면 400.

**로그인·회원가입·재발급 응답 (201 / 200)**

```json
{ "accessToken": "eyJ...", "expiresIn": 1800 }
```

- 리프레시 토큰은 `Set-Cookie: refresh_token=...; HttpOnly; Secure; SameSite=Strict; Path=/api/auth; Max-Age=1209600`로 내려준다.
- 재발급은 쿠키를 먼저 읽고, 없으면 본문 `{"refreshToken": "..."}`에서 읽는다 (추후 앱 대비).
- 로그아웃은 Redis에서 해당 리프레시 토큰을 지우고 같은 쿠키를 `Max-Age=0`으로 내려 200을 반환한다.

**앱 클라이언트 (요청 헤더 `X-Client-Type: app`)**

앱(Capacitor)은 쿠키가 안정적으로 동작하지 않으므로, 이 헤더가 있으면 리프레시 토큰을 쿠키 대신 응답 본문으로 주고받는다.

```json
{ "accessToken": "eyJ...", "refreshToken": "eyJ...", "expiresIn": 1800 }
```

| API | 웹 (헤더 없음) | 앱 (`X-Client-Type: app`) |
| --- | --- | --- |
| 가입·로그인·재발급 응답 | 리프레시 토큰을 `Set-Cookie`로, 본문에는 없음 | 본문 `refreshToken`에 담고 `Set-Cookie`는 보내지 않음 |
| 재발급 요청 | 쿠키에서 읽음 | 본문 `{"refreshToken": "..."}`에서 읽음 |
| 로그아웃 요청 | 쿠키에서 읽고 쿠키를 `Max-Age=0`으로 지움 | 본문 `{"refreshToken": "..."}`에서 읽음 |

- 헤더 값은 `app`만 인정하고, 없거나 다른 값이면 웹으로 처리한다.
- 앱은 받은 리프레시 토큰을 기기 보안 저장소(iOS Keychain, Android Keystore)에 저장한다. 웹은 지금처럼 HttpOnly 쿠키라 보안 수준이 바뀌지 않는다.
- Redis 저장 구조, 로테이션, 재사용 감지, 동시 재발급 유예는 웹·앱이 같다. 달라지는 것은 토큰을 전달하는 통로뿐이다.
- 근거: 웹에 리프레시 토큰을 본문으로 주면 XSS로 탈취될 수 있어 웹은 쿠키를 유지하고, 앱만 명시적으로 본문 방식을 고르게 했다. 엔드포인트를 앱용으로 따로 만들지 않아 인증 로직이 한 벌로 유지된다.
- 앱은 웹과 출처가 달라(`capacitor://localhost`, `https://localhost`) 앱 출처에 한해 CORS를 허용한다. 웹은 같은 출처라 그대로 CORS가 필요 없다.

**리프레시 토큰 저장 구조 (Redis)**

사용자 키 하나 아래에 기기별 리프레시 토큰을 필드로 둔다. 키 하나를 지우면 모든 기기가 로그아웃된다.

```
키:   refresh:{userId}      만료 14일 (발급할 때마다 갱신)
필드: {tokenId}             로그인·재발급마다 새로 만드는 UUID
값:   토큰 해시 + 만료 시각
```

- 리프레시 토큰은 JWT로 만들고 `sub`(userId)와 `jti`(tokenId)를 담는다. 재발급 요청에서 어느 키·필드를 볼지 바로 알 수 있다.
- 원문 대신 해시만 저장한다. Redis가 유출돼도 토큰을 그대로 쓸 수 없게 하기 위해서다.

| 상황 | Redis 동작 | 결과 |
| --- | --- | --- |
| 로그인 | 새 tokenId 필드 추가, 키 만료 갱신 | 기기 하나 추가 |
| 재발급 | 해시 비교 → 기존 필드 삭제 → 새 tokenId 필드 추가 | 로테이션 |
| 로그아웃 | 해당 tokenId 필드만 삭제 | 이 기기만 로그아웃 |
| 비밀번호 변경·탈퇴 | 키 전체 삭제 | 모든 기기 로그아웃 |
| 재사용 감지 | 서명은 유효한데 필드가 없으면 키 전체 삭제 | 탈취 의심, 전체 폐기 |

- Hash는 기본적으로 키 단위로만 만료되므로, 값의 만료 시각을 재발급 때 확인하고 지난 필드는 함께 지운다. Redis 7.4 이상이면 필드별 만료(`HEXPIRE`)를 써도 된다.
- 동시 요청으로 같은 토큰이 거의 동시에 재발급을 시도하면 재사용 감지에 잘못 걸릴 수 있다. 구현 시 프론트 재발급 대기열과 서버 유예 시간으로 처리한다.

## 4. 회원 API

| 메서드 | 경로 | 인증 | 설명 |
| --- | --- | --- | --- |
| GET | /api/members/me | O | 내 정보 조회 |
| PATCH | /api/members/me | O | 주간 출석 목표, 폴 시작일 변경 |
| PATCH | /api/members/me/password | O | 비밀번호 변경 |
| DELETE | /api/members/me | O | 회원 탈퇴 |
| GET | /api/members/check?nickname= 또는 ?email= | X | 가입 화면 중복 확인 |

**내 정보 응답**

```json
{
  "id": 1,
  "nickname": "폴린이",
  "email": "user@example.com",
  "poleStartDate": "2025-03-01",
  "weeklyGoal": 2
}
```

- 내 정보 변경: `{"weeklyGoal": 3}`처럼 바꿀 값만 보낸다. 폴 시작일을 비우려면 `null`.
- 비밀번호 변경: `{"currentPassword": "...", "newPassword": "..."}`. 성공하면 모든 기기의 리프레시 토큰을 지우고 200. 현재 기기도 다시 로그인해야 한다.
- 회원 탈퇴: `{"password": "..."}`. 카드·기록 삭제(기술명 사용 횟수는 유지), 회원 정보는 탈퇴 회원 테이블로 이관, 리프레시 토큰 삭제 후 200.
- 중복 확인 응답: `{"available": true}`.

## 5. 기술명 API

| 메서드 | 경로 | 인증 | 설명 |
| --- | --- | --- | --- |
| GET | /api/tech-names?keyword=아이&size=10 | O | 자동완성. 접두어 일치, 사용 횟수 많은 순 |

**응답**

```json
[
  { "id": 3, "name": "아이샤", "usageCount": 128, "myCardId": 12 },
  { "id": 7, "name": "아이샤 스핀", "usageCount": 34, "myCardId": null }
]
```

- `myCardId`가 있으면 이미 내 카드가 있는 기술명이다. 화면에서 "이미 내 카드 · 이동"을 보여주는 데 쓴다.
- 사용 횟수 0인 기술명은 제외한다.
- 기술명 생성 API는 따로 두지 않는다. 카드 생성 시 입력한 이름이 없으면 서버가 함께 만든다.

## 6. 카드 API

| 메서드 | 경로 | 인증 | 설명 |
| --- | --- | --- | --- |
| GET | /api/cards?keyword= | O | 내 카드 목록. 기술명 검색 가능, 페이징 없음 |
| POST | /api/cards | O | 카드 생성 |
| GET | /api/cards/{cardId} | O | 카드 상세 |
| PATCH | /api/cards/{cardId} | O | 카드 수정 |
| DELETE | /api/cards/{cardId} | O | 카드 삭제 (하위 기록 포함) |

**목록 응답**

```json
[
  {
    "cardId": 12,
    "techName": "아이샤",
    "difficulty": "MID",
    "attemptCount": 12,
    "bestResult": "PARTIAL",
    "lastRecord": { "practiceDate": "2026-10-30", "result": "PARTIAL" }
  }
]
```

- 정렬: 최근 기록 날짜 내림차순. 기록이 없는 카드는 생성일 기준으로 맨 위에 둔다.
- `lastRecord`는 기록이 없으면 `null`.
- `bestResult`: 카드 기록 중 가장 좋은 결과(`SUCCESS` > `PARTIAL` > `FAIL`), 기록이 없으면 `null`. 프론트는 이 값으로 성장 단계(담아둠·도전 중·감 잡는 중·완성)를 매핑하고, 통계 화면의 성장 현황도 이 목록으로 계산한다. 단계 이름을 서버가 내려주지 않는 이유: 단계는 화면 표현이고, 이름·그림이 바뀌어도 API를 바꾸지 않기 위해서다 (`01-requirements.md` 4.1).

**생성 요청**

```json
{ "techName": "아이샤", "difficulty": "MID", "pinnedMemo": "골반 더 열기" }
```

- 응답 201 `{"cardId": 12}`.
- 같은 기술명의 내 카드가 있으면 409 `DUPLICATE_CARD`, 응답에 `existingCardId`를 담아 화면에서 이동할 수 있게 한다.

**상세 응답**

```json
{
  "cardId": 12,
  "techName": "아이샤",
  "difficulty": "MID",
  "pinnedMemo": "골반 더 열기",
  "firstRecordDate": "2026-09-12",
  "firstSuccessDate": "2026-10-03",
  "stats": { "attempt": 12, "success": 5, "partial": 4, "fail": 3 }
}
```

- `firstRecordDate`, `firstSuccessDate`는 해당 기록이 없으면 `null`. `firstSuccessDate`는 완성 단계의 "MM.DD 첫 성공" 안내에 쓴다. 성장 단계는 `stats`로 프론트에서 계산한다(`success > 0`이면 완성).
- 기록 목록은 상세에 포함하지 않고 기록 API로 따로 불러온다 (페이징 때문).
- 수정: 바꿀 값만 보낸다. 기술명을 바꾸면 이전 기술명 사용 횟수는 줄고 새 기술명은 늘어난다.

## 7. 기록 API

| 메서드 | 경로 | 인증 | 설명 |
| --- | --- | --- | --- |
| GET | /api/cards/{cardId}/records?cursor=&size=20 | O | 카드의 기록 목록. 커서 페이징 |
| POST | /api/cards/{cardId}/records | O | 기록 작성 |
| PATCH | /api/records/{recordId} | O | 기록 수정 |
| DELETE | /api/records/{recordId} | O | 기록 삭제 |

**목록 응답**

```json
{
  "items": [
    { "recordId": 88, "practiceDate": "2026-10-30", "result": "PARTIAL", "memo": "왼쪽은 2초" }
  ],
  "nextCursor": "MjAyNi0xMC0yMHw3MQ",
  "hasNext": true
}
```

- 정렬: 기록 날짜 내림차순, 같은 날짜는 id 내림차순.
- 커서는 마지막 항목의 (기록 날짜, id)를 인코딩한 문자열이다. 첫 요청은 `cursor` 없이 보낸다.

**작성 요청**

```json
{ "practiceDate": "2026-11-01", "result": "SUCCESS", "memo": "처음 3초 홀드" }
```

- 응답 201 `{"recordId": 89}`. 미래 날짜는 400.
- 작성·수정·삭제 시 카드 통계, 기술명 통계 캐시, 출석일이 함께 바뀐다.

## 8. 통계 API

| 메서드 | 경로 | 인증 | 설명 |
| --- | --- | --- | --- |
| GET | /api/stats/summary | O | 주간 출석률, 가장 잘하는 기술, 가장 많이 시도한 기술, 최근 시도한 기술 |
| GET | /api/stats/attendance?month=2026-10 | O | 월간 출석 달력 |

**요약 응답**

```json
{
  "weekly": {
    "startDate": "2026-10-26",
    "endDate": "2026-11-01",
    "attendedDays": 2,
    "goal": 2,
    "rate": 100,
    "achieved": true
  },
  "bestCard": { "cardId": 15, "techName": "브라스 몽키", "difficulty": "MID", "successCount": 6, "attemptCount": 8 },
  "mostAttempted": [ { "cardId": 20, "techName": "피루엣 스핀", "attemptCount": 15 } ],
  "recent": [ { "cardId": 12, "techName": "아이샤", "practiceDate": "2026-10-30", "result": "PARTIAL" } ]
}
```

- `rate`는 0\~100 정수, 목표 이상이면 100으로 자른다.
- `bestCard`는 후보가 없으면 `null`. `mostAttempted`, `recent`는 최대 5개.
- 요약 결과는 Redis에 캐시하고, 기록·카드가 바뀌면 해당 사용자 캐시를 지운다.

**출석 달력 응답**

```json
{ "month": "2026-10", "attendedDates": ["2026-10-02", "2026-10-06"], "attendedCount": 9 }
```

- `month` 생략 시 이번 달.

## 9. 에러 코드

| HTTP | code | 상황 |
| --- | --- | --- |
| 400 | VALIDATION\_ERROR | 입력값 형식·길이 위반, 필수 동의 누락. `fields`에 항목별 사유 |
| 400 | FUTURE\_DATE | 기록 날짜가 오늘 이후 |
| 400 | FORBIDDEN\_WORD | 기술명에 금칙어 포함 |
| 400 | PASSWORD\_MISMATCH | 비밀번호 변경·탈퇴 시 현재 비밀번호 불일치 |
| 401 | LOGIN\_FAILED | 이메일 또는 비밀번호 불일치 (어느 쪽인지 구분하지 않음) |
| 401 | TOKEN\_EXPIRED | 액세스 토큰 만료. 프론트는 이 코드일 때만 재발급을 시도 |
| 401 | TOKEN\_INVALID | 위조·형식 오류 토큰 |
| 401 | REFRESH\_TOKEN\_INVALID | 리프레시 토큰 없음·만료·폐기·재사용 감지. 로그인 화면으로 |
| 404 | CARD\_NOT\_FOUND | 카드가 없거나 내 카드가 아님 |
| 404 | RECORD\_NOT\_FOUND | 기록이 없거나 내 기록이 아님 |
| 409 | DUPLICATE\_EMAIL | 이미 가입된 이메일 |
| 409 | DUPLICATE\_NICKNAME | 이미 사용 중인 닉네임 |
| 409 | DUPLICATE\_CARD | 같은 기술명의 내 카드가 있음. `existingCardId` 포함 |

`TOKEN_EXPIRED`와 `TOKEN_INVALID`를 나누는 이유: 만료일 때만 재발급을 시도하고, 위조 토큰에는 재발급을 시도하지 않게 하기 위해서다.

**공통 처리용 코드** (초기 세팅 때 추가)

위 표는 도메인 에러 목록이다. 어느 API에서든 날 수 있는 프레임워크 수준의 실패도 같은 응답 형식으로 내려주기 위해 아래 코드를 추가했다.

| HTTP | code | 상황 |
| --- | --- | --- |
| 403 | ACCESS\_DENIED | 인증은 됐지만 권한 없음 (소유권 위반은 403이 아니라 위의 404 코드를 쓴다) |
| 404 | NOT\_FOUND | 없는 API 경로 |
| 405 | METHOD\_NOT\_ALLOWED | 지원하지 않는 HTTP 메서드 |
| 500 | INTERNAL\_ERROR | 예상하지 못한 서버 오류. 원인은 로그에만 남기고 응답에 노출하지 않는다 |

- 인증 없이 보호된 API를 호출하면 `TOKEN_INVALID`(401)로 응답한다. 토큰이 아예 없을 때 `TOKEN_EXPIRED`를 주면 프론트가 불필요한 재발급을 시도하기 때문이다.
- JSON 형식 오류, 필수 파라미터 누락, 타입 변환 실패도 `VALIDATION_ERROR`로 응답한다. `fields` 항목은 `{"field": "email", "reason": "..."}` 형태다.
