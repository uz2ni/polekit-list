# 폴킷리스트 UI 디자인

Nov 19, 2026 · **v3 확정** (성장 단계는 11.19에 4단계로 개정)

- **시안**: https://claude.ai/artifact/WvP5LUQ7WNiFafbwwpwdNQ → 캔버스 상단 페이지 **`v3 확정`** (보드 20개). `v1 초안`, `v2 컨셉`, `v4 아이템 비교`(화분 대체 아이템 검토)는 비교용으로 남겨둔 이전 시안이다.
- **기준**: 모바일 웹 375px. 데스크톱에서는 가운데 `max-w-[480px]` 컬럼으로 보여준다.
- **색 출처**: 폴크닉 디자인 시스템(https://claude.ai/artifact/MiJbWiNgz6Tqm5JnhE4ZRF)의 크림·갈색·핑크 색감을 가져왔다. 캔버스에 `polknic` 디자인 시스템으로 연결돼 있다.
- 화면 구성과 정책은 `01-requirements.md` 8장, 데이터 필드는 `02-api-design.md`를 따른다. 이 문서는 "어떻게 보이는가"만 정한다.

## 0. 컨셉과 결정 과정

**"기술마다 화분 하나, 성공하면 꽃이 핀다."** 서비스명 폴킷리스트(버킷리스트 + Pole kit)처럼 하고 싶은 기술을 담아두고 하나씩 완성해 가는 느낌을 주되, 기술 정리 도구로서 차분함을 유지한다.

| 버전 | 방향 | 결과 |
| --- | --- | --- |
| v1 | 로즈 + 스톤, Tailwind 기본 | "딱딱하고 감정이 없다" |
| v2 | 폴크닉 그대로(하늘 바탕, Jua, 캐릭터, 장난감 그림자, 축하 모달) | "귀엽지만 기술만 정리하려는 사용자에게 유치하다" |
| **v3** | 폴크닉 색감 + 차분한 레이아웃(크림 바탕·흰 카드·IBM Plex Sans KR). 성장은 작은 **화분 일러스트**(v2 그림)와 단계 이름 | **확정** |

v3에서 뺀 것: 캐릭터, Jua 글꼴, 컨페티, 기울어진 도장, 장난감 그림자, 화면 가운데 축하 모달.

**11.19 개정 (성장 단계)**: 서비스명이 폴킷리스트로 정해지면서 화분 대신 폴 클라임·원석→보석·도장판(그리고 힐 높이·실루엣 포즈 등)을 `v4 아이템 비교` 페이지에서 검토했고, **화분을 유지**하기로 했다. 대신 단계 규칙을 바꿨다.
- "한 번에 성공할 수도 있는데 여러 번 성공해야 완성되는 건 이상하다" → **성공하면 무조건 완성**.
- 단계는 적게: 5단계(기록 수·성공 수 기준) → **4단계(카드의 가장 좋은 결과 기준)**. 기록 결과 3단계(성공·부분 성공·실패)와 1:1이라 따로 설명할 규칙이 없다.

## 1. 디자인 토큰

### 1.1 Tailwind v4 테마

폴크닉 색은 Tailwind 기본 팔레트에 없어서 `@theme`에 직접 정의한다. 클래스 이름은 의미 이름(`bg-cream`, `text-ink`, `bg-rose`)으로 쓴다.

```css
/* src/assets/main.css */
@import "tailwindcss";

@theme {
  --font-sans: "IBM Plex Sans KR", "Apple SD Gothic Neo", system-ui, sans-serif;

  /* 바탕·글자 */
  --color-cream: #fffaee;        /* 화면 바탕 */
  --color-ink: #5a4237;          /* 본문·제목 (검정 대신 따뜻한 갈색) */
  --color-ink-mid: #7d6355;      /* 보조 글자 (흰 바탕 5.4:1) */
  --color-ink-soft: #9a8172;     /* 라벨·캡션, 굵은 12px 이상만 */
  --color-line: #ece3d6;         /* 카드 테두리 (= rgba(90,66,55,.10)) */
  --color-line-strong: #e2d6c4;  /* 입력 테두리 */
  --color-sunken: #f5efe6;       /* 목록 구분선, 빈 트랙 */

  /* 강조 */
  --color-rose: #bd4f76;         /* 주 버튼, 활성 탭 (흰 글자 4.6:1) */
  --color-rose-text: #a8436a;    /* 연한 면 위 강조 글자 */
  --color-pink: #f0789a;         /* 출석 표시, 진행 막대 (글자 X) */
  --color-pink-light: #f7a8bd;
  --color-pink-50: #fdeef2;      /* + 기록 버튼, 목표 달성 칩, 완성 단계 타일 */
  --color-sky-50: #eef8fc;       /* 고정 메모 면 */
  --color-sky-text: #3f7fa0;

  /* 결과 */
  --color-success-bg: #e9f6e4;  --color-success: #3d7a2d;  --color-success-bar: #79c565;
  --color-partial-bg: #fff4cc;  --color-partial: #7f6200;  --color-partial-bar: #ffd23f;
  --color-fail-bg: #f3ece2;     --color-fail: #7d6355;     --color-fail-bar: #e7dccb;

  /* 난이도 */
  --color-level-bg: #f4f0fb;  --color-level: #5b3f92;  --color-level-dot: #8e6cc4;

  /* 화분 일러스트 */
  --color-leaf: #79c565;  --color-stem: #5aa548;  --color-pot: #ee8455;  --color-pot-rim: #f6a27c;
  --color-seed: #a9785a;  --color-butter: #ffd23f;
  --color-sprout-50: #eef7ea;    /* 도전 중 타일 */
  --color-bud-50: #fff6d9;       /* 감 잡는 중 타일 */

  --radius-card: 18px;
  --radius-btn: 14px;
  --radius-chip: 7px;
}
```

폰트는 `index.html`에서 Google Fonts로 불러온다: `IBM Plex Sans KR` 400·500·600·700.

### 1.2 색 쓰임

| 역할 | 클래스 | 쓰는 곳 |
| --- | --- | --- |
| 화면 바탕 | `bg-cream` | `body`, 모든 페이지 |
| 카드·시트·탭바 | `bg-white border border-line` | 목록 카드, 통계 블록, 하단 시트, 탭바 |
| 본문 | `text-ink` | 제목, 기술명, 숫자 |
| 보조 | `text-ink-mid` | 날짜, 설명, 메모 |
| 라벨 | `text-ink-soft text-xs font-semibold` | 섹션 라벨("이번 주", "성장 단계") |
| 주 버튼 | `bg-rose text-white` | 저장·생성·로그인, FAB, 활성 탭 글자 |
| 연한 강조 | `bg-pink-50 text-rose-text` | "+ 기록", "목표 달성" 칩, "오늘" 칩 |
| 출석·진행 | `bg-pink` | 달력 출석일, 요일 점, 진행 막대 |
| 안내 면 | `bg-sky-50` | 고정 메모 |
| 오류 | `text-red-600 border-red-600` | 입력 오류 |
| 위험 버튼 | `bg-red-700 text-white` | 카드 삭제, 탈퇴 |

- **pink(#f0789a) 위에 흰 글자를 쓰지 않는다**(2.6:1). 버튼은 rose를 쓴다. 달력 출석일 숫자만 예외(굵은 짧은 숫자, 장식에 가까움).
- ink-soft는 크림·흰 바탕에서 3.4:1이라 굵은 라벨에만 쓴다. 문장은 ink-mid 이상.

### 1.3 타이포 (IBM Plex Sans KR 하나)

| 용도 | 클래스 |
| --- | --- |
| 통계 큰 숫자 | `text-[32px] font-bold leading-[38px]` |
| 카드 상세 기술명 | `text-[26px] font-bold leading-8` |
| 탭 루트 화면 제목 | `text-[22px] font-bold` |
| 앱바·시트·다이얼로그 제목 | `text-lg font-bold` |
| 카드 기술명, 본문, 입력 | `text-base` (기술명 `font-bold`) |
| 목록 항목, 보조 | `text-[15px]` / `text-sm` |
| 라벨, 칩, 캡션 | `text-xs font-semibold` / `text-[13px]` |
| 탭바 라벨 | `text-[11px] font-semibold` |

기본 굵기는 500(`font-medium`)으로 둔다(`body { font-weight: 500 }`). 입력 글자는 16px 미만으로 줄이지 않는다(iOS 확대 방지).

### 1.4 모양·간격

| 항목 | 값 | 클래스 |
| --- | --- | --- |
| 카드 | 18px, 테두리 1px, 그림자 `0 1px 2px rgba(90,66,55,.05)` | `rounded-card border border-line shadow-[0_1px_2px_rgba(90,66,55,.05)]` |
| 버튼·입력·FAB | 14–16px | `rounded-btn` |
| 칩(결과·난이도·목표 달성) | 7px | `rounded-chip` |
| 화분 타일 | 13px(목록 44px) / 18px(상세 60px) | |
| 하단 시트 | 위 24px | `rounded-t-3xl` |
| 다이얼로그 | 20px | `rounded-[20px]` |
| 화면 좌우 여백 | 16px | `px-4` |
| 카드 사이 | 8px(목록) / 12px(블록) | `gap-2` / `gap-3` |
| 터치 영역 | 최소 44px | `min-h-11`, `size-11` |

떠 있는 요소(FAB, 드롭다운, 단계 상승 알림)만 진한 그림자(`shadow-[0_10px_28px_rgba(90,66,55,.16)]`)를 쓴다.

## 2. 표시 규칙

### 2.1 성장 단계 (화분 4단계) — 신규

카드마다 화분 하나. **카드에서 지금까지 받은 가장 좋은 결과**(`bestResult`)로 정한다. 기록 횟수는 보지 않는다. 서버에 단계를 저장하지 않고 프론트에서 매핑한다.

| 단계 | 조건 | 그림 | 타일 배경 | 이름 색 |
| --- | --- | --- | --- | --- |
| 담아둠 | 기록 없음 (`bestResult = null`) | 흙 위 씨앗 | `bg-fail-bg` | `text-ink-mid` |
| 도전 중 | 실패만 있음 (`FAIL`) | 새싹(잎 2장) | `bg-sprout-50` | `text-success` |
| 감 잡는 중 | 부분 성공이 있음 (`PARTIAL`) | 분홍 꽃봉오리 | `bg-bud-50` | `text-partial` |
| 완성 | 성공이 한 번이라도 있음 (`SUCCESS`) | 분홍 꽃 + 노란 중심 | `bg-pink-50` | `text-rose-text` |

- **성공하면 무조건 완성**이다. 첫 기록이 성공이면 담아둠 → 완성으로 바로 간다. 완성 후 실패 기록이 생겨도 완성은 유지된다(가장 좋은 결과 기준이라 자연히 유지).
- 단계는 내려갈 수 있다: 유일한 성공 기록을 삭제하거나 결과를 바꾸면 이전 단계로 돌아간다(조용히 바뀜, 알림 없음).
- 카드 상태 이름은 기록 라벨과 다르게 쓴다. 카드 전체에 "실패"가 붙으면 "이 기술은 실패"로 읽혀서, 기준과 색은 결과 3단계를 따르되 이름만 도전 중 / 감 잡는 중 / 완성으로 바꿨다.
- 그림은 40×40 SVG 하나(`<PlantIcon :stage>`)로 만들고, 단계별로 부품(씨앗·줄기·잎·봉오리·꽃)의 표시 여부만 바꾼다. 경로 데이터는 시안 `V3RecordList` 보드에서 그대로 가져온다. v3 5단계에 있던 "자라는 중"(잎 3장)은 없앴다.
- 상세의 다음 단계 문구: 담아둠 "첫 기록을 남겨보세요", 도전 중·감 잡는 중 "성공 한 번이면 완성", 완성 "MM.DD 첫 성공".
- 저장·수정·삭제 전후 단계를 비교해서 **올라갔을 때만** 단계 상승 알림을 띄운다.
- ⚠️ **API 변경 필요**: 카드 목록 응답에 단계 계산용 값이 없다(`attemptCount`, `lastRecord`만 있음). `GET /api/cards` 항목에 `bestResult`(`SUCCESS / PARTIAL / FAIL / null`)를 추가해야 한다. 상세 문구의 "첫 성공 날짜"까지 쓰려면 `firstSuccessDate`도 필요(선택). `02-api-design.md`·`03-db-design.md`에 반영 필요.

### 2.2 난이도 `<DifficultyChip>`

API `INTRO / BASIC / MID / HIGH` ↔ `입문 / 초급 / 중급 / 고급`.

- 모든 단계 같은 칩: `bg-level-bg text-level text-xs font-semibold h-[22px] px-2 rounded-chip`.
- 선택 UI(카드 생성·수정): 4칸 버튼, 각 버튼에 **점 4개 중 N개 채움**(`fill-level-dot`, 빈 점 opacity .25) + 라벨. 선택 시 `border-2 border-level-dot bg-level-bg text-level font-bold`.
- 근거: 난이도는 "내 기준" 참고값이라 목록에서 눈에 띄게 할 필요가 없다. 색 단계를 빼고 글자로만 구분해 화분(완성 여부)이 주인공이 되게 했다.

### 2.3 결과 `<ResultChip>`

| enum | 라벨 | 칩 | 비율 막대 |
| --- | --- | --- | --- |
| `SUCCESS` | 성공 | `bg-success-bg text-success` | `bg-success-bar` |
| `PARTIAL` | 부분 성공 | `bg-partial-bg text-partial` | `bg-partial-bar` |
| `FAIL` | 실패 | `bg-fail-bg text-fail` | `bg-fail-bar` |

- 공통: `inline-flex items-center gap-1 h-[22px] px-2 rounded-chip text-xs font-semibold`.
- 기록 시트의 결과 버튼에는 모양 아이콘(● 채운 원 / ◐ 반 원 / ○ 빈 원)을 함께 둔다(색각 이상 대비). 선택 시 `border-2` + 해당 결과 색.
- **실패는 빨강이 아니라 베이지**다. 연습에서 실패는 정상 과정이라 경고처럼 보이지 않게 한다. 빨강은 오류·삭제에만.

## 3. 공통 컴포넌트

| 컴포넌트 | 구성 · 핵심 클래스 | 비고 |
| --- | --- | --- |
| `AppBar` | `h-14 px-2 flex items-center`. 뒤로/닫기 아이콘 버튼(44px), 제목 `text-lg font-bold`, 오른쪽 액션 | 탭 루트는 앱바 대신 큰 제목 `text-[22px] font-bold px-5` |
| `BottomTabBar` | `fixed inset-x-0 bottom-0 h-16 bg-white border-t border-line grid grid-cols-3` + safe-area. 아이콘 24px + 라벨 11px. 활성 `text-rose`, 비활성 `text-ink-soft` | 기록장·통계·마이 루트에서만. 라우트 meta `showTabBar` |
| `WeekStrip` | 흰 카드: 왼쪽 "이번 주" 라벨 + "2 / 2회" + (달성 시) 목표 달성 칩, 오른쪽 월~일 7개 점(10px, 출석 `bg-pink`, 미출석 `#efe6d8`), 오늘은 요일 글자 `text-rose` | 기록장 상단. `GET /api/stats/summary`의 `weekly` 사용 |
| `PlantIcon` | 2.1 참고. props `stage`, `size` | 타일은 부모가 감쌈 |
| `TechCardItem` | 흰 카드 한 줄: 화분 타일(44px) · 기술명 + 난이도 칩 / "단계 · N회 · MM.DD · 결과칩"(기록 없으면 "아직 기록 없음") · "+ 기록" 버튼(`h-10 px-3 rounded-xl bg-pink-50 text-rose-text font-bold`) | 기술명 `truncate`. "+ 기록"은 바로 기록 시트 |
| `Fab` | `fixed right-4 bottom-20 h-13 px-5 rounded-2xl bg-rose text-white font-bold` "+ 새 카드" | 기록장만 |
| `BaseButton` | `h-13 w-full rounded-btn font-bold`. `primary`(rose), `secondary`(`bg-white border border-line-strong text-ink`, 다이얼로그 안은 `bg-sunken`), `danger`(red-700), `danger-outline`(`bg-white text-red-700 border-red-200`) | disabled: primary `bg-[#f3c3d1]`, danger `bg-red-200` |
| `TextField` / `TextArea` | 라벨 `text-sm font-medium` + 입력 `h-12 rounded-btn border border-line-strong bg-white px-3.5 text-base` + 도움말 `text-xs text-ink-mid`. 포커스 `border-rose ring-3 ring-pink-50`. 오류 `border-red-600` + `text-red-600`, 확인 문구 `text-success`. TextArea는 `N / 1,000` | `aria-invalid`, `aria-describedby` |
| `DateField` | 달력 아이콘 + `YYYY.MM.DD (요일)`, 오늘이면 "오늘" 칩 | 실제 입력은 `<input type="date" max="오늘(KST)">` |
| `SegmentedChoice` | 결과 3칸 / 난이도 4칸 / 주간 목표 7칸(선택 `bg-rose text-white`) | `aria-pressed` 또는 `role="radio"` |
| `BottomSheet` | 딤 `bg-[rgba(60,40,30,.45)]` + 시트 `bg-white rounded-t-3xl px-5 pt-2 pb-5` + 손잡이 `w-9 h-1 rounded bg-line-strong` + 제목줄(제목·부제·X) | 딤·X·ESC로 닫힘, 스크롤 잠금, `max-h-[90dvh]` 내부 스크롤 |
| `ConfirmDialog` | 딤 + `bg-white rounded-[20px] p-5`, 제목 18px, 본문 15px ink-mid, 버튼 2칸 | `role="alertdialog"` |
| `Toast` | `fixed inset-x-5 bottom-20 bg-ink text-white rounded-xl px-4 py-3 text-sm` | 2.5초, `role="status"` |
| `LevelUpNotice` | 흰 카드 `rounded-card border border-rose/25 shadow-[0_10px_28px_rgba(90,66,55,.16)]`: 화분 타일(52px) + "감 잡는 중 → 완성"(rose-text 12px) + "크루시픽스 완성!"(15px bold) + "첫 성공을 기록했어요. 꽃이 피었어요."(13px) + 닫기. 완성이 아닌 상승(→ 도전 중, → 감 잡는 중)은 "{기술명} 감 잡는 중이에요" + "성공 한 번이면 완성이에요." | 단계가 오를 때 Toast 대신 표시. 4초 후 사라짐 |
| `GrowthStepper` | 4개 점 + 연결선. 지난 단계 `bg-pink`, 현재 `bg-rose` 16px + `ring-3 ring-pink-50`, 남은 단계 `#efe6d8`. 위에 "완성 · 11.03 첫 성공" / "감 잡는 중 · 성공 한 번이면 완성", 아래 "성공을 한 번이라도 기록하면 완성이에요. 이후 실패해도 완성은 그대로예요." | 카드 상세 |
| `Autocomplete` | 입력 아래 흰 목록 `rounded-[14px] shadow-xl p-1.5`. 항목: 기술명(일치 부분 `font-bold text-rose-text`) · `N명` · `myCardId` 있으면 "이미 내 카드 · 이동 ›" 칩(`bg-ink text-white`). 마지막 "‘입력값’ 새 기술명으로 만들기"(정확히 일치하는 이름이 없을 때만) | 200–300ms 디바운스 |
| `AttendanceCalendar` | 월 이동 + 월~일 7칸. 출석일 `size-[34px] rounded-full bg-pink text-white font-bold`, 오늘 `ring-[1.5px] ring-rose ring-offset-2`, 미래 `text-[#d9cbb8]` | **월요일 시작** |
| `EmptyState` | 씨앗 화분(56px, `bg-pink-50` 원) + 제목 20px + 설명 + 주 버튼 | 빈 기록장 |

아이콘: 선 아이콘 1.8–2px. `lucide-vue-next`로 대체 가능(ChevronLeft, X, MoreVertical, Search, Plus, Calendar, Pin, Check, AlertCircle, BarChart3, User, NotebookText). 이모지 쓰지 않음. 화분만 직접 그린 SVG.

## 4. 내비게이션

- 탭 루트: `/`(기록장), `/stats`, `/my` — 하단 탭바 표시.
- 하위 화면(카드 생성·상세·수정, 비밀번호 변경, 탈퇴, 약관): 탭바 숨김. 생성은 닫기(X), 나머지는 뒤로(‹).
- 기록 작성·수정, 주간 목표 변경은 **하단 시트**(라우트 이동 없음).
- 로그인·회원가입: 탭바 없음. 가입 성공 시 바로 기록장.

## 5. 화면별 구성

괄호 안은 시안 `v3 확정` 페이지의 보드 이름.

### 01 로그인 (`V3Login`)
- 로고(rose 둥근 사각형 + 흰 폴 아이콘) "폴킷리스트", 부제 "기술마다 쌓이는 나의 폴 기록".
- 이메일, 비밀번호, [로그인], "아직 계정이 없나요? 회원가입".
- `LOGIN_FAILED`: 폼 위 빨간 안내 박스 "이메일 또는 비밀번호가 맞지 않아요." + 두 입력 빨간 테두리.

### 02 회원가입 (`V3Signup`)
- 닉네임 → 이메일 → 비밀번호 → 비밀번호 확인 → 폴 시작일(선택) → 주간 출석 목표(1~7, 기본 2) → 동의(전체 / [필수] 이용약관 보기 / [필수] 개인정보 보기) → 안내 박스 → [가입하기].
- 닉네임·이메일 blur 시 `GET /api/members/check`: "사용할 수 있는 닉네임이에요."(success) / "이미 가입된 이메일이에요."(red).
- 안내 박스(partial 색): "아직 이메일 인증과 비밀번호 찾기가 없어요. 이메일과 비밀번호를 꼭 기억해 주세요."

### 03 기록장 (`V3RecordList`, `V3RecordListEmpty`, `V3LevelUp`)
- 제목 "기록장" → `WeekStrip` → 검색 입력 → `TechCardItem` 목록(API 정렬 그대로) → FAB "+ 새 카드".
- 저장 후: 단계가 올랐으면 `LevelUpNotice`, 아니면 토스트 "{기술명} 기록을 저장했어요".
- 빈 상태: 씨앗 화분 + "첫 기술 카드를 만들어보세요" + "연습하는 기술마다 카드를 하나 만들고 성공을 기록하면 꽃이 피어요." + [+ 새 카드 만들기] + 예시. 빈 상태에서는 검색창·WeekStrip 숨김.

### 04 카드 생성 (`V3CardCreate`, `V3CardDuplicate`)
- X + "새 카드". 기술명(자동완성) → 난이도(필수) → 고정 메모(선택) → 하단 [카드 만들기].
- 도움말 "변형·콤보도 각각 카드로 만들어요. 예: 아이샤 → 브라스".
- 409 `DUPLICATE_CARD`: "이미 있는 카드예요 / ‘아이샤’ 카드가 이미 있어요. 기존 카드로 이동할까요?" [취소] [카드로 이동].
- 생성 성공 → 카드 상세 + 첫 기록 시트 자동 열기.

### 05 카드 상세 (`V3CardDetail`, `V3CardDelete`)
- 뒤로 + ⋮(카드 수정 / 카드 삭제).
- 머리: 화분 타일(60px) + 기술명 26px + 난이도 칩 + "첫 기록 YYYY.MM.DD · N일째"(첫 기록일부터 오늘까지, 첫날 = 1일째. 기록 없으면 숨김).
- `GrowthStepper` 카드 → 통계 카드(시도·성공·부분·실패 + 비율 막대) → 고정 메모(sky-50, 없으면 숨김) → "기록 N" 목록(날짜 · 결과칩 · 메모, 20개씩 무한 스크롤) → 하단 [+ 기록 추가].
- 삭제 확인: "‘아이샤’ 카드를 삭제할까요? / 기록 12개도 함께 삭제되고 통계에서 빠져요. 삭제하면 되돌릴 수 없어요." [취소] [삭제].

### 06 카드 수정 (`V3CardEdit`)
- 생성과 같은 폼, 값 채움, 버튼 [저장]. 이름 중복 시 "이미 같은 이름의 카드가 있어요. 그 카드로 이동".
- 난이도 도움말 "난이도를 바꾸면 통계도 바뀐 값으로 계산돼요."

### 07 기록 시트 (`V3RecordSheet`, `V3RecordEditSheet`)
- "기록 추가"/"기록 수정" + 부제 기술명 + X.
- 날짜(기본 오늘, "오늘 이전 날짜만 고를 수 있어요.") → 결과 3버튼(필수, 기본값 없음, 미선택 시 저장 비활성) → 메모(0/1,000) → [저장].
- 수정 시트 하단은 [삭제(outline)] 1 : [저장] 2.

### 08 통계 (`V3Stats`, `V3StatsLow`)
1. **이번 주 출석**: "11.09 – 11.15", "2 / 2회", 진행 막대, 달성 시 "목표 달성" 칩 + "주 2회 목표를 채웠어요." / 미달 시 `rate`% + "목표까지 N일 남았어요".
2. **출석 달력**: "이번 달 N일 출석".
3. **성장 현황**(신규): 오른쪽에 "완성 N / 전체", 단계별 카드 수 막대(완성 pink · 감 잡는 중 butter · 도전 중 leaf · 담아둠 fail-bar) + 4칸 숫자. 카드 목록(`bestResult` 포함)으로 프론트에서 계산.
4. **내가 가장 잘하는 기술**: 화분 타일 + 기술명 + 난이도 + "성공 N회 · 시도 N회". 없으면 "아직 완성한 기술이 없어요. 첫 성공을 기록하면 여기에 보여요."
5. **가장 많이 시도한 기술**(최대 5): 순위(1위 rose) + 기술명 + 비율 막대(pink-light) + "N회".
6. **최근 시도한 기술**(최대 5): 기술명 + MM.DD + 결과칩.
- 모든 기술 항목 → 카드 상세.

### 09 마이 (`V3My`, `V3GoalSheet`)
- 프로필(닉네임 첫 글자 원형 아바타 `bg-pink-50 text-rose-text`, 닉네임, 이메일).
- 그룹: 연습 설정(주간 출석 목표 "주 N회", 폴 시작일) / 계정(비밀번호 변경, 로그아웃) / 정보(이용약관, 개인정보 처리방침). 맨 아래 작은 "회원 탈퇴" 링크.
- 주간 목표 = 하단 시트, 1~7 버튼, "주 중간에 바꾸면 이번 주 출석률도 새 목표로 다시 계산돼요.", [주 N회로 저장].
- 폴 시작일 = 날짜 선택(오늘 이전) + 비우기 가능.

### 10 비밀번호 변경 (`V3PasswordChange`)
- 현재 → 새 비밀번호 → 확인 → 안내 "변경하면 모든 기기에서 로그아웃돼요. 이 기기에서도 새 비밀번호로 다시 로그인해 주세요." → [변경하기].
- `PASSWORD_MISMATCH`: "현재 비밀번호가 맞지 않아요." 성공 시 로그인 화면 + 토스트.

### 11 회원 탈퇴 (`V3Withdraw`)
- "탈퇴하기 전에 확인해 주세요" → 빨간 박스(삭제되는 것: 카드 N개·기록 N개, 메모, 달력·통계) → 처리 안내(회원 정보 1년 보관 후 파기, 기술명은 자동완성에 남되 등록자 비공개, 재가입 가능) → 비밀번호 → 동의 체크 → [탈퇴하기(red-700)].
- N은 `GET /api/cards` 결과의 카드 수와 `attemptCount` 합.

### 12 약관 (`V3Terms`)
- 뒤로 + "약관 및 정책", 탭 [이용약관 | 개인정보 처리방침]. 본문은 별도 작성(시안은 자리표시). `/terms?tab=privacy`로 탭 지정 진입.

## 6. 문구 톤

- 해요체, 다정하되 담백하게. "12번째 기록이에요", "성공 한 번이면 완성이에요".
- 에러 메시지는 API 메시지 톤("카드를 찾을 수 없어요.")과 맞춘다.
- 날짜: 목록 `MM.DD (요일)`, 상세·설정 `YYYY.MM.DD`, 기간 `MM.DD – MM.DD`. 모두 KST.
- 단위: 시도 "N회", 출석 "N일", 사용자 수 "N명", 글자 수 "N / 1,000".

## 7. 프론트 구현 시 주의할 점

- **"오늘"은 KST로 계산**한다(`todayKST()` 하나로 통일). `DateField`의 `max`, "오늘" 칩, 달력의 오늘, "N일째" 계산 모두 같은 유틸을 쓴다.
- 달력은 **월요일 시작**: 앞 빈칸 수 = `(getDay() + 6) % 7`.
- **성장 단계는 순수 함수 하나**(`stageOf(bestResult)`: `SUCCESS→완성, PARTIAL→감 잡는 중, FAIL→도전 중, null→담아둠`)로 만들고 단위 테스트한다. 단계 상승 알림은 저장 전 카드 값과 저장 후 재조회 값을 이 함수로 비교한다.
- 기록 저장·수정·삭제 후 카드 목록, 카드 상세, 기록 목록, 통계 요약, 출석 달력 쿼리를 무효화한다(TanStack Query `invalidateQueries`).
- 기록장은 카드 목록 + 통계 요약(WeekStrip) 2개, 통계 화면은 요약 + 달력 2개를 동시에 호출한다 → axios 재발급 대기열 필수(CLAUDE.md "토큰 재발급 동시 요청 문제").
- 하단 시트·다이얼로그가 열리면 `body` 스크롤 잠금, 시트는 `max-h-[90dvh]` + 내부 스크롤로 키보드에 저장 버튼이 가리지 않게.
- 하단 고정 요소(탭바, 하단 버튼, FAB, 알림)는 `env(safe-area-inset-bottom)`을 더한다. viewport에 `viewport-fit=cover`.
- 결과·난이도·단계의 라벨과 클래스는 매핑 객체 하나(`src/constants/display.ts`)에서만 관리한다. Tailwind는 클래스를 정적으로 스캔하므로 `bg-${x}`처럼 조합하지 말고 완성된 클래스 문자열을 적는다.
- 자동완성은 디바운스 + 이전 요청 취소. 한글 조합 중에도 검색되게 `v-model` 대신 `@input`으로 값을 읽는다.
- 터치 영역 44px 이상, 아이콘 버튼 `aria-label`, 화분 SVG는 옆에 단계 이름 텍스트가 있으므로 `aria-hidden`.

## 8. 아직 정할 것 / 다른 문서 반영 필요

- **카드 목록 API에 `bestResult` 추가** — 화분 단계·성장 현황에 필요. `02-api-design.md` 6장 목록 응답과 카드 목록 쿼리(`03-db-design.md`)에 반영해야 한다. 카드 목록 쿼리에서 `bool_or(result = 'SUCCESS')`, `bool_or(result = 'PARTIAL')`, `count(*)`를 함께 집계해 우선순위로 정하면 된다. (예전 초안의 `successCount` 대신)
- **성장 단계 정책** — "성공 한 번 = 완성, 가장 좋은 결과로 4단계"는 기획 정책이다. `01-requirements.md` 정책·화면 구성에 반영해야 한다.
- **기획에 없던 화면 요소**(v3에서 추가): 기록장 WeekStrip, 화분 4단계와 단계 상승 알림, 통계 "성장 현황", 탈퇴 동의 체크. 확정되면 `01-requirements.md` 8장 화면 구성에 반영한다.
- **로고** — 지금은 임시(rose 둥근 사각형 + 흰 폴 아이콘 + "폴킷리스트" 글자). 별도 로고 디자인 여부는 미정, 배포 전에 정한다.
- **폴크닉 세계관 로드맵(나중에)**: 2단계 = 내 폴메이트 캐릭터(출석·기록 경험치, 성공한 기술 = 캐릭터가 배운 동작), 3단계 = 폴크닉 연동(같은 계정으로 캐릭터·동작 공유). MVP 범위 밖.
